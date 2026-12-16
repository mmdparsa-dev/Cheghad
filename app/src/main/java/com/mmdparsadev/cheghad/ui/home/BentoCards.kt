package com.mmdparsadev.cheghad.ui.home

import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AttachMoney
import androidx.compose.material.icons.filled.CurrencyBitcoin
import androidx.compose.material.icons.filled.Euro
import androidx.compose.material.icons.filled.Paid
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.ripple
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalLocale
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.zIndex
import com.mmdparsadev.cheghad.data.models.CurrencyItem
import com.mmdparsadev.cheghad.ui.components.AutoResizingText
import com.mmdparsadev.cheghad.ui.components.adaptiveDp
import com.mmdparsadev.cheghad.ui.components.adaptiveSp
import com.mmdparsadev.cheghad.ui.components.isTvDevice
import com.mmdparsadev.cheghad.ui.rememberTvFocusState
import com.mmdparsadev.cheghad.ui.theme.getFontFamilyForText
import com.mmdparsadev.cheghad.utils.HapticType
import com.mmdparsadev.cheghad.utils.HapticUtils
import com.mmdparsadev.cheghad.utils.formatPercent
import com.mmdparsadev.cheghad.utils.formatPrice
import com.mmdparsadev.cheghad.utils.getAssetUnitLabel
import com.mmdparsadev.cheghad.utils.getLocalizedTitle
import kotlin.math.abs

private data class BentoCardColors(
    val bgColor: Color,
    val contentColor: Color,
    val trendColor: Color,
    val borderColor: Color,
    val iconBgColor: Color,
    val iconColor: Color
)

@Composable
private fun rememberBentoCardColors(
    changePercentage: Double,
    hasItem: Boolean,
    colorSchemeMode: String,
    coloredCardsMode: Boolean,
    defaultBgColor: Color,
    defaultContentColor: Color,
    isHero: Boolean = false
): BentoCardColors {
    val motionScheme = MaterialTheme.motionScheme
    val isDark = MaterialTheme.colorScheme.background.red < 0.5f
    val isZeroChange = !hasItem || abs(changePercentage) < 0.001
    val isUp = changePercentage >= 0.0
    val isGreen = if (colorSchemeMode == "inverted") !isUp else isUp

    val targetBg = if (coloredCardsMode) {
        when {
            isZeroChange -> if (isDark) Color(0xFF333333) else Color(0xFFEEEEEE)
            isGreen -> if (isDark) Color(0xFF1B382B) else Color(0xFFE8F5E9)
            else -> if (isDark) Color(0xFF381A1F) else Color(0xFFFFEBEE)
        }
    } else {
        defaultBgColor
    }

    val targetContent = if (coloredCardsMode) {
        when {
            isZeroChange -> if (isDark) Color.White else Color.Black
            isGreen -> if (isDark) Color(0xFFE8F5E9) else Color(0xFF1B5E20)
            else -> if (isDark) Color(0xFFFFEBEE) else Color(0xFF8C1D18)
        }
    } else {
        defaultContentColor
    }

    val trendColor = when {
        isZeroChange -> if (isDark) Color.LightGray else Color.Gray
        isGreen -> if (isDark) Color(0xFF81C784) else Color(0xFF2E7D32)
        else -> if (isDark) Color(0xFFE57373) else Color(0xFFC62828)
    }

    val targetBorder = when {
        coloredCardsMode && isHero -> trendColor.copy(alpha = 0.3f)
        coloredCardsMode -> Color.Transparent
        else -> MaterialTheme.colorScheme.outlineVariant
    }

    val bgColor by animateColorAsState(
        targetBg,
        motionScheme.defaultEffectsSpec(),
        label = "CardBg"
    )
    val contentColor by animateColorAsState(
        targetContent,
        motionScheme.defaultEffectsSpec(),
        label = "CardContent"
    )
    val borderColor by animateColorAsState(
        targetBorder,
        motionScheme.defaultEffectsSpec(),
        label = "CardBorder"
    )
    val iconBgColor by animateColorAsState(
        targetValue = if (coloredCardsMode) trendColor.copy(alpha = 0.15f) else MaterialTheme.colorScheme.surfaceVariant,
        animationSpec = motionScheme.defaultEffectsSpec(),
        label = "CardIconBg"
    )
    val iconColor by animateColorAsState(
        targetValue = if (coloredCardsMode) trendColor else MaterialTheme.colorScheme.primary,
        animationSpec = motionScheme.defaultEffectsSpec(),
        label = "CardIcon"
    )

    return BentoCardColors(bgColor, contentColor, trendColor, borderColor, iconBgColor, iconColor)
}

