package com.mmdparsadev.cheghad.ui.technical

import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.SizeTransform
import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.tween
import androidx.compose.animation.expandVertically
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.shrinkVertically
import androidx.compose.animation.slideInVertically
import androidx.compose.animation.slideOutVertically
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableDoubleStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.lerp
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.TextUnit
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.mmdparsadev.cheghad.R
import com.mmdparsadev.cheghad.data.models.CandleData
import com.mmdparsadev.cheghad.data.models.CurrencyItem
import com.mmdparsadev.cheghad.ui.theme.getFontFamilyForText
import com.mmdparsadev.cheghad.utils.formatPrice
import com.mmdparsadev.cheghad.utils.toLocalizedDigits
import kotlinx.coroutines.ensureActive
import java.util.Locale
import kotlin.math.abs

@Composable
internal fun TechnicalHudBar(
    visible: Boolean,
    latestCandle: CandleData?,
    hoveredCandle: CandleData?,
    currentCurrency: CurrencyItem,
    currentUnitLabel: String,
    digitType: String,
    calendarType: String,
    isTv: Boolean
) {
    AnimatedVisibility(
        visible = visible,
        enter = expandVertically(animationSpec = tween(350, easing = FastOutSlowInEasing)) + fadeIn(
            animationSpec = tween(300)
        ),
        exit = shrinkVertically(animationSpec = tween(350, easing = FastOutSlowInEasing)) + fadeOut(
            animationSpec = tween(200)
        )
    ) {
        Card(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 10.dp, vertical = 2.dp),
            shape = RoundedCornerShape(12.dp),
            colors = CardDefaults.cardColors(
                containerColor = MaterialTheme.colorScheme.surfaceContainerHighest.copy(
                    alpha = 0.45f
                )
            )
        ) {
            Column(modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp)) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    val candleTime = latestCandle?.time ?: System.currentTimeMillis()
                    val dateStr = formatCandleDateTime(candleTime, digitType, calendarType)
                    AnimatedContent(
                        targetState = dateStr,
                        transitionSpec = { fadeIn(tween(180)) togetherWith fadeOut(tween(140)) },
                        label = "HudDate"
                    ) { targetDate ->
                        Text(
                            text = targetDate,
                            fontSize = if (isTv) 13.sp else 10.sp,
                            fontWeight = FontWeight.Bold,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }

                    val hudPrice = latestCandle?.close ?: currentCurrency.currentPrice
                    val hudPriceLabel = if (hoveredCandle != null) {
                        stringResource(R.string.tech_candle_price_label)
                    } else {
                        stringResource(R.string.tech_current_price_label)
                    }

                    Row(verticalAlignment = Alignment.CenterVertically) {
                        AnimatedContent(
                            targetState = hudPriceLabel,
                            transitionSpec = { fadeIn(tween(150)) togetherWith fadeOut(tween(120)) },
                            label = "HudPriceLabel"
                        ) { label ->
                            Text(
                                text = label,
                                fontSize = if (isTv) 14.sp else 11.sp,
                                fontWeight = FontWeight.Bold,
                                color = MaterialTheme.colorScheme.primary,
                                fontFamily = getFontFamilyForText()
                            )
                        }
                        val currentUnitSuffix = " $currentUnitLabel"
                        AnimatedPriceText(
                            price = hudPrice,
                            symbol = currentCurrency.symbol,
                            digitType = digitType,
                            suffix = currentUnitSuffix,
                            fontSize = if (isTv) 15.sp else 11.sp,
                            fontWeight = FontWeight.Bold,
                            defaultColor = MaterialTheme.colorScheme.primary,
                            fontFamily = getFontFamilyForText()
                        )
                    }
                }

                if (latestCandle != null) {
                    Spacer(modifier = Modifier.height(2.dp))
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        HudItem(
                            stringResource(R.string.tech_ohlc_open),
                            latestCandle.open,
                            digitType,
                            isTv = isTv
                        )
                        HudItem(
                            stringResource(R.string.tech_ohlc_high),
                            latestCandle.high,
                            digitType,
                            isTv = isTv
                        )
                        HudItem(
                            stringResource(R.string.tech_ohlc_low),
                            latestCandle.low,
                            digitType,
                            isTv = isTv
                        )
                        HudItem(
                            stringResource(R.string.tech_ohlc_close),
                            latestCandle.close,
                            digitType,
                            isTv = isTv
                        )
                    }
                }
            }
        }
    }
}

