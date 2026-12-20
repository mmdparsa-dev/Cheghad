package com.mmdparsadev.cheghad.ui.alarms

import android.widget.Toast
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.text.input.TextFieldLineLimits
import androidx.compose.foundation.text.input.TextFieldState
import androidx.compose.foundation.text.input.setTextAndPlaceCursorAtEnd
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.TrendingDown
import androidx.compose.material.icons.automirrored.filled.TrendingUp
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material.icons.filled.NotificationsActive
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.ListItemDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.SegmentedListItem
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.runtime.snapshotFlow
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.scale
import androidx.compose.ui.focus.FocusRequester
import androidx.compose.ui.focus.focusRequester
import androidx.compose.ui.focus.onFocusChanged
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalResources
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.TextRange
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.input.TextFieldValue
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.zIndex
import com.mmdparsadev.cheghad.R
import com.mmdparsadev.cheghad.data.models.AlarmEntity
import com.mmdparsadev.cheghad.ui.ExpressiveConnectedButtonGroup
import com.mmdparsadev.cheghad.ui.TvFocusableIconButton
import com.mmdparsadev.cheghad.ui.components.isTvDevice
import com.mmdparsadev.cheghad.ui.rememberTvFocusState
import com.mmdparsadev.cheghad.ui.theme.getFontFamilyForText
import com.mmdparsadev.cheghad.utils.HapticType
import com.mmdparsadev.cheghad.utils.HapticUtils
import com.mmdparsadev.cheghad.utils.formatPrice
import com.mmdparsadev.cheghad.utils.formatPriceInput
import com.mmdparsadev.cheghad.utils.formatPriceTextFieldValue
import com.mmdparsadev.cheghad.utils.formatTargetPrice
import com.mmdparsadev.cheghad.utils.getAssetUnitLabel
import com.mmdparsadev.cheghad.utils.getLocalizedTitle
import com.mmdparsadev.cheghad.utils.parseTargetPrice

