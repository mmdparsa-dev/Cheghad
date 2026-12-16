package com.mmdparsadev.cheghad.ui.detail

import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.focusable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.focus.onFocusChanged
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.PathEffect
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.input.key.Key
import androidx.compose.ui.input.key.KeyEventType
import androidx.compose.ui.input.key.key
import androidx.compose.ui.input.key.onKeyEvent
import androidx.compose.ui.input.key.type
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.mmdparsadev.cheghad.ui.components.isTvDevice
import com.mmdparsadev.cheghad.utils.formatPrice
import kotlinx.coroutines.delay
import kotlin.math.roundToInt
import kotlin.time.Duration.Companion.milliseconds

@Composable
fun InteractiveAssetChart(
    points: List<Double>,
    labels: List<String>,
    chartColor: Color,
    activeIndex: Int?,
    digitType: String = "fa",
    symbol: String? = null,
    onActiveIndexChanged: (Int?) -> Unit
) {
    val minPrice = points.minOrNull() ?: 0.0
    val maxPrice = points.maxOrNull() ?: 1.0
    val midPrice = (maxPrice + minPrice) / 2.0
    val deltaY = if (maxPrice == minPrice) 1.0 else maxPrice - minPrice

    val gridColor = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.08f)
    val verticalGridColor = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.06f)
    val primaryColor = MaterialTheme.colorScheme.primary
    val primaryGlowColor = MaterialTheme.colorScheme.primary.copy(alpha = 0.25f)
    val primaryLineColor = MaterialTheme.colorScheme.primary.copy(alpha = 0.6f)

    var animationPlayed by remember { mutableStateOf(false) }
    val animationProgress by animateFloatAsState(
        targetValue = if (animationPlayed) 1f else 0f,
        animationSpec = tween(durationMillis = 800, easing = FastOutSlowInEasing),
        label = "ChartAnim"
    )
    LaunchedEffect(points) {
        animationPlayed = false
        delay(50.milliseconds)
        animationPlayed = true
    }

    val isTv = isTvDevice()
    var isChartFocused by remember { mutableStateOf(false) }
    val tvBorderColor by animateColorAsState(
        targetValue = if (isTv && isChartFocused) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.outlineVariant.copy(
            alpha = 0.4f
        ),
        animationSpec = tween(180),
        label = "SimpleChartBorder"
    )

    Row(
        modifier = Modifier
            .fillMaxWidth()
            .height(if (isTv) 220.dp else 200.dp)
            .background(
                MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.15f),
                RoundedCornerShape(24.dp)
            )
            .border(
                width = if (isTv && isChartFocused) 2.5.dp else 1.dp,
                color = tvBorderColor,
                shape = RoundedCornerShape(24.dp)
            )
            .onFocusChanged { isChartFocused = it.isFocused }
            .then(if (isTv) Modifier.focusable() else Modifier)
            .onKeyEvent { keyEvent ->
                if (!isTv || points.isEmpty() || keyEvent.type != KeyEventType.KeyDown) return@onKeyEvent false
                when (keyEvent.key) {
                    Key.DirectionLeft -> {
                        val nextIdx =
                            ((activeIndex ?: points.lastIndex) - 1).coerceIn(0, points.lastIndex)
                        onActiveIndexChanged(nextIdx)
                        true
                    }

                    Key.DirectionRight -> {
                        val nextIdx = ((activeIndex ?: 0) + 1).coerceIn(0, points.lastIndex)
                        onActiveIndexChanged(nextIdx)
                        true
                    }

                    Key.DirectionCenter, Key.Enter -> {
                        onActiveIndexChanged(if (activeIndex != null) null else points.lastIndex)
                        true
                    }

                    else -> false
                }
            }
            .padding(12.dp)
    ) {
        Column(
            modifier = Modifier
                .fillMaxHeight()
                .padding(end = 12.dp),
            verticalArrangement = Arrangement.SpaceBetween,
            horizontalAlignment = Alignment.End
        ) {
            listOf(maxPrice, midPrice, minPrice).forEach { level ->
                Text(
                    text = formatPrice(level, digitType, symbol),
                    fontSize = 9.sp,
                    fontWeight = FontWeight.SemiBold,
                    color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.5f)
                )
            }
            Spacer(modifier = Modifier.height(18.dp))
        }

        Column(
            modifier = Modifier
                .weight(1f)
                .fillMaxHeight()
        ) {
            Box(
                modifier = Modifier
                    .weight(1f)
                    .fillMaxWidth()
                    .pointerInput(points) {
                        awaitPointerEventScope {
                            while (true) {
                                val event = awaitPointerEvent()
                                val dragChange = event.changes.firstOrNull()
                                if (dragChange != null && dragChange.pressed) {
                                    val width = size.width.toFloat()
                                    if (width > 0 && points.size > 1) {
                                        val idx =
                                            ((dragChange.position.x / width) * (points.size - 1))
                                                .roundToInt()
                                                .coerceIn(0, points.size - 1)
                                        onActiveIndexChanged(idx)
                                    }
                                    dragChange.consume()
                                } else {
                                    onActiveIndexChanged(null)
                                }
                            }
                        }
                    }
            ) {
                Canvas(modifier = Modifier.fillMaxSize()) {
                    val width = size.width
                    val height = size.height
                    val dashEffect = PathEffect.dashPathEffect(floatArrayOf(10f, 10f), 0f)

                    for (i in 0 until 3) {
                        val y = (i.toFloat() / 2f) * height
                        drawLine(
                            color = gridColor,
                            start = Offset(0f, y),
                            end = Offset(width, y),
                            strokeWidth = 1.dp.toPx(),
                            pathEffect = dashEffect
                        )
                    }

                    if (points.size >= 2) {
                        listOf(0, points.size / 2, points.size - 1).forEach { idx ->
                            val x = (idx.toFloat() / (points.size - 1)) * width
                            drawLine(
                                color = verticalGridColor,
                                start = Offset(x, 0f),
                                end = Offset(x, height),
                                strokeWidth = 1.dp.toPx(),
                                pathEffect = dashEffect
                            )
                        }

                        val path = Path()
                        points.forEachIndexed { i, price ->
                            val x = (i.toDouble() / (points.size - 1)) * width
                            val normalizedY = (price - minPrice) / deltaY
                            val finalY = (1.0 - normalizedY) * height
                            val y = finalY * animationProgress + height * (1 - animationProgress)
                            if (i == 0) path.moveTo(
                                x.toFloat(),
                                y.toFloat()
                            ) else path.lineTo(x.toFloat(), y.toFloat())
                        }

                        val fillPath = Path().apply {
                            addPath(path)
                            lineTo(width, height)
                            lineTo(0f, height)
                            close()
                        }
                        drawPath(
                            path = fillPath,
                            brush = Brush.verticalGradient(
                                colors = listOf(
                                    chartColor.copy(alpha = 0.25f * animationProgress),
                                    Color.Transparent
                                ),
                                startY = 0f,
                                endY = height
                            )
                        )
                        drawPath(
                            path = path,
                            color = chartColor,
                            style = Stroke(width = 2.5.dp.toPx(), cap = StrokeCap.Round)
                        )
                    }

                    if (activeIndex != null && activeIndex < points.size && points.size >= 2) {
                        val x = (activeIndex.toDouble() / (points.size - 1)) * width
                        val y = (1.0 - (points[activeIndex] - minPrice) / deltaY) * height
                        drawLine(
                            color = primaryLineColor,
                            start = Offset(x.toFloat(), 0f),
                            end = Offset(x.toFloat(), height),
                            strokeWidth = 1.5.dp.toPx(),
                            pathEffect = PathEffect.dashPathEffect(floatArrayOf(8f, 8f), 0f)
                        )
                        drawCircle(
                            color = primaryGlowColor,
                            radius = 9.dp.toPx(),
                            center = Offset(x.toFloat(), y.toFloat())
                        )
                        drawCircle(
                            color = primaryColor,
                            radius = 4.5.dp.toPx(),
                            center = Offset(x.toFloat(), y.toFloat())
                        )
                    }
                }
            }

            Spacer(modifier = Modifier.height(6.dp))

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                if (labels.isNotEmpty()) {
                    Text(
                        labels.first(),
                        fontSize = 10.sp,
                        color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.5f),
                        fontWeight = FontWeight.Medium
                    )
                    if (labels.size >= 3) {
                        Text(
                            labels[labels.size / 2],
                            fontSize = 10.sp,
                            color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.5f),
                            fontWeight = FontWeight.Medium
                        )
                    }
                    Text(
                        labels.last(),
                        fontSize = 10.sp,
                        color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.5f),
                        fontWeight = FontWeight.Medium
                    )
                }
            }
        }
    }
}