@Composable
fun AnimatedNumericText(
    value: Double,
    displayText: String,
    modifier: Modifier = Modifier,
    fontSize: TextUnit = 11.sp,
    fontWeight: FontWeight = FontWeight.Bold,
    defaultColor: Color = MaterialTheme.colorScheme.onSurface,
    fontFamily: FontFamily? = null,
    enableFlash: Boolean = true
) {
    var previousValue by remember { mutableDoubleStateOf(value) }
    var isFirstComposition by remember { mutableStateOf(true) }
    val flashAnim = remember { Animatable(0f) }
    var flashColor by remember { mutableStateOf(defaultColor) }

    LaunchedEffect(value) {
        if (isFirstComposition) {
            isFirstComposition = false
            previousValue = value
            return@LaunchedEffect
        }
        if (enableFlash && value != previousValue) {
            flashColor = if (value > previousValue) Color(0xFF00C853) else Color(0xFFFF3D00)
            try {
                flashAnim.snapTo(1f)
                flashAnim.animateTo(0f, animationSpec = tween(350, easing = FastOutSlowInEasing))
            } catch (_: Exception) {
                ensureActive()
            }
        }
        previousValue = value
    }

    val currentColor = if (enableFlash && flashAnim.value > 0f) {
        lerp(defaultColor, flashColor, flashAnim.value)
    } else {
        defaultColor
    }

    AnimatedContent(
        targetState = Pair(value, displayText),
        transitionSpec = {
            val isIncreasing = targetState.first >= initialState.first
            if (isIncreasing) {
                (slideInVertically(
                    animationSpec = tween(
                        180,
                        easing = FastOutSlowInEasing
                    )
                ) { height -> height / 2 } + fadeIn(tween(140)))
                    .togetherWith(
                        slideOutVertically(
                            animationSpec = tween(
                                180,
                                easing = FastOutSlowInEasing
                            )
                        ) { height -> -height / 2 } + fadeOut(tween(120))
                    )
            } else {
                (slideInVertically(
                    animationSpec = tween(
                        180,
                        easing = FastOutSlowInEasing
                    )
                ) { height -> -height / 2 } + fadeIn(tween(140)))
                    .togetherWith(
                        slideOutVertically(
                            animationSpec = tween(
                                180,
                                easing = FastOutSlowInEasing
                            )
                        ) { height -> height / 2 } + fadeOut(tween(120))
                    )
            }.using(SizeTransform(clip = false))
        },
        modifier = modifier,
        label = "AnimatedNumericText"
    ) { [_, text] ->
        Text(
            text = text,
            fontSize = fontSize,
            fontWeight = fontWeight,
            color = currentColor,
            fontFamily = fontFamily
        )
    }
}

@Composable
fun AnimatedPriceText(
    price: Double,
    symbol: String,
    digitType: String,
    modifier: Modifier = Modifier,
    prefix: String = "",
    suffix: String = "",
    fontSize: TextUnit = 11.sp,
    fontWeight: FontWeight = FontWeight.Bold,
    defaultColor: Color = MaterialTheme.colorScheme.onSurface,
    fontFamily: FontFamily? = null,
    enableFlash: Boolean = true
) {
    val formattedPrice = formatPrice(price, digitType, symbol)
    val displayText = buildString {
        if (prefix.isNotEmpty()) append(prefix)
        append(formattedPrice)
        if (suffix.isNotEmpty()) append(suffix)
    }
    AnimatedNumericText(
        value = price,
        displayText = displayText,
        modifier = modifier,
        fontSize = fontSize,
        fontWeight = fontWeight,
        defaultColor = defaultColor,
        fontFamily = fontFamily,
        enableFlash = enableFlash
    )
}

@Composable
fun AnimatedPercentageText(
    percentage: Double,
    digitType: String,
    modifier: Modifier = Modifier,
    fontSize: TextUnit = 10.sp,
    fontWeight: FontWeight = FontWeight.Bold,
    upColor: Color = Color(0xFF00C853),
    downColor: Color = Color(0xFFFF3D00)
) {
    val isNegative = percentage < 0
    val targetColor = if (isNegative) downColor else upColor
    val formatted = String.format(Locale.US, "%+.1f%%", percentage)
    val displayText = formatted.toLocalizedDigits(digitType)

    AnimatedNumericText(
        value = percentage,
        displayText = displayText,
        modifier = modifier,
        fontSize = fontSize,
        fontWeight = fontWeight,
        defaultColor = targetColor,
        enableFlash = false
    )
}

@Composable
private fun HudItem(
    label: String,
    value: Double,
    digitType: String,
    isTv: Boolean = false
) {
    Column(horizontalAlignment = Alignment.CenterHorizontally) {
        Text(
            text = label,
            fontSize = if (isTv) 12.sp else 9.sp,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            fontWeight = FontWeight.Medium,
            fontFamily = getFontFamilyForText()
        )
        val formattedVal =
            if (abs(value) >= 1.0) String.format(Locale.US, "%,.1f", value) else String.format(
                Locale.US,
                "%.4f",
                value
            )
        AnimatedNumericText(
            value = value,
            displayText = formattedVal.toLocalizedDigits(digitType),
            fontSize = if (isTv) 15.sp else 11.sp,
            fontWeight = FontWeight.Bold,
            defaultColor = MaterialTheme.colorScheme.onSurface
        )
    }
}