@Composable
fun AlarmPriceSegmentedInput(
    state: TextFieldState,
    digitType: String,
    label: String,
    modifier: Modifier = Modifier,
    unitLabel: String? = null,
    index: Int = 0,
    count: Int = 1
) {
    val isTv = isTvDevice()
    val fontFamily = getFontFamilyForText()
    val focusRequester = remember { FocusRequester() }
    val itemShapes = ListItemDefaults.segmentedShapes(index = index, count = count)
    (val interactionSource, val isFocused, val scale, val borderWidth, val borderColor) = rememberTvFocusState(
        isTv = isTv,
        focusedScale = 1.02f,
        focusedBorderWidth = 2.5.dp,
        unfocusedBorderWidth = 0.dp,
        unfocusedBorderColor = Color.Transparent
    )
    var isInputFocused by remember { mutableStateOf(false) }

    LaunchedEffect(state, digitType) {
        var lastValue = TextFieldValue(state.text.toString(), state.selection)
        val initialFormatted = formatPriceInput(lastValue.text, digitType)
        if (initialFormatted != lastValue.text) {
            state.setTextAndPlaceCursorAtEnd(initialFormatted)
            lastValue = TextFieldValue(initialFormatted, TextRange(initialFormatted.length))
        }
        snapshotFlow { state.text.toString() to state.selection }.collect { [rawText, sel] ->
            val current = TextFieldValue(rawText, sel)
            if (current == lastValue) return@collect
            val formatted = formatPriceTextFieldValue(lastValue, current, digitType)
            lastValue = formatted
            if (formatted.text != rawText || formatted.selection != sel) {
                state.edit {
                    if (formatted.text != originalText.toString()) {
                        replace(0, length, formatted.text)
                    }
                    selection = TextRange(
                        formatted.selection.start.coerceIn(0, length),
                        formatted.selection.end.coerceIn(0, length)
                    )
                }
            }
        }
    }

    SegmentedListItem(
        onClick = { focusRequester.requestFocus() },
        shapes = itemShapes,
        colors = ListItemDefaults.segmentedColors(
            containerColor = if (isFocused || isInputFocused) {
                MaterialTheme.colorScheme.secondaryContainer.copy(alpha = 0.65f)
            } else {
                MaterialTheme.colorScheme.surfaceContainerLow
            },
            contentColor = MaterialTheme.colorScheme.onSurface,
            supportingContentColor = MaterialTheme.colorScheme.onSurfaceVariant,
            overlineContentColor = if (isInputFocused) {
                MaterialTheme.colorScheme.primary
            } else {
                MaterialTheme.colorScheme.onSurfaceVariant
            }
        ),
        interactionSource = if (isTv) interactionSource else null,
        modifier = modifier
            .fillMaxWidth()
            .then(
                if (isTv) {
                    Modifier
                        .zIndex(if (isFocused) 2f else 0f)
                        .graphicsLayer {
                            scaleX = scale
                            scaleY = scale
                        }
                        .then(
                            if (isFocused) {
                                Modifier.border(
                                    width = borderWidth,
                                    color = borderColor,
                                    shape = itemShapes.focusedShape
                                )
                            } else {
                                Modifier
                            }
                        )
                } else {
                    Modifier
                }
            ),
        leadingContent = {
            Box(
                modifier = Modifier
                    .size(38.dp)
                    .clip(CircleShape)
                    .background(
                        if (isInputFocused) MaterialTheme.colorScheme.primaryContainer
                        else MaterialTheme.colorScheme.secondaryContainer
                    ),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = Icons.Default.Edit,
                    contentDescription = null,
                    tint = if (isInputFocused) MaterialTheme.colorScheme.primary
                    else MaterialTheme.colorScheme.onSecondaryContainer,
                    modifier = Modifier.size(18.dp)
                )
            }
        },
        overlineContent = {
            Text(
                text = label,
                fontSize = 11.sp,
                fontWeight = FontWeight.SemiBold,
                fontFamily = fontFamily
            )
        },
        trailingContent = if (!unitLabel.isNullOrBlank()) {
            {
                Text(
                    text = unitLabel,
                    fontSize = 12.sp,
                    fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    fontFamily = fontFamily
                )
            }
        } else {
            null
        },
        content = {
            BasicTextField(
                state = state,
                lineLimits = TextFieldLineLimits.SingleLine,
                keyboardOptions = KeyboardOptions(
                    keyboardType = KeyboardType.Number,
                    imeAction = ImeAction.Done
                ),
                textStyle = TextStyle(
                    color = MaterialTheme.colorScheme.onSurface,
                    fontFamily = fontFamily,
                    fontWeight = FontWeight.Bold,
                    fontSize = 18.sp
                ),
                cursorBrush = SolidColor(MaterialTheme.colorScheme.primary),
                modifier = Modifier
                    .fillMaxWidth()
                    .focusRequester(focusRequester)
                    .onFocusChanged { isInputFocused = it.isFocused },
                decorator = { innerTextField ->
                    if (state.text.isEmpty()) {
                        Text(
                            text = "0",
                            fontSize = 18.sp,
                            fontWeight = FontWeight.Bold,
                            color = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.45f),
                            fontFamily = fontFamily
                        )
                    }
                    innerTextField()
                }
            )
        }
    )
}

@Composable
fun AlarmConditionSelector(
    isAbove: Boolean,
    onConditionChanged: (Boolean) -> Unit,
    height: Dp = 46.dp,
    iconSize: Dp = 16.dp,
    fontSize: androidx.compose.ui.unit.TextUnit = 11.sp
) {
    val context = LocalContext.current
    val conditionLabels = listOf(R.string.alarm_condition_above, R.string.alarm_condition_below)
    val conditionIcons =
        listOf(Icons.AutoMirrored.Filled.TrendingUp, Icons.AutoMirrored.Filled.TrendingDown)

    ExpressiveConnectedButtonGroup(
        itemsCount = 2,
        selectedIndex = if (isAbove) 0 else 1,
        onSelect = { index ->
            HapticUtils.vibrate(context, HapticType.LIGHT)
            onConditionChanged(index == 0)
        },
        height = height
    ) { index, isSelected ->
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.Center
        ) {
            Icon(
                imageVector = conditionIcons[index],
                contentDescription = null,
                tint = when {
                    isSelected -> MaterialTheme.colorScheme.onPrimary
                    index == 0 -> Color(0xFF4CAF50)
                    else -> MaterialTheme.colorScheme.error
                },
                modifier = Modifier.size(iconSize)
            )
            Spacer(modifier = Modifier.width(6.dp))
            Text(
                text = stringResource(conditionLabels[index]),
                fontSize = fontSize,
                fontWeight = if (isSelected) FontWeight.ExtraBold else FontWeight.Medium
            )
        }
    }
}

