package com.mmdparsadev.cheghad.ui.technical

import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsFocusedAsState
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxScope
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.ChevronLeft
import androidx.compose.material.icons.filled.ChevronRight
import androidx.compose.material.icons.filled.Remove
import androidx.compose.material.icons.filled.RestartAlt
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.scale
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.PathEffect
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.mmdparsadev.cheghad.R
import com.mmdparsadev.cheghad.data.models.CandleData
import com.mmdparsadev.cheghad.data.models.EmaPeriod
import com.mmdparsadev.cheghad.utils.toLocalizedDigits
import java.util.Locale

@Composable
internal fun BoxScope.TechnicalChartLegendOverlay(
    candles: List<CandleData>,
    hoveredIndex: Int?,
    enabledEmas: Set<EmaPeriod>,
    showRsi: Boolean,
    isDarkTheme: Boolean,
    isTvMode: Boolean,
    isLandscapeMode: Boolean,
    digitType: String,
    calendarType: String,
    upColor: Color,
    downColor: Color,
    rsiColor: Color,
    crosshairColor: Color
) {
    Column(
        modifier = Modifier
            .align(Alignment.TopStart)
            .padding(
                horizontal = if (isTvMode) 14.dp else 10.dp,
                vertical = if (isTvMode) 10.dp else 6.dp
            ),
        verticalArrangement = Arrangement.spacedBy(if (isTvMode) 6.dp else 4.dp)
    ) {
        val activeCandle = hoveredIndex?.let { candles.getOrNull(it) } ?: candles.lastOrNull()

        Row(
            modifier = Modifier
                .fillMaxWidth(if (isTvMode || isLandscapeMode) 0.92f else 0.86f)
                .horizontalScroll(rememberScrollState()),
            horizontalArrangement = Arrangement.spacedBy(if (isTvMode) 8.dp else 6.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            for (period in EmaPeriod.entries) {
                if (period !in enabledEmas) continue
                val emaVal = activeCandle?.let { period.extractFrom(it) } ?: continue
                val style = emaVisualStyle(period, isDarkTheme)
                val isSubtleLine = period == EmaPeriod.EMA_50 || period == EmaPeriod.EMA_100
                val textColor = if (isSubtleLine) {
                    MaterialTheme.colorScheme.onSurface.copy(alpha = 0.78f)
                } else {
                    style.color
                }

                Surface(
                    shape = RoundedCornerShape(if (isTvMode) 10.dp else 8.dp),
                    color = style.color.copy(alpha = if (isSubtleLine) 0.08f else 0.14f),
                    border = BorderStroke(
                        1.dp,
                        style.color.copy(alpha = if (isSubtleLine) 0.35f else 0.45f)
                    )
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(if (isTvMode) 6.dp else 4.dp),
                        modifier = Modifier.padding(
                            horizontal = if (isTvMode) 10.dp else 6.dp,
                            vertical = if (isTvMode) 4.dp else 2.dp
                        )
                    ) {
                        Canvas(
                            modifier = Modifier.size(
                                width = if (isTvMode) 16.dp else 12.dp,
                                height = if (isTvMode) 8.dp else 6.dp
                            )
                        ) {
                            drawLine(
                                color = style.color,
                                start = Offset(0f, size.height / 2f),
                                end = Offset(size.width, size.height / 2f),
                                strokeWidth = style.strokeWidthDp.dp.toPx(),
                                cap = StrokeCap.Round,
                                pathEffect = style.dashIntervals?.let {
                                    PathEffect.dashPathEffect(
                                        it,
                                        0f
                                    )
                                }
                            )
                        }
                        Text(
                            text = "${period.label}: ${formatPriceShort(emaVal, digitType)}",
                            fontSize = if (isTvMode) 12.sp else 9.5.sp,
                            fontWeight = FontWeight.Bold,
                            color = textColor
                        )
                    }
                }
            }

            if (showRsi && activeCandle?.rsi != null) {
                val rVal = activeCandle.rsi
                val rColor = when {
                    rVal >= 70 -> downColor
                    rVal <= 30 -> upColor
                    else -> rsiColor
                }
                Surface(
                    shape = RoundedCornerShape(if (isTvMode) 10.dp else 8.dp),
                    color = rColor.copy(alpha = 0.14f),
                    border = BorderStroke(1.dp, rColor.copy(alpha = 0.4f))
                ) {
                    Text(
                        text = "RSI (14): " + String.format(Locale.US, "%.1f", rVal)
                            .toLocalizedDigits(digitType),
                        fontSize = if (isTvMode) 12.sp else 9.5.sp,
                        fontWeight = FontWeight.Bold,
                        color = rColor,
                        modifier = Modifier.padding(
                            horizontal = if (isTvMode) 10.dp else 6.dp,
                            vertical = if (isTvMode) 4.dp else 2.dp
                        )
                    )
                }
            }
        }

        hoveredIndex?.let { hIdx ->
            candles.getOrNull(hIdx)?.let { inspected ->
                Surface(
                    shape = RoundedCornerShape(if (isTvMode) 12.dp else 10.dp),
                    color = MaterialTheme.colorScheme.surface.copy(alpha = 0.90f),
                    border = BorderStroke(1.dp, crosshairColor.copy(alpha = 0.45f)),
                    tonalElevation = 2.dp
                ) {
                    val dateTimeText = formatCandleDateTime(inspected.time, digitType, calendarType)
                    val oLabel = stringResource(R.string.tech_ohlc_open_short)
                    val hLabel = stringResource(R.string.tech_ohlc_high_short)
                    val lLabel = stringResource(R.string.tech_ohlc_low_short)
                    val cLabel = stringResource(R.string.tech_ohlc_close_short)
                    val ohlcSummary = "$oLabel: ${formatPriceShort(inspected.open, digitType)}  " +
                            "$hLabel: ${formatPriceShort(inspected.high, digitType)}  " +
                            "$lLabel: ${formatPriceShort(inspected.low, digitType)}  " +
                            "$cLabel: ${formatPriceShort(inspected.close, digitType)}"
                    Column(
                        modifier = Modifier.padding(
                            horizontal = if (isTvMode) 12.dp else 8.dp,
                            vertical = if (isTvMode) 6.dp else 4.dp
                        )
                    ) {
                        Text(
                            text = "$dateTimeText  •  ${
                                formatPriceShort(
                                    inspected.close,
                                    digitType
                                )
                            }",
                            fontSize = if (isTvMode) 13.sp else 10.sp,
                            fontWeight = FontWeight.Bold,
                            color = crosshairColor
                        )
                        Text(
                            text = ohlcSummary,
                            fontSize = if (isTvMode) 11.5.sp else 9.sp,
                            fontWeight = FontWeight.Medium,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }
            }
        }
    }
}

@Composable
internal fun BoxScope.TechnicalChartTvControls(
    timeAxisHeightDp: Dp,
    onStepCandle: (Int) -> Unit,
    onAdjustZoom: (Int) -> Unit,
    onResetZoom: () -> Unit
) {
    Surface(
        shape = RoundedCornerShape(16.dp),
        color = MaterialTheme.colorScheme.surfaceContainerHigh.copy(alpha = 0.94f),
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.45f)),
        modifier = Modifier
            .align(Alignment.BottomStart)
            .padding(start = 14.dp, bottom = timeAxisHeightDp + 8.dp)
    ) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(4.dp),
            modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
        ) {
            TvChartIconButton(
                icon = Icons.Default.ChevronLeft,
                contentDescription = stringResource(R.string.tech_tv_prev_candle),
                onClick = { onStepCandle(-1) }
            )
            TvChartIconButton(
                icon = Icons.Default.ChevronRight,
                contentDescription = stringResource(R.string.tech_tv_next_candle),
                onClick = { onStepCandle(1) }
            )
            TvChartIconButton(
                icon = Icons.Default.Add,
                contentDescription = stringResource(R.string.tech_tv_zoom_in),
                onClick = { onAdjustZoom(-5) }
            )
            TvChartIconButton(
                icon = Icons.Default.Remove,
                contentDescription = stringResource(R.string.tech_tv_zoom_out),
                onClick = { onAdjustZoom(5) }
            )
            TvChartIconButton(
                icon = Icons.Default.RestartAlt,
                contentDescription = stringResource(R.string.tech_tv_zoom_reset),
                onClick = onResetZoom
            )
            Spacer(modifier = Modifier.width(4.dp))
            Text(
                text = stringResource(R.string.tech_tv_remote_hint),
                fontSize = 12.sp,
                fontWeight = FontWeight.Medium,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                modifier = Modifier.padding(horizontal = 4.dp)
            )
        }
    }
}