@Composable
fun RenderCard(
    style: String,
    item: CurrencyItem?,
    isMerged: Boolean,
    onClickItem: (CurrencyItem) -> Unit,
    isEditing: Boolean,
    digitType: String,
    colorSchemeMode: String,
    upColor: Color,
    downColor: Color,
    coloredCardsMode: Boolean,
    modifier: Modifier = Modifier
) {
    val context = LocalContext.current
    val isTv = isTvDevice()
    val motionScheme = MaterialTheme.motionScheme
    val changeVal = item?.changePercentage ?: 0.0
    val isZeroChange = item == null || abs(changeVal) < 0.001
    val isDark = MaterialTheme.colorScheme.background.red < 0.5f
    val isGreen = if (colorSchemeMode == "inverted") changeVal < 0.0 else changeVal >= 0.0

    when (style) {
        "hero" if isMerged -> {
            (val bgColor, val contentColor, val trendColor, val borderColor, val iconBgColor, val iconColor) = rememberBentoCardColors(
                changePercentage = changeVal,
                hasItem = item != null,
                colorSchemeMode = colorSchemeMode,
                coloredCardsMode = coloredCardsMode,
                defaultBgColor = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.3f),
                defaultContentColor = MaterialTheme.colorScheme.onSurface,
                isHero = true
            )
            (val interactionSource, val isFocused, val scale, val borderWidth, val borderColor1 = borderColor) = rememberTvFocusState(
                isTv = isTv,
                focusedScale = 1.025f,
                focusedBorderWidth = adaptiveDp(2.5f),
                unfocusedBorderWidth = adaptiveDp(1f),
                unfocusedBorderColor = borderColor
            )

            Box(
                modifier = modifier
                    .fillMaxWidth()
                    .zIndex(if (isFocused) 5f else 0f)
                    .graphicsLayer {
                        scaleX = scale
                        scaleY = scale
                    }
                    .clip(RoundedCornerShape(adaptiveDp(32f)))
                    .background(bgColor)
                    .border(
                        borderWidth,
                        borderColor1,
                        RoundedCornerShape(adaptiveDp(32f))
                    )
                    .clickable(
                        interactionSource = interactionSource,
                        indication = ripple(bounded = true)
                    ) {
                        if (!isEditing) {
                            item?.let {
                                HapticUtils.vibrate(context, HapticType.LIGHT)
                                onClickItem(it)
                            }
                        }
                    }
                    .padding(
                        top = adaptiveDp(22f),
                        bottom = if (isTv) adaptiveDp(54f) else adaptiveDp(24f),
                        start = adaptiveDp(24f),
                        end = adaptiveDp(24f)
                    )
            ) {
                Column(
                    modifier = if (isTv) Modifier.fillMaxHeight() else Modifier,
                    verticalArrangement = if (isTv) Arrangement.SpaceBetween else Arrangement.Top
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.Top
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Box(
                                modifier = Modifier
                                    .size(adaptiveDp(52f))
                                    .clip(RoundedCornerShape(adaptiveDp(24f)))
                                    .background(iconBgColor),
                                contentAlignment = Alignment.Center
                            ) {
                                val iconVector = when (item?.symbol) {
                                    "EUR" -> Icons.Default.Euro
                                    "GOLD", "XAU", "ETH" -> Icons.Default.Paid
                                    "BTC" -> Icons.Default.CurrencyBitcoin
                                    else -> Icons.Default.AttachMoney
                                }
                                Icon(
                                    iconVector,
                                    contentDescription = null,
                                    tint = iconColor,
                                    modifier = Modifier.size(adaptiveDp(28f))
                                )
                            }
                            Spacer(modifier = Modifier.width(adaptiveDp(12f)))
                            Column {
                                val localizedTitle = getLocalizedTitle(
                                    item?.symbol ?: "USD",
                                    item?.title ?: "دلار آمریکا"
                                )
                                Text(
                                    localizedTitle,
                                    fontSize = adaptiveSp(22f),
                                    fontWeight = FontWeight.ExtraBold,
                                    color = contentColor,
                                    fontFamily = getFontFamilyForText()
                                )
                                Text(
                                    item?.symbol ?: "USD",
                                    fontSize = adaptiveSp(14f),
                                    fontWeight = FontWeight.Medium,
                                    color = contentColor.copy(alpha = 0.7f),
                                    fontFamily = getFontFamilyForText()
                                )
                            }
                        }
                        Box(
                            modifier = Modifier
                                .clip(RoundedCornerShape(adaptiveDp(24f)))
                                .background(trendColor.copy(alpha = 0.18f))
                                .padding(horizontal = adaptiveDp(12f), vertical = adaptiveDp(6f))
                        ) {
                            val percentStr =
                                if (item != null) formatPercent(changeVal, digitType) else "------"
                            AnimatedContent(
                                targetState = percentStr,
                                transitionSpec = {
                                    fadeIn(motionScheme.defaultEffectsSpec()).togetherWith(
                                        fadeOut(
                                            motionScheme.defaultEffectsSpec()
                                        )
                                    )
                                },
                                label = "PercentAnim"
                            ) { pStr ->
                                AutoResizingText(
                                    pStr,
                                    fontSize = adaptiveSp(13f),
                                    fontWeight = FontWeight.Bold,
                                    color = trendColor,
                                    fontFamily = getFontFamilyForText()
                                )
                            }
                        }
                    }

                    if (!isTv) Spacer(modifier = Modifier.height(adaptiveDp(20f)))

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.Start,
                        verticalAlignment = Alignment.Bottom
                    ) {
                        val formattedPrice = if (item != null) formatPrice(
                            item.currentPrice,
                            digitType,
                            item.symbol
                        ) else "------"
                        val unitStr = getAssetUnitLabel(context, item?.symbol)
                        AnimatedContent(
                            targetState = formattedPrice,
                            transitionSpec = {
                                fadeIn(motionScheme.defaultEffectsSpec()).togetherWith(
                                    fadeOut(
                                        motionScheme.defaultEffectsSpec()
                                    )
                                )
                            },
                            label = "PriceAnim",
                            modifier = Modifier
                                .alignByBaseline()
                                .weight(1f, fill = false)
                        ) { price ->
                            AutoResizingText(
                                price,
                                fontSize = adaptiveSp(46f),
                                fontWeight = FontWeight.Bold,
                                color = contentColor,
                                fontFamily = getFontFamilyForText()
                            )
                        }
                        Spacer(modifier = Modifier.width(adaptiveDp(6f)))
                        Text(
                            unitStr,
                            fontSize = adaptiveSp(17f),
                            fontWeight = FontWeight.Medium,
                            color = contentColor.copy(alpha = 0.7f),
                            modifier = Modifier.alignByBaseline(),
                            fontFamily = getFontFamilyForText()
                        )
                    }

                    if (isTv) Spacer(modifier = Modifier.height(adaptiveDp(8f)))
                }
            }
        }

        "small" if !isMerged -> {
            val iconStr = when (item?.symbol) {
                "EUR" -> "€"
                "GBP" -> "£"
                "GOLD" -> "ج"
                "BTC" -> "₿"
                "ETH" -> "Ξ"
                else -> item?.symbol?.take(1) ?: "$"
            }
            (val bgColor, val contentColor, val borderColor) = rememberBentoCardColors(
                changePercentage = changeVal,
                hasItem = item != null,
                colorSchemeMode = colorSchemeMode,
                coloredCardsMode = coloredCardsMode,
                defaultBgColor = MaterialTheme.colorScheme.surface,
                defaultContentColor = MaterialTheme.colorScheme.onBackground
            )
            (val interactionSource, val isFocused, val scale, val borderWidth, val borderColor1 = borderColor) = rememberTvFocusState(
                isTv = isTv,
                focusedScale = 1.03f,
                focusedBorderWidth = adaptiveDp(2.5f),
                unfocusedBorderWidth = adaptiveDp(1f),
                unfocusedBorderColor = borderColor
            )

            SmallCard(
                modifier = modifier
                    .fillMaxWidth()
                    .zIndex(if (isFocused) 5f else 0f)
                    .graphicsLayer {
                        scaleX = scale
                        scaleY = scale
                    }
                    .clip(RoundedCornerShape(adaptiveDp(28f)))
                    .clickable(
                        interactionSource = interactionSource,
                        indication = ripple(bounded = true)
                    ) {
                        if (!isEditing) {
                            item?.let {
                                HapticUtils.vibrate(context, HapticType.LIGHT)
                                onClickItem(it)
                            }
                        }
                    },
                icon = iconStr,
                value = if (item != null) formatPrice(
                    item.currentPrice,
                    digitType,
                    item.symbol
                ) else "------",
                trend = if (item != null) formatPercent(
                    item.changePercentage,
                    digitType
                ) else "------",
                trendColor = when {
                    isZeroChange -> if (isDark) Color.LightGray else Color.Gray
                    isGreen -> upColor
                    else -> downColor
                },
                backgroundColor = bgColor,
                contentColor = contentColor,
                borderColor = borderColor1,
                borderWidth = borderWidth
            )
        }

        else -> {
            val isEngCard = LocalLocale.current.platformLocale.language == "en"
            val unitLabel = getAssetUnitLabel(context, item?.symbol)
            (val bgColor, val contentColor, val trendColor, val borderColor) = rememberBentoCardColors(
                changePercentage = changeVal,
                hasItem = item != null,
                colorSchemeMode = colorSchemeMode,
                coloredCardsMode = coloredCardsMode,
                defaultBgColor = MaterialTheme.colorScheme.surface,
                defaultContentColor = MaterialTheme.colorScheme.onSurface
            )
            (val interactionSource, val isFocused, val scale, val borderWidth, val borderColor1 = borderColor) = rememberTvFocusState(
                isTv = isTv,
                focusedScale = 1.03f,
                focusedBorderWidth = adaptiveDp(2.5f),
                unfocusedBorderWidth = adaptiveDp(1f),
                unfocusedBorderColor = borderColor
            )

            SecondaryCard(
                modifier = modifier
                    .fillMaxWidth()
                    .zIndex(if (isFocused) 5f else 0f)
                    .graphicsLayer {
                        scaleX = scale
                        scaleY = scale
                    }
                    .clip(RoundedCornerShape(adaptiveDp(28f)))
                    .clickable(
                        interactionSource = interactionSource,
                        indication = ripple(bounded = true)
                    ) {
                        if (!isEditing) {
                            item?.let {
                                HapticUtils.vibrate(context, HapticType.LIGHT)
                                onClickItem(it)
                            }
                        }
                    },
                title = getLocalizedTitle(item?.symbol ?: "GOLD", item?.title ?: "سکه امامی"),
                subtitle = when (item?.symbol) {
                    "GOLD" -> if (isEngCard) "Emami Coin / New Design" else "سکه امامی / طرح جدید"
                    "XAU" -> if (isEngCard) "Gold Ounce / Global Price" else "انس طلا / قیمت جهانی"
                    else -> "${
                        getLocalizedTitle(
                            item?.symbol ?: "",
                            item?.title ?: ""
                        )
                    } / $unitLabel"
                },
                value = if (item != null) formatPrice(
                    item.currentPrice,
                    digitType,
                    item.symbol
                ) else "------",
                trend = if (item != null) (if (isZeroChange) "—" else if (changeVal >= 0) "↑" else "↓") else "------",
                trendColor = trendColor,
                backgroundColor = bgColor,
                contentColor = contentColor,
                borderColor = borderColor1,
                borderWidth = borderWidth
            )
        }
    }
}

