package com.mmdparsadev.cheghad.ui.technical

import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.focusable
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.focus.onFocusChanged
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.luminance
import androidx.compose.ui.graphics.toArgb
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.mmdparsadev.cheghad.R
import com.mmdparsadev.cheghad.data.models.CandleData
import com.mmdparsadev.cheghad.data.models.ChartDrawing
import com.mmdparsadev.cheghad.data.models.ChartPoint
import com.mmdparsadev.cheghad.data.models.ChartTimeframe
import com.mmdparsadev.cheghad.data.models.CurrencyItem
import com.mmdparsadev.cheghad.data.models.DrawingToolType
import com.mmdparsadev.cheghad.data.models.EmaPeriod
import kotlin.math.max
import kotlin.math.min
import kotlin.math.roundToInt

@Composable
fun TechnicalCandlestickChart(
    candles: List<CandleData>,
    currency: CurrencyItem,
    modifier: Modifier = Modifier,
    timeframe: ChartTimeframe? = null,
    enabledEmas: Set<EmaPeriod> = setOf(EmaPeriod.EMA_200),
    showRsi: Boolean = true,
    digitType: String = "fa",
    calendarType: String = "jalali",
    activeTool: DrawingToolType = DrawingToolType.NONE,
    activeColor: Color = Color(0xFFFFEB3B),
    drawings: List<ChartDrawing> = emptyList(),
    drawingsAlpha: Float = 1f,
    cornerRadius: Dp = 16.dp,
    isTvMode: Boolean = false,
    isLandscapeMode: Boolean = false,
    bullishColor: Color = Color(0xFF00C853),
    bearishColor: Color = Color(0xFFFF3D00),
    onHoverCandleChanged: (CandleData?) -> Unit = {},
    onZoomChanged: () -> Unit = {},
    onDrawingCreated: (ChartDrawing) -> Unit = {},
    onRequestTextInput: (ChartPoint) -> Unit = {}
) {
    if (candles.isEmpty()) {
        Box(
            modifier = modifier
                .fillMaxWidth()
                .background(MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.2f)),
            contentAlignment = Alignment.Center
        ) {
            Text(
                text = stringResource(R.string.tech_loading_chart),
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }
        return
    }

    var visibleCandlesCount by remember(candles) { mutableIntStateOf(candles.size.coerceAtLeast(1)) }
    var panOffset by remember(candles) { mutableFloatStateOf(0f) }
    var hoveredIndex by remember { mutableStateOf<Int?>(null) }
    var draftDrawing by remember { mutableStateOf<ChartDrawing?>(null) }

    val ema25Alpha by animateFloatAsState(
        targetValue = if (EmaPeriod.EMA_25 in enabledEmas) 1f else 0f,
        animationSpec = tween(durationMillis = 320, easing = FastOutSlowInEasing),
        label = "ema25Alpha"
    )
    val ema50Alpha by animateFloatAsState(
        targetValue = if (EmaPeriod.EMA_50 in enabledEmas) 1f else 0f,
        animationSpec = tween(durationMillis = 320, easing = FastOutSlowInEasing),
        label = "ema50Alpha"
    )
    val ema100Alpha by animateFloatAsState(
        targetValue = if (EmaPeriod.EMA_100 in enabledEmas) 1f else 0f,
        animationSpec = tween(durationMillis = 320, easing = FastOutSlowInEasing),
        label = "ema100Alpha"
    )
    val ema200Alpha by animateFloatAsState(
        targetValue = if (EmaPeriod.EMA_200 in enabledEmas) 1f else 0f,
        animationSpec = tween(durationMillis = 320, easing = FastOutSlowInEasing),
        label = "ema200Alpha"
    )
    val rsiAnimProgress by animateFloatAsState(
        targetValue = if (showRsi) 1f else 0f,
        animationSpec = tween(durationMillis = 350, easing = FastOutSlowInEasing),
        label = "rsiAnimProgress"
    )

    LaunchedEffect(timeframe) {
        if (timeframe != null && candles.isNotEmpty()) {
            visibleCandlesCount = candles.size.coerceAtLeast(1)
            panOffset = 0f
        }
    }

    val isDarkTheme = MaterialTheme.colorScheme.surface.luminance() < 0.5f
    val upColor = bullishColor
    val downColor = bearishColor
    val rsiColor = Color(0xFF7C4DFF)
    val gridColor = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.08f)
    val crosshairColor = MaterialTheme.colorScheme.primary

    val activeColorLong = remember(activeColor) {
        activeColor.toArgb().toLong() and 0xFFFFFFFFL
    }

    val totalCandles = candles.size
    val minZoomCandles = min(15, totalCandles).coerceAtLeast(1)
    val maxZoomCandles = totalCandles.coerceAtLeast(1)
    val effectiveVisibleCount = visibleCandlesCount.coerceIn(minZoomCandles, maxZoomCandles)
    val maxPan = max(0, totalCandles - effectiveVisibleCount)
    val currentPanIndex = (panOffset / 10f).roundToInt().coerceIn(0, maxPan)

    val startIndex = max(0, totalCandles - effectiveVisibleCount - currentPanIndex)
    val endIndex = min(totalCandles, startIndex + effectiveVisibleCount)
    val visibleCandles = remember(startIndex, endIndex, candles) {
        candles.subList(startIndex, endIndex)
    }

    val (calcMinPrice, calcMaxPrice) = remember(visibleCandles, enabledEmas) {
        if (visibleCandles.isEmpty()) {
            0.0 to 1.0
        } else {
            var minP = Double.MAX_VALUE
            var maxP = Double.MIN_VALUE
            for (c in visibleCandles) {
                if (c.low < minP) minP = c.low
                if (c.high > maxP) maxP = c.high
                for (period in enabledEmas) {
                    val emaVal = period.extractFrom(c)
                    if (emaVal != null && emaVal > 0.0) {
                        if (emaVal < minP) minP = emaVal
                        if (emaVal > maxP) maxP = emaVal
                    }
                }
            }
            if (maxP == minP) {
                maxP += 1.0
                minP -= 1.0
            }
            val pad = (maxP - minP) * 0.02
            (minP - pad) to (maxP + pad)
        }
    }

    val priceAxisWidthDp = when {
        isTvMode -> 76.dp
        isLandscapeMode -> 56.dp
        else -> 46.dp
    }
    val timeAxisHeightDp = when {
        isTvMode -> 30.dp
        isLandscapeMode -> 16.dp
        else -> 18.dp
    }

    val latestCandles by rememberUpdatedState(candles)
    val latestVisibleCandles by rememberUpdatedState(visibleCandles)
    val latestStartIndex by rememberUpdatedState(startIndex)
    val latestMaxPan by rememberUpdatedState(maxPan)

    val allDrawings = remember(drawings, draftDrawing) {
        if (draftDrawing != null) drawings + draftDrawing!! else drawings
    }

    var isChartFocused by remember { mutableStateOf(false) }

    fun stepHoveredCandle(delta: Int) {
        if (totalCandles <= 0) return
        val fallbackStart = if (delta < 0) startIndex + visibleCandles.size - 1 else startIndex
        val currentHover = hoveredIndex ?: fallbackStart
        val newHover = (currentHover + delta).coerceIn(0, totalCandles - 1)
        hoveredIndex = newHover
        if (newHover < startIndex) {
            panOffset =
                ((totalCandles - effectiveVisibleCount - newHover) * 10f).coerceIn(0f, maxPan * 10f)
        } else if (newHover >= endIndex) {
            panOffset =
                ((totalCandles - effectiveVisibleCount - (newHover - effectiveVisibleCount + 1)) * 10f).coerceIn(
                    0f,
                    maxPan * 10f
                )
        }
        onHoverCandleChanged(candles.getOrNull(newHover))
    }

    fun adjustTvZoom(deltaCandles: Int) {
        val newCount = (visibleCandlesCount + deltaCandles).coerceIn(minZoomCandles, maxZoomCandles)
        if (newCount != visibleCandlesCount) {
            visibleCandlesCount = newCount
            onZoomChanged()
        }
    }

    fun resetTvZoom() {
        visibleCandlesCount = candles.size.coerceAtLeast(1)
        panOffset = 0f
        onZoomChanged()
    }

    val tvBorderColor by animateColorAsState(
        targetValue = if (isTvMode && isChartFocused) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.outlineVariant.copy(
            alpha = 0.35f
        ),
        animationSpec = tween(220, easing = FastOutSlowInEasing),
        label = "tvChartBorder"
    )
    val tvBorderWidth = if (isTvMode && isChartFocused) 2.5.dp else 1.dp

    Box(
        modifier = modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(cornerRadius))
            .background(MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.18f))
            .border(
                width = tvBorderWidth,
                color = tvBorderColor,
                shape = RoundedCornerShape(cornerRadius)
            )
            .onFocusChanged { isChartFocused = it.isFocused }
            .then(if (isTvMode) Modifier.focusable() else Modifier)
            .chartKeyNavigation(
                onStepCandle = ::stepHoveredCandle,
                onAdjustZoom = ::adjustTvZoom,
                onResetZoom = ::resetTvZoom,
                onToggleHoverCenter = {
                    if (hoveredIndex != null) {
                        hoveredIndex = null
                        onHoverCandleChanged(null)
                    } else {
                        val defaultIdx =
                            (startIndex + visibleCandles.size - 1).coerceIn(0, totalCandles - 1)
                        hoveredIndex = defaultIdx
                        onHoverCandleChanged(candles.getOrNull(defaultIdx))
                    }
                }
            )
            .chartGestures(
                activeTool = activeTool,
                activeColorLong = activeColorLong,
                totalCandles = totalCandles,
                minZoomCandles = minZoomCandles,
                maxZoomCandles = maxZoomCandles,
                visibleCandles = visibleCandles,
                startIndex = startIndex,
                calcMinPrice = calcMinPrice,
                calcMaxPrice = calcMaxPrice,
                rsiAnimProgress = rsiAnimProgress,
                priceAxisWidthDp = priceAxisWidthDp,
                timeAxisHeightDp = timeAxisHeightDp,
                getLatestCandles = { latestCandles },
                getLatestVisibleCandles = { latestVisibleCandles },
                getLatestStartIndex = { latestStartIndex },
                getLatestMaxPan = { latestMaxPan },
                getVisibleCount = { visibleCandlesCount },
                getPanOffset = { panOffset },
                getDraftDrawing = { draftDrawing },
                setVisibleCount = { visibleCandlesCount = it },
                setPanOffset = { panOffset = it },
                setHoveredIndex = { hoveredIndex = it },
                setDraftDrawing = { draftDrawing = it },
                onHoverCandleChanged = onHoverCandleChanged,
                onZoomChanged = onZoomChanged,
                onDrawingCreated = onDrawingCreated,
                onRequestTextInput = onRequestTextInput
            )
    ) {
        Canvas(
            modifier = Modifier.fillMaxSize()
        ) {
            drawCandlestickCanvas(
                visibleCandles = visibleCandles,
                allDrawings = allDrawings,
                drawingsAlpha = drawingsAlpha,
                startIndex = startIndex,
                hoveredIndex = hoveredIndex,
                calcMinPrice = calcMinPrice,
                calcMaxPrice = calcMaxPrice,
                ema25Alpha = ema25Alpha,
                ema50Alpha = ema50Alpha,
                ema100Alpha = ema100Alpha,
                ema200Alpha = ema200Alpha,
                rsiAnimProgress = rsiAnimProgress,
                priceAxisWidthDp = priceAxisWidthDp,
                timeAxisHeightDp = timeAxisHeightDp,
                digitType = digitType,
                calendarType = calendarType,
                isTvMode = isTvMode,
                isLandscapeMode = isLandscapeMode,
                isDarkTheme = isDarkTheme,
                upColor = upColor,
                downColor = downColor,
                rsiColor = rsiColor,
                gridColor = gridColor,
                crosshairColor = crosshairColor
            )
        }

        TechnicalChartLegendOverlay(
            candles = candles,
            hoveredIndex = hoveredIndex,
            enabledEmas = enabledEmas,
            showRsi = showRsi,
            isDarkTheme = isDarkTheme,
            isTvMode = isTvMode,
            isLandscapeMode = isLandscapeMode,
            digitType = digitType,
            calendarType = calendarType,
            upColor = upColor,
            downColor = downColor,
            rsiColor = rsiColor,
            crosshairColor = crosshairColor
        )

        if (isTvMode) {
            TechnicalChartTvControls(
                timeAxisHeightDp = timeAxisHeightDp,
                onStepCandle = ::stepHoveredCandle,
                onAdjustZoom = ::adjustTvZoom,
                onResetZoom = ::resetTvZoom
            )
        }
    }
}