@Composable
fun EditAlarmDialog(
    alarm: AlarmEntity,
    digitType: String = "fa",
    onDismiss: () -> Unit,
    onSaveAlarm: (updatedAlarm: AlarmEntity) -> Unit
) {
    val context = LocalContext.current
    val resources = LocalResources.current
    val isTv = isTvDevice()
    val targetPriceState = remember(alarm.id) {
        val initialText = formatTargetPrice(alarm.targetPrice, digitType)
        TextFieldState(initialText, TextRange(initialText.length))
    }
    var isAbove by remember { mutableStateOf(alarm.isAbove) }

    Dialog(onDismissRequest = onDismiss) {
        Card(
            modifier = Modifier
                .fillMaxWidth()
                .then(if (isTv) Modifier.widthIn(max = 520.dp) else Modifier)
                .padding(16.dp),
            shape = RoundedCornerShape(24.dp),
            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(24.dp)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = stringResource(
                            R.string.edit_alarm_title,
                            getLocalizedTitle(alarm.symbol, alarm.title)
                        ),
                        fontSize = 16.sp,
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.onBackground
                    )
                    TvFocusableIconButton(
                        onClick = {
                            HapticUtils.vibrate(context, HapticType.LIGHT)
                            onDismiss()
                        },
                        isTv = isTv
                    ) {
                        Icon(Icons.Default.Close, contentDescription = "Close")
                    }
                }

                Spacer(modifier = Modifier.height(16.dp))

                AlarmPriceSegmentedInput(
                    state = targetPriceState,
                    digitType = digitType,
                    label = stringResource(R.string.alarm_target_price),
                    unitLabel = getAssetUnitLabel(context, alarm.symbol)
                )

                Spacer(modifier = Modifier.height(12.dp))

                AlarmConditionSelector(
                    isAbove = isAbove,
                    onConditionChanged = { isAbove = it },
                    height = 46.dp,
                    iconSize = 16.dp,
                    fontSize = 11.sp
                )

                Spacer(modifier = Modifier.height(16.dp))

                (val interactionSource, val isFocused, val scale, val borderWidth, val borderColor) = rememberTvFocusState(
                    isTv = isTv,
                    focusedScale = 1.03f,
                    focusedBorderWidth = 2.5.dp,
                    unfocusedBorderWidth = 0.dp,
                    focusedBorderColor = MaterialTheme.colorScheme.inversePrimary,
                    unfocusedBorderColor = Color.Transparent
                )
                Button(
                    onClick = {
                        val price = parseTargetPrice(targetPriceState.text.toString())
                        if (price == null || price <= 0.0) {
                            HapticUtils.vibrate(context, HapticType.ERROR)
                            Toast.makeText(
                                context,
                                resources.getString(R.string.alarm_invalid_price),
                                Toast.LENGTH_SHORT
                            ).show()
                        } else {
                            HapticUtils.vibrate(context, HapticType.SUCCESS)
                            onSaveAlarm(
                                alarm.copy(
                                    targetPrice = price,
                                    isAbove = isAbove,
                                    isActive = true
                                )
                            )
                        }
                    },
                    interactionSource = interactionSource,
                    border = if (isFocused) BorderStroke(
                        borderWidth,
                        borderColor
                    ) else null,
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(56.dp)
                        .scale(scale),
                    shape = RoundedCornerShape(20.dp)
                ) {
                    Text(stringResource(R.string.save_changes))
                }
            }
        }
    }
}