@Composable
fun SecondaryCard(
    modifier: Modifier = Modifier,
    title: String,
    subtitle: String,
    value: String,
    trend: String,
    trendColor: Color,
    backgroundColor: Color,
    contentColor: Color = MaterialTheme.colorScheme.onPrimaryContainer,
    borderColor: Color = Color.Transparent,
    borderWidth: Dp = adaptiveDp(1f)
) {
    val isTv = isTvDevice()
    val motionScheme = MaterialTheme.motionScheme
    Box(
        modifier = modifier
            .clip(RoundedCornerShape(adaptiveDp(28f)))
            .background(backgroundColor)
            .border(borderWidth, borderColor, RoundedCornerShape(adaptiveDp(28f)))
            .padding(
                top = adaptiveDp(18f),
                bottom = if (isTv) adaptiveDp(44f) else adaptiveDp(22f),
                start = adaptiveDp(20f),
                end = adaptiveDp(20f)
            )
    ) {
        Column(
            modifier = if (isTv) Modifier.fillMaxHeight() else Modifier,
            verticalArrangement = if (isTv) Arrangement.SpaceBetween else Arrangement.Top
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Text(
                    title,
                    fontSize = adaptiveSp(14f),
                    fontWeight = FontWeight.Bold,
                    color = contentColor,
                    fontFamily = getFontFamilyForText()
                )
                AnimatedContent(
                    targetState = trend,
                    transitionSpec = {
                        fadeIn(motionScheme.defaultEffectsSpec()).togetherWith(fadeOut(motionScheme.defaultEffectsSpec()))
                    },
                    label = "TrendAnim"
                ) { trnd ->
                    AutoResizingText(
                        trnd,
                        fontSize = adaptiveSp(14f),
                        fontWeight = FontWeight.Black,
                        color = trendColor,
                        fontFamily = getFontFamilyForText(),
                        modifier = Modifier.weight(1f, fill = false)
                    )
                }
            }

            if (!isTv) Spacer(modifier = Modifier.height(adaptiveDp(18f)))

            Column {
                AnimatedContent(
                    targetState = value,
                    transitionSpec = {
                        fadeIn(motionScheme.defaultEffectsSpec()).togetherWith(fadeOut(motionScheme.defaultEffectsSpec()))
                    },
                    label = "ValueAnim"
                ) { valStr ->
                    AutoResizingText(
                        valStr,
                        fontSize = adaptiveSp(18f),
                        fontWeight = FontWeight.Bold,
                        color = contentColor,
                        fontFamily = getFontFamilyForText()
                    )
                }
                Spacer(modifier = Modifier.height(adaptiveDp(2f)))
                Text(
                    subtitle,
                    fontSize = adaptiveSp(11f),
                    fontWeight = FontWeight.Medium,
                    color = contentColor.copy(alpha = 0.7f),
                    fontFamily = getFontFamilyForText()
                )
            }

            if (isTv) Spacer(modifier = Modifier.height(adaptiveDp(6f)))
        }
    }
}

