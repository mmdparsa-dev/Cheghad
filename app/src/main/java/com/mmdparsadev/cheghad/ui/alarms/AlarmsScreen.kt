package com.mmdparsadev.cheghad.ui.alarms

import android.widget.Toast
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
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
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.automirrored.filled.TrendingDown
import androidx.compose.material.icons.automirrored.filled.TrendingUp
import androidx.compose.material.icons.filled.CandlestickChart
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material.icons.filled.NotificationsActive
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.LocalTextStyle
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.rotate
import androidx.compose.ui.draw.scale
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalResources
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.TextRange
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
import com.mmdparsadev.cheghad.utils.getLocalizedTitle
import com.mmdparsadev.cheghad.utils.parseTargetPrice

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
    var targetPriceTextFieldValue by remember(alarm.id) {
        val initialText = formatTargetPrice(alarm.targetPrice, digitType)
        mutableStateOf(
            TextFieldValue(
                text = initialText,
                selection = TextRange(initialText.length)
            )
        )
    }
    var isAbove by remember { mutableStateOf(alarm.isAbove) }

    LaunchedEffect(digitType) {
        val currentFormatted = formatPriceInput(targetPriceTextFieldValue.text, digitType)
        targetPriceTextFieldValue = TextFieldValue(
            text = currentFormatted,
            selection = TextRange(currentFormatted.length)
        )
    }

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

                OutlinedTextField(
                    value = targetPriceTextFieldValue,
                    onValueChange = { newValue ->
                        targetPriceTextFieldValue = formatPriceTextFieldValue(
                            targetPriceTextFieldValue,
                            newValue,
                            digitType
                        )
                    },
                    label = { Text(stringResource(R.string.alarm_target_price)) },
                    singleLine = true,
                    keyboardOptions = KeyboardOptions(
                        keyboardType = KeyboardType.Number,
                        imeAction = ImeAction.Done
                    ),
                    textStyle = LocalTextStyle.current.copy(
                        fontFamily = getFontFamilyForText(targetPriceTextFieldValue.text),
                        fontWeight = FontWeight.SemiBold
                    ),
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(24.dp)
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

                val saveFocus = rememberTvFocusState(
                    isTv = isTv,
                    focusedScale = 1.03f,
                    focusedBorderWidth = 2.5.dp,
                    unfocusedBorderWidth = 0.dp,
                    focusedBorderColor = MaterialTheme.colorScheme.inversePrimary,
                    unfocusedBorderColor = Color.Transparent
                )
                Button(
                    onClick = {
                        val price = parseTargetPrice(targetPriceTextFieldValue.text)
                        if (price == null || price <= 0.0) {
                            Toast.makeText(
                                context,
                                resources.getString(R.string.alarm_invalid_price),
                                Toast.LENGTH_SHORT
                            ).show()
                        } else {
                            onSaveAlarm(
                                alarm.copy(
                                    targetPrice = price,
                                    isAbove = isAbove,
                                    isActive = true
                                )
                            )
                        }
                    },
                    interactionSource = saveFocus.interactionSource,
                    border = if (saveFocus.isFocused) BorderStroke(
                        saveFocus.borderWidth,
                        saveFocus.borderColor
                    ) else null,
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(56.dp)
                        .scale(saveFocus.scale),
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
    onEditAlarm: (AlarmEntity) -> Unit,
    onOpenTechnicalChart: () -> Unit = {}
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
                color = MaterialTheme.colorScheme.onBackground
            )
            Text(
                text = stringResource(R.string.alerts_subtitle),
                fontSize = 12.sp,
                color = MaterialTheme.colorScheme.onBackground.copy(alpha = 0.6f)
            )
            Spacer(modifier = Modifier.height(16.dp))

            val techCardFocus = rememberTvFocusState(
                isTv = isTv,
                focusedScale = 1.02f,
                focusedBorderWidth = 2.5.dp,
                unfocusedBorderWidth = 1.dp,
                unfocusedBorderColor = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.5f)
            )
            Surface(
                onClick = onOpenTechnicalChart,
                interactionSource = techCardFocus.interactionSource,
                shape = RoundedCornerShape(20.dp),
                color = if (techCardFocus.isFocused) MaterialTheme.colorScheme.primaryContainer.copy(
                    alpha = 0.7f
                ) else MaterialTheme.colorScheme.surfaceContainerHigh,
                border = BorderStroke(techCardFocus.borderWidth, techCardFocus.borderColor),
                modifier = Modifier
                    .fillMaxWidth()
                    .zIndex(if (techCardFocus.isFocused) 2f else 0f)
                    .scale(techCardFocus.scale)
            ) {
                Row(
                    modifier = Modifier.padding(14.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        modifier = Modifier.weight(1f)
                    ) {
                        Box(
                            modifier = Modifier
                                .size(44.dp)
                                .clip(RoundedCornerShape(14.dp))
                                .background(MaterialTheme.colorScheme.primaryContainer),
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(
                                imageVector = Icons.Default.CandlestickChart,
                                contentDescription = null,
                                tint = MaterialTheme.colorScheme.onPrimaryContainer,
                                modifier = Modifier.size(24.dp)
                            )
                        }
                        Spacer(modifier = Modifier.width(14.dp))
                        Column {
                            Text(
                                text = stringResource(R.string.technical_chart_alarms_card),
                                fontSize = 14.sp,
                                fontWeight = FontWeight.Bold,
                                color = MaterialTheme.colorScheme.onSurface,
                                fontFamily = getFontFamilyForText("نمودار")
                            )
                            Text(
                                text = stringResource(R.string.technical_chart_alarms_desc),
                                fontSize = 11.sp,
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                                fontFamily = getFontFamilyForText("نمودار")
                            )
                        }
                    }
                    Icon(
                        imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                        contentDescription = null,
                        tint = MaterialTheme.colorScheme.primary,
                        modifier = Modifier
                            .size(18.dp)
                            .rotate(180f)
                    )
                }
            }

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
                        verticalArrangement = Arrangement.spacedBy(12.dp)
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
    onDelete: () -> Unit,
    onEdit: () -> Unit
) {
    val context = LocalContext.current
    val formattedPrice = formatPrice(alarm.targetPrice, digitType, alarm.symbol)

    Card(
        modifier = modifier.fillMaxWidth(),
        shape = RoundedCornerShape(28.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceContainer),
        elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp, vertical = 14.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Column(modifier = Modifier.weight(1f)) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Box(
                        modifier = Modifier
                            .size(32.dp)
                            .clip(CircleShape)
                            .background(MaterialTheme.colorScheme.secondaryContainer),
                        contentAlignment = Alignment.Center
                    ) {
                        Text(
                            text = alarm.symbol.take(3),
                            fontSize = 10.sp,
                            fontWeight = FontWeight.Bold,
                            color = MaterialTheme.colorScheme.onSecondaryContainer
                        )
                    }
                    Spacer(modifier = Modifier.width(8.dp))
                    Text(
                        text = getLocalizedTitle(alarm.symbol, alarm.title),
                        fontSize = 14.sp,
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.onBackground
                    )
                    Spacer(modifier = Modifier.width(4.dp))
                    Text(
                        text = "(${alarm.symbol})",
                        fontSize = 12.sp,
                        color = MaterialTheme.colorScheme.onBackground.copy(alpha = 0.5f)
                    )
                }
                Spacer(modifier = Modifier.height(8.dp))
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(
                        imageVector = if (alarm.isAbove) Icons.AutoMirrored.Filled.TrendingUp else Icons.AutoMirrored.Filled.TrendingDown,
                        contentDescription = null,
                        tint = if (alarm.isAbove) Color(0xFF4CAF50) else MaterialTheme.colorScheme.error,
                        modifier = Modifier.size(16.dp)
                    )
                    Spacer(modifier = Modifier.width(4.dp))
                    val conditionText = stringResource(
                        if (alarm.isAbove) R.string.alarm_condition_above else R.string.alarm_condition_below
                    )
                    val tomanUnit = stringResource(R.string.currency_toman)
                    Text(
                        text = "$conditionText: $formattedPrice $tomanUnit",
                        fontSize = 12.sp,
                        fontWeight = FontWeight.Medium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }

            Row(verticalAlignment = Alignment.CenterVertically) {
                val statusText =
                    stringResource(if (alarm.isActive) R.string.alarm_active else R.string.alarm_inactive)
                val statusColor = if (alarm.isActive) Color(0xFF4CAF50) else Color.Gray

                Surface(
                    color = statusColor.copy(alpha = 0.15f),
                    shape = CircleShape,
                    border = BorderStroke(1.dp, statusColor.copy(alpha = 0.4f)),
                    modifier = Modifier.padding(end = 8.dp)
                ) {
                    Text(
                        text = statusText,
                        fontSize = 10.sp,
                        fontWeight = FontWeight.Bold,
                        color = statusColor,
                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
                    )
                }

                TvFocusableIconButton(
                    onClick = {
                        HapticUtils.vibrate(context, HapticType.LIGHT)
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
                        HapticUtils.vibrate(context, HapticType.LIGHT)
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
        }
    }
}
