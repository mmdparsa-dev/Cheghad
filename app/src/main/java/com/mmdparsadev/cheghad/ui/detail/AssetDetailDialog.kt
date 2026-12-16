package com.mmdparsadev.cheghad.ui.detail

import android.widget.Toast
import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInVertically
import androidx.compose.animation.slideOutVertically
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.CandlestickChart
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.Notifications
import androidx.compose.material3.BottomSheetDefaults
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.LocalTextStyle
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.SheetValue
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.rememberBottomSheetState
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
import androidx.compose.ui.platform.LocalLocale
import androidx.compose.ui.platform.LocalResources
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.TextRange
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.input.TextFieldValue
import androidx.compose.ui.unit.dp
import com.mmdparsadev.cheghad.R
import com.mmdparsadev.cheghad.data.models.CurrencyItem
import com.mmdparsadev.cheghad.data.models.TimeRange
import com.mmdparsadev.cheghad.ui.ExpressiveConnectedButtonGroup
import com.mmdparsadev.cheghad.ui.TvFocusableIconButton
import com.mmdparsadev.cheghad.ui.alarms.AlarmConditionSelector
import com.mmdparsadev.cheghad.ui.components.adaptiveDp
import com.mmdparsadev.cheghad.ui.components.adaptiveSp
import com.mmdparsadev.cheghad.ui.components.isTvDevice
import com.mmdparsadev.cheghad.ui.rememberTvFocusState
import com.mmdparsadev.cheghad.ui.theme.getFontFamilyForText
import com.mmdparsadev.cheghad.utils.HapticType
import com.mmdparsadev.cheghad.utils.HapticUtils
import com.mmdparsadev.cheghad.utils.formatPercent
import com.mmdparsadev.cheghad.utils.formatPrice
import com.mmdparsadev.cheghad.utils.formatPriceInput
import com.mmdparsadev.cheghad.utils.formatPriceTextFieldValue
import com.mmdparsadev.cheghad.utils.formatTargetPrice
import com.mmdparsadev.cheghad.utils.getAssetUnitLabel
import com.mmdparsadev.cheghad.utils.getLocalizedTitle
import com.mmdparsadev.cheghad.utils.parseTargetPrice
import com.mmdparsadev.cheghad.utils.toLocalizedDigits
import java.util.Calendar
import java.util.Locale
import kotlin.math.abs

