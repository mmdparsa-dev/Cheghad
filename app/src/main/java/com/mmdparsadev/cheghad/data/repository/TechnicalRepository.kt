package com.mmdparsadev.cheghad.data.repository

import com.mmdparsadev.cheghad.data.api.ApiClient
import com.mmdparsadev.cheghad.data.models.CandleData
import com.mmdparsadev.cheghad.data.models.ChartTimeframe
import com.mmdparsadev.cheghad.data.models.CurrencyItem
import com.mmdparsadev.cheghad.data.models.EmaAssetAnalysis
import com.mmdparsadev.cheghad.data.models.EmaTouchStatus
import com.mmdparsadev.cheghad.data.models.TgjuHistoryResponse
import com.mmdparsadev.cheghad.data.models.TgjuSymbolMapper
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.async
import kotlinx.coroutines.awaitAll
import kotlinx.coroutines.coroutineScope
import kotlinx.coroutines.withContext
import kotlinx.serialization.json.Json
import okhttp3.OkHttpClient
import okhttp3.Request
import java.util.concurrent.ConcurrentHashMap
import java.util.concurrent.TimeUnit
import kotlin.math.abs
import kotlin.math.max
import kotlin.math.min

class TechnicalRepository {

    private val json = Json {
        ignoreUnknownKeys = true
        isLenient = true
    }

    private val client = OkHttpClient.Builder()
        .connectTimeout(10, TimeUnit.SECONDS)
        .readTimeout(10, TimeUnit.SECONDS)
        .build()

    private val candleCache = ConcurrentHashMap<String, Pair<Long, List<CandleData>>>()

    suspend fun getCandles(
        currency: CurrencyItem,
        timeframe: ChartTimeframe,
        forceRefresh: Boolean = false
    ): List<CandleData> = withContext(Dispatchers.IO) {
        val cacheKey = "${currency.symbol}_${timeframe.resolution}"
        val nowMs = System.currentTimeMillis()
        if (!forceRefresh) {
            val cached = candleCache[cacheKey]
            if (cached != null && (nowMs - cached.first) < 60_000L && cached.second.isNotEmpty()) {
                return@withContext cached.second
            }
        }

        try {
            val tgjuSymbol = TgjuSymbolMapper.toTgjuSymbol(currency.symbol)
            val toTimestamp = nowMs / 1000L
            // Pad intraday ranges so off-hours/weekends still return enough history for EMA 200.
            val minWindowSeconds = if (timeframe.secondsPerCandle < 86400L) 14L * 86400L else 0L
            val candleWindowSeconds = max(timeframe.secondsPerCandle * 350L, minWindowSeconds)
            val fromTimestamp = max(0L, toTimestamp - candleWindowSeconds)

            val resolutionsToTry = when (timeframe) {
                ChartTimeframe.MIN1 -> listOf("1", "5", "15", "60")
                ChartTimeframe.MIN5 -> listOf("5", "15", "60")
                ChartTimeframe.D1 -> listOf("D", "1D")
                ChartTimeframe.D5 -> listOf("5D", "D")
                ChartTimeframe.W1 -> listOf("W", "1W")
                ChartTimeframe.W2 -> listOf("2W", "W", "D")
                ChartTimeframe.M1 -> listOf("M", "1M", "W")
                ChartTimeframe.M3 -> listOf("3M", "M", "W")
                else -> listOf(timeframe.resolution)
            }

            val usdTomanRate = if (TgjuSymbolMapper.isUsdCrypto(currency.symbol)) {
                ApiClient.getLiveUsdTomanRate()
            } else {
                null
            }

            for (res in resolutionsToTry) {
                val url =
                    "https://dashboard-api.tgju.org/v1/tv2/history?symbol=$tgjuSymbol&resolution=$res&from=$fromTimestamp&to=$toTimestamp"
                val request = Request.Builder()
                    .url(url)
                    .header("Referer", "https://www.tgju.org/")
                    .header(
                        "User-Agent",
                        "Mozilla/5.0 (Windows NT 10.0; Win64; x64) AppleWebKit/537.36 (KHTML, like Gecko) Chrome/120.0.0.0 Safari/537.36"
                    )
                    .header("Accept", "application/json, text/plain, */*")
                    .build()

                client.newCall(request).execute().use { response ->
                    if (response.isSuccessful) {
                        val responseBody = response.body.string()
                        if (responseBody.isNotEmpty()) {
                            val history = json.decodeFromString<TgjuHistoryResponse>(responseBody)
                            if (history.status == "ok") {
                                val rawCandles = convertToCandles(history, currency, usdTomanRate)
                                if (rawCandles.isNotEmpty()) {
                                    val computedCandles = computeIndicators(rawCandles)
                                    candleCache[cacheKey] = nowMs to computedCandles
                                    return@withContext computedCandles
                                }
                            }
                        }
                    }
                }
            }
        } catch (_: Exception) {
        }

        emptyList()
    }

