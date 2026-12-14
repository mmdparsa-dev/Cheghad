package com.mmdparsadev.cheghad.ui.settings

import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.CandlestickChart
import androidx.compose.material.icons.filled.Check
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.zIndex
import com.mmdparsadev.cheghad.R
import com.mmdparsadev.cheghad.ui.components.adaptiveDp
import com.mmdparsadev.cheghad.ui.components.adaptiveSp
import com.mmdparsadev.cheghad.ui.components.isTvDevice
import com.mmdparsadev.cheghad.ui.rememberTvFocusState
import com.mmdparsadev.cheghad.utils.HapticType
import com.mmdparsadev.cheghad.utils.HapticUtils
import com.mmdparsadev.cheghad.utils.parseHexColor

private val bullishPalette = listOf(
    "#00C853" to R.string.candle_color_classic_green,
    "#26A69A" to R.string.candle_color_mint_green,
    "#00E676" to R.string.candle_color_neon_green,
    "#00BCD4" to R.string.candle_color_cyan,
    "#2196F3" to R.string.candle_color_blue,
    "#FFD600" to R.string.candle_color_gold,
    "#FFFFFF" to R.string.candle_color_white
)

private val bearishPalette = listOf(
    "#FF3D00" to R.string.candle_color_classic_red,
    "#EF5350" to R.string.candle_color_coral,
    "#FF1744" to R.string.candle_color_crimson,
    "#FF6D00" to R.string.candle_color_vivid_orange,
    "#9C27B0" to R.string.candle_color_purple,
    "#78909C" to R.string.candle_color_blue_grey,
    "#37474F" to R.string.candle_color_charcoal
)

@Composable
fun CandleColorSettingsCard(
    candleBullishColor: String,
    onCandleBullishColorSelected: (String) -> Unit,
    candleBearishColor: String,
    onCandleBearishColorSelected: (String) -> Unit,
    onOpenCustomColorPicker: (isBullish: Boolean, initialHex: String) -> Unit
) {
    val parsedBullishColor = parseHexColor(candleBullishColor, Color(0xFF00C853))
    val parsedBearishColor = parseHexColor(candleBearishColor, Color(0xFFFF3D00))

    SettingsCard(
        title = stringResource(R.string.settings_candle_colors_title),
        icon = Icons.Default.CandlestickChart
    ) {
        Card(
            modifier = Modifier
                .fillMaxWidth()
                .padding(bottom = adaptiveDp(14f)),
            shape = RoundedCornerShape(adaptiveDp(18f)),
            colors = CardDefaults.cardColors(
                containerColor = MaterialTheme.colorScheme.surfaceVariant.copy(
                    alpha = 0.35f
                )
            )
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(adaptiveDp(12f)),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                Text(
                    text = stringResource(R.string.settings_candle_preview_label),
                    fontSize = adaptiveSp(11f),
                    fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    modifier = Modifier.padding(bottom = adaptiveDp(8f))
                )
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(adaptiveDp(64f))
                        .clip(RoundedCornerShape(adaptiveDp(12f)))
                        .background(Color(0xFF131722))
                        .padding(horizontal = adaptiveDp(24f)),
                    horizontalArrangement = Arrangement.SpaceEvenly,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    CandlePreviewItem(
                        color = parsedBullishColor,
                        label = stringResource(R.string.settings_candle_preview_bullish),
                        bodyTopFraction = 0.25f,
                        bodyHeightFraction = 0.48f
                    )
                    CandlePreviewItem(
                        color = parsedBearishColor,
                        label = stringResource(R.string.settings_candle_preview_bearish),
                        bodyTopFraction = 0.20f,
                        bodyHeightFraction = 0.54f
                    )
                }
            }
        }

        CandleColorPaletteRow(
            label = stringResource(R.string.settings_candle_bullish_label),
            palette = bullishPalette,
            selectedHex = candleBullishColor,
            parsedSelectedColor = parsedBullishColor,
            onColorSelected = onCandleBullishColorSelected,
            onOpenCustom = { onOpenCustomColorPicker(true, candleBullishColor) }
        )

        Spacer(modifier = Modifier.height(adaptiveDp(14f)))

        CandleColorPaletteRow(
            label = stringResource(R.string.settings_candle_bearish_label),
            palette = bearishPalette,
            selectedHex = candleBearishColor,
            parsedSelectedColor = parsedBearishColor,
            onColorSelected = onCandleBearishColorSelected,
            onOpenCustom = { onOpenCustomColorPicker(false, candleBearishColor) }
        )
    }
}