@Composable
fun AssetDetailDialog(
    item: CurrencyItem,
    timeRangeOrder: List<TimeRange>,
    historyPoints: List<Double>,
    historyTimestamps: List<Long> = emptyList(),
    isHistoryLoading: Boolean,
    calendarType: String = "jalali",
    colorSchemeMode: String = "standard",
    digitType: String = "fa",
    onFetchHistory: (TimeRange) -> Unit,
    onDismiss: () -> Unit,
    onOpenTechnicalChart: () -> Unit = {},
    onSaveAlarm: (targetPrice: Double, isAbove: Boolean) -> Unit
) {
    val context = LocalContext.current
    val resources = LocalResources.current
    val motionScheme = MaterialTheme.motionScheme
    var targetPriceTextFieldValue by remember(item.symbol) {
        val initialText = formatTargetPrice(item.currentPrice, digitType)
        mutableStateOf(
            TextFieldValue(
                text = initialText,
                selection = TextRange(initialText.length)
            )
        )
    }
    var isAbove by remember { mutableStateOf(true) }
    var selectedTimeRange by remember { mutableStateOf(TimeRange.DAY) }

    LaunchedEffect(digitType) {
        val currentFormatted = formatPriceInput(targetPriceTextFieldValue.text, digitType)
        targetPriceTextFieldValue = TextFieldValue(
            text = currentFormatted,
            selection = TextRange(currentFormatted.length)
        )
    }

    LaunchedEffect(item.symbol, selectedTimeRange) {
        onFetchHistory(selectedTimeRange)
    }

    val points = historyPoints.ifEmpty {
        listOf(
        item.currentPrice,
        item.currentPrice
    )
    }
    val isJalali = calendarType == "jalali"
    val isEnglish = LocalLocale.current.platformLocale.language == "en"

    val labels = remember(
        item.symbol,
        points.size,
        historyTimestamps,
        selectedTimeRange,
        calendarType,
        isEnglish
    ) {
        buildChartAxisLabels(
            count = points.size,
            timestampsMs = historyTimestamps,
            range = selectedTimeRange,
            isJalali = isJalali,
            isEnglish = isEnglish
        )
    }

    var activeIndex by remember { mutableStateOf<Int?>(null) }

    val displayPrice =
        if (activeIndex != null && activeIndex!! < points.size) points[activeIndex!!] else item.currentPrice
    val displayLabel = if (activeIndex != null && activeIndex!! < labels.size) {
        val timePrefix = if (isEnglish) {
            when (selectedTimeRange) {
                TimeRange.HOUR, TimeRange.DAY -> "at "
                TimeRange.WEEK -> "on "
                TimeRange.MONTH -> "on date "
                TimeRange.YEAR -> "in "
            }
        } else {
            when (selectedTimeRange) {
                TimeRange.HOUR, TimeRange.DAY -> "ساعت "
                TimeRange.WEEK -> "روز "
                TimeRange.MONTH -> "تاریخ "
                TimeRange.YEAR -> "ماه "
            }
        }
        if (isEnglish) "Price $timePrefix${labels[activeIndex!!]}" else "قیمت در $timePrefix${labels[activeIndex!!]}"
    } else {
        if (isEnglish) "Current Price" else "قیمت فعلی"
    }

    val formattedDisplayPrice = formatPrice(displayPrice, digitType, item.symbol)
    val unitLabel = getAssetUnitLabel(
        symbol = item.symbol,
        tomanLabel = stringResource(R.string.currency_toman),
        usdLabel = stringResource(R.string.currency_usd_unit),
        pointLabel = stringResource(R.string.currency_point_unit)
    )
    val isTv = isTvDevice()
    val sheetState = rememberBottomSheetState(
        initialValue = SheetValue.Hidden,
        enabledValues = setOf(SheetValue.Hidden, SheetValue.Expanded)
    )

    ModalBottomSheet(
        onDismissRequest = onDismiss,
        sheetState = sheetState,
        dragHandle = { BottomSheetDefaults.DragHandle() },
        containerColor = MaterialTheme.colorScheme.surface,
        shape = RoundedCornerShape(topStart = adaptiveDp(28f), topEnd = adaptiveDp(28f))
    ) {
        Box(
            modifier = Modifier.fillMaxWidth(),
            contentAlignment = Alignment.TopCenter
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .then(if (isTv) Modifier.widthIn(max = 760.dp) else Modifier)
                    .verticalScroll(rememberScrollState())
                    .navigationBarsPadding()
                    .padding(horizontal = adaptiveDp(24f), vertical = adaptiveDp(8f))
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Box(
                            modifier = Modifier
                                .size(adaptiveDp(48f))
                                .clip(CircleShape)
                                .background(MaterialTheme.colorScheme.primaryContainer),
                            contentAlignment = Alignment.Center
                        ) {
                            Text(
                                text = item.symbol.take(3),
                                fontSize = adaptiveSp(12f),
                                fontWeight = FontWeight.Bold,
                                color = MaterialTheme.colorScheme.onPrimaryContainer
                            )
                        }
                        Spacer(modifier = Modifier.width(adaptiveDp(12f)))
                        Column {
                            Text(
                                getLocalizedTitle(item.symbol, item.title),
                                fontSize = adaptiveSp(16f),
                                fontWeight = FontWeight.Bold,
                                color = MaterialTheme.colorScheme.onBackground
                            )
                            Text(
                                item.symbol,
                                fontSize = adaptiveSp(12f),
                                color = MaterialTheme.colorScheme.onBackground.copy(alpha = 0.6f)
                            )
                        }
                    }
                    TvFocusableIconButton(onClick = onDismiss, isTv = isTv) {
                        Icon(Icons.Default.Close, contentDescription = "Close")
                    }
                }

                Spacer(modifier = Modifier.height(adaptiveDp(16f)))

                val upColor =
                    if (colorSchemeMode == "inverted") MaterialTheme.colorScheme.error else Color(
                        0xFF4CAF50
                    )
                val downColor =
                    if (colorSchemeMode == "inverted") Color(0xFF4CAF50) else MaterialTheme.colorScheme.error
                val isZeroChange = abs(item.changePercentage) < 0.001
                val isDark = MaterialTheme.colorScheme.background.red < 0.5f
                val changeColor = when {
                    isZeroChange -> if (isDark) Color.LightGray else Color.Gray
                    item.changePercentage < 0 -> downColor
                    else -> upColor
                }

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.Bottom
                ) {
                    Column {
                        AnimatedContent(
                            targetState = displayLabel.toLocalizedDigits(digitType),
                            transitionSpec = {
                                (fadeIn(motionScheme.defaultEffectsSpec()) +
                                        slideInVertically(motionScheme.defaultEffectsSpec()) { it / 2 })
                                    .togetherWith(
                                        fadeOut(motionScheme.fastEffectsSpec()) +
                                                slideOutVertically(motionScheme.fastEffectsSpec()) { -it / 2 }
                                    )
                            },
                            label = "DialogLabelAnim"
                        ) { localizedLabel ->
                            Text(
                                text = localizedLabel,
                                fontSize = adaptiveSp(12f),
                                color = MaterialTheme.colorScheme.onBackground.copy(alpha = 0.6f)
                            )
                        }
                        Spacer(modifier = Modifier.height(adaptiveDp(4f)))
                        AnimatedContent(
                            targetState = formattedDisplayPrice,
                            transitionSpec = {
                                fadeIn(motionScheme.defaultEffectsSpec()).togetherWith(
                                    fadeOut(
                                        motionScheme.defaultEffectsSpec()
                                    )
                                )
                            },
                            label = "DialogPriceAnim"
                        ) { priceStr ->
                            Text(
                                text = "$priceStr $unitLabel",
                                fontSize = adaptiveSp(22f),
                                fontWeight = FontWeight.ExtraBold,
                                color = MaterialTheme.colorScheme.onBackground
                            )
                        }
                    }

                    AnimatedContent(
                        targetState = formatPercent(item.changePercentage, digitType),
                        label = "DialogPercentAnim"
                    ) { pctStr ->
                        Text(
                            text = pctStr,
                            fontSize = adaptiveSp(14f),
                            fontWeight = FontWeight.Bold,
                            color = changeColor
                        )
                    }
                }

                Spacer(modifier = Modifier.height(adaptiveDp(16f)))

                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(adaptiveDp(200f)),
                    contentAlignment = Alignment.Center
                ) {
                    InteractiveAssetChart(
                        points = points,
                        labels = labels,
                        chartColor = changeColor,
                        activeIndex = activeIndex,
                        digitType = digitType,
                        symbol = item.symbol,
                        onActiveIndexChanged = { activeIndex = it }
                    )

                    if (isHistoryLoading) {
                        Box(
                            modifier = Modifier
                                .matchParentSize()
                                .background(
                                    MaterialTheme.colorScheme.surface.copy(alpha = 0.4f),
                                    RoundedCornerShape(adaptiveDp(24f))
                                ),
                            contentAlignment = Alignment.Center
                        ) {
                            CircularProgressIndicator(
                                modifier = Modifier.size(adaptiveDp(32f)),
                                strokeWidth = adaptiveDp(3f),
                                color = MaterialTheme.colorScheme.primary
                            )
                        }
                    }
                }

                Spacer(modifier = Modifier.height(adaptiveDp(16f)))

                ExpressiveConnectedButtonGroup(
                    itemsCount = timeRangeOrder.size,
                    selectedIndex = timeRangeOrder.indexOf(selectedTimeRange).coerceAtLeast(0),
                    onSelect = { selectedTimeRange = timeRangeOrder[it] }
                ) { index, isSelected ->
                    Text(
                        text = stringResource(timeRangeOrder[index].stringRes),
                        fontSize = adaptiveSp(11f),
                        fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Medium
                    )
                }

                Spacer(modifier = Modifier.height(adaptiveDp(14f)))

                (val interactionSource1 = interactionSource, val isFocused1 = isFocused, val scale1 = scale, val borderWidth1 = borderWidth, val borderColor1 = borderColor) = rememberTvFocusState(
                    isTv = isTv,
                    focusedScale = 1.02f,
                    focusedBorderWidth = adaptiveDp(2.5f),
                    unfocusedBorderWidth = adaptiveDp(1f),
                    unfocusedBorderColor = MaterialTheme.colorScheme.primary.copy(alpha = 0.45f)
                )
                Surface(
                    onClick = onOpenTechnicalChart,
                    interactionSource = interactionSource1,
                    shape = RoundedCornerShape(adaptiveDp(18f)),
                    color = if (isFocused1) MaterialTheme.colorScheme.primaryContainer else MaterialTheme.colorScheme.primaryContainer.copy(
                        alpha = 0.45f
                    ),
                    border = BorderStroke(borderWidth1, borderColor1),
                    modifier = Modifier
                        .fillMaxWidth()
                        .scale(scale1)
                ) {
                    Row(
                        modifier = Modifier.padding(adaptiveDp(12f)),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            modifier = Modifier.weight(1f)
                        ) {
                            Box(
                                modifier = Modifier
                                    .size(adaptiveDp(38f))
                                    .clip(RoundedCornerShape(adaptiveDp(10f)))
                                    .background(MaterialTheme.colorScheme.primary),
                                contentAlignment = Alignment.Center
                            ) {
                                Icon(
                                    imageVector = Icons.Default.CandlestickChart,
                                    contentDescription = null,
                                    tint = MaterialTheme.colorScheme.onPrimary,
                                    modifier = Modifier.size(adaptiveDp(22f))
                                )
                            }
                            Spacer(modifier = Modifier.width(adaptiveDp(12f)))
                            Column {
                                Text(
                                    text = stringResource(R.string.technical_chart_open_btn),
                                    fontSize = adaptiveSp(12f),
                                    fontWeight = FontWeight.Bold,
                                    color = MaterialTheme.colorScheme.onPrimaryContainer,
                                    fontFamily = getFontFamilyForText()
                                )
                                Text(
                                    text = stringResource(R.string.technical_chart_subtitle),
                                    fontSize = adaptiveSp(10f),
                                    color = MaterialTheme.colorScheme.onPrimaryContainer.copy(alpha = 0.75f),
                                    fontFamily = getFontFamilyForText()
                                )
                            }
                        }
                        Icon(
                            imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                            contentDescription = null,
                            tint = MaterialTheme.colorScheme.primary,
                            modifier = Modifier
                                .size(adaptiveDp(18f))
                                .rotate(180f)
                        )
                    }
                }

                Spacer(modifier = Modifier.height(adaptiveDp(18f)))

                Card(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(adaptiveDp(18f)),
                    colors = CardDefaults.cardColors(
                        containerColor = MaterialTheme.colorScheme.surfaceVariant.copy(
                            alpha = 0.35f
                        )
                    ),
                    border = BorderStroke(
                        adaptiveDp(1f),
                        MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.5f)
                    )
                ) {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(adaptiveDp(16f))
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Icon(
                                imageVector = Icons.Default.Notifications,
                                contentDescription = null,
                                tint = MaterialTheme.colorScheme.primary,
                                modifier = Modifier.size(adaptiveDp(20f))
                            )
                            Spacer(modifier = Modifier.width(adaptiveDp(8f)))
                            Text(
                                text = stringResource(R.string.alarm_create_title),
                                fontSize = adaptiveSp(14f),
                                fontWeight = FontWeight.Bold,
                                color = MaterialTheme.colorScheme.primary
                            )
                        }
                        Spacer(modifier = Modifier.height(adaptiveDp(12f)))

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
                                fontFamily = getFontFamilyForText(),
                                fontWeight = FontWeight.SemiBold
                            ),
                            modifier = Modifier.fillMaxWidth(),
                            shape = RoundedCornerShape(adaptiveDp(24f))
                        )

                        Spacer(modifier = Modifier.height(adaptiveDp(12f)))

                        AlarmConditionSelector(
                            isAbove = isAbove,
                            onConditionChanged = { isAbove = it },
                            height = adaptiveDp(46f),
                            iconSize = adaptiveDp(16f),
                            fontSize = adaptiveSp(11f)
                        )

                        Spacer(modifier = Modifier.height(adaptiveDp(16f)))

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
                                val price = parseTargetPrice(targetPriceTextFieldValue.text)
                                if (price == null || price <= 0.0) {
                                    HapticUtils.vibrate(context, HapticType.ERROR)
                                    Toast.makeText(
                                        context,
                                        resources.getString(R.string.alarm_invalid_price),
                                        Toast.LENGTH_SHORT
                                    ).show()
                                } else {
                                    HapticUtils.vibrate(context, HapticType.SUCCESS)
                                    onSaveAlarm(price, isAbove)
                                }
                            },
                            interactionSource = interactionSource,
                            border = if (isFocused) BorderStroke(
                                borderWidth,
                                borderColor
                            ) else null,
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(adaptiveDp(56f))
                                .scale(scale),
                            shape = RoundedCornerShape(adaptiveDp(20f))
                        ) {
                            Text(stringResource(R.string.alarm_button_save))
                        }
                    }
                }

                Spacer(modifier = Modifier.height(adaptiveDp(16f)))
            }
        }
    }
}