    private fun convertToCandles(
        history: TgjuHistoryResponse,
        currency: CurrencyItem,
        liveUsdTomanRate: Double?,
        maxCandles: Int = 350
    ): List<CandleData> {
        val times = history.timestamps ?: return emptyList()
        val opens = history.openPrices ?: return emptyList()
        val highs = history.highPrices ?: return emptyList()
        val lows = history.lowPrices ?: return emptyList()
        val closes = history.closePrices ?: return emptyList()
        val volumes = history.volumes ?: emptyList()

        val count = minOf(times.size, opens.size, highs.size, lows.size, closes.size)
        if (count == 0) return emptyList()

        val startIdx = max(0, count - maxCandles)
        val isToman = TgjuSymbolMapper.isTomanPrice(currency.symbol)
        val isUsdCrypto = TgjuSymbolMapper.isUsdCrypto(currency.symbol)
        val multiplier = when {
            isToman -> 0.1
            isUsdCrypto -> {
                val usdRate = liveUsdTomanRate ?: return emptyList()
                if (usdRate <= 0.0) return emptyList()
                usdRate
            }

            else -> 1.0
        }

        val list = ArrayList<CandleData>(count - startIdx)
        for (i in startIdx until count) {
            val o = opens[i] * multiplier
            val h = highs[i] * multiplier
            val l = lows[i] * multiplier
            val c = closes[i] * multiplier
            if (o <= 0.0 || c <= 0.0 || o.isNaN() || c.isNaN()) continue
            val v = if (i < volumes.size) volumes[i] else 0.0

            list.add(
                CandleData(
                    time = times[i] * 1000L,
                    open = o,
                    high = max(h, max(o, c)),
                    low = min(l, min(o, c)),
                    close = c,
                    volume = v
                )
            )
        }
        return list.sortedBy { it.time }
    }

    private fun computeEmaSeries(candles: List<CandleData>, period: Int): DoubleArray {
        val n = candles.size
        val emaList = DoubleArray(n)
        if (n == 0) return emaList

        val alpha = 2.0 / (period + 1.0)
        val seedCount = min(period, n)
        var runningSum = 0.0
        var currentEma = candles[0].close

        for (i in 0 until n) {
            val close = candles[i].close
            if (i < seedCount) {
                runningSum += close
                currentEma = runningSum / (i + 1).toDouble()
            } else {
                currentEma = (close * alpha) + (currentEma * (1.0 - alpha))
            }
            emaList[i] = currentEma
        }
        return emaList
    }