@Composable
private fun TvChartIconButton(
    icon: ImageVector,
    contentDescription: String,
    onClick: () -> Unit
) {
    val interactionSource = remember { MutableInteractionSource() }
    val isFocused by interactionSource.collectIsFocusedAsState()
    val scale by animateFloatAsState(if (isFocused) 1.15f else 1.0f, label = "tvBtnScale")
    val bgColor by animateColorAsState(
        if (isFocused) MaterialTheme.colorScheme.primaryContainer else Color.Transparent,
        label = "tvBtnBg"
    )
    val tintColor by animateColorAsState(
        if (isFocused) MaterialTheme.colorScheme.onPrimaryContainer else MaterialTheme.colorScheme.onSurfaceVariant,
        label = "tvBtnTint"
    )

    Surface(
        onClick = onClick,
        interactionSource = interactionSource,
        shape = RoundedCornerShape(12.dp),
        color = bgColor,
        border = if (isFocused) BorderStroke(2.dp, MaterialTheme.colorScheme.primary) else null,
        modifier = Modifier
            .size(36.dp)
            .scale(scale)
    ) {
        Box(contentAlignment = Alignment.Center) {
            Icon(
                imageVector = icon,
                contentDescription = contentDescription,
                tint = tintColor,
                modifier = Modifier.size(20.dp)
            )
        }
    }
}
