package com.mmdparsadev.cheghad.ui.home

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.CallMerge
import androidx.compose.material.icons.automirrored.filled.CallSplit
import androidx.compose.material.icons.filled.Palette
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.scale
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.zIndex
import com.mmdparsadev.cheghad.R
import com.mmdparsadev.cheghad.data.models.CurrencyItem
import com.mmdparsadev.cheghad.data.models.CurrencyType
import com.mmdparsadev.cheghad.ui.components.adaptiveDp
import com.mmdparsadev.cheghad.ui.components.adaptiveSp
import com.mmdparsadev.cheghad.ui.components.isTvDevice
import com.mmdparsadev.cheghad.ui.rememberTvFocusState
import com.mmdparsadev.cheghad.utils.getLocalizedTitle

data class HomeRowConfig(
    val id: Int,
    val isMerged: Boolean,
    val style: String,
    val isColored: Boolean
)

@Composable
internal fun BentoEditRowHeader(
    rowConfig: HomeRowConfig,
    isTv: Boolean,
    onToggleColor: () -> Unit,
    onToggleMerge: () -> Unit
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = adaptiveDp(4f), vertical = adaptiveDp(2f)),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Text(
            text = stringResource(
                id = when (rowConfig.id) {
                    1 -> R.string.first_row_customize
                    2 -> R.string.second_row_customize
                    else -> R.string.third_row_customize
                }
            ),
            style = MaterialTheme.typography.labelMedium,
            color = MaterialTheme.colorScheme.primary,
            fontWeight = FontWeight.Bold
        )

        Row(
            horizontalArrangement = Arrangement.spacedBy(adaptiveDp(8f)),
            verticalAlignment = Alignment.CenterVertically
        ) {
            (val interactionSource1 = interactionSource, val isFocused1 = isFocused, val scale1 = scale, val borderWidth1 = borderWidth, val borderColor1 = borderColor) = rememberTvFocusState(
                isTv = isTv,
                focusedScale = 1.06f,
                focusedBorderWidth = 2.dp,
                unfocusedBorderWidth = 0.dp,
                unfocusedBorderColor = Color.Transparent
            )
            Surface(
                onClick = onToggleColor,
                interactionSource = interactionSource1,
                shape = RoundedCornerShape(10.dp),
                color = if (isFocused1) MaterialTheme.colorScheme.primaryContainer else Color.Transparent,
                border = if (isFocused1) BorderStroke(
                    borderWidth1,
                    borderColor1
                ) else null,
                modifier = Modifier
                    .height(if (isTv) 32.dp else adaptiveDp(28f))
                    .scale(scale1)
            ) {
                Row(
                    modifier = Modifier.padding(
                        horizontal = adaptiveDp(8f),
                        vertical = adaptiveDp(4f)
                    ),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Icon(
                        imageVector = Icons.Default.Palette,
                        contentDescription = null,
                        modifier = Modifier.size(adaptiveDp(16f)),
                        tint = if (rowConfig.isColored) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.outline
                    )
                    Spacer(modifier = Modifier.width(adaptiveDp(4f)))
                    Text(
                        text = stringResource(if (rowConfig.isColored) R.string.colorful_customize else R.string.not_colorful_customize),
                        fontSize = adaptiveSp(11f),
                        fontWeight = FontWeight.Bold,
                        color = if (rowConfig.isColored) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }

            (val interactionSource, val isFocused, val scale, val borderWidth, val borderColor) = rememberTvFocusState(
                isTv = isTv,
                focusedScale = 1.06f,
                focusedBorderWidth = 2.dp,
                unfocusedBorderWidth = 0.dp,
                unfocusedBorderColor = Color.Transparent
            )
            Surface(
                onClick = onToggleMerge,
                interactionSource = interactionSource,
                shape = RoundedCornerShape(10.dp),
                color = if (isFocused) MaterialTheme.colorScheme.primaryContainer else Color.Transparent,
                border = if (isFocused) BorderStroke(
                    borderWidth,
                    borderColor
                ) else null,
                modifier = Modifier
                    .height(if (isTv) 32.dp else adaptiveDp(28f))
                    .scale(scale)
            ) {
                Row(
                    modifier = Modifier.padding(
                        horizontal = adaptiveDp(8f),
                        vertical = adaptiveDp(4f)
                    ),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Icon(
                        imageVector = if (rowConfig.isMerged) Icons.AutoMirrored.Filled.CallSplit else Icons.AutoMirrored.Filled.CallMerge,
                        contentDescription = null,
                        modifier = Modifier.size(adaptiveDp(16f)),
                        tint = MaterialTheme.colorScheme.primary
                    )
                    Spacer(modifier = Modifier.width(adaptiveDp(4f)))
                    Text(
                        text = stringResource(if (rowConfig.isMerged) R.string.integration_customize else R.string.separation_customize),
                        fontSize = adaptiveSp(11f),
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.primary
                    )
                }
            }
        }
    }
}

