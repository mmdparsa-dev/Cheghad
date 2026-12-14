package com.mmdparsadev.cheghad.ui.technical

import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.animation.expandVertically
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.shrinkVertically
import androidx.compose.animation.slideInHorizontally
import androidx.compose.animation.slideOutHorizontally
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsFocusedAsState
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.TrendingDown
import androidx.compose.material.icons.automirrored.filled.TrendingUp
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
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.zIndex
import com.mmdparsadev.cheghad.R
import com.mmdparsadev.cheghad.data.models.CurrencyItem
import com.mmdparsadev.cheghad.data.models.EmaAssetAnalysis
import com.mmdparsadev.cheghad.data.models.EmaTouchStatus
import com.mmdparsadev.cheghad.ui.theme.getFontFamilyForText
import com.mmdparsadev.cheghad.utils.getAssetUnitLabel
import kotlin.math.abs

@Composable
internal fun TechnicalCarouselsPanel(
    visible: Boolean,
    selectedCarouselTab: Int,
    onTabSelected: (Int) -> Unit,
    currenciesList: List<CurrencyItem>,
    goldList: List<CurrencyItem>,
    cryptoList: List<CurrencyItem>,
    commoditiesList: List<CurrencyItem>,
    emaAnalyses: List<EmaAssetAnalysis>,
    selectedSymbol: String,
    digitType: String,
    isTv: Boolean,
    onSelectCurrency: (CurrencyItem) -> Unit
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
        Surface(
            modifier = Modifier.fillMaxWidth(),
            color = MaterialTheme.colorScheme.surfaceContainer,
            tonalElevation = 3.dp,
            shadowElevation = 6.dp
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(vertical = 4.dp)
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .horizontalScroll(rememberScrollState())
                        .padding(horizontal = 8.dp, vertical = if (isTv) 5.dp else 2.dp),
                    horizontalArrangement = Arrangement.spacedBy(if (isTv) 6.dp else 4.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    val tabs = listOf(
                        stringResource(R.string.tech_tab_currencies),
                        stringResource(R.string.tech_tab_gold),
                        stringResource(R.string.tech_tab_crypto),
                        stringResource(R.string.tech_tab_commodities),
                        stringResource(R.string.tech_tab_ema_status)
                    )
                    tabs.forEachIndexed { index, tabTitle ->
                        val isTabSelected = selectedCarouselTab == index
                        val tabInteraction = remember { MutableInteractionSource() }
                        val isTabFocused by tabInteraction.collectIsFocusedAsState()
                        val tabScale by animateFloatAsState(
                            targetValue = if (isTv && isTabFocused) 1.08f else 1.0f,
                            label = "tabScale"
                        )

                        Surface(
                            onClick = { onTabSelected(index) },
                            interactionSource = tabInteraction,
                            shape = RoundedCornerShape(12.dp),
                            color = when {
                                isTv && isTabFocused -> MaterialTheme.colorScheme.primaryContainer
                                isTabSelected -> {
                                    if (index == 4) Color(0xFFFFB300).copy(alpha = 0.25f)
                                    else MaterialTheme.colorScheme.primaryContainer
                                }

                                else -> MaterialTheme.colorScheme.surfaceContainerLow
                            },
                            border = BorderStroke(
                                if (isTv && isTabFocused) 2.5.dp else 1.dp,
                                when {
                                    isTv && isTabFocused -> MaterialTheme.colorScheme.primary
                                    isTabSelected -> {
                                        if (index == 4) Color(0xFFFFB300)
                                        else MaterialTheme.colorScheme.primary
                                    }

                                    else -> MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.3f)
                                }
                            ),
                            modifier = Modifier
                                .height(if (isTv) 36.dp else 28.dp)
                                .zIndex(if (isTv && isTabFocused) 1f else 0f)
                                .scale(tabScale)
                        ) {
                            Box(
                                modifier = Modifier.padding(horizontal = if (isTv) 14.dp else 10.dp),
                                contentAlignment = Alignment.Center
                            ) {
                                Text(
                                    text = tabTitle,
                                    fontSize = if (isTv) 13.sp else 11.sp,
                                    fontWeight = if (isTabSelected) FontWeight.Bold else FontWeight.Medium,
                                    color = if (isTabSelected || (isTv && isTabFocused)) {
                                        if (index == 4) Color(0xFFFFB300)
                                        else MaterialTheme.colorScheme.onPrimaryContainer
                                    } else {
                                        MaterialTheme.colorScheme.onSurfaceVariant
                                    },
                                    fontFamily = getFontFamilyForText(tabTitle)
                                )
                            }
                        }
                    }
                }

                AnimatedContent(
                    targetState = selectedCarouselTab,
                    transitionSpec = {
                        val isForward = targetState > initialState
                        (slideInHorizontally(
                            animationSpec = tween(
                                320,
                                easing = FastOutSlowInEasing
                            )
                        ) { width -> if (isForward) width / 2 else -width / 2 } +
                                fadeIn(animationSpec = tween(320)))
                            .togetherWith(
                                slideOutHorizontally(
                                    animationSpec = tween(
                                        260,
                                        easing = FastOutSlowInEasing
                                    )
                                ) { width -> if (isForward) -width / 2 else width / 2 } +
                                        fadeOut(animationSpec = tween(200))
                            )
                    },
                    label = "carouselSwitchAnim"
                ) { tabIndex ->
                    when (tabIndex) {
                        0 -> CarouselSection(
                            currenciesList,
                            selectedSymbol,
                            digitType,
                            isTv,
                            onSelectCurrency
                        )

                        1 -> CarouselSection(
                            goldList,
                            selectedSymbol,
                            digitType,
                            isTv,
                            onSelectCurrency
                        )

                        2 -> CarouselSection(
                            cryptoList,
                            selectedSymbol,
                            digitType,
                            isTv,
                            onSelectCurrency
                        )

                        3 -> CarouselSection(
                            commoditiesList,
                            selectedSymbol,
                            digitType,
                            isTv,
                            onSelectCurrency
                        )

                        4 -> EmaTouchCarouselSection(
                            emaAnalyses,
                            selectedSymbol,
                            digitType,
                            isTv,
                            onSelectCurrency
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun CarouselSection(
    items: List<CurrencyItem>,
    selectedSymbol: String,
    digitType: String,
    isTv: Boolean = false,
    onSelect: (CurrencyItem) -> Unit
) {
    val context = LocalContext.current
    LazyRow(
        contentPadding = PaddingValues(horizontal = if (isTv) 16.dp else 12.dp, vertical = 4.dp),
        horizontalArrangement = Arrangement.spacedBy(if (isTv) 12.dp else 8.dp)
    ) {
        items(items, key = { it.symbol }) { item ->
            val isSelected = item.symbol == selectedSymbol
            val interactionSource = remember { MutableInteractionSource() }
            val isFocused by interactionSource.collectIsFocusedAsState()
            val cardScale by animateFloatAsState(
                targetValue = if (isTv && isFocused) 1.06f else 1.0f,
                label = "carouselCardScale"
            )
            val upColor = Color(0xFF00C853)
            val downColor = Color(0xFFFF3D00)

            Surface(
                onClick = { onSelect(item) },
                interactionSource = interactionSource,
                shape = RoundedCornerShape(16.dp),
                color = if (isSelected || (isTv && isFocused)) {
                    MaterialTheme.colorScheme.primaryContainer
                } else {
                    MaterialTheme.colorScheme.surfaceContainerLow
                },
                border = BorderStroke(
                    if (isTv && isFocused) 2.5.dp else 1.2.dp,
                    if (isSelected || (isTv && isFocused)) {
                        MaterialTheme.colorScheme.primary
                    } else {
                        MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.35f)
                    }
                ),
                modifier = Modifier
                    .width(if (isTv) 165.dp else 135.dp)
                    .scale(cardScale)
            ) {
                Column(
                    modifier = Modifier.padding(
                        horizontal = if (isTv) 12.dp else 10.dp,
                        vertical = if (isTv) 10.dp else 8.dp
                    )
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = item.symbol,
                            fontSize = if (isTv) 14.sp else 12.sp,
                            fontWeight = FontWeight.ExtraBold,
                            color = if (isSelected || (isTv && isFocused)) MaterialTheme.colorScheme.onPrimaryContainer else MaterialTheme.colorScheme.onSurface
                        )
                        AnimatedPercentageText(
                            percentage = item.changePercentage,
                            digitType = digitType,
                            fontSize = if (isTv) 12.sp else 10.sp,
                            fontWeight = FontWeight.Bold,
                            upColor = upColor,
                            downColor = downColor
                        )
                    }
                    Spacer(modifier = Modifier.height(4.dp))
                    val itemUnitSuffix = " ${getAssetUnitLabel(context, item.symbol)}"
                    AnimatedPriceText(
                        price = item.currentPrice,
                        symbol = item.symbol,
                        digitType = digitType,
                        suffix = itemUnitSuffix,
                        fontSize = if (isTv) 14.sp else 12.sp,
                        fontWeight = FontWeight.Bold,
                        defaultColor = if (isSelected || (isTv && isFocused)) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }
        }
    }
}

@Composable
private fun EmaTouchCarouselSection(
    analyses: List<EmaAssetAnalysis>,
    selectedSymbol: String,
    digitType: String,
    isTv: Boolean = false,
    onSelect: (CurrencyItem) -> Unit
) {
    val context = LocalContext.current
    val sortedAnalyses = remember(analyses) {
        analyses
            .filter { it.status != EmaTouchStatus.NONE }
            .sortedWith(
                compareBy<EmaAssetAnalysis> {
                    when (it.status) {
                        EmaTouchStatus.TOUCHED_FROM_ABOVE, EmaTouchStatus.TOUCHED_FROM_BELOW -> 0
                        else -> 1
                    }
                }.thenBy { abs(it.distancePercentage) }
            )
    }

    LazyRow(
        contentPadding = PaddingValues(horizontal = if (isTv) 16.dp else 12.dp),
        horizontalArrangement = Arrangement.spacedBy(if (isTv) 14.dp else 10.dp)
    ) {
        items(sortedAnalyses, key = { it.currencyItem.symbol }) { analysis ->
            val isSelected = analysis.currencyItem.symbol == selectedSymbol
            val interactionSource = remember { MutableInteractionSource() }
            val isFocused by interactionSource.collectIsFocusedAsState()
            val cardScale by animateFloatAsState(
                targetValue = if (isTv && isFocused) 1.06f else 1.0f,
                label = "emaCardScale"
            )

            val (cardBgColor, borderColor, statusBadge, statusIcon, statusColor) = when (analysis.status) {
                EmaTouchStatus.TOUCHED_FROM_ABOVE -> {
                    Tuple5(
                        Color(0x38FF5252),
                        Color(0xFFFF5252),
                        stringResource(R.string.tech_ema_touched_above),
                        Icons.AutoMirrored.Filled.TrendingDown,
                        Color(0xFFFF1744)
                    )
                }

                EmaTouchStatus.TOUCHED_FROM_BELOW -> {
                    Tuple5(
                        Color(0x384CAF50),
                        Color(0xFF4CAF50),
                        stringResource(R.string.tech_ema_touched_below),
                        Icons.AutoMirrored.Filled.TrendingUp,
                        Color(0xFF00C853)
                    )
                }

                EmaTouchStatus.ABOVE_EMA -> {
                    Tuple5(
                        MaterialTheme.colorScheme.surfaceContainerLow,
                        MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.4f),
                        stringResource(R.string.tech_ema_above),
                        Icons.AutoMirrored.Filled.TrendingUp,
                        Color(0xFF4CAF50)
                    )
                }

                EmaTouchStatus.BELOW_EMA, EmaTouchStatus.NONE -> {
                    Tuple5(
                        MaterialTheme.colorScheme.surfaceContainerLow,
                        MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.4f),
                        stringResource(R.string.tech_ema_below),
                        Icons.AutoMirrored.Filled.TrendingDown,
                        Color(0xFFFF5252)
                    )
                }
            }

            Surface(
                onClick = { onSelect(analysis.currencyItem) },
                interactionSource = interactionSource,
                shape = RoundedCornerShape(18.dp),
                color = if (isTv && isFocused) MaterialTheme.colorScheme.primaryContainer else cardBgColor,
                border = BorderStroke(
                    if (isTv && isFocused) 2.5.dp else if (isSelected) 2.dp else 1.2.dp,
                    if (isTv && isFocused || isSelected) MaterialTheme.colorScheme.primary else borderColor
                ),
                modifier = Modifier
                    .width(if (isTv) 210.dp else 185.dp)
                    .scale(cardScale)
            ) {
                Column(modifier = Modifier.padding(if (isTv) 14.dp else 12.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = analysis.currencyItem.symbol,
                            fontSize = if (isTv) 15.sp else 13.sp,
                            fontWeight = FontWeight.ExtraBold,
                            color = MaterialTheme.colorScheme.onSurface
                        )
                        Surface(
                            shape = RoundedCornerShape(8.dp),
                            color = statusColor.copy(alpha = 0.15f)
                        ) {
                            Row(
                                modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Icon(
                                    imageVector = statusIcon,
                                    contentDescription = null,
                                    tint = statusColor,
                                    modifier = Modifier.size(if (isTv) 14.dp else 12.dp)
                                )
                                Spacer(modifier = Modifier.width(2.dp))
                                AnimatedPercentageText(
                                    percentage = analysis.distancePercentage,
                                    digitType = digitType,
                                    fontSize = if (isTv) 12.sp else 10.sp,
                                    fontWeight = FontWeight.Bold,
                                    upColor = statusColor,
                                    downColor = statusColor
                                )
                            }
                        }
                    }

                    Spacer(modifier = Modifier.height(6.dp))

                    val itemUnitSuffix =
                        " ${getAssetUnitLabel(context, analysis.currencyItem.symbol)}"
                    AnimatedPriceText(
                        price = analysis.currentPrice,
                        symbol = analysis.currencyItem.symbol,
                        digitType = digitType,
                        suffix = itemUnitSuffix,
                        fontSize = if (isTv) 15.sp else 13.sp,
                        fontWeight = FontWeight.Bold,
                        defaultColor = MaterialTheme.colorScheme.onSurface
                    )

                    Spacer(modifier = Modifier.height(4.dp))

                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Text(
                            text = "EMA: ",
                            fontSize = if (isTv) 12.sp else 10.sp,
                            color = Color(0xFFFFB300),
                            fontWeight = FontWeight.SemiBold
                        )
                        AnimatedPriceText(
                            price = analysis.ema200,
                            symbol = analysis.currencyItem.symbol,
                            digitType = digitType,
                            fontSize = if (isTv) 12.sp else 10.sp,
                            fontWeight = FontWeight.SemiBold,
                            defaultColor = Color(0xFFFFB300)
                        )
                    }

                    Spacer(modifier = Modifier.height(4.dp))

                    Text(
                        text = statusBadge,
                        fontSize = if (isTv) 11.sp else 9.sp,
                        fontWeight = FontWeight.Bold,
                        color = statusColor,
                        fontFamily = getFontFamilyForText(statusBadge)
                    )
                }
            }
        }
    }
}

private data class Tuple5<A, B, C, D, E>(
    val a: A,
    val b: B,
    val c: C,
    val d: D,
    val e: E
)
