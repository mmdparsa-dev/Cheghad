package com.mmdparsadev.cheghad.ui.technical

import android.graphics.Paint
import android.graphics.Typeface
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.PathEffect
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.nativeCanvas
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.mmdparsadev.cheghad.data.models.CandleData
import com.mmdparsadev.cheghad.data.models.ChartDrawing
import com.mmdparsadev.cheghad.data.models.ChartPoint
import com.mmdparsadev.cheghad.data.models.EmaPeriod
import com.mmdparsadev.cheghad.utils.toLocalizedDigits
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale
import kotlin.math.abs
import kotlin.math.max
import kotlin.math.min
import kotlin.math.roundToInt

fun timeToScreenX(
    time: Long,
    visibleCandles: List<CandleData>,
    chartWidth: Float
): Float? {
    if (visibleCandles.isEmpty()) return null
    val candleWidth = chartWidth / visibleCandles.size
    if (visibleCandles.size == 1) return candleWidth / 2f

    val firstTime = visibleCandles.first().time
    val lastTime = visibleCandles.last().time

    if (time <= firstTime) {
        val dt = (visibleCandles[1].time - firstTime).coerceAtLeast(1L)
        val diff = (firstTime - time).toFloat() / dt
        return (candleWidth / 2f) - (diff * candleWidth)
    }
    if (time >= lastTime) {
        val dt = (lastTime - visibleCandles[visibleCandles.size - 2].time).coerceAtLeast(1L)
        val diff = (time - lastTime).toFloat() / dt
        val lastX = ((visibleCandles.size - 1) * candleWidth) + (candleWidth / 2f)
        return lastX + (diff * candleWidth)
    }

    for (i in 0 until visibleCandles.size - 1) {
        val t0 = visibleCandles[i].time
        val t1 = visibleCandles[i + 1].time
        if (time in t0..t1) {
            val frac = if (t1 > t0) (time - t0).toFloat() / (t1 - t0) else 0f
            val x0 = (i * candleWidth) + (candleWidth / 2f)
            val x1 = ((i + 1) * candleWidth) + (candleWidth / 2f)
            return x0 + frac * (x1 - x0)
        }
    }
    return ((visibleCandles.size - 1) * candleWidth) + (candleWidth / 2f)
}

fun screenToChartPoint(
    screenX: Float,
    screenY: Float,
    chartWidth: Float,
    mainHeight: Float,
    minPrice: Double,
    maxPrice: Double,
    visibleCandles: List<CandleData>
): ChartPoint {
    if (visibleCandles.isEmpty() || chartWidth <= 0f || mainHeight <= 0f) {
        return ChartPoint(
            time = visibleCandles.lastOrNull()?.time ?: System.currentTimeMillis(),
            price = (minPrice + maxPrice) / 2.0
        )
    }
    val priceRange = if (maxPrice > minPrice) maxPrice - minPrice else 1.0
    val ratio = ((mainHeight - screenY) / mainHeight).toDouble().coerceIn(0.0, 1.0)
    val price = minPrice + (ratio * priceRange)

    val candleWidth = chartWidth / visibleCandles.size
    val idx =
        (screenX / candleWidth).toInt().coerceIn(0, (visibleCandles.size - 1).coerceAtLeast(0))
    return ChartPoint(visibleCandles[idx].time, price)
}

