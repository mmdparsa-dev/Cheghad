package com.mmdparsadev.cheghad.ui.technical

import android.graphics.Paint
import android.graphics.Rect
import android.graphics.Typeface
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.PathEffect
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.nativeCanvas
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.mmdparsadev.cheghad.data.models.CandleData
import com.mmdparsadev.cheghad.data.models.ChartDrawing
import com.mmdparsadev.cheghad.data.models.EmaPeriod
import kotlin.math.abs
import kotlin.math.max
import kotlin.math.min

internal fun DrawScope.drawCandlestickCanvas(
    visibleCandles: List<CandleData>,
    allDrawings: List<ChartDrawing>,
    drawingsAlpha: Float,
    startIndex: Int,
    hoveredIndex: Int?,
    calcMinPrice: Double,
    calcMaxPrice: Double,
    ema25Alpha: Float,
    ema50Alpha: Float,
    ema100Alpha: Float,
    ema200Alpha: Float,
    rsiAnimProgress: Float,
    priceAxisWidthDp: Dp,
    timeAxisHeightDp: Dp,
    digitType: String,
    calendarType: String,
    isTvMode: Boolean,
    isLandscapeMode: Boolean,
    isDarkTheme: Boolean,
    upColor: Color,
    downColor: Color,
    rsiColor: Color,
    gridColor: Color,
    crosshairColor: Color
) {
    val totalWidth = size.width
    val totalHeight = size.height

    val timeAxisHeight = timeAxisHeightDp.toPx()
    val usablePlotHeight = (totalHeight - timeAxisHeight).coerceAtLeast(0f)

    val priceAxisWidth = priceAxisWidthDp.toPx()
    val chartWidth = (totalWidth - priceAxisWidth).coerceAtLeast(0f)

    val rsiHeight = usablePlotHeight * 0.24f * rsiAnimProgress
    val mainHeight = (usablePlotHeight - rsiHeight).coerceAtLeast(0f)
    val separatorY = mainHeight

    if (visibleCandles.isEmpty() || totalWidth <= 0f || totalHeight <= 0f || chartWidth <= 12f || mainHeight <= 12f) {
        return
    }

    val minPrice = calcMinPrice
    val maxPrice = calcMaxPrice
    val priceRange = if (maxPrice > minPrice) maxPrice - minPrice else 1.0

    fun priceToY(price: Double): Float {
        val ratio = (price - minPrice) / priceRange
        return (mainHeight - (ratio * mainHeight)).toFloat()
    }

    val gridSteps = 4
    for (i in 0..gridSteps) {
        val y = (mainHeight / gridSteps) * i
        drawLine(
            color = gridColor,
            start = Offset(0f, y),
            end = Offset(totalWidth, y),
            strokeWidth = 1.dp.toPx(),
            pathEffect = PathEffect.dashPathEffect(floatArrayOf(6f, 6f), 0f)
        )

        val priceAtY = maxPrice - ((priceRange / gridSteps) * i)
        val priceText = formatPriceShort(priceAtY, digitType)
        drawContext.canvas.nativeCanvas.drawText(
            priceText,
            chartWidth + 3.dp.toPx(),
            y + 4.dp.toPx(),
            Paint().apply {
                color = android.graphics.Color.GRAY
                textSize = if (isTvMode) 12.sp.toPx() else 8.5.sp.toPx()
                isAntiAlias = true
                typeface = Typeface.DEFAULT_BOLD
            }
        )
    }

    drawLine(
        color = gridColor.copy(alpha = 0.5f),
        start = Offset(chartWidth, 0f),
        end = Offset(chartWidth, usablePlotHeight),
        strokeWidth = 1.dp.toPx()
    )

    val candleWidth = chartWidth / visibleCandles.size
    val bodyWidth = (candleWidth * 0.78f).coerceAtLeast(1.2f).coerceAtMost(candleWidth)

    for (i in visibleCandles.indices) {
        val c = visibleCandles[i]
        val centerX = (i * candleWidth) + (candleWidth / 2f)

        val openY = priceToY(c.open)
        val closeY = priceToY(c.close)
        val highY = priceToY(c.high)
        val lowY = priceToY(c.low)

        val isUp = c.close >= c.open
        val candleColor = if (isUp) upColor else downColor

        drawLine(
            color = candleColor,
            start = Offset(centerX, highY),
            end = Offset(centerX, lowY),
            strokeWidth = (candleWidth * 0.22f).coerceIn(0.8f, 1.4.dp.toPx()),
            cap = StrokeCap.Round
        )

        val bodyTop = min(openY, closeY)
        val bodyHeight = max(abs(closeY - openY), 1.5f)

        drawRect(
            color = candleColor,
            topLeft = Offset(centerX - (bodyWidth / 2f), bodyTop),
            size = Size(bodyWidth, bodyHeight)
        )
    }

    val emaAlphas = mapOf(
        EmaPeriod.EMA_25 to ema25Alpha,
        EmaPeriod.EMA_50 to ema50Alpha,
        EmaPeriod.EMA_100 to ema100Alpha,
        EmaPeriod.EMA_200 to ema200Alpha
    )

    for (period in EmaPeriod.entries) {
        val alpha = emaAlphas[period] ?: 0f
        if (alpha <= 0.005f) continue

        val style = emaVisualStyle(period, isDarkTheme)
        val emaPath = Path()
        var hasStarted = false

        for (i in visibleCandles.indices) {
            val ema = period.extractFrom(visibleCandles[i])
            if (ema != null && ema > 0.0) {
                val x = (i * candleWidth) + (candleWidth / 2f)
                val y = priceToY(ema)
                if (!hasStarted) {
                    emaPath.moveTo(x, y)
                    hasStarted = true
                } else {
                    emaPath.lineTo(x, y)
                }
            }
        }

        if (hasStarted) {
            drawPath(
                path = emaPath,
                color = style.color.copy(alpha = style.color.alpha * alpha),
                style = Stroke(
                    width = style.strokeWidthDp.dp.toPx() * alpha.coerceIn(0.6f, 1f),
                    cap = StrokeCap.Round,
                    pathEffect = style.dashIntervals?.let { PathEffect.dashPathEffect(it, 0f) }
                )
            )
        }
    }

    if (rsiAnimProgress > 0.01f && rsiHeight > 2.dp.toPx()) {
        val rsiAlpha = rsiAnimProgress.coerceIn(0f, 1f)
        val rsiTop = separatorY + 4.dp.toPx()
        val rsiBottom = usablePlotHeight - 2.dp.toPx()
        val rsiPlotHeight = (rsiBottom - rsiTop).coerceAtLeast(1f)

        drawLine(
            color = gridColor.copy(alpha = gridColor.alpha * rsiAlpha),
            start = Offset(0f, separatorY),
            end = Offset(totalWidth, separatorY),
            strokeWidth = 1.dp.toPx()
        )

        fun rsiToY(rsi: Double): Float {
            val ratio = rsi.coerceIn(0.0, 100.0) / 100.0
            return (rsiBottom - (ratio * rsiPlotHeight)).toFloat()
        }

        val y70 = rsiToY(70.0)
        val y50 = rsiToY(50.0)
        val y30 = rsiToY(30.0)

        drawRect(
            color = rsiColor.copy(alpha = 0.05f * rsiAlpha),
            topLeft = Offset(0f, y70),
            size = Size(chartWidth, (y30 - y70).coerceAtLeast(0f))
        )

        drawLine(
            color = downColor.copy(alpha = 0.4f * rsiAlpha),
            start = Offset(0f, y70),
            end = Offset(totalWidth, y70),
            strokeWidth = 1.dp.toPx(),
            pathEffect = PathEffect.dashPathEffect(floatArrayOf(4f, 4f), 0f)
        )
        drawContext.canvas.nativeCanvas.drawText(
            "70",
            chartWidth + 3.dp.toPx(),
            y70 + 3.dp.toPx(),
            Paint().apply {
                color = android.graphics.Color.argb((120 * rsiAlpha).toInt(), 244, 67, 54)
                textSize = if (isTvMode) 11.sp.toPx() else 8.sp.toPx()
                isAntiAlias = true
            }
        )

        drawLine(
            color = gridColor.copy(alpha = gridColor.alpha * rsiAlpha),
            start = Offset(0f, y50),
            end = Offset(totalWidth, y50),
            strokeWidth = 1.dp.toPx(),
            pathEffect = PathEffect.dashPathEffect(floatArrayOf(4f, 4f), 0f)
        )

        drawLine(
            color = upColor.copy(alpha = 0.4f * rsiAlpha),
            start = Offset(0f, y30),
            end = Offset(totalWidth, y30),
            strokeWidth = 1.dp.toPx(),
            pathEffect = PathEffect.dashPathEffect(floatArrayOf(4f, 4f), 0f)
        )
        drawContext.canvas.nativeCanvas.drawText(
            "30",
            chartWidth + 3.dp.toPx(),
            y30 + 3.dp.toPx(),
            Paint().apply {
                color = android.graphics.Color.argb((120 * rsiAlpha).toInt(), 76, 175, 80)
                textSize = if (isTvMode) 11.sp.toPx() else 8.sp.toPx()
                isAntiAlias = true
            }
        )

        val rsiPath = Path()
        var rsiStarted = false
        for (i in visibleCandles.indices) {
            val r = visibleCandles[i].rsi
            if (r != null) {
                val x = (i * candleWidth) + (candleWidth / 2f)
                val y = rsiToY(r)
                if (!rsiStarted) {
                    rsiPath.moveTo(x, y)
                    rsiStarted = true
                } else {
                    rsiPath.lineTo(x, y)
                }
            }
        }
        if (rsiStarted) {
            drawPath(
                path = rsiPath,
                color = rsiColor.copy(alpha = rsiAlpha),
                style = Stroke(width = 1.8.dp.toPx(), cap = StrokeCap.Round)
            )
        }
    }

    drawChartDrawings(
        drawings = allDrawings,
        timeToX = { t -> timeToScreenX(t, visibleCandles, chartWidth) },
        priceToY = { p -> priceToY(p) },
        chartWidth = chartWidth,
        mainHeight = mainHeight,
        digitType = digitType,
        drawingsAlpha = drawingsAlpha
    )

    hoveredIndex?.let { hIdx ->
        val localIdx = hIdx - startIndex
        if (localIdx in visibleCandles.indices) {
            val candle = visibleCandles[localIdx]
            val crossX = (localIdx * candleWidth) + (candleWidth / 2f)
            val crossY = priceToY(candle.close)

            drawLine(
                color = crosshairColor.copy(alpha = 0.7f),
                start = Offset(crossX, 0f),
                end = Offset(crossX, usablePlotHeight),
                strokeWidth = 1.2.dp.toPx(),
                pathEffect = PathEffect.dashPathEffect(floatArrayOf(6f, 4f), 0f)
            )

            drawLine(
                color = crosshairColor.copy(alpha = 0.7f),
                start = Offset(0f, crossY),
                end = Offset(totalWidth, crossY),
                strokeWidth = 1.2.dp.toPx(),
                pathEffect = PathEffect.dashPathEffect(floatArrayOf(6f, 4f), 0f)
            )

            drawCircle(
                color = crosshairColor,
                radius = 4.dp.toPx(),
                center = Offset(crossX, crossY)
            )

            val crossPriceText = formatPriceShort(candle.close, digitType)
            val crossPricePaint = Paint().apply {
                color = android.graphics.Color.WHITE
                textSize = if (isTvMode) 12.sp.toPx() else 8.sp.toPx()
                isAntiAlias = true
                typeface = Typeface.DEFAULT_BOLD
            }
            val cpBounds = Rect()
            crossPricePaint.getTextBounds(crossPriceText, 0, crossPriceText.length, cpBounds)
            val maxBadgeW = when {
                isTvMode -> 72.dp.toPx()
                isLandscapeMode -> 52.dp.toPx()
                else -> 44.dp.toPx()
            }
            val cpW = (cpBounds.width().toFloat() + 10.dp.toPx()).coerceAtMost(maxBadgeW)
            val cpH = (if (isTvMode) 22.dp.toPx() else 15.dp.toPx()).coerceAtMost(mainHeight)
            val cpX = chartWidth + 2.dp.toPx()
            val cpY = (crossY - (cpH / 2f)).coerceIn(0f, (mainHeight - cpH).coerceAtLeast(0f))

            if (cpH >= 4f && cpW > 0f) {
                drawRoundRect(
                    color = Color(0xFF1E293B),
                    topLeft = Offset(cpX, cpY),
                    size = Size(cpW, cpH),
                    cornerRadius = CornerRadius(3.dp.toPx())
                )
                drawRoundRect(
                    color = crosshairColor,
                    topLeft = Offset(cpX, cpY),
                    size = Size(cpW, cpH),
                    cornerRadius = CornerRadius(3.dp.toPx()),
                    style = Stroke(width = 1.dp.toPx())
                )
                drawContext.canvas.nativeCanvas.drawText(
                    crossPriceText,
                    cpX + 4.dp.toPx(),
                    cpY + cpH - (if (isTvMode) 5.dp.toPx() else 3.5f.dp.toPx()),
                    crossPricePaint
                )
            }

            val crossTimeText = formatCandleDateTime(candle.time, digitType, calendarType)
            val crossTimePaint = Paint().apply {
                color = android.graphics.Color.WHITE
                textSize = if (isTvMode) 11.5.sp.toPx() else 8.sp.toPx()
                isAntiAlias = true
                typeface = Typeface.DEFAULT_BOLD
            }
            val ctBounds = Rect()
            crossTimePaint.getTextBounds(crossTimeText, 0, crossTimeText.length, ctBounds)
            val ctW = (ctBounds.width().toFloat() + 12.dp.toPx()).coerceAtMost(chartWidth)
            val ctH = (if (isTvMode) 24.dp.toPx() else 16.dp.toPx()).coerceAtMost(
                timeAxisHeight.coerceAtLeast(1f)
            )
            val ctX = (crossX - (ctW / 2f)).coerceIn(0f, (chartWidth - ctW).coerceAtLeast(0f))
            val ctY = usablePlotHeight + 2.dp.toPx()

            if (ctH >= 4f && ctW > 0f) {
                drawRoundRect(
                    color = Color(0xFF1E293B),
                    topLeft = Offset(ctX, ctY),
                    size = Size(ctW, ctH),
                    cornerRadius = CornerRadius(3.dp.toPx())
                )
                drawRoundRect(
                    color = crosshairColor,
                    topLeft = Offset(ctX, ctY),
                    size = Size(ctW, ctH),
                    cornerRadius = CornerRadius(3.dp.toPx()),
                    style = Stroke(width = 1.dp.toPx())
                )
                drawContext.canvas.nativeCanvas.drawText(
                    crossTimeText,
                    ctX + 6.dp.toPx(),
                    ctY + ctH - (if (isTvMode) 6.dp.toPx() else 4.dp.toPx()),
                    crossTimePaint
                )
            }
        }
    }

    val timeAxisTop = usablePlotHeight
    drawLine(
        color = gridColor.copy(alpha = 0.5f),
        start = Offset(0f, timeAxisTop),
        end = Offset(totalWidth, timeAxisTop),
        strokeWidth = 1.dp.toPx()
    )

    val tickCount = if (isTvMode || isLandscapeMode) 6 else 4
    val timeSpanMs =
        if (visibleCandles.size >= 2) visibleCandles.last().time - visibleCandles.first().time else 86400000L
    val timePaint = Paint().apply {
        color = android.graphics.Color.GRAY
        textSize = if (isTvMode) 11.5.sp.toPx() else 8.sp.toPx()
        isAntiAlias = true
        typeface = Typeface.DEFAULT_BOLD
    }

    for (t in 0..tickCount) {
        val candleIdx =
            ((visibleCandles.size - 1) * t / tickCount).coerceIn(0, visibleCandles.size - 1)
        val c = visibleCandles[candleIdx]
        val cX = (candleIdx * candleWidth) + (candleWidth / 2f)

        drawLine(
            color = gridColor.copy(alpha = 0.6f),
            start = Offset(cX, timeAxisTop),
            end = Offset(cX, timeAxisTop + 3.dp.toPx()),
            strokeWidth = 1.dp.toPx()
        )

        val label = formatTimeAxisLabel(c.time, timeSpanMs, digitType, calendarType)
        val bounds = Rect()
        timePaint.getTextBounds(label, 0, label.length, bounds)
        val textW = bounds.width().toFloat()
        val labelX = (cX - (textW / 2f)).coerceIn(0f, (chartWidth - textW).coerceAtLeast(0f))
        drawContext.canvas.nativeCanvas.drawText(
            label,
            labelX,
            timeAxisTop + (if (isTvMode) 18.dp.toPx() else 12.dp.toPx()),
            timePaint
        )
    }

    val latestC = visibleCandles.lastOrNull()
    if (latestC != null) {
        val curY = priceToY(latestC.close).coerceIn(0f, mainHeight)
        val curColor = if (latestC.close >= latestC.open) upColor else downColor
        val curPriceText = formatPriceShort(latestC.close, digitType)
        val badgePaint = Paint().apply {
            color = android.graphics.Color.WHITE
            textSize = if (isTvMode) 12.sp.toPx() else 8.sp.toPx()
            isAntiAlias = true
            typeface = Typeface.DEFAULT_BOLD
        }
        val bBounds = Rect()
        badgePaint.getTextBounds(curPriceText, 0, curPriceText.length, bBounds)
        val maxCurBadgeW = when {
            isTvMode -> 72.dp.toPx()
            isLandscapeMode -> 52.dp.toPx()
            else -> 44.dp.toPx()
        }
        val bW = (bBounds.width().toFloat() + 10.dp.toPx()).coerceAtMost(maxCurBadgeW)
        val bH = (if (isTvMode) 22.dp.toPx() else 15.dp.toPx()).coerceAtMost(mainHeight)
        val bX = chartWidth + 2.dp.toPx()
        val bY = (curY - (bH / 2f)).coerceIn(0f, (mainHeight - bH).coerceAtLeast(0f))

        val lastCandleX = ((visibleCandles.size - 1) * candleWidth) + (candleWidth / 2f)
        drawLine(
            color = curColor.copy(alpha = 0.5f),
            start = Offset(lastCandleX, curY),
            end = Offset(bX, curY),
            strokeWidth = 1.dp.toPx(),
            pathEffect = PathEffect.dashPathEffect(floatArrayOf(4f, 4f), 0f)
        )

        if (bH >= 4f && bW > 0f) {
            drawRoundRect(
                color = curColor,
                topLeft = Offset(bX, bY),
                size = Size(bW, bH),
                cornerRadius = CornerRadius(3.dp.toPx())
            )
            drawContext.canvas.nativeCanvas.drawText(
                curPriceText,
                bX + 4.dp.toPx(),
                bY + bH - 3.5f.dp.toPx(),
                badgePaint
            )
        }
    }
}
