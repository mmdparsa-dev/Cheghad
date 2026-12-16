package com.mmdparsadev.cheghad.ui.technical

import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateDpAsState
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.animation.expandVertically
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.shrinkVertically
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.BorderStroke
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
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ShowChart
import androidx.compose.material.icons.automirrored.filled.Undo
import androidx.compose.material.icons.filled.AutoGraph
import androidx.compose.material.icons.filled.Brush
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.CropSquare
import androidx.compose.material.icons.filled.DeleteSweep
import androidx.compose.material.icons.filled.HorizontalRule
import androidx.compose.material.icons.filled.NorthEast
import androidx.compose.material.icons.filled.PanTool
import androidx.compose.material.icons.filled.TextFields
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.scale
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.zIndex
import com.mmdparsadev.cheghad.R
import com.mmdparsadev.cheghad.data.models.DrawingToolType
import com.mmdparsadev.cheghad.ui.TvFocusableIconButton
import com.mmdparsadev.cheghad.ui.components.isTvDevice
import com.mmdparsadev.cheghad.ui.rememberTvFocusState
import com.mmdparsadev.cheghad.ui.theme.getFontFamilyForText
import kotlinx.coroutines.launch

@Composable
fun DrawingToolbar(
    activeTool: DrawingToolType,
    onToolSelected: (DrawingToolType) -> Unit,
    activeColor: Color,
    onColorSelected: (Color) -> Unit,
    canUndo: Boolean,
    onUndo: () -> Unit,
    canClear: Boolean,
    onClear: () -> Unit,
    modifier: Modifier = Modifier
) {
    val toolbarScope = rememberCoroutineScope()
    val isTv = isTvDevice()
    val undoRotation = remember { Animatable(0f) }
    val undoScale = remember { Animatable(1f) }
    val clearRotation = remember { Animatable(0f) }
    val clearScale = remember { Animatable(1f) }

    val drawingColors = listOf(
        Color(0xFFFFEB3B),
        Color(0xFF00E676),
        Color(0xFFFF5252),
        Color(0xFF00E5FF),
        Color(0xFFFF9100),
        Color(0xFFE040FB),
        Color(0xFFFFFFFF)
    )

    Card(
        modifier = modifier
            .fillMaxWidth()
            .padding(horizontal = 12.dp),
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(
            containerColor = MaterialTheme.colorScheme.surfaceContainerHigh.copy(alpha = 0.7f)
        )
    ) {
        Column(modifier = Modifier.padding(vertical = 6.dp, horizontal = 8.dp)) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .horizontalScroll(rememberScrollState()),
                horizontalArrangement = Arrangement.spacedBy(6.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                val tools = listOf(
                    DrawingToolType.NONE to (Icons.Default.PanTool to stringResource(R.string.tech_tool_pan)),
                    DrawingToolType.TREND_LINE to (Icons.AutoMirrored.Filled.ShowChart to stringResource(
                        R.string.tech_tool_trend
                    )),
                    DrawingToolType.HORIZONTAL_LINE to (Icons.Default.HorizontalRule to stringResource(
                        R.string.tech_tool_hline
                    )),
                    DrawingToolType.RAY to (Icons.Default.NorthEast to stringResource(R.string.tech_tool_ray)),
                    DrawingToolType.RECTANGLE to (Icons.Default.CropSquare to stringResource(R.string.tech_tool_rect)),
                    DrawingToolType.FIBONACCI to (Icons.Default.AutoGraph to stringResource(R.string.tech_tool_fib)),
                    DrawingToolType.BRUSH to (Icons.Default.Brush to stringResource(R.string.tech_tool_brush)),
                    DrawingToolType.TEXT to (Icons.Default.TextFields to stringResource(R.string.tech_tool_text))
                )

                tools.forEach { [tool, iconAndName] ->
                    val [icon, title] = iconAndName
                    val isSelected = activeTool == tool

                    val animatedBg by animateColorAsState(
                        targetValue = if (isSelected) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.surfaceContainerLow,
                        animationSpec = tween(240, easing = FastOutSlowInEasing),
                        label = "toolBg"
                    )
                    val animatedBorderColor by animateColorAsState(
                        targetValue = if (isSelected) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.outlineVariant.copy(
                            alpha = 0.35f
                        ),
                        animationSpec = tween(240, easing = FastOutSlowInEasing),
                        label = "toolBorder"
                    )
                    val animatedContentColor by animateColorAsState(
                        targetValue = if (isSelected) MaterialTheme.colorScheme.onPrimary else MaterialTheme.colorScheme.onSurfaceVariant,
                        animationSpec = tween(240, easing = FastOutSlowInEasing),
                        label = "toolContent"
                    )
                    val animatedScale by animateFloatAsState(
                        targetValue = if (isSelected) 1.05f else 1.0f,
                        animationSpec = spring(
                            dampingRatio = Spring.DampingRatioMediumBouncy,
                            stiffness = Spring.StiffnessMedium
                        ),
                        label = "toolScale"
                    )
                    (val interactionSource, val isFocused, val scale, val borderWidth, val borderColor) = rememberTvFocusState(
                        isTv = isTv,
                        focusedScale = 1.08f,
                        focusedBorderWidth = 2.dp,
                        unfocusedBorderWidth = 1.dp,
                        unfocusedBorderColor = animatedBorderColor
                    )

                    Surface(
                        onClick = { onToolSelected(tool) },
                        interactionSource = interactionSource,
                        shape = RoundedCornerShape(12.dp),
                        color = animatedBg,
                        border = BorderStroke(borderWidth, borderColor),
                        modifier = Modifier
                            .height(32.dp)
                            .zIndex(if (isFocused) 2f else 0f)
                            .graphicsLayer {
                                val s = animatedScale * scale
                                scaleX = s
                                scaleY = s
                            }
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 9.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(5.dp)
                        ) {
                            Icon(
                                imageVector = icon,
                                contentDescription = title,
                                modifier = Modifier.size(15.dp),
                                tint = animatedContentColor
                            )
                            Text(
                                text = title,
                                fontSize = 11.sp,
                                fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Medium,
                                color = animatedContentColor,
                                fontFamily = getFontFamilyForText()
                            )
                        }
                    }
                }

                Spacer(modifier = Modifier.width(4.dp))

                TvFocusableIconButton(
                    onClick = {
                        if (canUndo) {
                            toolbarScope.launch {
                                launch {
                                    undoRotation.snapTo(0f)
                                    undoRotation.animateTo(
                                        -360f,
                                        tween(360, easing = FastOutSlowInEasing)
                                    )
                                    undoRotation.snapTo(0f)
                                }
                                launch {
                                    undoScale.animateTo(0.65f, tween(90))
                                    undoScale.animateTo(1.25f, tween(130))
                                    undoScale.animateTo(1.0f, tween(100))
                                }
                            }
                            onUndo()
                        }
                    },
                    enabled = canUndo,
                    isTv = isTv,
                    modifier = Modifier.size(32.dp)
                ) {
                    Icon(
                        imageVector = Icons.AutoMirrored.Filled.Undo,
                        contentDescription = stringResource(R.string.tech_tool_undo),
                        modifier = Modifier
                            .size(18.dp)
                            .graphicsLayer {
                                rotationZ = undoRotation.value
                                scaleX = undoScale.value
                                scaleY = undoScale.value
                            },
                        tint = if (canUndo) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.outline.copy(
                            alpha = 0.4f
                        )
                    )
                }

                TvFocusableIconButton(
                    onClick = {
                        if (canClear) {
                            toolbarScope.launch {
                                launch {
                                    clearRotation.animateTo(-22f, tween(60))
                                    clearRotation.animateTo(22f, tween(70))
                                    clearRotation.animateTo(-12f, tween(60))
                                    clearRotation.animateTo(12f, tween(60))
                                    clearRotation.animateTo(0f, tween(50))
                                }
                                launch {
                                    clearScale.animateTo(0.65f, tween(90))
                                    clearScale.animateTo(1.3f, tween(130))
                                    clearScale.animateTo(1.0f, tween(100))
                                }
                            }
                            onClear()
                        }
                    },
                    enabled = canClear,
                    isTv = isTv,
                    modifier = Modifier.size(32.dp)
                ) {
                    Icon(
                        imageVector = Icons.Default.DeleteSweep,
                        contentDescription = stringResource(R.string.tech_tool_clear),
                        modifier = Modifier
                            .size(18.dp)
                            .graphicsLayer {
                                rotationZ = clearRotation.value
                                scaleX = clearScale.value
                                scaleY = clearScale.value
                            },
                        tint = if (canClear) MaterialTheme.colorScheme.error else MaterialTheme.colorScheme.outline.copy(
                            alpha = 0.4f
                        )
                    )
                }
            }

            AnimatedVisibility(
                visible = activeTool != DrawingToolType.NONE,
                enter = expandVertically(
                    animationSpec = tween(320, easing = FastOutSlowInEasing),
                    expandFrom = Alignment.Top
                ) + fadeIn(animationSpec = tween(280)),
                exit = shrinkVertically(
                    animationSpec = tween(260, easing = FastOutSlowInEasing),
                    shrinkTowards = Alignment.Top
                ) + fadeOut(animationSpec = tween(200))
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(top = 6.dp)
                        .horizontalScroll(rememberScrollState()),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    val colorLabel = stringResource(R.string.tech_tool_color)
                    Text(
                        text = colorLabel,
                        fontSize = 10.sp,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        fontWeight = FontWeight.Bold,
                        fontFamily = getFontFamilyForText()
                    )

                    drawingColors.forEach { col ->
                        val isSelected = activeColor == col
                        val animatedCircleScale by animateFloatAsState(
                            targetValue = if (isSelected) 1.18f else 1.0f,
                            animationSpec = spring(dampingRatio = Spring.DampingRatioMediumBouncy),
                            label = "colorCircleScale"
                        )
                        val animatedBorderWidth by animateDpAsState(
                            targetValue = if (isSelected) 2.5.dp else 1.dp,
                            animationSpec = tween(200),
                            label = "colorBorderWidth"
                        )
                        val animatedBorderColor by animateColorAsState(
                            targetValue = if (isSelected) MaterialTheme.colorScheme.primary else Color.Gray.copy(
                                alpha = 0.4f
                            ),
                            animationSpec = tween(200),
                            label = "colorBorderColor"
                        )

                        (val interactionSource, val isFocused, val scale, val borderWidth, val borderColor) = rememberTvFocusState(
                            isTv = isTv,
                            focusedScale = 1.15f,
                            focusedBorderWidth = 2.5.dp,
                            unfocusedBorderWidth = animatedBorderWidth,
                            unfocusedBorderColor = animatedBorderColor
                        )

                        Box(
                            modifier = Modifier
                                .padding(vertical = 2.dp)
                                .zIndex(if (isFocused) 2f else 0f)
                                .size(24.dp)
                                .graphicsLayer {
                                    val s = animatedCircleScale * scale
                                    scaleX = s
                                    scaleY = s
                                }
                                .clip(CircleShape)
                                .background(col)
                                .border(
                                    width = borderWidth,
                                    color = borderColor,
                                    shape = CircleShape
                                )
                                .clickable(
                                    interactionSource = interactionSource,
                                    indication = null,
                                    onClick = { onColorSelected(col) }
                                ),
                            contentAlignment = Alignment.Center
                        ) {
                            if (isSelected) {
                                Icon(
                                    imageVector = Icons.Default.Check,
                                    contentDescription = null,
                                    modifier = Modifier.size(13.dp),
                                    tint = if (col == Color.White) Color.Black else Color.White
                                )
                            }
                        }
                    }

                    Spacer(modifier = Modifier.width(8.dp))

                    AnimatedContent(
                        targetState = activeTool,
                        transitionSpec = {
                            fadeIn(animationSpec = tween(200)) togetherWith fadeOut(
                                animationSpec = tween(
                                    150
                                )
                            )
                        },
                        label = "hintAnim"
                    ) { tool ->
                        val hintText = when (tool) {
                            DrawingToolType.HORIZONTAL_LINE, DrawingToolType.TEXT -> stringResource(
                                R.string.tech_tool_hint_tap
                            )

                            else -> stringResource(R.string.tech_tool_hint_drag)
                        }
                        Text(
                            text = hintText,
                            fontSize = 10.sp,
                            color = MaterialTheme.colorScheme.primary,
                            fontWeight = FontWeight.Medium,
                            fontFamily = getFontFamilyForText()
                        )
                    }
                }
            }
        }
    }
}