fun DrawScope.drawChartDrawings(
    drawings: List<ChartDrawing>,
    timeToX: (Long) -> Float?,
    priceToY: (Double) -> Float,
    chartWidth: Float,
    mainHeight: Float,
    digitType: String,
    drawingsAlpha: Float = 1f
) {
    if (drawingsAlpha <= 0f || chartWidth <= 0f || mainHeight <= 0f) return
    for (drawing in drawings) {
        val baseColor = Color(drawing.color)
        val color = baseColor.copy(alpha = baseColor.alpha * drawingsAlpha)
        val strokePx = drawing.strokeWidth.dp.toPx()

        when (drawing) {
            is ChartDrawing.TrendLine -> {
                val x1 = timeToX(drawing.start.time)
                val x2 = timeToX(drawing.end.time)
                if (x1 != null && x2 != null) {
                    val y1 = priceToY(drawing.start.price)
                    val y2 = priceToY(drawing.end.price)
                    drawLine(
                        color = color,
                        start = Offset(x1, y1),
                        end = Offset(x2, y2),
                        strokeWidth = strokePx,
                        cap = StrokeCap.Round
                    )
                    drawCircle(color = color, radius = 3.5.dp.toPx(), center = Offset(x1, y1))
                    drawCircle(color = color, radius = 3.5.dp.toPx(), center = Offset(x2, y2))
                }
            }

            is ChartDrawing.HorizontalLine -> {
                val y = priceToY(drawing.price)
                if (y in 0f..mainHeight) {
                    drawLine(
                        color = color,
                        start = Offset(0f, y),
                        end = Offset(chartWidth, y),
                        strokeWidth = strokePx,
                        pathEffect = PathEffect.dashPathEffect(floatArrayOf(8f, 6f), 0f)
                    )
                    val priceText = formatPriceShort(drawing.price, digitType)
                    val labelAlphaInt = (255 * drawingsAlpha).toInt().coerceIn(0, 255)
                    drawContext.canvas.nativeCanvas.drawText(
                        priceText,
                        chartWidth + 3.dp.toPx(),
                        y + 4.dp.toPx(),
                        Paint().apply {
                            this.color =
                                (drawing.color.toInt() and 0x00FFFFFF) or (labelAlphaInt shl 24)
                            textSize = 8.5.sp.toPx()
                            isAntiAlias = true
                            typeface = Typeface.DEFAULT_BOLD
                        }
                    )
                }
            }

            is ChartDrawing.Ray -> {
                val x1 = timeToX(drawing.start.time)
                val x2 = timeToX(drawing.end.time)
                if (x1 != null && x2 != null) {
                    val y1 = priceToY(drawing.start.price)
                    val y2 = priceToY(drawing.end.price)
                    drawLine(
                        color = color,
                        start = Offset(x1, y1),
                        end = Offset(x2, y2),
                        strokeWidth = strokePx,
                        cap = StrokeCap.Round
                    )
                    val angle = kotlin.math.atan2(y2 - y1, x2 - x1)
                    val arrowLen = 16.dp.toPx()
                    val arrowAngle = 0.45f
                    drawLine(
                        color = color,
                        start = Offset(x2, y2),
                        end = Offset(
                            x2 - arrowLen * kotlin.math.cos(angle - arrowAngle),
                            y2 - arrowLen * kotlin.math.sin(angle - arrowAngle)
                        ),
                        strokeWidth = strokePx,
                        cap = StrokeCap.Round
                    )
                    drawLine(
                        color = color,
                        start = Offset(x2, y2),
                        end = Offset(
                            x2 - arrowLen * kotlin.math.cos(angle + arrowAngle),
                            y2 - arrowLen * kotlin.math.sin(angle + arrowAngle)
                        ),
                        strokeWidth = strokePx,
                        cap = StrokeCap.Round
                    )
                }
            }

            is ChartDrawing.Rectangle -> {
                val x1 = timeToX(drawing.start.time)
                val x2 = timeToX(drawing.end.time)
                if (x1 != null && x2 != null) {
                    val y1 = priceToY(drawing.start.price)
                    val y2 = priceToY(drawing.end.price)
                    val left = min(x1, x2)
                    val top = min(y1, y2)
                    val rectW = abs(x2 - x1)
                    val rectH = abs(y2 - y1)

                    if (drawing.filled) {
                        drawRect(
                            color = color.copy(alpha = 0.18f * drawingsAlpha),
                            topLeft = Offset(left, top),
                            size = Size(rectW, rectH)
                        )
                    }
                    drawRect(
                        color = color,
                        topLeft = Offset(left, top),
                        size = Size(rectW, rectH),
                        style = Stroke(width = strokePx)
                    )
                }
            }

            is ChartDrawing.Fibonacci -> {
                val x1 = timeToX(drawing.start.time)
                val x2 = timeToX(drawing.end.time)
                if (x1 != null && x2 != null) {
                    val p0 = drawing.start.price
                    val diff = drawing.end.price - p0
                    val minX = min(x1, x2)
                    val maxX = max(chartWidth, max(x1, x2))

                    val fibLevels = listOf(
                        0.000 to "0.0%",
                        0.236 to "23.6%",
                        0.382 to "38.2%",
                        0.500 to "50.0%",
                        0.618 to "61.8%",
                        0.786 to "78.6%",
                        1.000 to "100.0%"
                    )

                    val y382 = priceToY(p0 + diff * 0.382)
                    val y618 = priceToY(p0 + diff * 0.618)
                    drawRect(
                        color = color.copy(alpha = 0.14f * drawingsAlpha),
                        topLeft = Offset(minX, min(y382, y618)),
                        size = Size((maxX - minX).coerceAtLeast(0f), abs(y618 - y382))
                    )

                    val fibAlphaInt = (255 * drawingsAlpha).toInt().coerceIn(0, 255)
                    for ((ratio, label) in fibLevels) {
                        val levelPrice = p0 + diff * ratio
                        val y = priceToY(levelPrice)
                        val isGolden = ratio == 0.618 || ratio == 0.500
                        drawLine(
                            color = if (isGolden) Color(0xFFFFD54F).copy(alpha = drawingsAlpha) else color.copy(
                                alpha = 0.75f * drawingsAlpha
                            ),
                            start = Offset(minX, y),
                            end = Offset(maxX, y),
                            strokeWidth = if (isGolden) 1.6.dp.toPx() else 1.dp.toPx(),
                            pathEffect = PathEffect.dashPathEffect(floatArrayOf(6f, 6f), 0f)
                        )
                        val levelText = "$label (${formatPriceShort(levelPrice, digitType)})"
                        drawContext.canvas.nativeCanvas.drawText(
                            levelText,
                            minX + 8.dp.toPx(),
                            y - 4.dp.toPx(),
                            Paint().apply {
                                val rawColor = if (isGolden) android.graphics.Color.rgb(
                                    255,
                                    213,
                                    79
                                ) else drawing.color.toInt()
                                this.color = (rawColor and 0x00FFFFFF) or (fibAlphaInt shl 24)
                                textSize = 8.5.sp.toPx()
                                isAntiAlias = true
                                typeface = Typeface.DEFAULT_BOLD
                            }
                        )
                    }
                }
            }

            is ChartDrawing.Brush -> {
                if (drawing.points.size >= 2) {
                    val brushPath = Path()
                    var started = false
                    for (pt in drawing.points) {
                        val x = timeToX(pt.time)
                        if (x != null) {
                            val y = priceToY(pt.price)
                            if (!started) {
                                brushPath.moveTo(x, y)
                                started = true
                            } else {
                                brushPath.lineTo(x, y)
                            }
                        }
                    }
                    if (started) {
                        drawPath(
                            path = brushPath,
                            color = color,
                            style = Stroke(width = strokePx, cap = StrokeCap.Round)
                        )
                    }
                }
            }

            is ChartDrawing.Text -> {
                val rawX = timeToX(drawing.position.time)
                if (rawX != null) {
                    val rawY = priceToY(drawing.position.price)
                    val textAlphaInt = (255 * drawingsAlpha).toInt().coerceIn(0, 255)
                    val textPaint = Paint().apply {
                        this.color = (drawing.color.toInt() and 0x00FFFFFF) or (textAlphaInt shl 24)
                        textSize = drawing.fontSizeSp.sp.toPx()
                        isAntiAlias = true
                        typeface = Typeface.DEFAULT_BOLD
                    }
                    val lines = drawing.text.split("\n")
                    val lineHeight = textPaint.fontSpacing
                    val textW = lines.maxOfOrNull { textPaint.measureText(it) } ?: 0f
                    val textH = (lineHeight * lines.size).coerceAtLeast(textPaint.textSize)
                    val padH = 6.dp.toPx()
                    val padV = 6.dp.toPx()
                    val boxW = textW + padH * 2f
                    val boxH = textH + padV * 2f
                    val boxLeft = rawX.coerceIn(0f, (chartWidth - boxW).coerceAtLeast(0f))
                    val boxTop =
                        (rawY - boxH + padV).coerceIn(0f, (mainHeight - boxH).coerceAtLeast(0f))

                    drawRoundRect(
                        color = Color(0xDD1E293B).copy(alpha = 0.86f * drawingsAlpha),
                        topLeft = Offset(boxLeft, boxTop),
                        size = Size(boxW, boxH),
                        cornerRadius = androidx.compose.ui.geometry.CornerRadius(6.dp.toPx())
                    )
                    drawRoundRect(
                        color = color.copy(alpha = 0.6f * drawingsAlpha),
                        topLeft = Offset(boxLeft, boxTop),
                        size = Size(boxW, boxH),
                        cornerRadius = androidx.compose.ui.geometry.CornerRadius(6.dp.toPx()),
                        style = Stroke(width = 1.dp.toPx())
                    )
                    val fm = textPaint.fontMetrics
                    lines.forEachIndexed { lineIdx, lineText ->
                        drawContext.canvas.nativeCanvas.drawText(
                            lineText,
                            boxLeft + padH,
                            boxTop + padV - fm.ascent + (lineIdx * lineHeight),
                            textPaint
                        )
                    }
                }
            }
        }
    }
}

