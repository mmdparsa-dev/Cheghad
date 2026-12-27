package com.mmdparsadev.cheghad.ui.technical

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.PaddingValues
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
import androidx.compose.material3.ButtonGroupDefaults
import androidx.compose.material3.Checkbox
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.ToggleButton
import androidx.compose.material3.ToggleButtonDefaults
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.scale
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.PathEffect
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.zIndex
import com.mmdparsadev.cheghad.R
import com.mmdparsadev.cheghad.data.models.ChartTimeframe
import com.mmdparsadev.cheghad.data.models.EmaPeriod
import com.mmdparsadev.cheghad.ui.ExpressiveConnectedButtonGroup
import com.mmdparsadev.cheghad.ui.rememberTvFocusState
import com.mmdparsadev.cheghad.ui.theme.getFontFamilyForText
import com.mmdparsadev.cheghad.utils.HapticType
import com.mmdparsadev.cheghad.utils.HapticUtils
import com.mmdparsadev.cheghad.utils.toLocalizedDigits

@Composable
internal fun MultiEmaTogglesBar(
    enabledEmas: Set<EmaPeriod>,
    isDarkTheme: Boolean,
    isTv: Boolean,
    onToggleEmaPeriod: (EmaPeriod) -> Unit,
    onApplyEmaPreset: (Set<EmaPeriod>) -> Unit
) {
    val context = LocalContext.current
    val buttonHeight = if (isTv) 38.dp else 32.dp
    val hPadding = if (isTv) 12.dp else 9.dp
    val periods = EmaPeriod.entries

    Row(
        modifier = Modifier
            .fillMaxWidth()
            .horizontalScroll(rememberScrollState())
            .padding(horizontal = 10.dp, vertical = if (isTv) 5.dp else 3.dp),
        horizontalArrangement = Arrangement.spacedBy(if (isTv) 10.dp else 8.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        // Multi-select connected ButtonGroup for individual EMA periods
        Row(
            horizontalArrangement = Arrangement.spacedBy(ButtonGroupDefaults.ConnectedSpaceBetween),
            verticalAlignment = Alignment.CenterVertically
        ) {
            periods.forEachIndexed { index, period ->
                val isActive = period in enabledEmas
                val style = emaVisualStyle(period, isDarkTheme)
                val isSubtleLine = period == EmaPeriod.EMA_50 || period == EmaPeriod.EMA_100
                val chipAccentText =
                    if (isSubtleLine) MaterialTheme.colorScheme.onSurface else style.color
                val shapes = when (index) {
                    0 -> ButtonGroupDefaults.connectedLeadingButtonShapes()
                    periods.lastIndex -> ButtonGroupDefaults.connectedTrailingButtonShapes()
                    else -> ButtonGroupDefaults.connectedMiddleButtonShapes()
                }
                (val interactionSource, val isFocused, val scale, val borderWidth, val borderColor) = rememberTvFocusState(
                    isTv = isTv,
                    focusedScale = 1.06f,
                    focusedBorderWidth = 2.dp,
                    unfocusedBorderWidth = 0.dp,
                    unfocusedBorderColor = Color.Transparent
                )

                ToggleButton(
                    checked = isActive,
                    onCheckedChange = {
                        HapticUtils.vibrate(
                            context,
                            if (isActive) HapticType.LIGHT else HapticType.MEDIUM
                        )
                        onToggleEmaPeriod(period)
                    },
                    shapes = shapes,
                    colors = ToggleButtonDefaults.colors(
                        containerColor = MaterialTheme.colorScheme.surfaceContainerLow,
                        contentColor = MaterialTheme.colorScheme.onSurfaceVariant,
                        checkedContainerColor = style.color.copy(alpha = if (isSubtleLine) 0.16f else 0.2f),
                        checkedContentColor = chipAccentText
                    ),
                    interactionSource = interactionSource,
                    border = if (isFocused) BorderStroke(borderWidth, borderColor) else null,
                    contentPadding = PaddingValues(horizontal = hPadding, vertical = 0.dp),
                    modifier = Modifier
                        .height(buttonHeight)
                        .zIndex(if (isFocused) 1f else 0f)
                        .graphicsLayer {
                            scaleX = scale
                            scaleY = scale
                        }
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(5.dp)
                    ) {
                        Canvas(
                            modifier = Modifier.size(
                                width = if (isTv) 16.dp else 13.dp,
                                height = 6.dp
                            )
                        ) {
                            drawLine(
                                color = if (isActive || isFocused) style.color else style.color.copy(
                                    alpha = 0.45f
                                ),
                                start = Offset(0f, size.height / 2f),
                                end = Offset(size.width, size.height / 2f),
                                strokeWidth = style.strokeWidthDp.dp.toPx(),
                                cap = StrokeCap.Round,
                                pathEffect = style.dashIntervals?.let {
                                    PathEffect.dashPathEffect(it, 0f)
                                }
                            )
                        }
                        Text(
                            text = period.label,
                            fontSize = if (isTv) 12.sp else 10.sp,
                            fontWeight = if (isActive || isFocused) FontWeight.Bold else FontWeight.Medium,
                            maxLines = 1
                        )
                    }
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
        // Connected ButtonGroup without nested horizontalScroll (outer Row already scrolls).
        val presetHorizontalPadding = if (isTv) 12.dp else 10.dp
        val selectedPresetIndex = presets.indexOfFirst { enabledEmas == it.second }
        Row(
            horizontalArrangement = Arrangement.spacedBy(ButtonGroupDefaults.ConnectedSpaceBetween),
            verticalAlignment = Alignment.CenterVertically
        ) {
            presets.forEachIndexed { index, [presetTitle, presetSet] ->
                val isSelected = index == selectedPresetIndex
                val shapes = when (index) {
                    0 -> ButtonGroupDefaults.connectedLeadingButtonShapes()
                    presets.lastIndex -> ButtonGroupDefaults.connectedTrailingButtonShapes()
                    else -> ButtonGroupDefaults.connectedMiddleButtonShapes()
                }
                (val interactionSource, val isFocused, val scale, val borderWidth, val borderColor) = rememberTvFocusState(
                    isTv = isTv,
                    focusedScale = 1.06f,
                    focusedBorderWidth = 2.dp,
                    unfocusedBorderWidth = 0.dp,
                    unfocusedBorderColor = Color.Transparent
                )

                ToggleButton(
                    checked = isSelected,
                    onCheckedChange = {
                        HapticUtils.vibrate(context, HapticType.MEDIUM)
                        onApplyEmaPreset(presetSet)
                    },
                    shapes = shapes,
                    colors = ToggleButtonDefaults.colors(
                        containerColor = MaterialTheme.colorScheme.surfaceContainerLow,
                        contentColor = MaterialTheme.colorScheme.onSurfaceVariant,
                        checkedContainerColor = MaterialTheme.colorScheme.secondaryContainer,
                        checkedContentColor = MaterialTheme.colorScheme.onSecondaryContainer
                    ),
                    interactionSource = interactionSource,
                    border = if (isFocused) BorderStroke(borderWidth, borderColor) else null,
                    contentPadding = PaddingValues(
                        horizontal = presetHorizontalPadding,
                        vertical = 0.dp
                    ),
                    modifier = Modifier
                        .height(buttonHeight)
                        .zIndex(if (isFocused) 1f else 0f)
                        .graphicsLayer {
                            scaleX = scale
                            scaleY = scale
                        }
                ) {
                    Text(
                        text = presetTitle,
                        fontSize = if (isTv) 12.sp else 10.sp,
                        fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Medium,
                        fontFamily = getFontFamilyForText(),
                        maxLines = 1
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
    val context = LocalContext.current
    val timeframes = ChartTimeframe.entries
    val selectedIndex = selectedTimeframe?.let { timeframes.indexOf(it) } ?: -1

    ExpressiveConnectedButtonGroup(
        modifier = modifier.padding(
            horizontal = if (compact) 4.dp else 10.dp,
            vertical = if (isTv) 5.dp else if (compact) 2.dp else 3.dp
        ),
        itemsCount = timeframes.size,
        selectedIndex = selectedIndex,
        height = if (isTv) 38.dp else if (compact) 30.dp else 34.dp,
        scrollable = true,
        horizontalContentPadding = if (isTv) 14.dp else if (compact) 9.dp else 12.dp,
        colors = ToggleButtonDefaults.colors(
            containerColor = MaterialTheme.colorScheme.surfaceContainerLow,
            contentColor = MaterialTheme.colorScheme.onSurface,
            checkedContainerColor = MaterialTheme.colorScheme.primaryContainer,
            checkedContentColor = MaterialTheme.colorScheme.onPrimaryContainer
        ),
        onSelect = { index ->
            HapticUtils.vibrate(context, HapticType.LIGHT)
            onSelectTimeframe(timeframes[index])
        }
    ) { index, isSelected ->
        Text(
            text = timeframes[index].localizedTitle(isEnglish),
            fontSize = if (isTv) 13.sp else if (compact) 10.sp else 11.sp,
            fontWeight = if (isSelected) FontWeight.ExtraBold else FontWeight.Medium,
            fontFamily = getFontFamilyForText(),
            maxLines = 1
        )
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
    (val interactionSource, val scale, val borderWidth, val borderColor) = rememberTvFocusState(
        isTv = isTv,
        focusedScale = 1.08f,
        unfocusedBorderColor = animatedEmaBorder
    )
    Box {
        Surface(
            onClick = { if (openMenuFromEma) onShowEmaMenu(true) else onToggleHeaderEma() },
            interactionSource = interactionSource,
            shape = RoundedCornerShape(if (compact) 8.dp else 12.dp),
            color = animatedEmaBg,
            border = BorderStroke(borderWidth, borderColor),
            modifier = Modifier
                .padding(end = 2.dp)
                .scale(scale)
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

    (val interactionSource1 = interactionSource, val scale1 = scale, val borderWidth1 = borderWidth, val borderColor1 = borderColor) = rememberTvFocusState(
        isTv = isTv,
        focusedScale = 1.08f,
        unfocusedBorderColor = animatedRsiBorder
    )
    Surface(
        onClick = onToggleRsi,
        interactionSource = interactionSource1,
        shape = RoundedCornerShape(if (compact) 8.dp else 12.dp),
        color = animatedRsiBg,
        border = BorderStroke(borderWidth1, borderColor1),
        modifier = Modifier
            .padding(end = 2.dp)
            .scale(scale1)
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