@Composable
internal fun TechnicalNoteInputDialog(
    inputNoteText: String,
    onInputChanged: (String) -> Unit,
    onConfirm: () -> Unit,
    onDismiss: () -> Unit
) {
    AlertDialog(
        onDismissRequest = onDismiss,
        title = {
            val noteTitle = stringResource(R.string.tech_note_dialog_title)
            Text(
                text = noteTitle,
                fontWeight = FontWeight.Bold,
                fontFamily = getFontFamilyForText()
            )
        },
        text = {
            Column {
                Text(
                    text = stringResource(R.string.tech_note_dialog_desc),
                    fontSize = 12.sp,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
                Spacer(modifier = Modifier.height(8.dp))
                OutlinedTextField(
                    value = inputNoteText,
                    onValueChange = onInputChanged,
                    placeholder = { Text(stringResource(R.string.tech_note_dialog_hint)) },
                    singleLine = true,
                    keyboardOptions = KeyboardOptions(imeAction = ImeAction.Done),
                    modifier = Modifier.fillMaxWidth()
                )
            }
        },
        confirmButton = {
            val isTv = isTvDevice()
            (val interactionSource, val isFocused, val scale, val borderWidth, val borderColor) = rememberTvFocusState(
                isTv = isTv,
                focusedScale = 1.06f,
                focusedBorderWidth = 2.dp,
                unfocusedBorderWidth = 0.dp,
                unfocusedBorderColor = Color.Transparent
            )
            TextButton(
                onClick = onConfirm,
                interactionSource = interactionSource,
                border = if (isFocused) BorderStroke(
                    borderWidth,
                    borderColor
                ) else null,
                modifier = Modifier.scale(scale)
            ) {
                Text(
                    stringResource(R.string.tech_note_dialog_confirm),
                    fontWeight = FontWeight.Bold
                )
            }
        },
        dismissButton = {
            val isTv = isTvDevice()
            (val interactionSource, val isFocused, val scale, val borderWidth, val borderColor) = rememberTvFocusState(
                isTv = isTv,
                focusedScale = 1.06f,
                focusedBorderWidth = 2.dp,
                unfocusedBorderWidth = 0.dp,
                unfocusedBorderColor = Color.Transparent
            )
            TextButton(
                onClick = onDismiss,
                interactionSource = interactionSource,
                border = if (isFocused) BorderStroke(
                    borderWidth,
                    borderColor
                ) else null,
                modifier = Modifier.scale(scale)
            ) {
                Text(stringResource(R.string.cancel))
            }
        }
    )
}
