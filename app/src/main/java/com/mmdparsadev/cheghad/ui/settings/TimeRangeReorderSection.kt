package com.mmdparsadev.cheghad.ui.settings

import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateDpAsState
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.foundation.gestures.detectDragGestures
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.DragHandle
import androidx.compose.material.icons.filled.KeyboardArrowDown
import androidx.compose.material.icons.filled.KeyboardArrowUp
import androidx.compose.material3.Icon
import androidx.compose.material3.ListItemDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.SegmentedListItem
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.key
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.zIndex
import com.mmdparsadev.cheghad.data.models.TimeRange
import com.mmdparsadev.cheghad.ui.TvFocusableIconButton
import com.mmdparsadev.cheghad.ui.components.adaptiveDp
import com.mmdparsadev.cheghad.ui.components.adaptiveSp
import com.mmdparsadev.cheghad.ui.components.isTvDevice
import com.mmdparsadev.cheghad.ui.theme.getFontFamilyForText
import com.mmdparsadev.cheghad.utils.HapticType
import com.mmdparsadev.cheghad.utils.HapticUtils
import com.mmdparsadev.cheghad.utils.toLocalizedDigits
import kotlinx.coroutines.CoroutineStart
import kotlinx.coroutines.launch
import kotlin.math.roundToInt

