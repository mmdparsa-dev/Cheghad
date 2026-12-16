package com.mmdparsadev.cheghad.data.repository

import com.mmdparsadev.cheghad.R
import com.mmdparsadev.cheghad.data.api.CheghadApi
import com.mmdparsadev.cheghad.data.database.CurrencyDao
import com.mmdparsadev.cheghad.data.models.CurrencyItem
import com.mmdparsadev.cheghad.data.models.HistorySeriesResponse
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ensureActive
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.withContext
import java.io.IOException
import java.net.SocketTimeoutException
import java.util.concurrent.ConcurrentHashMap

class CurrencyRepository(
    private val api: CheghadApi,
    private val currencyDao: CurrencyDao
) {
    private val historyCache = ConcurrentHashMap<String, Pair<Long, HistorySeriesResponse>>()

    val allCurrenciesFlow: Flow<List<CurrencyItem>> = currencyDao.getAllCurrenciesFlow()

    suspend fun getCachedCurrencies(): List<CurrencyItem> {
        return withContext(Dispatchers.IO) {
            try {
                currencyDao.getAllCurrencies()
            } catch (_: Exception) {
                ensureActive()
                emptyList()
            }
        }
    }

    suspend fun saveCurrenciesToCache(currencies: List<CurrencyItem>) {
        withContext(Dispatchers.IO) {
            try {
                currencyDao.upsertPreservingHiddenUntil(currencies)
            } catch (e: Exception) {
                android.util.Log.e("CurrencyRepository", "Failed to cache currencies to DB", e)
            }
        }
    }

    suspend fun hideCurrency(id: String, durationMillis: Long) {
        withContext(Dispatchers.IO) {
            val until = System.currentTimeMillis() + durationMillis
            currencyDao.updateHiddenUntil(id, until)
        }
    }

    suspend fun fetchLivePrices(): NetworkResult<List<CurrencyItem>> {
        return withContext(Dispatchers.IO) {
            try {
                val response = api.getLivePrices()
                if (response.items.isNotEmpty()) {
                    saveCurrenciesToCache(response.items)
                    val merged = currencyDao.getAllCurrencies().ifEmpty { response.items }
                    NetworkResult.Success(merged, isFresh = true)
                } else {
                    fallbackToCache(IllegalStateException("Empty live price list"))
                }
            } catch (e: Exception) {
                fallbackToCache(e)
            }
        }
    }

    private suspend fun fallbackToCache(error: Exception): NetworkResult<List<CurrencyItem>> {
        val cached = getCachedCurrencies()
        if (cached.isNotEmpty()) {
            return NetworkResult.Success(cached, isFresh = false)
        }
        val resId = when (error) {
            is SocketTimeoutException -> R.string.error_timeout
            is IOException -> R.string.error_network
            else -> R.string.error_server
        }
        return NetworkResult.Error(resId, error)
    }

    suspend fun fetchHistorySeries(
        symbol: String,
        range: String,
        currentPrice: Double? = null
    ): HistorySeriesResponse {
        return withContext(Dispatchers.IO) {
            val cacheKey = "${symbol.uppercase()}_${range.uppercase()}"
            val cachedEntry = historyCache[cacheKey]
            val nowMs = System.currentTimeMillis()
            if (cachedEntry != null && (nowMs - cachedEntry.first < 60_000L)) {
                return@withContext cachedEntry.second
            }

            try {
                (val prices, val timestamps) = api.getHistorySeries(symbol, range)
                val validIndices = prices.indices.filter { idx ->
                    val p = prices[idx]
                    p > 0.0 && !p.isNaN() && !p.isInfinite()
                }
                if (validIndices.size >= 2) {
                    val cleanSeries = HistorySeriesResponse(
                        prices = validIndices.map { prices[it] },
                        timestamps = validIndices.mapNotNull { timestamps.getOrNull(it) }
                    )
                    historyCache[cacheKey] = nowMs to cleanSeries
                    return@withContext cleanSeries
                }
            } catch (e: Exception) {
                android.util.Log.e(
                    "CurrencyRepository",
                    "fetchHistorySeries failed for $symbol $range",
                    e
                )
            }

            if (currentPrice != null && currentPrice > 0.0) {
                HistorySeriesResponse(listOf(currentPrice, currentPrice), emptyList())
            } else {
                HistorySeriesResponse(emptyList(), emptyList())
            }
        }
    }

    suspend fun fetchHistory(
        symbol: String,
        range: String,
        currentPrice: Double? = null,
        @Suppress("UNUSED_PARAMETER") changePercentage: Double? = null
    ): List<Double> = fetchHistorySeries(symbol, range, currentPrice).prices
}
