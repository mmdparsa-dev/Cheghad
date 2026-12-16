package com.mmdparsadev.cheghad.ui.calculator

import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInVertically
import androidx.compose.animation.slideOutVertically
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.focusable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material3.FilledTonalIconButton
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButtonDefaults
import androidx.compose.material3.ListItemDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.SegmentedListItem
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.scale
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.zIndex
import com.mmdparsadev.cheghad.R
import com.mmdparsadev.cheghad.data.models.CurrencyItem
import com.mmdparsadev.cheghad.ui.components.adaptiveDp
import com.mmdparsadev.cheghad.ui.components.isTvDevice
import com.mmdparsadev.cheghad.ui.rememberTvFocusState
import com.mmdparsadev.cheghad.utils.getLocalizedTitle

@Composable
internal fun CalculatorTotalValueSegmentedItem(
    totalToman: Double,
    digitType: String,
    isTv: Boolean,
    onSaveClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    (val interactionSource, val isFocused, val scale, val borderWidth, val borderColor) = rememberTvFocusState(
        isTv = isTv,
        focusedScale = 1.12f,
        focusedBorderWidth = 2.dp,
        unfocusedBorderWidth = 0.dp,
        focusedBorderColor = MaterialTheme.colorScheme.onPrimary,
        unfocusedBorderColor = Color.Transparent
    )

    SegmentedListItem(
        shapes = ListItemDefaults.segmentedShapes(index = 0, count = 1),
        colors = ListItemDefaults.segmentedColors(
            containerColor = MaterialTheme.colorScheme.primary,
            contentColor = MaterialTheme.colorScheme.onPrimary,
            overlineContentColor = MaterialTheme.colorScheme.onPrimary.copy(alpha = 0.85f),
            trailingContentColor = MaterialTheme.colorScheme.onPrimary
        ),
        contentPadding = PaddingValues(horizontal = 20.dp, vertical = 18.dp),
        modifier = modifier.fillMaxWidth(),
        overlineContent = {
            Text(
                text = stringResource(R.string.calc_total_value),
                fontSize = 12.sp
            )
        },
        trailingContent = {
            FilledTonalIconButton(
                onClick = onSaveClick,
                interactionSource = interactionSource,
                colors = IconButtonDefaults.filledTonalIconButtonColors(
                    containerColor = MaterialTheme.colorScheme.onPrimary.copy(
                        alpha = if (isFocused) 0.4f else 0.2f
                    ),
                    contentColor = MaterialTheme.colorScheme.onPrimary
                ),
                modifier = Modifier
                    .scale(scale)
                    .then(
                        if (isFocused) {
                            Modifier.border(
                                borderWidth,
                                borderColor,
                                CircleShape
                            )
                        } else {
                            Modifier
                        }
                    )
            ) {
                Icon(Icons.Default.Add, contentDescription = "Save")
            }
        }
    ) {
        AnimatedContent(
            targetState = totalToman,
            transitionSpec = {
                (slideInVertically { it } + fadeIn()).togetherWith(
                    slideOutVertically { -it } + fadeOut()
                )
            },
            label = "ResultAnimation"
        ) { value ->
            Text(
                text = formatCalculatorToman(
                    value,
                    digitType,
                    stringResource(R.string.currency_toman)
                ),
                fontSize = 22.sp,
                fontWeight = FontWeight.ExtraBold
            )
        }
    }
}

@Composable
internal fun CalculatorEquivalentsSegmentedList(
    convertibleItems: List<CurrencyItem>,
    usdTomanRate: Double,
    tomanEntered: Double,
    isTomanOverflow: Boolean,
    digitType: String,
    modifier: Modifier = Modifier,
    isTv: Boolean = isTvDevice()
) {
    Column(
        modifier = modifier.fillMaxWidth(),
        verticalArrangement = Arrangement.spacedBy(ListItemDefaults.SegmentedGap)
    ) {
        convertibleItems.forEachIndexed { index, item ->
            val itemTomanPrice = resolveTomanUnitPrice(item, usdTomanRate)
            val calculatedAmount =
                if (itemTomanPrice > 0.0) tomanEntered / itemTomanPrice else 0.0
            val itemShapes = ListItemDefaults.segmentedShapes(
                index = index,
                count = convertibleItems.size
            )
            (val interactionSource, val isFocused, val scale, val borderWidth, val borderColor) = rememberTvFocusState(
                isTv = isTv,
                focusedScale = 1.015f,
                focusedBorderWidth = adaptiveDp(2f),
                unfocusedBorderWidth = 0.dp,
                unfocusedBorderColor = Color.Transparent
            )
            val itemModifier = Modifier
                .fillMaxWidth()
                .then(
                    if (isTv) {
                        Modifier
                            .zIndex(if (isFocused) 2f else 0f)
                            .scale(scale)
                            .focusable(interactionSource = interactionSource)
                            .then(
                                if (isFocused) {
                                    Modifier.border(
                                        borderWidth,
                                        borderColor,
                                        itemShapes.focusedShape
                                    )
                                } else {
                                    Modifier
                                }
                            )
                    } else {
                        Modifier
                    }
                )

            SegmentedListItem(
                shapes = itemShapes,
                colors = ListItemDefaults.segmentedColors(
                    containerColor = if (isFocused) {
                        MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.35f)
                    } else {
                        MaterialTheme.colorScheme.surfaceContainerLow
                    },
                    contentColor = MaterialTheme.colorScheme.onSurface,
                    trailingContentColor = MaterialTheme.colorScheme.primary
                ),
                modifier = itemModifier,
                leadingContent = {
                    Box(
                        modifier = Modifier
                            .size(30.dp)
                            .clip(CircleShape)
                            .background(MaterialTheme.colorScheme.secondaryContainer),
                        contentAlignment = Alignment.Center
                    ) {
                        Text(
                            text = item.symbol.take(3),
                            fontSize = 9.sp,
                            fontWeight = FontWeight.Bold,
                            color = MaterialTheme.colorScheme.onSecondaryContainer
                        )
                    }
                },
                trailingContent = {
                    AnimatedContent(
                        targetState = calculatedAmount,
                        transitionSpec = {
                            (slideInVertically { it } + fadeIn()).togetherWith(
                                slideOutVertically { -it } + fadeOut()
                            )
                        },
                        label = "EquivalentAnimation"
                    ) { amount ->
                        Text(
                            text = formatCalculatorAssetAmount(
                                amount,
                                item.symbol,
                                digitType,
                                isTomanOverflow
                            ),
                            fontWeight = FontWeight.Bold,
                            fontSize = 15.sp,
                            color = MaterialTheme.colorScheme.primary
                        )
                    }
                }
            ) {
                Text(
                    text = getLocalizedTitle(item.symbol, item.title),
                    fontWeight = FontWeight.SemiBold,
                    fontSize = 14.sp
                )
            }
        }
    }
}
