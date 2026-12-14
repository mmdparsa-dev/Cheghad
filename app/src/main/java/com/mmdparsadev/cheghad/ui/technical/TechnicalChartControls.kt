package com.mmdparsadev.cheghad.ui.technical

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Checkbox
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.scale
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.PathEffect
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.zIndex
import com.mmdparsadev.cheghad.R
import com.mmdparsadev.cheghad.data.models.ChartTimeframe
import com.mmdparsadev.cheghad.data.models.EmaPeriod
import com.mmdparsadev.cheghad.ui.rememberTvFocusState
import com.mmdparsadev.cheghad.ui.theme.getFontFamilyForText
import com.mmdparsadev.cheghad.utils.toLocalizedDigits

@Composable
internal fun MultiEmaTogglesBar(
    enabledEmas: Set<EmaPeriod>,
    isDarkTheme: Boolean,
    isTv: Boolean,
    onToggleEmaPeriod: (EmaPeriod) -> Unit,
    onApplyEmaPreset: (Set<EmaPeriod>) -> Unit
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .horizontalScroll(rememberScrollState())
            .padding(horizontal = 10.dp, vertical = if (isTv) 5.dp else 2.dp),
        horizontalArrangement = Arrangement.spacedBy(if (isTv) 8.dp else 6.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        for (period in EmaPeriod.entries) {
            val isActive = period in enabledEmas
            val style = emaVisualStyle(period, isDarkTheme)
            val isSubtleLine = period == EmaPeriod.EMA_50 || period == EmaPeriod.EMA_100
            val chipAccentText =
                if (isSubtleLine) MaterialTheme.colorScheme.onSurface else style.color
            val unfocusedBorder = if (isActive) {
                if (isSubtleLine) MaterialTheme.colorScheme.onSurface.copy(alpha = 0.45f) else style.color
            } else {
                MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.35f)
            }
            val emaFocus = rememberTvFocusState(
                isTv = isTv,
                focusedScale = 1.08f,
                focusedBorderWidth = 2.5.dp,
                unfocusedBorderWidth = if (isActive) 1.3.dp else 1.dp,
                unfocusedBorderColor = unfocusedBorder
            )

            Surface(
                onClick = { onToggleEmaPeriod(period) },
                interactionSource = emaFocus.interactionSource,
                shape = RoundedCornerShape(12.dp),
                color = when {
                    emaFocus.isFocused -> MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.7f)
                    isActive -> style.color.copy(alpha = if (isSubtleLine) 0.12f else 0.16f)
                    else -> MaterialTheme.colorScheme.surfaceContainerLow
                },
                border = BorderStroke(emaFocus.borderWidth, emaFocus.borderColor),
                modifier = Modifier
                    .height(if (isTv) 34.dp else 26.dp)
                    .zIndex(if (emaFocus.isFocused) 1f else 0f)
                    .scale(emaFocus.scale)
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(5.dp),
                    modifier = Modifier.padding(horizontal = if (isTv) 10.dp else 8.dp)
                ) {
                    Canvas(
                        modifier = Modifier.size(
                            width = if (isTv) 16.dp else 14.dp,
                            height = 6.dp
                        )
                    ) {
                        drawLine(
                            color = if (isActive || emaFocus.isFocused) style.color else style.color.copy(
                                alpha = 0.4f
                            ),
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
                        text = period.label,
                        fontSize = if (isTv) 12.sp else 10.sp,
                        fontWeight = if (isActive || emaFocus.isFocused) FontWeight.Bold else FontWeight.Medium,
                        color = if (isActive || emaFocus.isFocused) chipAccentText else MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }
        }

        val allEmaSet = EmaPeriod.entries.toSet()
        val duoPreset = setOf(EmaPeriod.EMA_25, EmaPeriod.EMA_200)
        val presets = listOf(
            stringResource(R.string.tech_ema_preset_25_200) to duoPreset,
            stringResource(R.string.tech_ema_chip_all) to allEmaSet,
            stringResource(R.string.tech_ema_chip_off) to emptySet()
        )
        for ((presetTitle, presetSet) in presets) {
            val matchesPreset = enabledEmas == presetSet
            val presetFocus = rememberTvFocusState(
                isTv = isTv,
                focusedScale = 1.08f,
                unfocusedBorderColor = if (matchesPreset) MaterialTheme.colorScheme.secondary else MaterialTheme.colorScheme.outlineVariant.copy(
                    alpha = 0.3f
                )
            )
            Surface(
                onClick = { onApplyEmaPreset(presetSet) },
                interactionSource = presetFocus.interactionSource,
                shape = RoundedCornerShape(12.dp),
                color = when {
                    presetFocus.isFocused -> MaterialTheme.colorScheme.primaryContainer
                    matchesPreset -> MaterialTheme.colorScheme.secondaryContainer
                    else -> MaterialTheme.colorScheme.surfaceContainerLow
                },
                border = BorderStroke(presetFocus.borderWidth, presetFocus.borderColor),
                modifier = Modifier
                    .height(if (isTv) 34.dp else 26.dp)
                    .zIndex(if (presetFocus.isFocused) 1f else 0f)
                    .scale(presetFocus.scale)
            ) {
                Box(
                    contentAlignment = Alignment.Center,
                    modifier = Modifier.padding(horizontal = if (isTv) 12.dp else 8.dp)
                ) {
                    Text(
                        text = presetTitle,
                        fontSize = if (isTv) 12.sp else 9.5.sp,
                        fontWeight = if (matchesPreset || presetFocus.isFocused) FontWeight.Bold else FontWeight.Medium,
                        color = if (matchesPreset || presetFocus.isFocused) MaterialTheme.colorScheme.onSecondaryContainer else MaterialTheme.colorScheme.onSurfaceVariant,
                        fontFamily = getFontFamilyForText(presetTitle)
                    )
                }
            }
        }
    }
}