@Composable
fun SmallCard(
    modifier: Modifier = Modifier,
    icon: String,
    value: String,
    trend: String,
    trendColor: Color,
    backgroundColor: Color = MaterialTheme.colorScheme.surface,
    contentColor: Color = MaterialTheme.colorScheme.onBackground,
    borderColor: Color = MaterialTheme.colorScheme.outlineVariant,
    borderWidth: Dp = adaptiveDp(1f)
) {
    val isTv = isTvDevice()
    Box(
        modifier = modifier
            .clip(RoundedCornerShape(adaptiveDp(28f)))
            .background(backgroundColor)
            .border(borderWidth, borderColor, RoundedCornerShape(adaptiveDp(28f)))
            .padding(
                top = adaptiveDp(16f),
                bottom = if (isTv) adaptiveDp(42f) else adaptiveDp(20f),
                start = adaptiveDp(18f),
                end = adaptiveDp(18f)
            )
    ) {
        Column(
            modifier = if (isTv) Modifier.fillMaxHeight() else Modifier,
            verticalArrangement = if (isTv) Arrangement.SpaceBetween else Arrangement.Top
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Box(
                    modifier = Modifier
                        .size(adaptiveDp(28f))
                        .clip(CircleShape)
                        .background(MaterialTheme.colorScheme.surfaceVariant),
                    contentAlignment = Alignment.Center
                ) {
                    AutoResizingText(
                        icon,
                        fontSize = adaptiveSp(12f),
                        fontWeight = FontWeight.Bold,
                        color = contentColor,
                        fontFamily = getFontFamilyForText()
                    )
                }
                AutoResizingText(
                    trend,
                    fontSize = adaptiveSp(12f),
                    fontWeight = FontWeight.Bold,
                    color = trendColor,
                    fontFamily = getFontFamilyForText(),
                    modifier = Modifier.weight(1f, fill = false)
                )
            }
            if (!isTv) Spacer(modifier = Modifier.height(adaptiveDp(10f)))
            AutoResizingText(
                value,
                fontSize = adaptiveSp(15f),
                fontWeight = FontWeight.Bold,
                color = contentColor,
                fontFamily = getFontFamilyForText()
            )

            if (isTv) Spacer(modifier = Modifier.height(adaptiveDp(6f)))
        }
    }
}