@Composable
fun TimeRangeReorderSection(
    timeRangeOrder: List<TimeRange>,
    onTimeRangeOrderChanged: (List<TimeRange>) -> Unit,
    digitType: String = "fa"
) {
    val context = LocalContext.current
    val isTv = isTvDevice()
    val coroutineScope = rememberCoroutineScope()
    val density = LocalDensity.current

    val itemHeightDp = adaptiveDp(58f).coerceAtLeast(56.dp)
    val spacingDp = ListItemDefaults.SegmentedGap
    val slotDistancePx = with(density) { (itemHeightDp + spacingDp).toPx().coerceAtLeast(1f) }

    var localOrder by remember { mutableStateOf(timeRangeOrder) }
    var draggedId by remember { mutableStateOf<String?>(null) }
    var lastMovedId by remember { mutableStateOf<String?>(null) }

    LaunchedEffect(timeRangeOrder, draggedId) {
        if (draggedId == null && localOrder != timeRangeOrder) {
            localOrder = timeRangeOrder
        }
    }

    val latestOrder by rememberUpdatedState(localOrder)
    val latestSlotDistancePx by rememberUpdatedState(slotDistancePx)
    val containerHeightDp = if (localOrder.isEmpty()) {
        0.dp
    } else {
        itemHeightDp * localOrder.size + spacingDp * (localOrder.size - 1)
    }

    Box(
        modifier = Modifier
            .fillMaxWidth()
            .height(containerHeightDp)
    ) {
        localOrder.forEachIndexed { index, range ->
            key(range.id) {
                val isDragging = draggedId == range.id
                val targetY = index * slotDistancePx
                val yAnim = remember { Animatable(targetY) }
                var activeDragY by remember { mutableFloatStateOf(targetY) }

                LaunchedEffect(targetY, isDragging) {
                    if (!isDragging) {
                        yAnim.animateTo(
                            targetValue = targetY,
                            animationSpec = spring(
                                dampingRatio = 0.85f,
                                stiffness = Spring.StiffnessMedium
                            )
                        )
                    }
                }

                val scale by animateFloatAsState(
                    targetValue = if (isDragging) 1.03f else 1f,
                    animationSpec = spring(
                        dampingRatio = 0.82f,
                        stiffness = Spring.StiffnessMedium
                    ),
                    label = "scale_${range.id}"
                )
                val shadowElevation by animateDpAsState(
                    targetValue = if (isDragging) adaptiveDp(8f) else 0.dp,
                    animationSpec = spring(
                        dampingRatio = 0.85f,
                        stiffness = Spring.StiffnessMedium
                    ),
                    label = "elevation_${range.id}"
                )
                val rowBackground by animateColorAsState(
                    targetValue = if (isDragging) {
                        MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.55f)
                    } else {
                        MaterialTheme.colorScheme.surfaceContainerLow
                    },
                    animationSpec = tween(durationMillis = 180, easing = FastOutSlowInEasing),
                    label = "bg_${range.id}"
                )
                val zIndex = when {
                    isDragging -> 15f
                    lastMovedId == range.id -> 5f
                    else -> 1f
                }

                val rangeLabel = stringResource(range.stringRes)

                SegmentedListItem(
                    shapes = ListItemDefaults.segmentedShapes(
                        index = index,
                        count = localOrder.size
                    ),
                    colors = ListItemDefaults.segmentedColors(
                        containerColor = rowBackground,
                        contentColor = MaterialTheme.colorScheme.onSurface
                    ),
                    contentPadding = PaddingValues(
                        horizontal = adaptiveDp(10f),
                        vertical = adaptiveDp(4f)
                    ),
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(itemHeightDp)
                        .zIndex(zIndex)
                        .graphicsLayer {
                            translationY = if (isDragging) activeDragY else yAnim.value
                            scaleX = scale
                            scaleY = scale
                            this.shadowElevation = shadowElevation.toPx()
                        },
                    leadingContent = {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            if (!isTv) {
                                Box(
                                    modifier = Modifier
                                        .size(adaptiveDp(40f))
                                        .pointerInput(range.id) {
                                            detectDragGestures(
                                                onDragStart = {
                                                    activeDragY = yAnim.value
                                                    draggedId = range.id
                                                    lastMovedId = range.id
                                                    HapticUtils.vibrate(context, HapticType.MEDIUM)
                                                },
                                                onDrag = { change, dragAmount ->
                                                    change.consume()
                                                    if (draggedId != range.id) return@detectDragGestures
                                                    val order = latestOrder
                                                    val stepPx = latestSlotDistancePx
                                                    val maxY =
                                                        (order.lastIndex * stepPx).coerceAtLeast(0f)
                                                    activeDragY =
                                                        (activeDragY + dragAmount.y).coerceIn(
                                                            0f,
                                                            maxY
                                                        )

                                                    val currentIdx =
                                                        order.indexOfFirst { it.id == range.id }
                                                    val targetIdx =
                                                        (activeDragY / stepPx).roundToInt()
                                                            .coerceIn(0, order.lastIndex)
                                                    if (currentIdx != -1 && targetIdx != currentIdx) {
                                                        val mutable = order.toMutableList()
                                                        val moved = mutable.removeAt(currentIdx)
                                                        mutable.add(targetIdx, moved)
                                                        localOrder = mutable
                                                        HapticUtils.vibrate(
                                                            context,
                                                            HapticType.LIGHT
                                                        )
                                                    }
                                                },
                                                onDragEnd = {
                                                    if (draggedId == range.id) {
                                                        val finalOrder = latestOrder
                                                        val snapY = activeDragY
                                                        // Snap immediately before releasing draggedId so there's zero frame flicker.
                                                        coroutineScope.launch(start = CoroutineStart.UNDISPATCHED) {
                                                            yAnim.snapTo(snapY)
                                                            draggedId = null
                                                        }
                                                        onTimeRangeOrderChanged(finalOrder)
                                                        HapticUtils.vibrate(
                                                            context,
                                                            HapticType.SUCCESS
                                                        )
                                                    }
                                                },
                                                onDragCancel = {
                                                    if (draggedId == range.id) {
                                                        val finalOrder = latestOrder
                                                        val snapY = activeDragY
                                                        coroutineScope.launch(start = CoroutineStart.UNDISPATCHED) {
                                                            yAnim.snapTo(snapY)
                                                            draggedId = null
                                                        }
                                                        onTimeRangeOrderChanged(finalOrder)
                                                    }
                                                }
                                            )
                                        },
                                    contentAlignment = Alignment.Center
                                ) {
                                    Icon(
                                        imageVector = Icons.Default.DragHandle,
                                        contentDescription = "Drag to reorder",
                                        tint = if (isDragging) {
                                            MaterialTheme.colorScheme.primary
                                        } else {
                                            MaterialTheme.colorScheme.onSurfaceVariant
                                        }
                                    )
                                }
                                Spacer(modifier = Modifier.width(adaptiveDp(4f)))
                            }

                            Surface(
                                shape = CircleShape,
                                color = MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.7f),
                                modifier = Modifier.size(adaptiveDp(24f))
                            ) {
                                Box(contentAlignment = Alignment.Center) {
                                    Text(
                                        text = (index + 1).toString().toLocalizedDigits(digitType),
                                        fontSize = adaptiveSp(11f),
                                        fontWeight = FontWeight.Bold,
                                        color = MaterialTheme.colorScheme.primary
                                    )
                                }
                            }
                        }
                    },
                    trailingContent = {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(
                                if (isTv) 8.dp else adaptiveDp(2f)
                            )
                        ) {
                            val canMoveUp = index > 0 && draggedId == null
                            val canMoveDown = index < localOrder.lastIndex && draggedId == null
                            val reorderBtnSize = if (isTv) 40.dp else adaptiveDp(32f)
                            val moveItem: (Int) -> Unit = { delta ->
                                HapticUtils.vibrate(context, HapticType.LIGHT)
                                lastMovedId = range.id
                                val mutable = localOrder.toMutableList()
                                val moved = mutable.removeAt(index)
                                mutable.add(index + delta, moved)
                                localOrder = mutable
                                onTimeRangeOrderChanged(mutable)
                            }

                            TvFocusableIconButton(
                                onClick = { if (canMoveUp) moveItem(-1) },
                                enabled = canMoveUp,
                                isTv = isTv,
                                modifier = Modifier.size(reorderBtnSize)
                            ) {
                                Icon(
                                    imageVector = Icons.Default.KeyboardArrowUp,
                                    contentDescription = "Move Up",
                                    tint = if (canMoveUp) {
                                        MaterialTheme.colorScheme.primary
                                    } else {
                                        MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.25f)
                                    },
                                    modifier = Modifier.size(if (isTv) 22.dp else adaptiveDp(20f))
                                )
                            }

                            TvFocusableIconButton(
                                onClick = { if (canMoveDown) moveItem(1) },
                                enabled = canMoveDown,
                                isTv = isTv,
                                modifier = Modifier.size(reorderBtnSize)
                            ) {
                                Icon(
                                    imageVector = Icons.Default.KeyboardArrowDown,
                                    contentDescription = "Move Down",
                                    tint = if (canMoveDown) {
                                        MaterialTheme.colorScheme.primary
                                    } else {
                                        MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.25f)
                                    },
                                    modifier = Modifier.size(if (isTv) 22.dp else adaptiveDp(20f))
                                )
                            }
                        }
                    }
                ) {
                    Text(
                        text = rangeLabel,
                        fontSize = adaptiveSp(14f),
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.onSurface,
                        fontFamily = getFontFamilyForText(rangeLabel)
                    )
                }
            }
        }
    }
}
