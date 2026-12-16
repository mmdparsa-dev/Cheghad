package com.mmdparsadev.cheghad.ui.technical

import android.graphics.Bitmap
import android.graphics.Paint
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.toArgb
import androidx.core.graphics.createBitmap
import com.mmdparsadev.cheghad.data.models.CandleData
import com.mmdparsadev.cheghad.data.models.ChartDrawing
import com.mmdparsadev.cheghad.data.models.EmaPeriod
import kotlin.math.abs
import kotlin.math.max
import kotlin.math.min

fun renderChartToBitmap(
    candles: List<CandleData>,
    width: Int = 1200,
    height: Int = 680,
    enabledEmas: Set<EmaPeriod> = setOf(EmaPeriod.EMA_200),
    showRsi: Boolean = true,
    isDark: Boolean = false,
    drawings: List<ChartDrawing> = emptyList(),
    bullishColor: Color = Color(0xFF00C853),
    bearishColor: Color = Color(0xFFFF3D00),
    digitType: String = "en"
): Bitmap {
    val bitmap = createBitmap(width, height)
    val canvas = android.graphics.Canvas(bitmap)

    val bgColor =
        if (isDark) android.graphics.Color.rgb(18, 24, 38) else android.graphics.Color.rgb(
            248,
            250,
            252
        )
    canvas.drawColor(bgColor)

    if (candles.isEmpty()) return bitmap

    val paddingLeft = 20f
    val paddingRight = 100f
    val paddingTop = 40f
    val paddingBottom = 30f

    val chartWidth = width - paddingLeft - paddingRight
    val totalHeight = height - paddingTop - paddingBottom

    val mainHeight = if (showRsi) totalHeight * 0.70f else totalHeight
    val rsiHeight = if (showRsi) totalHeight * 0.28f else 0f
    val separatorY = paddingTop + mainHeight + 10f

    val visibleCandles = candles.takeLast(min(candles.size, 350))
    if (visibleCandles.isEmpty()) return bitmap

    var minPrice = Double.MAX_VALUE
    var maxPrice = Double.MIN_VALUE
    for (c in visibleCandles) {
        if (c.low < minPrice) minPrice = c.low
        if (c.high > maxPrice) maxPrice = c.high
        for (period in enabledEmas) {
            val emaVal = period.extractFrom(c)
            if (emaVal != null && emaVal > 0.0) {
                if (emaVal < minPrice) minPrice = emaVal
                if (emaVal > maxPrice) maxPrice = emaVal
            }
        }
    }
    if (maxPrice == minPrice) {
        maxPrice += 1.0; minPrice -= 1.0
    }
    val pPad = (maxPrice - minPrice) * 0.05
    minPrice -= pPad
    maxPrice += pPad
    val priceRange = maxPrice - minPrice

    fun toY(p: Double): Float {
        val r = (p - minPrice) / priceRange
        return (paddingTop + mainHeight - (r * mainHeight)).toFloat()
    }

    val gridPaint = Paint().apply {
        color = if (isDark) android.graphics.Color.rgb(40, 50, 70) else android.graphics.Color.rgb(
            226,
            232,
            240
        )
        strokeWidth = 1.5f
    }

    val textPaint = Paint().apply {
        color =
            if (isDark) android.graphics.Color.rgb(160, 174, 192) else android.graphics.Color.rgb(
                100,
                116,
                139
            )
        textSize = 18f
        isAntiAlias = true
    }

    for (i in 0..4) {
        val y = paddingTop + (mainHeight / 4) * i
        canvas.drawLine(paddingLeft, y, paddingLeft + chartWidth, y, gridPaint)
        val pAtY = maxPrice - ((priceRange / 4) * i)
        canvas.drawText(
            formatPriceShort(pAtY, digitType),
            paddingLeft + chartWidth + 10f,
            y + 6f,
            textPaint
        )
    }

    val candleW = chartWidth / visibleCandles.size
    val bodyW = max(candleW * 0.7f, 1.5f).coerceAtMost(candleW)

    val greenPaint = Paint().apply { color = bullishColor.toArgb(); isAntiAlias = true }
    val redPaint = Paint().apply { color = bearishColor.toArgb(); isAntiAlias = true }

    for (i in visibleCandles.indices) {
        (val open, val high, val low, val close) = visibleCandles[i]
        val cX = paddingLeft + (i * candleW) + (candleW / 2f)
        val oY = toY(open)
        val cY = toY(close)
        val hY = toY(high)
        val lY = toY(low)

        val p = if (close >= open) greenPaint else redPaint

        p.strokeWidth = max(1f, min(2f, candleW * 0.25f))
        canvas.drawLine(cX, hY, cX, lY, p)

        val bTop = min(oY, cY)
        val bH = max(abs(cY - oY), 2f)
        canvas.drawRect(cX - (bodyW / 2f), bTop, cX + (bodyW / 2f), bTop + bH, p)
    }

    for (period in EmaPeriod.entries) {
        if (period !in enabledEmas) continue
        val emaStyle = emaVisualStyle(period, isDark)
        val emaPaint = Paint().apply {
            color = emaStyle.color.toArgb()
            strokeWidth = emaStyle.strokeWidthDp * 1.5f
            style = Paint.Style.STROKE
            strokeCap = Paint.Cap.ROUND
            isAntiAlias = true
            pathEffect = emaStyle.dashIntervals?.let { android.graphics.DashPathEffect(it, 0f) }
        }
        val emaPath = android.graphics.Path()
        var started = false
        for (i in visibleCandles.indices) {
            val ema = period.extractFrom(visibleCandles[i])
            if (ema != null && ema > 0.0) {
                val x = paddingLeft + (i * candleW) + (candleW / 2f)
                val y = toY(ema)
                if (!started) {
                    emaPath.moveTo(x, y); started = true
                } else {
                    emaPath.lineTo(x, y)
                }
            }
        }
        if (started) canvas.drawPath(emaPath, emaPaint)
    }

    if (showRsi && rsiHeight > 0) {
        val rsiTop = separatorY + 10f
        val rsiBottom = height - paddingBottom
        val rsiPlotH = rsiBottom - rsiTop

        canvas.drawLine(paddingLeft, separatorY, paddingLeft + chartWidth, separatorY, gridPaint)

        fun rToY(rsi: Double): Float {
            val r = rsi.coerceIn(0.0, 100.0) / 100.0
            return (rsiBottom - (r * rsiPlotH)).toFloat()
        }

        val y70 = rToY(70.0)
        val y30 = rToY(30.0)
        canvas.drawLine(paddingLeft, y70, paddingLeft + chartWidth, y70, gridPaint)
        canvas.drawLine(paddingLeft, y30, paddingLeft + chartWidth, y30, gridPaint)
        canvas.drawText("70", paddingLeft + chartWidth + 10f, y70 + 6f, textPaint)
        canvas.drawText("30", paddingLeft + chartWidth + 10f, y30 + 6f, textPaint)

        val rsiPaint = Paint().apply {
            color = android.graphics.Color.rgb(124, 77, 255)
            strokeWidth = 2.5f
            style = Paint.Style.STROKE
            isAntiAlias = true
        }
        val rsiPath = android.graphics.Path()
        var rStarted = false
        for (i in visibleCandles.indices) {
            val r = visibleCandles[i].rsi
            if (r != null) {
                val x = paddingLeft + (i * candleW) + (candleW / 2f)
                val y = rToY(r)
                if (!rStarted) {
                    rsiPath.moveTo(x, y); rStarted = true
                } else {
                    rsiPath.lineTo(x, y)
                }
            }
        }
        if (rStarted) canvas.drawPath(rsiPath, rsiPaint)
    }

    if (drawings.isNotEmpty()) {
        fun bmpTimeToX(time: Long): Float =
            timeToScreenX(time, visibleCandles, chartWidth)?.let { paddingLeft + it } ?: paddingLeft

        for (d in drawings) {
            val dPaint = Paint().apply {
                color = d.color.toInt()
                strokeWidth = d.strokeWidth * 1.5f
                isAntiAlias = true
            }
            when (d) {
                is ChartDrawing.TrendLine -> {
                    val x1 = bmpTimeToX(d.start.time)
                    val x2 = bmpTimeToX(d.end.time)
                    val y1 = toY(d.start.price)
                    val y2 = toY(d.end.price)
                    dPaint.style = Paint.Style.STROKE
                    canvas.drawLine(x1, y1, x2, y2, dPaint)
                    dPaint.style = Paint.Style.FILL
                    canvas.drawCircle(x1, y1, 5f, dPaint)
                    canvas.drawCircle(x2, y2, 5f, dPaint)
                }

                is ChartDrawing.HorizontalLine -> {
                    val y = toY(d.price)
                    dPaint.style = Paint.Style.STROKE
                    dPaint.pathEffect = android.graphics.DashPathEffect(floatArrayOf(12f, 8f), 0f)
                    canvas.drawLine(paddingLeft, y, paddingLeft + chartWidth, y, dPaint)
                    dPaint.pathEffect = null
                    dPaint.style = Paint.Style.FILL
                    dPaint.textSize = 16f
                    canvas.drawText(
                        formatPriceShort(d.price, digitType),
                        paddingLeft + chartWidth + 10f,
                        y + 5f,
                        dPaint
                    )
                }

                is ChartDrawing.Ray -> {
                    val x1 = bmpTimeToX(d.start.time)
                    val x2 = bmpTimeToX(d.end.time)
                    val y1 = toY(d.start.price)
                    val y2 = toY(d.end.price)
                    dPaint.style = Paint.Style.STROKE
                    canvas.drawLine(x1, y1, x2, y2, dPaint)

                    val angle = kotlin.math.atan2(y2 - y1, x2 - x1)
                    val arrowLen = 20f
                    val arrowAngle = 0.45f
                    canvas.drawLine(
                        x2,
                        y2,
                        x2 - arrowLen * kotlin.math.cos(angle - arrowAngle),
                        y2 - arrowLen * kotlin.math.sin(angle - arrowAngle),
                        dPaint
                    )
                    canvas.drawLine(
                        x2,
                        y2,
                        x2 - arrowLen * kotlin.math.cos(angle + arrowAngle),
                        y2 - arrowLen * kotlin.math.sin(angle + arrowAngle),
                        dPaint
                    )
                }

                is ChartDrawing.Rectangle -> {
                    val x1 = bmpTimeToX(d.start.time)
                    val x2 = bmpTimeToX(d.end.time)
                    val y1 = toY(d.start.price)
                    val y2 = toY(d.end.price)
                    val left = min(x1, x2)
                    val top = min(y1, y2)
                    val right = max(x1, x2)
                    val bottom = max(y1, y2)

                    if (d.filled) {
                        val fillPaint = Paint(dPaint).apply {
                            style = Paint.Style.FILL
                            alpha = 40
                        }
                        canvas.drawRect(left, top, right, bottom, fillPaint)
                    }
                    dPaint.style = Paint.Style.STROKE
                    canvas.drawRect(left, top, right, bottom, dPaint)
                }

                is ChartDrawing.Fibonacci -> {
                    val x1 = bmpTimeToX(d.start.time)
                    val x2 = bmpTimeToX(d.end.time)
                    val p0 = d.start.price
                    val diff = d.end.price - p0
                    val minX = min(x1, x2)
                    val maxX = paddingLeft + chartWidth

                    val fibLevels = listOf(
                        0.000 to "0.0%",
                        0.236 to "23.6%",
                        0.382 to "38.2%",
                        0.500 to "50.0%",
                        0.618 to "61.8%",
                        0.786 to "78.6%",
                        1.000 to "100.0%"
                    )
                    val y382 = toY(p0 + diff * 0.382)
                    val y618 = toY(p0 + diff * 0.618)
                    val pocketPaint = Paint(dPaint).apply {
                        style = Paint.Style.FILL
                        alpha = 35
                    }
                    canvas.drawRect(minX, min(y382, y618), maxX, max(y382, y618), pocketPaint)

                    dPaint.style = Paint.Style.STROKE
                    dPaint.textSize = 14f
                    for ([ratio, label] in fibLevels) {
                        val lPrice = p0 + diff * ratio
                        val y = toY(lPrice)
                        dPaint.pathEffect =
                            android.graphics.DashPathEffect(floatArrayOf(8f, 6f), 0f)
                        canvas.drawLine(minX, y, maxX, y, dPaint)
                        dPaint.pathEffect = null
                        canvas.drawText(
                            "$label (${formatPriceShort(lPrice, digitType)})",
                            minX + 10f,
                            y - 6f,
                            dPaint
                        )
                    }
                }

                is ChartDrawing.Brush -> {
                    if (d.points.size >= 2) {
                        val path = android.graphics.Path()
                        var started = false
                        for ((val time, val price) in d.points) {
                            val x = bmpTimeToX(time)
                            val y = toY(price)
                            if (!started) {
                                path.moveTo(x, y); started = true
                            } else {
                                path.lineTo(x, y)
                            }
                        }
                        dPaint.style = Paint.Style.STROKE
                        dPaint.strokeCap = Paint.Cap.ROUND
                        canvas.drawPath(path, dPaint)
                    }
                }

                is ChartDrawing.Text -> {
                    val rawX = bmpTimeToX(d.position.time)
                    val rawY = toY(d.position.price)
                    dPaint.style = Paint.Style.FILL
                    dPaint.textSize = 18f
                    dPaint.isFakeBoldText = true

                    val lines = d.text.split("\n")
                    val lineHeight = dPaint.fontSpacing
                    val textW = lines.maxOfOrNull { dPaint.measureText(it) } ?: 0f
                    val textH = (lineHeight * lines.size).coerceAtLeast(dPaint.textSize)
                    val padH = 10f
                    val padV = 8f
                    val boxW = textW + padH * 2f
                    val boxH = textH + padV * 2f
                    val boxLeft = rawX.coerceIn(
                        paddingLeft,
                        (paddingLeft + chartWidth - boxW).coerceAtLeast(paddingLeft)
                    )
                    val boxTop = (rawY - boxH + padV).coerceIn(
                        paddingTop,
                        (paddingTop + mainHeight - boxH).coerceAtLeast(paddingTop)
                    )

                    val bgPaint = Paint().apply {
                        color = android.graphics.Color.argb(220, 30, 41, 59)
                        style = Paint.Style.FILL
                    }
                    canvas.drawRect(boxLeft, boxTop, boxLeft + boxW, boxTop + boxH, bgPaint)
                    val fm = dPaint.fontMetrics
                    lines.forEachIndexed { lineIdx, lineText ->
                        canvas.drawText(
                            lineText,
                            boxLeft + padH,
                            boxTop + padV - fm.ascent + (lineIdx * lineHeight),
                            dPaint
                        )
                    }
                }
            }
        }
    }

    return bitmap
}