internal class EmaVisualStyle(
    val color: Color,
    val strokeWidthDp: Float,
    val dashIntervals: FloatArray?
)

internal fun emaVisualStyle(period: EmaPeriod, isDark: Boolean): EmaVisualStyle {
    val subtleCharcoal =
        if (isDark) Color.White.copy(alpha = 0.45f) else Color.Black.copy(alpha = 0.45f)
    return when (period) {
        EmaPeriod.EMA_25 -> EmaVisualStyle(Color(0xFFFF9800), 1.8f, null)
        EmaPeriod.EMA_50 -> EmaVisualStyle(subtleCharcoal, 1.3f, floatArrayOf(8f, 6f))
        EmaPeriod.EMA_100 -> EmaVisualStyle(subtleCharcoal, 2.2f, null)
        EmaPeriod.EMA_200 -> EmaVisualStyle(Color(0xFF2196F3), 2.1f, null)
    }
}

fun formatCandleDateTime(
    timestamp: Long,
    digitType: String,
    calendarType: String = "jalali"
): String {
    val formatted = if (calendarType == "jalali") {
        try {
            val uLocale = android.icu.util.ULocale("fa_IR@calendar=persian")
            val cal =
                android.icu.util.Calendar.getInstance(uLocale).apply { timeInMillis = timestamp }
            String.format(
                Locale.US,
                "%04d/%02d/%02d %02d:%02d",
                cal.get(android.icu.util.Calendar.YEAR),
                cal.get(android.icu.util.Calendar.MONTH) + 1,
                cal.get(android.icu.util.Calendar.DAY_OF_MONTH),
                cal.get(android.icu.util.Calendar.HOUR_OF_DAY),
                cal.get(android.icu.util.Calendar.MINUTE)
            )
        } catch (_: Throwable) {
            SimpleDateFormat("yyyy/MM/dd HH:mm", Locale.US).format(Date(timestamp))
        }
    } else {
        SimpleDateFormat("yyyy/MM/dd HH:mm", Locale.US).format(Date(timestamp))
    }
    return formatted.toLocalizedDigits(digitType)
}