    fun computeIndicators(candles: List<CandleData>): List<CandleData> {
        if (candles.isEmpty()) return candles

        val n = candles.size
        val ema25List = computeEmaSeries(candles, 25)
        val ema50List = computeEmaSeries(candles, 50)
        val ema100List = computeEmaSeries(candles, 100)
        val ema200List = computeEmaSeries(candles, 200)
        val rsiList = DoubleArray(n) { 50.0 }

        val rsiPeriod = 14
        if (n > 1) {
            var sumGain = 0.0
            var sumLoss = 0.0
            var avgGain = 0.0
            var avgLoss = 0.0

            for (i in 1 until n) {
                val diff = candles[i].close - candles[i - 1].close
                val gain = if (diff > 0) diff else 0.0
                val loss = if (diff < 0) -diff else 0.0

                if (i <= rsiPeriod) {
                    sumGain += gain
                    sumLoss += loss
                    avgGain = sumGain / i
                    avgLoss = sumLoss / i
                } else {
                    avgGain = (avgGain * (rsiPeriod - 1) + gain) / rsiPeriod
                    avgLoss = (avgLoss * (rsiPeriod - 1) + loss) / rsiPeriod
                }

                val rsiVal = when (avgLoss) {
                    0.0 if avgGain == 0.0 -> 50.0
                    0.0 -> 100.0
                    else -> 100.0 - (100.0 / (1.0 + (avgGain / avgLoss)))
                }
                rsiList[i] = rsiVal.coerceIn(0.0, 100.0)
            }
            rsiList[0] = rsiList[1]
        }

        return candles.mapIndexed { i, candle ->
            candle.copy(
                ema25 = ema25List[i],
                ema50 = ema50List[i],
                ema100 = ema100List[i],
                ema200 = ema200List[i],
                rsi = rsiList[i]
            )
        }
    }

    suspend fun evaluateMarketEmaStatuses(
        items: List<CurrencyItem>,
        existingCandles: Map<String, List<CandleData>>,
        timeframe: ChartTimeframe = ChartTimeframe.D1
    ): List<EmaAssetAnalysis> = coroutineScope {
        val candlesMap = existingCandles.toMutableMap()
        val missing = items.filter { (candlesMap[it.symbol]?.size ?: 0) < 30 }
        if (missing.isNotEmpty()) {
            val fetched = missing.map { item ->
                async { item.symbol to getCandles(item, timeframe) }
            }.awaitAll()
            for ([sym, series] in fetched) {
                if (series.isNotEmpty()) candlesMap[sym] = series
            }
        }
        evaluateEmaStatus(items, candlesMap)
    }

    fun evaluateEmaStatus(
        items: List<CurrencyItem>,
        recentCandlesMap: Map<String, List<CandleData>>
    ): List<EmaAssetAnalysis> {
        return items.map { item ->
            val candles = recentCandlesMap[item.symbol]
            val currentPrice = item.currentPrice

            if (candles != null && candles.size >= 30 && currentPrice > 0.0) {
                (val close1 = close, val ema2001 = ema200) = candles.last()
                val emaVal = ema2001 ?: close1
                val distPct = if (emaVal > 0) ((currentPrice - emaVal) / emaVal) * 100.0 else 0.0

                val pastCandles = candles.takeLast(10)
                val wasAbove = pastCandles.any { (val close, val ema200) ->
                    close > (ema200 ?: close) * 1.01
                }
                val wasBelow = pastCandles.any { (val close, val ema200) ->
                    close < (ema200 ?: close) * 0.99
                }

                val status = when {
                    abs(distPct) <= 2.5 -> {
                        if (wasAbove && distPct <= 0.8) {
                            EmaTouchStatus.TOUCHED_FROM_ABOVE
                        } else if (wasBelow && distPct >= -0.8) {
                            EmaTouchStatus.TOUCHED_FROM_BELOW
                        } else if (item.changePercentage < 0) {
                            EmaTouchStatus.TOUCHED_FROM_ABOVE
                        } else {
                            EmaTouchStatus.TOUCHED_FROM_BELOW
                        }
                    }

                    distPct > 0 -> {
                        if (item.changePercentage < -0.3 && distPct <= 5.0) {
                            EmaTouchStatus.TOUCHED_FROM_ABOVE
                        } else {
                            EmaTouchStatus.ABOVE_EMA
                        }
                    }

                    else -> {
                        if (item.changePercentage > 0.3 && distPct >= -5.0) {
                            EmaTouchStatus.TOUCHED_FROM_BELOW
                        } else {
                            EmaTouchStatus.BELOW_EMA
                        }
                    }
                }

                EmaAssetAnalysis(
                    currencyItem = item,
                    status = status,
                    currentPrice = currentPrice,
                    ema200 = emaVal,
                    distancePercentage = distPct
                )
            } else {
                EmaAssetAnalysis(
                    currencyItem = item,
                    status = EmaTouchStatus.NONE,
                    currentPrice = currentPrice,
                    ema200 = 0.0,
                    distancePercentage = 0.0
                )
            }
        }
    }
}