@Composable
internal fun ReplaceHomeSlotDialog(
    availableItems: List<CurrencyItem>,
    onSelect: (CurrencyItem) -> Unit,
    onDismiss: () -> Unit
) {
    val isTv = isTvDevice()
    (val interactionSource1 = interactionSource, val isFocused1 = isFocused, val scale1 = scale, val borderWidth1 = borderWidth, val borderColor1 = borderColor) = rememberTvFocusState(
        isTv = isTv,
        focusedScale = 1.06f,
        focusedBorderWidth = 2.dp,
        unfocusedBorderWidth = 0.dp,
        unfocusedBorderColor = Color.Transparent
    )
    AlertDialog(
        onDismissRequest = onDismiss,
        modifier = if (isTv) Modifier.widthIn(max = 520.dp) else Modifier,
        title = {
            Text(
                text = stringResource(R.string.replace_hero_title),
                fontSize = adaptiveSp(18f),
                fontWeight = FontWeight.Bold,
                modifier = Modifier.fillMaxWidth()
            )
        },
        text = {
            if (availableItems.isEmpty()) {
                Text(
                    text = stringResource(R.string.no_new_options),
                    fontSize = adaptiveSp(14f),
                    modifier = Modifier.fillMaxWidth()
                )
            } else {
                LazyColumn(
                    modifier = Modifier
                        .fillMaxWidth()
                        .heightIn(max = if (isTv) 320.dp else adaptiveDp(280f)),
                    contentPadding = PaddingValues(vertical = 4.dp),
                    verticalArrangement = Arrangement.spacedBy(adaptiveDp(8f))
                ) {
                    items(availableItems) { item ->
                        (val interactionSource, val isFocused, val scale, val borderWidth, val borderColor) = rememberTvFocusState(
                            isTv = isTv,
                            focusedScale = 1.02f,
                            focusedBorderWidth = 2.dp,
                            unfocusedBorderWidth = 1.dp,
                            unfocusedBorderColor = Color.Transparent
                        )
                        Card(
                            colors = CardDefaults.cardColors(
                                containerColor = if (isFocused) {
                                    MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.6f)
                                } else {
                                    MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.5f)
                                }
                            ),
                            border = if (isFocused) BorderStroke(
                                borderWidth,
                                borderColor
                            ) else null,
                            shape = RoundedCornerShape(adaptiveDp(12f)),
                            modifier = Modifier
                                .fillMaxWidth()
                                .zIndex(if (isFocused) 2f else 0f)
                                .scale(scale)
                                .clickable(
                                    interactionSource = interactionSource,
                                    indication = null,
                                    onClick = { onSelect(item) }
                                )
                        ) {
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(adaptiveDp(12f)),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Text(
                                    text = item.symbol,
                                    fontSize = adaptiveSp(12f),
                                    fontWeight = FontWeight.SemiBold,
                                    color = MaterialTheme.colorScheme.primary
                                )
                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(adaptiveDp(8f))
                                ) {
                                    Text(
                                        text = getLocalizedTitle(item.symbol, item.title),
                                        fontSize = adaptiveSp(14f),
                                        fontWeight = FontWeight.Medium,
                                        color = MaterialTheme.colorScheme.onSurface
                                    )
                                    Text(
                                        text = when (item.category) {
                                            CurrencyType.Crypto -> "🪙"
                                            CurrencyType.GoldAndCoin -> "🥇"
                                            else -> "💵"
                                        },
                                        fontSize = adaptiveSp(16f)
                                    )
                                }
                            }
                        }
                    }
                }
            }
        },
        confirmButton = {
            TextButton(
                onClick = onDismiss,
                interactionSource = interactionSource1,
                border = if (isFocused1) BorderStroke(
                    borderWidth1,
                    borderColor1
                ) else null,
                modifier = Modifier.scale(scale1)
            ) {
                Text(stringResource(R.string.cancel), color = MaterialTheme.colorScheme.error)
            }
        }
    )
}
