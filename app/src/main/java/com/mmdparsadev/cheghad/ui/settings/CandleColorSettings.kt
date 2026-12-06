package com.mmdparsadev.cheghad.ui.settings

import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.awaitEachGesture
import androidx.compose.foundation.gestures.awaitFirstDown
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
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.BrightnessMedium
import androidx.compose.material.icons.filled.CandlestickChart
import androidx.compose.material.icons.filled.Check
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Slider
import androidx.compose.material3.SliderDefaults
import androidx.compose.material3.SliderState
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.core.graphics.toColorInt
import com.mmdparsadev.cheghad.R
import com.mmdparsadev.cheghad.ui.components.adaptiveDp
import com.mmdparsadev.cheghad.ui.components.adaptiveSp
import com.mmdparsadev.cheghad.utils.HapticType
import com.mmdparsadev.cheghad.utils.HapticUtils
import com.mmdparsadev.cheghad.utils.parseHexColor
import java.util.Locale
import kotlin.math.atan2
import kotlin.math.cos
import kotlin.math.hypot
import kotlin.math.sin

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
            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.35f))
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
            drawLine(color = color, start = Offset(cX, 2f), end = Offset(cX, h - 2f), strokeWidth = 2.dp.toPx())
            drawRect(color = color, topLeft = Offset(2f, h * bodyTopFraction), size = Size(w - 4f, h * bodyHeightFraction))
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
            val animatedScale by animateFloatAsState(
                targetValue = if (isSelected) 1.15f else 1.0f,
                animationSpec = spring(dampingRatio = Spring.DampingRatioMediumBouncy),
                label = "paletteScale_$hex"
            )
            Column(
                horizontalAlignment = Alignment.CenterHorizontally,
                modifier = Modifier.clickable {
                    HapticUtils.vibrate(context, HapticType.LIGHT)
                    onColorSelected(hex)
                }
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
                            width = if (isSelected) adaptiveDp(2.5f) else adaptiveDp(1f),
                            color = if (isSelected) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.4f),
                            shape = CircleShape
                        ),
                    contentAlignment = Alignment.Center
                ) {
                    if (isSelected) {
                        Icon(
                            imageVector = Icons.Default.Check,
                            contentDescription = null,
                            tint = if (hex.equals("#FFFFFF", ignoreCase = true)) Color.Black else Color.White,
                            modifier = Modifier.size(adaptiveDp(16f))
                        )
                    }
                }
                Spacer(modifier = Modifier.height(adaptiveDp(3f)))
                Text(
                    text = stringResource(nameRes),
                    fontSize = adaptiveSp(9f),
                    fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Normal,
                    color = if (isSelected) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.7f)
                )
            }
        }

        val isCustom = palette.none { it.first.equals(selectedHex, ignoreCase = true) }
        val customScale by animateFloatAsState(
            targetValue = if (isCustom) 1.15f else 1.0f,
            animationSpec = spring(dampingRatio = Spring.DampingRatioMediumBouncy),
            label = "customPaletteScale"
        )
        Column(
            horizontalAlignment = Alignment.CenterHorizontally,
            modifier = Modifier.clickable {
                HapticUtils.vibrate(context, HapticType.LIGHT)
                onOpenCustom()
            }
        ) {
            Box(
                modifier = Modifier
                    .size(adaptiveDp(36f))
                    .graphicsLayer {
                        scaleX = customScale
                        scaleY = customScale
                    }
                    .clip(CircleShape)
                    .background(if (isCustom) parsedSelectedColor else MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.5f))
                    .border(
                        width = if (isCustom) adaptiveDp(2.5f) else adaptiveDp(1f),
                        color = if (isCustom) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.outlineVariant,
                        shape = CircleShape
                    ),
                contentAlignment = Alignment.Center
            ) {
                if (isCustom) {
                    Icon(
                        imageVector = Icons.Default.Check,
                        contentDescription = null,
                        tint = if (selectedHex.equals("#FFFFFF", ignoreCase = true)) Color.Black else Color.White,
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
                color = if (isCustom) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.7f)
            )
        }
    }
}