@Composable
fun AlarmsScreen(
    alarms: List<AlarmEntity>,
    innerPadding: PaddingValues,
    digitType: String = "fa",
    onDeleteAlarm: (AlarmEntity) -> Unit,
    onEditAlarm: (AlarmEntity) -> Unit
) {
    val isTv = isTvDevice()
    Box(
        modifier = Modifier
            .fillMaxSize()
            .padding(innerPadding),
        contentAlignment = Alignment.TopCenter
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .then(
                    if (isTv) Modifier
                        .widthIn(max = 1040.dp)
                        .padding(horizontal = 32.dp)
                    else Modifier.padding(horizontal = 16.dp)
                )
        ) {
            Spacer(modifier = Modifier.height(16.dp))
            Text(
                text = stringResource(R.string.nav_portfolio),
                fontSize = 24.sp,
                fontWeight = FontWeight.Bold,
                color = MaterialTheme.colorScheme.onBackground,
                fontFamily = getFontFamilyForText()
            )
            Text(
                text = stringResource(R.string.alerts_subtitle),
                fontSize = 12.sp,
                color = MaterialTheme.colorScheme.onBackground.copy(alpha = 0.6f),
                fontFamily = getFontFamilyForText()
            )
            Spacer(modifier = Modifier.height(16.dp))

            if (alarms.isEmpty()) {
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .weight(1f),
                    contentAlignment = Alignment.Center
                ) {
                    Column(
                        horizontalAlignment = Alignment.CenterHorizontally,
                        modifier = Modifier.padding(24.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Default.NotificationsActive,
                            contentDescription = null,
                            tint = MaterialTheme.colorScheme.primary.copy(alpha = 0.4f),
                            modifier = Modifier.size(72.dp)
                        )
                        Spacer(modifier = Modifier.height(16.dp))
                        Text(
                            text = stringResource(R.string.alarms_empty_title),
                            fontSize = 16.sp,
                            fontWeight = FontWeight.Bold,
                            color = MaterialTheme.colorScheme.onBackground
                        )
                        Spacer(modifier = Modifier.height(8.dp))
                        Text(
                            text = stringResource(R.string.alarms_empty_desc),
                            fontSize = 12.sp,
                            color = MaterialTheme.colorScheme.onBackground.copy(alpha = 0.6f),
                            textAlign = TextAlign.Center
                        )
                    }
                }
            } else {
                BoxWithConstraints(
                    modifier = Modifier
                        .fillMaxSize()
                        .weight(1f)
                ) {
                    val useTwoColumns = isTv && maxWidth >= 680.dp
                    LazyColumn(
                        modifier = Modifier.fillMaxSize(),
                        verticalArrangement = Arrangement.spacedBy(
                            if (useTwoColumns) 12.dp else ListItemDefaults.SegmentedGap
                        )
                    ) {
                        if (useTwoColumns) {
                            val tvRows = alarms.chunked(2)
                            items(
                                count = tvRows.size,
                                key = { idx -> tvRows[idx].joinToString("_") { it.id.toString() } }
                            ) { rowIdx ->
                                val pair = tvRows[rowIdx]
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                                ) {
                                    pair.forEach { alarm ->
                                        Box(modifier = Modifier.weight(1f)) {
                                            AlarmItemCard(
                                                alarm = alarm,
                                                digitType = digitType,
                                                index = 0,
                                                count = 1,
                                                onDelete = { onDeleteAlarm(alarm) },
                                                onEdit = { onEditAlarm(alarm) }
                                            )
                                        }
                                    }
                                    if (pair.size == 1) {
                                        Spacer(modifier = Modifier.weight(1f))
                                    }
                                }
                            }
                        } else {
                            items(
                                count = alarms.size,
                                key = { index -> alarms[index].id }
                            ) { index ->
                                val alarm = alarms[index]
                                AlarmItemCard(
                                    modifier = Modifier.animateItem(),
                                    alarm = alarm,
                                    digitType = digitType,
                                    index = index,
                                    count = alarms.size,
                                    onDelete = { onDeleteAlarm(alarm) },
                                    onEdit = { onEditAlarm(alarm) }
                                )
                            }
                        }
                        item { Spacer(modifier = Modifier.height(16.dp)) }
                    }
                }
            }
        }
    }
}