@Composable
private fun CandlePreviewItem(
    color: Color,
    label: String,
    bodyTopFraction: Float,
    bodyHeightFraction: Float
) {
    Column(horizontalAlignment = Alignment.CenterHorizontally) {
        Canvas(modifier = Modifier.size(width = adaptiveDp(20f), height = adaptiveDp(40f))) {
            val w = size.width
            val h = size.height
            val cX = w / 2f
            drawLine(
                color = color,
                start = Offset(cX, 2f),
                end = Offset(cX, h - 2f),
                strokeWidth = 2.dp.toPx()
            )
            drawRect(
                color = color,
                topLeft = Offset(2f, h * bodyTopFraction),
                size = Size(w - 4f, h * bodyHeightFraction)
            )
        }
        Spacer(modifier = Modifier.height(adaptiveDp(2f)))
        Text(label, fontSize = adaptiveSp(9f), fontWeight = FontWeight.Bold, color = color)
    }
}

@Composable
private fun CandleColorPaletteRow(
    label: String,
    palette: List<Pair<String, Int>>,
    selectedHex: String,
    parsedSelectedColor: Color,
    onColorSelected: (String) -> Unit,
    onOpenCustom: () -> Unit
) {
    val context = LocalContext.current
    val isTv = isTvDevice()
    Text(
        text = label,
        fontSize = adaptiveSp(12f),
        fontWeight = FontWeight.Medium,
        color = MaterialTheme.colorScheme.onSurfaceVariant,
        modifier = Modifier.padding(bottom = adaptiveDp(8f))
    )

    Row(
        modifier = Modifier
            .fillMaxWidth()
            .horizontalScroll(rememberScrollState()),
        horizontalArrangement = Arrangement.spacedBy(adaptiveDp(10f)),
        verticalAlignment = Alignment.CenterVertically
    ) {
        palette.forEach { (hex, nameRes) ->
            val isSelected = selectedHex.equals(hex, ignoreCase = true)
            val swatchColor = parseHexColor(hex)
            val swatchFocus = rememberTvFocusState(
                isTv = isTv,
                focusedScale = 1.15f,
                focusedBorderWidth = 2.5.dp,
                unfocusedBorderWidth = if (isSelected) adaptiveDp(2.5f) else adaptiveDp(1f),
                unfocusedBorderColor = if (isSelected) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.outlineVariant.copy(
                    alpha = 0.4f
                )
            )
            val animatedScale by animateFloatAsState(
                targetValue = if (swatchFocus.isFocused) 1.18f else if (isSelected) 1.15f else 1.0f,
                animationSpec = spring(dampingRatio = Spring.DampingRatioMediumBouncy),
                label = "paletteScale_$hex"
            )
            Column(
                horizontalAlignment = Alignment.CenterHorizontally,
                modifier = Modifier
                    .padding(vertical = 4.dp)
                    .zIndex(if (swatchFocus.isFocused) 2f else 0f)
                    .clickable(
                        interactionSource = swatchFocus.interactionSource,
                        indication = null,
                        onClick = {
                            HapticUtils.vibrate(context, HapticType.LIGHT)
                            onColorSelected(hex)
                        }
                    )
            ) {
                Box(
                    modifier = Modifier
                        .size(adaptiveDp(36f))
                        .graphicsLayer {
                            scaleX = animatedScale
                            scaleY = animatedScale
                        }
                        .clip(CircleShape)
                        .background(swatchColor)
                        .border(
                            width = swatchFocus.borderWidth,
                            color = swatchFocus.borderColor,
                            shape = CircleShape
                        ),
                    contentAlignment = Alignment.Center
                ) {
                    if (isSelected) {
                        Icon(
                            imageVector = Icons.Default.Check,
                            contentDescription = null,
                            tint = if (hex.equals(
                                    "#FFFFFF",
                                    ignoreCase = true
                                )
                            ) Color.Black else Color.White,
                            modifier = Modifier.size(adaptiveDp(16f))
                        )
                    }
                }
                Spacer(modifier = Modifier.height(adaptiveDp(3f)))
                Text(
                    text = stringResource(nameRes),
                    fontSize = adaptiveSp(9f),
                    fontWeight = if (isSelected || swatchFocus.isFocused) FontWeight.Bold else FontWeight.Normal,
                    color = if (isSelected || swatchFocus.isFocused) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurfaceVariant.copy(
                        alpha = 0.7f
                    )
                )
            }
        }

        val isCustom = palette.none { it.first.equals(selectedHex, ignoreCase = true) }
        val customFocus = rememberTvFocusState(
            isTv = isTv,
            focusedScale = 1.15f,
            focusedBorderWidth = 2.5.dp,
            unfocusedBorderWidth = if (isCustom) adaptiveDp(2.5f) else adaptiveDp(1f),
            unfocusedBorderColor = if (isCustom) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.outlineVariant
        )
        val customScale by animateFloatAsState(
            targetValue = if (customFocus.isFocused) 1.18f else if (isCustom) 1.15f else 1.0f,
            animationSpec = spring(dampingRatio = Spring.DampingRatioMediumBouncy),
            label = "customPaletteScale"
        )
        Column(
            horizontalAlignment = Alignment.CenterHorizontally,
            modifier = Modifier
                .padding(vertical = 4.dp)
                .zIndex(if (customFocus.isFocused) 2f else 0f)
                .clickable(
                    interactionSource = customFocus.interactionSource,
                    indication = null,
                    onClick = {
                        HapticUtils.vibrate(context, HapticType.LIGHT)
                        onOpenCustom()
                    }
                )
        ) {
            Box(
                modifier = Modifier
                    .size(adaptiveDp(36f))
                    .graphicsLayer {
                        scaleX = customScale
                        scaleY = customScale
                    }
                    .clip(CircleShape)
                    .background(
                        if (isCustom) parsedSelectedColor else MaterialTheme.colorScheme.surfaceVariant.copy(
                            alpha = 0.5f
                        )
                    )
                    .border(
                        width = customFocus.borderWidth,
                        color = customFocus.borderColor,
                        shape = CircleShape
                    ),
                contentAlignment = Alignment.Center
            ) {
                if (isCustom) {
                    Icon(
                        imageVector = Icons.Default.Check,
                        contentDescription = null,
                        tint = if (selectedHex.equals(
                                "#FFFFFF",
                                ignoreCase = true
                            )
                        ) Color.Black else Color.White,
                        modifier = Modifier.size(adaptiveDp(16f))
                    )
                } else {
                    Icon(
                        imageVector = Icons.Default.Add,
                        contentDescription = null,
                        tint = MaterialTheme.colorScheme.onSurfaceVariant,
                        modifier = Modifier.size(adaptiveDp(18f))
                    )
                }
            }
            Spacer(modifier = Modifier.height(adaptiveDp(3f)))
            Text(
                text = stringResource(R.string.settings_custom_color),
                fontSize = adaptiveSp(9f),
                fontWeight = if (isCustom) FontWeight.Bold else FontWeight.Normal,
                color = if (isCustom) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurfaceVariant.copy(
                    alpha = 0.7f
                )
            )
        }
    }
}

