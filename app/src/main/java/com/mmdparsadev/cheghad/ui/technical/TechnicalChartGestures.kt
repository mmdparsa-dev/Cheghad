package com.mmdparsadev.cheghad.ui.technical

import androidx.compose.foundation.gestures.awaitEachGesture
import androidx.compose.foundation.gestures.awaitFirstDown
import androidx.compose.foundation.gestures.calculatePan
import androidx.compose.foundation.gestures.calculateZoom
import androidx.compose.foundation.gestures.detectDragGestures
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.ui.Modifier
import androidx.compose.ui.input.key.Key
import androidx.compose.ui.input.key.KeyEventType
import androidx.compose.ui.input.key.key
import androidx.compose.ui.input.key.onKeyEvent
import androidx.compose.ui.input.key.type
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.input.pointer.positionChanged
import androidx.compose.ui.unit.Dp
import com.mmdparsadev.cheghad.data.models.CandleData
import com.mmdparsadev.cheghad.data.models.ChartDrawing
import com.mmdparsadev.cheghad.data.models.ChartPoint
import com.mmdparsadev.cheghad.data.models.DrawingToolType
import java.util.UUID
import kotlin.math.abs
import kotlin.math.hypot
import kotlin.math.max
import kotlin.math.roundToInt

internal fun Modifier.chartGestures(
    activeTool: DrawingToolType,
    activeColorLong: Long,
    totalCandles: Int,
    minZoomCandles: Int,
    maxZoomCandles: Int,
    visibleCandles: List<CandleData>,
    startIndex: Int,
    calcMinPrice: Double,
    calcMaxPrice: Double,
    rsiAnimProgress: Float,
    priceAxisWidthDp: Dp,
    timeAxisHeightDp: Dp,
    getLatestCandles: () -> List<CandleData>,
    getLatestVisibleCandles: () -> List<CandleData>,
    getLatestStartIndex: () -> Int,
    getLatestMaxPan: () -> Int,
    getVisibleCount: () -> Int,
    getPanOffset: () -> Float,
    getDraftDrawing: () -> ChartDrawing?,
    setVisibleCount: (Int) -> Unit,
    setPanOffset: (Float) -> Unit,
    setHoveredIndex: (Int?) -> Unit,
    setDraftDrawing: (ChartDrawing?) -> Unit,
    onHoverCandleChanged: (CandleData?) -> Unit,
    onZoomChanged: () -> Unit,
    onDrawingCreated: (ChartDrawing) -> Unit,
    onRequestTextInput: (ChartPoint) -> Unit
): Modifier {
    // Single gesture detector prevents transform & drag from stealing each other's events:
    // pinch zooms, zoomed 1-finger pans, and unzoomed (or held) 1-finger scrubs the crosshair.
    return this.then(
        when (activeTool) {
            DrawingToolType.NONE -> {
                Modifier.pointerInput(totalCandles) {
                    awaitEachGesture {
                        val down = awaitFirstDown(requireUnconsumed = false)
                        var isCrosshairMode = false
                        var pastSlop = false
                        var totalDragX = 0f
                        var totalDragY = 0f
                        val chartW =
                            (size.width.toFloat() - priceAxisWidthDp.toPx()).coerceAtLeast(1f)

                        fun updateHoverAt(screenX: Float) {
                            val vis = getLatestVisibleCandles()
                            if (vis.isNotEmpty() && screenX in 0f..chartW) {
                                val idx = (screenX / (chartW / vis.size)).toInt()
                                    .coerceIn(0, vis.size - 1)
                                val absIdx = getLatestStartIndex() + idx
                                setHoveredIndex(absIdx)
                                onHoverCandleChanged(getLatestCandles().getOrNull(absIdx))
                            }
                        }

                        val downTime = System.currentTimeMillis()
                        while (true) {
                            val event = awaitPointerEvent()
                            val pressed = event.changes.filter { it.pressed }
                            if (pressed.isEmpty()) {
                                if (isCrosshairMode) {
                                    setHoveredIndex(null)
                                    onHoverCandleChanged(null)
                                }
                                break
                            }

                            if (pressed.size >= 2) {
                                if (isCrosshairMode) {
                                    isCrosshairMode = false
                                    setHoveredIndex(null)
                                    onHoverCandleChanged(null)
                                }
                                val zoom = event.calculateZoom()
                                val pan = event.calculatePan()
                                if (zoom != 1f) {
                                    val newCount = (getVisibleCount() / zoom).roundToInt()
                                    val clamped = newCount.coerceIn(minZoomCandles, maxZoomCandles)
                                    if (clamped != getVisibleCount()) {
                                        setVisibleCount(clamped)
                                        onZoomChanged()
                                    }
                                }
                                if (pan.x != 0f) {
                                    val currentCount =
                                        getVisibleCount().coerceIn(minZoomCandles, maxZoomCandles)
                                    val updatedMax = max(0, totalCandles - currentCount) * 10f
                                    val candleStep =
                                        (pan.x / chartW) * currentCount.coerceAtLeast(1) * 10f
                                    setPanOffset(
                                        (getPanOffset() + candleStep).coerceIn(
                                            0f,
                                            updatedMax
                                        )
                                    )
                                }
                                event.changes.forEach { if (it.positionChanged()) it.consume() }
                                continue
                            }

                            val change = pressed.first()
                            val delta = change.position - change.previousPosition
                            totalDragX += abs(delta.x)
                            totalDragY += abs(delta.y)

                            if (!pastSlop) {
                                val dist = hypot(totalDragX, totalDragY)
                                val heldLong =
                                    (System.currentTimeMillis() - downTime) >= viewConfiguration.longPressTimeoutMillis
                                if (heldLong && dist <= viewConfiguration.touchSlop) {
                                    pastSlop = true
                                    isCrosshairMode = true
                                    updateHoverAt(change.position.x)
                                } else if (dist > viewConfiguration.touchSlop) {
                                    pastSlop = true
                                    if (getLatestMaxPan() == 0) {
                                        isCrosshairMode = true
                                        updateHoverAt(change.position.x)
                                    }
                                }
                            }

                            if (pastSlop) {
                                if (isCrosshairMode) {
                                    updateHoverAt(change.position.x)
                                } else if (delta.x != 0f) {
                                    val updatedMax = getLatestMaxPan() * 10f
                                    val candleStep =
                                        (delta.x / chartW) * getVisibleCount().coerceAtLeast(1) * 10f
                                    setPanOffset(
                                        (getPanOffset() + candleStep).coerceIn(
                                            0f,
                                            updatedMax
                                        )
                                    )
                                }
                                if (change.positionChanged()) change.consume()
                            } else if (down.pressed && (System.currentTimeMillis() - downTime) >= viewConfiguration.longPressTimeoutMillis) {
                                pastSlop = true
                                isCrosshairMode = true
                                updateHoverAt(change.position.x)
                            }
                        }
                    }
                }
            }

            DrawingToolType.HORIZONTAL_LINE, DrawingToolType.TEXT -> {
                Modifier.pointerInput(
                    activeTool,
                    activeColorLong,
                    visibleCandles,
                    startIndex,
                    calcMinPrice,
                    calcMaxPrice
                ) {
                    detectTapGestures { offset ->
                        val w = (size.width.toFloat() - priceAxisWidthDp.toPx()).coerceAtLeast(1f)
                        val totalH =
                            (size.height.toFloat() - timeAxisHeightDp.toPx()).coerceAtLeast(1f)
                        val mainH =
                            if (rsiAnimProgress > 0.01f) totalH * (1f - 0.24f * rsiAnimProgress) else totalH
                        val pt = screenToChartPoint(
                            screenX = offset.x.coerceIn(0f, w),
                            screenY = offset.y.coerceIn(0f, mainH),
                            chartWidth = w,
                            mainHeight = mainH,
                            minPrice = calcMinPrice,
                            maxPrice = calcMaxPrice,
                            visibleCandles = visibleCandles
                        )

                        if (activeTool == DrawingToolType.TEXT) {
                            onRequestTextInput(pt)
                        } else {
                            onDrawingCreated(
                                ChartDrawing.HorizontalLine(
                                    id = UUID.randomUUID().toString(),
                                    price = pt.price,
                                    color = activeColorLong
                                )
                            )
                        }
                    }
                }
            }

            else -> {
                Modifier.pointerInput(
                    activeTool,
                    activeColorLong,
                    visibleCandles,
                    startIndex,
                    calcMinPrice,
                    calcMaxPrice
                ) {
                    detectDragGestures(
                        onDragStart = { offset ->
                            val w =
                                (size.width.toFloat() - priceAxisWidthDp.toPx()).coerceAtLeast(1f)
                            val totalH =
                                (size.height.toFloat() - timeAxisHeightDp.toPx()).coerceAtLeast(1f)
                            val mainH =
                                if (rsiAnimProgress > 0.01f) totalH * (1f - 0.24f * rsiAnimProgress) else totalH
                            val pt = screenToChartPoint(
                                screenX = offset.x.coerceIn(0f, w),
                                screenY = offset.y.coerceIn(0f, mainH),
                                chartWidth = w,
                                mainHeight = mainH,
                                minPrice = calcMinPrice,
                                maxPrice = calcMaxPrice,
                                visibleCandles = visibleCandles
                            )
                            val id = UUID.randomUUID().toString()
                            setDraftDrawing(
                                when (activeTool) {
                                    DrawingToolType.TREND_LINE -> ChartDrawing.TrendLine(
                                        id,
                                        pt,
                                        pt,
                                        activeColorLong
                                    )

                                    DrawingToolType.RAY -> ChartDrawing.Ray(
                                        id,
                                        pt,
                                        pt,
                                        activeColorLong
                                    )

                                    DrawingToolType.RECTANGLE -> ChartDrawing.Rectangle(
                                        id,
                                        pt,
                                        pt,
                                        activeColorLong
                                    )

                                    DrawingToolType.FIBONACCI -> ChartDrawing.Fibonacci(
                                        id,
                                        pt,
                                        pt,
                                        activeColorLong
                                    )

                                    DrawingToolType.BRUSH -> ChartDrawing.Brush(
                                        id,
                                        listOf(pt),
                                        activeColorLong
                                    )
                                }
                            )
                        },
                        onDrag = { change, _ ->
                            val w =
                                (size.width.toFloat() - priceAxisWidthDp.toPx()).coerceAtLeast(1f)
                            val totalH =
                                (size.height.toFloat() - timeAxisHeightDp.toPx()).coerceAtLeast(1f)
                            val mainH =
                                if (rsiAnimProgress > 0.01f) totalH * (1f - 0.24f * rsiAnimProgress) else totalH
                            val pt = screenToChartPoint(
                                screenX = change.position.x.coerceIn(0f, w),
                                screenY = change.position.y.coerceIn(0f, mainH),
                                chartWidth = w,
                                mainHeight = mainH,
                                minPrice = calcMinPrice,
                                maxPrice = calcMaxPrice,
                                visibleCandles = visibleCandles
                            )
                            setDraftDrawing(
                                when (val curr = getDraftDrawing()) {
                                    is ChartDrawing.TrendLine -> curr.copy(end = pt)
                                    is ChartDrawing.Ray -> curr.copy(end = pt)
                                    is ChartDrawing.Rectangle -> curr.copy(end = pt)
                                    is ChartDrawing.Fibonacci -> curr.copy(end = pt)
                                    is ChartDrawing.Brush -> curr.copy(points = curr.points + pt)
                                    else -> null
                                }
                            )
                        },
                        onDragEnd = {
                            getDraftDrawing()?.let(onDrawingCreated)
                            setDraftDrawing(null)
                        },
                        onDragCancel = {
                            setDraftDrawing(null)
                        }
                    )
                }
            }
        })
}

internal fun Modifier.chartKeyNavigation(
    onStepCandle: (Int) -> Unit,
    onAdjustZoom: (Int) -> Unit,
    onResetZoom: () -> Unit,
    onToggleHoverCenter: () -> Unit
): Modifier = this.onKeyEvent { keyEvent ->
    if (keyEvent.type != KeyEventType.KeyDown) return@onKeyEvent false
    when (keyEvent.key) {
        Key.DirectionLeft -> {
            onStepCandle(-1); true
        }

        Key.DirectionRight -> {
            onStepCandle(1); true
        }

        Key.Plus, Key.Equals, Key.PageUp, Key.ZoomIn, Key.MediaFastForward -> {
            onAdjustZoom(-5); true
        }

        Key.Minus, Key.PageDown, Key.ZoomOut, Key.MediaRewind -> {
            onAdjustZoom(5); true
        }

        Key.R, Key.NumPad0 -> {
            onResetZoom(); true
        }

        Key.DirectionCenter, Key.Enter -> {
            onToggleHoverCenter(); true
        }

        else -> false
    }
}