fun formatTimeAxisLabel(
    timestamp: Long,
    timeSpanMs: Long,
    digitType: String,
    calendarType: String = "jalali"
): String {
    val formatted = if (calendarType == "jalali") {
        try {
            val uLocale = android.icu.util.ULocale("fa_IR@calendar=persian")
            val cal =
                android.icu.util.Calendar.getInstance(uLocale).apply { timeInMillis = timestamp }
            val y = cal.get(android.icu.util.Calendar.YEAR)
            val m = cal.get(android.icu.util.Calendar.MONTH) + 1
            val d = cal.get(android.icu.util.Calendar.DAY_OF_MONTH)
            val hh = cal.get(android.icu.util.Calendar.HOUR_OF_DAY)
            val mm = cal.get(android.icu.util.Calendar.MINUTE)
            when {
                timeSpanMs < 36 * 3600 * 1000L -> String.format(Locale.US, "%02d:%02d", hh, mm)
                timeSpanMs < 14 * 86400 * 1000L -> String.format(
                    Locale.US,
                    "%02d/%02d %02d:%02d",
                    m,
                    d,
                    hh,
                    mm
                )

                timeSpanMs < 120 * 86400 * 1000L -> String.format(
                    Locale.US,
                    "%04d/%02d/%02d",
                    y,
                    m,
                    d
                )

                else -> String.format(Locale.US, "%04d/%02d", y, m)
            }
        } catch (_: Throwable) {
            formatGregorianAxisDate(timestamp, timeSpanMs)
        }
    } else {
        formatGregorianAxisDate(timestamp, timeSpanMs)
    }
    return formatted.toLocalizedDigits(digitType)
}

private fun formatGregorianAxisDate(timestamp: Long, timeSpanMs: Long): String {
    val pattern = when {
        timeSpanMs < 36 * 3600 * 1000L -> "HH:mm"
        timeSpanMs < 14 * 86400 * 1000L -> "MM/dd HH:mm"
        timeSpanMs < 120 * 86400 * 1000L -> "yyyy/MM/dd"
        else -> "yyyy/MM"
    }
    return SimpleDateFormat(pattern, Locale.US).format(Date(timestamp))
}

internal fun formatPriceShort(price: Double, digitType: String): String {
    val formatted = when {
        abs(price) >= 1000.0 -> java.text.NumberFormat.getNumberInstance(Locale.US)
            .format(price.roundToInt())

        abs(price) >= 1.0 -> String.format(Locale.US, "%,.2f", price)
        else -> String.format(Locale.US, "%.4f", price)
    }
    return formatted.toLocalizedDigits(digitType)
}