@Composable
internal fun TechnicalTimeframeChipsRow(
    compact: Boolean,
    selectedTimeframe: ChartTimeframe?,
    isTv: Boolean,
    isEnglish: Boolean,
    onSelectTimeframe: (ChartTimeframe) -> Unit,
    modifier: Modifier = Modifier
) {
    Row(
        modifier = modifier
            .horizontalScroll(rememberScrollState())
            .padding(
                horizontal = if (compact) 4.dp else 10.dp,
                vertical = if (isTv) 5.dp else if (compact) 2.dp else 3.dp
            ),
        horizontalArrangement = Arrangement.spacedBy(if (isTv) 8.dp else if (compact) 4.dp else 6.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        ChartTimeframe.entries.forEach { tf ->
            val isSelected = selectedTimeframe == tf
            val tfFocus = rememberTvFocusState(
                isTv = isTv,
                focusedScale = 1.08f,
                focusedBorderWidth = 2.5.dp,
                unfocusedBorderWidth = 1.dp,
                unfocusedBorderColor = if (isSelected) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.outlineVariant.copy(
                    alpha = 0.4f
                )
            )

            Surface(
                onClick = { onSelectTimeframe(tf) },
                interactionSource = tfFocus.interactionSource,
                shape = RoundedCornerShape(if (compact) 10.dp else 14.dp),
                color = if (tfFocus.isFocused || isSelected) MaterialTheme.colorScheme.primaryContainer else MaterialTheme.colorScheme.surfaceContainerLow,
                border = BorderStroke(tfFocus.borderWidth, tfFocus.borderColor),
                modifier = Modifier
                    .height(if (isTv) 36.dp else if (compact) 26.dp else 28.dp)
                    .zIndex(if (tfFocus.isFocused) 1f else 0f)
                    .scale(tfFocus.scale)
            ) {
                Box(
                    modifier = Modifier.padding(horizontal = if (isTv) 14.dp else if (compact) 8.dp else 10.dp),
                    contentAlignment = Alignment.Center
                ) {
                    val tfTitle = tf.localizedTitle(isEnglish)
                    Text(
                        text = tfTitle,
                        fontSize = if (isTv) 13.sp else if (compact) 10.sp else 11.sp,
                        fontWeight = if (isSelected || tfFocus.isFocused) FontWeight.ExtraBold else FontWeight.Medium,
                        color = if (isSelected || tfFocus.isFocused) MaterialTheme.colorScheme.onPrimaryContainer else MaterialTheme.colorScheme.onSurface,
                        fontFamily = getFontFamilyForText(tfTitle)
                    )
                }
            }
        }
    }
}

@Composable
internal fun TechnicalHeaderEmaAndRsiControls(
    compact: Boolean,
    openMenuFromEma: Boolean,
    enabledEmas: Set<EmaPeriod>,
    showEmaMenu: Boolean,
    showRsi: Boolean,
    hasAnyEma: Boolean,
    emaHeaderColor: Color,
    rsiColor: Color,
    animatedEmaBg: Color,
    animatedEmaBorder: Color,
    animatedRsiBg: Color,
    animatedRsiBorder: Color,
    isDarkTheme: Boolean,
    isTv: Boolean,
    digitType: String,
    onToggleEmaPeriod: (EmaPeriod) -> Unit,
    onApplyPreset: (Set<EmaPeriod>) -> Unit,
    onToggleHeaderEma: () -> Unit,
    onShowEmaMenu: (Boolean) -> Unit,
    onToggleRsi: () -> Unit
) {
    val emaFocus = rememberTvFocusState(
        isTv = isTv,
        focusedScale = 1.08f,
        unfocusedBorderColor = animatedEmaBorder
    )
    Box {
        Surface(
            onClick = { if (openMenuFromEma) onShowEmaMenu(true) else onToggleHeaderEma() },
            interactionSource = emaFocus.interactionSource,
            shape = RoundedCornerShape(if (compact) 8.dp else 12.dp),
            color = animatedEmaBg,
            border = BorderStroke(emaFocus.borderWidth, emaFocus.borderColor),
            modifier = Modifier
                .padding(end = 2.dp)
                .scale(emaFocus.scale)
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                modifier = Modifier.padding(
                    horizontal = if (isTv) 10.dp else if (compact) 6.dp else 7.dp,
                    vertical = if (isTv) 5.dp else if (compact) 4.dp else 5.dp
                )
            ) {
                if (!compact) {
                    Box(
                        modifier = Modifier
                            .size(if (isTv) 8.dp else 7.dp)
                            .clip(CircleShape)
                            .background(if (hasAnyEma) emaHeaderColor else MaterialTheme.colorScheme.outline)
                    )
                    Spacer(modifier = Modifier.width(4.dp))
                }
                val emaBadge = when {
                    compact && enabledEmas.isNotEmpty() -> "EMA (${enabledEmas.size})".toLocalizedDigits(
                        digitType
                    )

                    !compact && enabledEmas.size > 1 -> "EMA ${enabledEmas.size}".toLocalizedDigits(
                        digitType
                    )

                    else -> "EMA"
                }
                Text(
                    text = emaBadge,
                    fontSize = if (isTv) 12.sp else if (compact) 10.sp else 11.sp,
                    fontWeight = FontWeight.Bold,
                    color = if (hasAnyEma) emaHeaderColor else MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
        }
        if (openMenuFromEma) {
            DropdownMenu(
                expanded = showEmaMenu,
                onDismissRequest = { onShowEmaMenu(false) }
            ) {
                for (period in EmaPeriod.entries) {
                    val style = emaVisualStyle(period, isDarkTheme)
                    val checked = period in enabledEmas
                    DropdownMenuItem(
                        text = {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                Canvas(modifier = Modifier.size(width = 16.dp, height = 8.dp)) {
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
                                    text = period.label,
                                    fontWeight = if (checked) FontWeight.Bold else FontWeight.Medium
                                )
                            }
                        },
                        trailingIcon = {
                            Checkbox(checked = checked, onCheckedChange = null)
                        },
                        onClick = { onToggleEmaPeriod(period) }
                    )
                }
                HorizontalDivider()
                DropdownMenuItem(
                    text = { Text(stringResource(R.string.tech_ema_preset_25_200)) },
                    onClick = { onApplyPreset(setOf(EmaPeriod.EMA_25, EmaPeriod.EMA_200)) }
                )
                DropdownMenuItem(
                    text = { Text(stringResource(R.string.tech_ema_enable_all)) },
                    onClick = { onApplyPreset(EmaPeriod.entries.toSet()) }
                )
                DropdownMenuItem(
                    text = { Text(stringResource(R.string.tech_ema_disable_all)) },
                    onClick = { onApplyPreset(emptySet()) }
                )
            }
        }
    }

    val rsiFocus = rememberTvFocusState(
        isTv = isTv,
        focusedScale = 1.08f,
        unfocusedBorderColor = animatedRsiBorder
    )
    Surface(
        onClick = onToggleRsi,
        interactionSource = rsiFocus.interactionSource,
        shape = RoundedCornerShape(if (compact) 8.dp else 12.dp),
        color = animatedRsiBg,
        border = BorderStroke(rsiFocus.borderWidth, rsiFocus.borderColor),
        modifier = Modifier
            .padding(end = 2.dp)
            .scale(rsiFocus.scale)
    ) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            modifier = Modifier.padding(
                horizontal = if (isTv) 10.dp else if (compact) 6.dp else 7.dp,
                vertical = if (isTv) 5.dp else if (compact) 4.dp else 5.dp
            )
        ) {
            if (!compact) {
                Box(
                    modifier = Modifier
                        .size(if (isTv) 8.dp else 7.dp)
                        .clip(CircleShape)
                        .background(if (showRsi) rsiColor else MaterialTheme.colorScheme.outline)
                )
                Spacer(modifier = Modifier.width(4.dp))
            }
            Text(
                text = "RSI",
                fontSize = if (isTv) 12.sp else if (compact) 10.sp else 11.sp,
                fontWeight = FontWeight.Bold,
                color = if (showRsi) rsiColor else MaterialTheme.colorScheme.onSurfaceVariant
            )
        }
    }
}