private fun buildChartAxisLabels(
    count: Int,
    timestampsMs: List<Long>,
    range: TimeRange,
    isJalali: Boolean,
    isEnglish: Boolean
): List<String> {
    if (count == 0) return emptyList()

    val daysOfWeek = when {
        isJalali && isEnglish -> listOf("Sat", "Sun", "Mon", "Tue", "Wed", "Thu", "Fri")
        isJalali -> listOf("شنبه", "یکشنبه", "دوشنبه", "سه‌شنبه", "چهارشنبه", "پنجشنبه", "جمعه")
        isEnglish -> listOf("Sun", "Mon", "Tue", "Wed", "Thu", "Fri", "Sat")
        else -> listOf("یکشنبه", "دوشنبه", "سه‌شنبه", "چهارشنبه", "پنجشنبه", "جمعه", "شنبه")
    }

    val monthNames = when {
        isJalali && isEnglish -> listOf(
            "Farvardin",
            "Ordibehesht",
            "Khordad",
            "Tir",
            "Mordad",
            "Shahrivar",
            "Mehr",
            "Aban",
            "Azar",
            "Dey",
            "Bahman",
            "Esfand"
        )

        isJalali -> listOf(
            "فروردین",
            "اردیبهشت",
            "خرداد",
            "تیر",
            "مرداد",
            "شهریور",
            "مهر",
            "آبان",
            "آذر",
            "دی",
            "بهمن",
            "اسفند"
        )

        isEnglish -> listOf(
            "Jan",
            "Feb",
            "Mar",
            "Apr",
            "May",
            "Jun",
            "Jul",
            "Aug",
            "Sep",
            "Oct",
            "Nov",
            "Dec"
        )

        else -> listOf(
            "ژانویه",
            "فوریه",
            "مارس",
            "آوریل",
            "مه",
            "ژوئن",
            "ژوئیه",
            "اوت",
            "سپتامبر",
            "اکتبر",
            "نوامبر",
            "دسامبر"
        )
    }

    val nowMs = System.currentTimeMillis()
    val durationMs = when (range) {
        TimeRange.HOUR -> 3_600_000L
        TimeRange.DAY -> 86_400_000L
        TimeRange.WEEK -> 7L * 86_400_000L
        TimeRange.MONTH -> 30L * 86_400_000L
        TimeRange.YEAR -> 365L * 86_400_000L
    }

    val useRealTimestamps = timestampsMs.size == count && timestampsMs.all { it > 0L }
    val cal = Calendar.getInstance()
    val persianLocale = if (isJalali) android.icu.util.ULocale("fa_IR@calendar=persian") else null

    return List(count) { i ->
        val pointTime = when {
            useRealTimestamps -> timestampsMs[i]
            count <= 1 -> nowMs
            else -> nowMs - durationMs * (count - 1 - i) / (count - 1)
        }
        cal.timeInMillis = pointTime

        when (range) {
            TimeRange.HOUR -> String.format(
                Locale.US,
                "%02d:%02d",
                cal.get(Calendar.HOUR_OF_DAY),
                cal.get(Calendar.MINUTE)
            )

            TimeRange.DAY -> String.format(Locale.US, "%02d:00", cal.get(Calendar.HOUR_OF_DAY))
            TimeRange.WEEK -> {
                val dayOfWeek = cal.get(Calendar.DAY_OF_WEEK)
                val dayIndex = if (isJalali) {
                    (dayOfWeek - Calendar.SATURDAY + 7) % 7
                } else {
                    (dayOfWeek - Calendar.SUNDAY + 7) % 7
                }
                daysOfWeek.getOrElse(dayIndex) { "" }
            }

            TimeRange.MONTH -> {
                if (persianLocale != null) {
                    try {
                        val pCal = android.icu.util.Calendar.getInstance(persianLocale)
                        pCal.timeInMillis = pointTime
                        "${pCal.get(android.icu.util.Calendar.DAY_OF_MONTH)}"
                    } catch (_: Exception) {
                        "${cal.get(Calendar.DAY_OF_MONTH)}"
                    }
                } else {
                    "${cal.get(Calendar.DAY_OF_MONTH)}"
                }
            }

            TimeRange.YEAR -> {
                val monthIdx = if (persianLocale != null) {
                    try {
                        val pCal = android.icu.util.Calendar.getInstance(persianLocale)
                        pCal.timeInMillis = pointTime
                        pCal.get(android.icu.util.Calendar.MONTH)
                    } catch (_: Exception) {
                        cal.get(Calendar.MONTH)
                    }
                } else {
                    cal.get(Calendar.MONTH)
                }
                monthNames.getOrElse(monthIdx) { "" }
            }
        }
    }
}