@Composable
fun CustomCandleColorDialog(
    isTargetBullish: Boolean,
    initialHex: String,
    onConfirm: (String) -> Unit,
    onDismiss: () -> Unit
) {
    val context = LocalContext.current
    val initialColorInt = remember(initialHex, isTargetBullish) {
        try {
            (if (initialHex.startsWith("#")) initialHex else "#$initialHex").toColorInt()
        } catch (_: Exception) {
            if (isTargetBullish) 0xFF00C853.toInt() else 0xFFFF3D00.toInt()
        }
    }
    val initialHsv = remember(initialColorInt) {
        FloatArray(3).apply { android.graphics.Color.colorToHSV(initialColorInt, this) }
    }
    var hue by remember(initialColorInt) { mutableFloatStateOf(initialHsv[0]) }
    var saturation by remember(initialColorInt) { mutableFloatStateOf(initialHsv[1]) }
    val brightnessSliderState = remember(initialColorInt) {
        SliderState(value = initialHsv[2].coerceIn(0.15f, 1f), trackRange = 0.15f..1.0f)
    }
    val brightness = brightnessSliderState.value

    val currentColorInt = android.graphics.Color.HSVToColor(floatArrayOf(hue, saturation, brightness))
    val currentColor = Color(currentColorInt)
    val currentHex = String.format(Locale.US, "#%06X", 0xFFFFFF and currentColorInt)

    val quickColors = if (isTargetBullish) {
        listOf("#00C853", "#00E676", "#69F0AE", "#26A69A", "#00BCD4", "#00B0FF", "#2196F3", "#76FF03", "#FFEB3B", "#FFFFFF")
    } else {
        listOf("#FF3D00", "#FF1744", "#EF5350", "#FF5252", "#FF6D00", "#FF9100", "#9C27B0", "#D500F9", "#78909C", "#37474F")
    }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = {
            Text(
                text = stringResource(if (isTargetBullish) R.string.settings_custom_color_title_bullish else R.string.settings_custom_color_title_bearish),
                fontSize = adaptiveSp(16f),
                fontWeight = FontWeight.Bold
            )
        },
        text = {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .verticalScroll(rememberScrollState()),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(adaptiveDp(60f))
                        .clip(RoundedCornerShape(adaptiveDp(14f)))
                        .background(Color(0xFF131722))
                        .padding(horizontal = adaptiveDp(16f)),
                    contentAlignment = Alignment.Center
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.Center
                    ) {
                        Canvas(modifier = Modifier.size(width = adaptiveDp(18f), height = adaptiveDp(36f))) {
                            val w = size.width
                            val h = size.height
                            val cX = w / 2f
                            drawLine(color = currentColor, start = Offset(cX, 2f), end = Offset(cX, h - 2f), strokeWidth = 2.dp.toPx())
                            drawRect(color = currentColor, topLeft = Offset(2f, h * 0.22f), size = Size(w - 4f, h * 0.52f))
                        }
                        Spacer(modifier = Modifier.width(adaptiveDp(14f)))
                        Column {
                            Text(currentHex, fontSize = adaptiveSp(15f), fontWeight = FontWeight.Bold, color = currentColor)
                            Text(
                                text = stringResource(if (isTargetBullish) R.string.settings_candle_dialog_bullish else R.string.settings_candle_dialog_bearish),
                                fontSize = adaptiveSp(10f),
                                color = Color.White.copy(alpha = 0.7f)
                            )
                        }
                        Spacer(modifier = Modifier.weight(1f))
                        Box(
                            modifier = Modifier
                                .size(adaptiveDp(28f))
                                .clip(CircleShape)
                                .background(currentColor)
                                .border(adaptiveDp(1.5f), Color.White.copy(alpha = 0.5f), CircleShape)
                        )
                    }
                }

                Spacer(modifier = Modifier.height(adaptiveDp(16f)))

                val density = LocalDensity.current
                val thumbRadiusPx = with(density) { adaptiveDp(12f).toPx() }

                Canvas(
                    modifier = Modifier
                        .size(adaptiveDp(200f))
                        .pointerInput(thumbRadiusPx) {
                            awaitEachGesture {
                                val down = awaitFirstDown(requireUnconsumed = false)
                                val cX = size.width / 2f
                                val cY = size.height / 2f
                                val wheelRadius = minOf(size.width, size.height) / 2f - thumbRadiusPx

                                fun updateFromPoint(pt: Offset) {
                                    val dx = pt.x - cX
                                    val dy = pt.y - cY
                                    val dist = hypot(dx.toDouble(), dy.toDouble()).toFloat()
                                    val clampedDist = dist.coerceAtMost(wheelRadius)
                                    var angleDeg = Math.toDegrees(atan2(dy.toDouble(), dx.toDouble())).toFloat()
                                    if (angleDeg < 0f) angleDeg += 360f
                                    hue = angleDeg
                                    saturation = (clampedDist / wheelRadius).coerceIn(0f, 1f)
                                }

                                updateFromPoint(down.position)
                                while (true) {
                                    val event = awaitPointerEvent()
                                    val change = event.changes.firstOrNull() ?: break
                                    if (!change.pressed) break
                                    change.consume()
                                    updateFromPoint(change.position)
                                }
                            }
                        }
                ) {
                    val cX = size.width / 2f
                    val cY = size.height / 2f
                    val wheelRadius = size.minDimension / 2f - thumbRadiusPx

                    drawCircle(
                        brush = Brush.sweepGradient(
                            colors = listOf(
                                Color(0xFFFF0000),
                                Color(0xFFFFFF00),
                                Color(0xFF00FF00),
                                Color(0xFF00FFFF),
                                Color(0xFF0000FF),
                                Color(0xFFFF00FF),
                                Color(0xFFFF0000)
                            ),
                            center = Offset(cX, cY)
                        ),
                        radius = wheelRadius,
                        center = Offset(cX, cY)
                    )
                    drawCircle(
                        brush = Brush.radialGradient(
                            colors = listOf(Color.White, Color.Transparent),
                            center = Offset(cX, cY),
                            radius = wheelRadius
                        ),
                        radius = wheelRadius,
                        center = Offset(cX, cY)
                    )
                    if (brightness < 1f) {
                        drawCircle(color = Color.Black.copy(alpha = 1f - brightness), radius = wheelRadius, center = Offset(cX, cY))
                    }
                    drawCircle(
                        color = Color.White.copy(alpha = 0.4f),
                        radius = wheelRadius,
                        center = Offset(cX, cY),
                        style = Stroke(width = 1.5.dp.toPx())
                    )

                    val angleRad = Math.toRadians(hue.toDouble())
                    val dist = saturation * wheelRadius
                    val thumbCenter = Offset(
                        cX + (dist * cos(angleRad)).toFloat(),
                        cY + (dist * sin(angleRad)).toFloat()
                    )

                    drawCircle(color = Color.Black.copy(alpha = 0.35f), radius = thumbRadiusPx + 1.5.dp.toPx(), center = thumbCenter + Offset(0f, 1.5.dp.toPx()))
                    drawCircle(color = Color.White, radius = thumbRadiusPx, center = thumbCenter)
                    drawCircle(color = Color.Black.copy(alpha = 0.15f), radius = thumbRadiusPx, center = thumbCenter, style = Stroke(width = 1.dp.toPx()))
                    drawCircle(color = currentColor, radius = thumbRadiusPx - 2.5.dp.toPx(), center = thumbCenter)
                }

                Spacer(modifier = Modifier.height(adaptiveDp(12f)))

                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = adaptiveDp(4f)),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Icon(
                        imageVector = Icons.Default.BrightnessMedium,
                        contentDescription = null,
                        modifier = Modifier.size(adaptiveDp(18f)),
                        tint = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                    Spacer(modifier = Modifier.width(adaptiveDp(6f)))
                    Slider(
                        state = brightnessSliderState,
                        onValueChange = { brightnessSliderState.value = it },
                        modifier = Modifier.weight(1f),
                        colors = SliderDefaults.colors(
                            thumbColor = currentColor,
                            activeTrackColor = currentColor,
                            inactiveTrackColor = MaterialTheme.colorScheme.surfaceVariant
                        )
                    )
                    Spacer(modifier = Modifier.width(adaptiveDp(6f)))
                    Text(
                        text = "${(brightness * 100).toInt()}%",
                        fontSize = adaptiveSp(11f),
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }

                Spacer(modifier = Modifier.height(adaptiveDp(8f)))

                Text(
                    text = stringResource(R.string.settings_custom_color_quick_palette),
                    fontSize = adaptiveSp(11f),
                    fontWeight = FontWeight.Medium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(bottom = adaptiveDp(6f))
                )

                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .horizontalScroll(rememberScrollState()),
                    horizontalArrangement = Arrangement.spacedBy(adaptiveDp(8f)),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    quickColors.forEach { qHex ->
                        val qc = parseHexColor(qHex)
                        val isPicked = currentHex.equals(qHex, ignoreCase = true)
                        Box(
                            modifier = Modifier
                                .size(adaptiveDp(30f))
                                .clip(CircleShape)
                                .background(qc)
                                .border(
                                    width = if (isPicked) adaptiveDp(2.5f) else adaptiveDp(1f),
                                    color = if (isPicked) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.5f),
                                    shape = CircleShape
                                )
                                .clickable {
                                    HapticUtils.vibrate(context, HapticType.LIGHT)
                                    try {
                                        val parsed = qHex.toColorInt()
                                        val tempHsv = FloatArray(3)
                                        android.graphics.Color.colorToHSV(parsed, tempHsv)
                                        hue = tempHsv[0]
                                        saturation = tempHsv[1]
                                        brightnessSliderState.value = tempHsv[2].coerceIn(0.15f, 1f)
                                    } catch (_: Exception) {
                                    }
                                },
                            contentAlignment = Alignment.Center
                        ) {
                            if (isPicked) {
                                Icon(
                                    imageVector = Icons.Default.Check,
                                    contentDescription = null,
                                    tint = if (qHex == "#FFFFFF" || qHex == "#FFEB3B" || qHex == "#76FF03" || qHex == "#69F0AE") Color.Black else Color.White,
                                    modifier = Modifier.size(adaptiveDp(14f))
                                )
                            }
                        }
                    }
                }
            }
        },
        confirmButton = {
            TextButton(
                onClick = {
                    HapticUtils.vibrate(context, HapticType.SUCCESS)
                    onConfirm(currentHex.uppercase(Locale.US))
                }
            ) {
                Text(stringResource(R.string.settings_custom_color_confirm), fontWeight = FontWeight.Bold, fontSize = adaptiveSp(13f))
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) {
                Text(stringResource(R.string.settings_custom_color_cancel), fontSize = adaptiveSp(13f))
            }
        }
    )
}