@Composable
fun AlarmItemCard(
    modifier: Modifier = Modifier,
    alarm: AlarmEntity,
    digitType: String = "fa",
    index: Int = 0,
    count: Int = 1,
    onDelete: () -> Unit,
    onEdit: () -> Unit
) {
    val context = LocalContext.current
    val isTv = isTvDevice()
    val fontFamily = getFontFamilyForText()
    val formattedPrice = formatPrice(alarm.targetPrice, digitType, alarm.symbol)
    val itemShapes = ListItemDefaults.segmentedShapes(index = index, count = count)
    (val interactionSource, val isFocused, val scale, val borderWidth, val borderColor) = rememberTvFocusState(
        isTv = isTv,
        focusedScale = 1.02f,
        focusedBorderWidth = 2.5.dp,
        unfocusedBorderWidth = 0.dp,
        unfocusedBorderColor = Color.Transparent
    )

    val statusText =
        stringResource(if (alarm.isActive) R.string.alarm_active else R.string.alarm_inactive)
    val statusColor = if (alarm.isActive) Color(0xFF4CAF50) else Color.Gray
    val conditionText = stringResource(
        if (alarm.isAbove) R.string.alarm_condition_above else R.string.alarm_condition_below
    )
    val tomanUnit = stringResource(R.string.currency_toman)

    SegmentedListItem(
        onClick = {
            HapticUtils.vibrate(context, HapticType.LIGHT)
            onEdit()
        },
        shapes = itemShapes,
        colors = ListItemDefaults.segmentedColors(
            containerColor = if (isFocused) {
                MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.55f)
            } else {
                MaterialTheme.colorScheme.surfaceContainerLow
            },
            contentColor = MaterialTheme.colorScheme.onSurface,
            supportingContentColor = MaterialTheme.colorScheme.onSurfaceVariant
        ),
        interactionSource = if (isTv) interactionSource else null,
        modifier = modifier
            .fillMaxWidth()
            .then(
                if (isTv) {
                    Modifier
                        .zIndex(if (isFocused) 2f else 0f)
                        .graphicsLayer {
                            scaleX = scale
                            scaleY = scale
                        }
                        .then(
                            if (isFocused) {
                                Modifier.border(
                                    width = borderWidth,
                                    color = borderColor,
                                    shape = itemShapes.focusedShape
                                )
                            } else {
                                Modifier
                            }
                        )
                } else {
                    Modifier
                }
            ),
        leadingContent = {
            Box(
                modifier = Modifier
                    .size(38.dp)
                    .clip(CircleShape)
                    .background(MaterialTheme.colorScheme.secondaryContainer),
                contentAlignment = Alignment.Center
            ) {
                Text(
                    text = alarm.symbol.take(3),
                    fontSize = 10.sp,
                    fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.onSecondaryContainer,
                    fontFamily = fontFamily
                )
            }
        },
        supportingContent = {
            Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(
                        imageVector = if (alarm.isAbove) Icons.AutoMirrored.Filled.TrendingUp else Icons.AutoMirrored.Filled.TrendingDown,
                        contentDescription = null,
                        tint = if (alarm.isAbove) Color(0xFF4CAF50) else MaterialTheme.colorScheme.error,
                        modifier = Modifier.size(16.dp)
                    )
                    Spacer(modifier = Modifier.width(4.dp))
                    Text(
                        text = "$conditionText: $formattedPrice $tomanUnit",
                        fontSize = 12.sp,
                        fontWeight = FontWeight.Medium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        fontFamily = fontFamily
                    )
                }
                Surface(
                    color = statusColor.copy(alpha = 0.14f),
                    shape = CircleShape,
                    border = BorderStroke(1.dp, statusColor.copy(alpha = 0.38f))
                ) {
                    Text(
                        text = statusText,
                        fontSize = 10.sp,
                        fontWeight = FontWeight.Bold,
                        color = statusColor,
                        fontFamily = fontFamily,
                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 2.dp)
                    )
                }
            }
        },
        trailingContent = {
            Row(verticalAlignment = Alignment.CenterVertically) {
                TvFocusableIconButton(
                    onClick = {
                        HapticUtils.vibrate(context, HapticType.MEDIUM)
                        onEdit()
                    },
                    modifier = Modifier.size(36.dp)
                ) {
                    Icon(
                        imageVector = Icons.Default.Edit,
                        contentDescription = "Edit Alarm",
                        tint = MaterialTheme.colorScheme.primary,
                        modifier = Modifier.size(20.dp)
                    )
                }

                TvFocusableIconButton(
                    onClick = {
                        HapticUtils.vibrate(context, HapticType.HEAVY)
                        onDelete()
                    },
                    modifier = Modifier.size(36.dp)
                ) {
                    Icon(
                        imageVector = Icons.Default.Delete,
                        contentDescription = "Delete Alarm",
                        tint = MaterialTheme.colorScheme.error,
                        modifier = Modifier.size(20.dp)
                    )
                }
            }
        },
        content = {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Text(
                    text = getLocalizedTitle(alarm.symbol, alarm.title),
                    fontSize = 14.sp,
                    fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.onSurface,
                    fontFamily = fontFamily
                )
                Spacer(modifier = Modifier.width(4.dp))
                Text(
                    text = "(${alarm.symbol})",
                    fontSize = 12.sp,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    fontFamily = fontFamily
                )
            }
        }
    )
}
