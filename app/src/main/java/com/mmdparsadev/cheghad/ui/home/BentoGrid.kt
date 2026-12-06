package com.mmdparsadev.cheghad.ui.home

import android.content.Context
import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateOffsetAsState
import androidx.compose.animation.core.spring
import androidx.compose.animation.expandVertically
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.scaleIn
import androidx.compose.animation.scaleOut
import androidx.compose.animation.shrinkVertically
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.detectDragGestures
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxScope
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.IntrinsicSize
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.CallMerge
import androidx.compose.material.icons.automirrored.filled.CallSplit
import androidx.compose.material.icons.filled.DragHandle
import androidx.compose.material.icons.filled.Palette
import androidx.compose.material.icons.filled.SwapHoriz
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.mutableStateMapOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.layout.LayoutCoordinates
import androidx.compose.ui.layout.onGloballyPositioned
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.zIndex
import androidx.core.content.edit
import com.mmdparsadev.cheghad.R
import com.mmdparsadev.cheghad.data.models.CurrencyItem
import com.mmdparsadev.cheghad.data.models.CurrencyType
import com.mmdparsadev.cheghad.ui.components.adaptiveDp
import com.mmdparsadev.cheghad.ui.components.adaptiveSp
import com.mmdparsadev.cheghad.ui.components.isTvDevice
import com.mmdparsadev.cheghad.utils.HapticType
import com.mmdparsadev.cheghad.utils.HapticUtils
import com.mmdparsadev.cheghad.utils.getLocalizedTitle

data class HomeRowConfig(
    val id: Int,
    val isMerged: Boolean,
    val style: String,
    val isColored: Boolean
)

@Composable
fun BentoGrid(
    items: List<CurrencyItem>,
    homeSymbols: List<String>,
    modifier: Modifier = Modifier,
    isEditing: Boolean = false,
    colorSchemeMode: String = "standard",
    digitType: String = "fa",
    onSymbolsChanged: (List<String>) -> Unit = {},
    onClickItem: (CurrencyItem) -> Unit = {}
) {
    val motionScheme = MaterialTheme.motionScheme
    val context = LocalContext.current
    val sharedPrefs = remember { context.getSharedPreferences("app_prefs", Context.MODE_PRIVATE) }

    var row1Merged by remember { mutableStateOf(sharedPrefs.getBoolean("row1_merged", true)) }
    var row2Merged by remember { mutableStateOf(sharedPrefs.getBoolean("row2_merged", false)) }
    var row3Merged by remember { mutableStateOf(sharedPrefs.getBoolean("row3_merged", false)) }

    var row1Colored by remember { mutableStateOf(sharedPrefs.getBoolean("row1_colored", true)) }
    var row2Colored by remember { mutableStateOf(sharedPrefs.getBoolean("row2_colored", true)) }
    var row3Colored by remember { mutableStateOf(sharedPrefs.getBoolean("row3_colored", false)) }

    val onRowMergeToggled: (Int, Boolean) -> Unit = { rowId, merged ->
        when (rowId) {
            1 -> {
                row1Merged = merged
                sharedPrefs.edit { putBoolean("row1_merged", merged) }
            }
            2 -> {
                row2Merged = merged
                sharedPrefs.edit { putBoolean("row2_merged", merged) }
            }
            3 -> {
                row3Merged = merged
                sharedPrefs.edit { putBoolean("row3_merged", merged) }
            }
        }
    }

    val onRowColorToggled: (Int, Boolean) -> Unit = { rowId, colored ->
        when (rowId) {
            1 -> {
                row1Colored = colored
                sharedPrefs.edit { putBoolean("row1_colored", colored) }
            }
            2 -> {
                row2Colored = colored
                sharedPrefs.edit { putBoolean("row2_colored", colored) }
            }
            3 -> {
                row3Colored = colored
                sharedPrefs.edit { putBoolean("row3_colored", colored) }
            }
        }
    }

    val rowsConfig = remember(row1Merged, row2Merged, row3Merged, row1Colored, row2Colored, row3Colored) {
        listOf(
            HomeRowConfig(id = 1, isMerged = row1Merged, style = "hero", isColored = row1Colored),
            HomeRowConfig(id = 2, isMerged = row2Merged, style = "secondary", isColored = row2Colored),
            HomeRowConfig(id = 3, isMerged = row3Merged, style = "small", isColored = row3Colored)
        )
    }

    val slotIndices = remember(rowsConfig) {
        var currentSlotIndex = 0
        rowsConfig.map { row ->
            if (row.isMerged) {
                listOf(currentSlotIndex++)
            } else {
                listOf(currentSlotIndex, currentSlotIndex + 1).also { currentSlotIndex += 2 }
            }
        }
    }

    val totalSlots = remember(row1Merged, row2Merged, row3Merged) {
        (if (row1Merged) 1 else 2) + (if (row2Merged) 1 else 2) + (if (row3Merged) 1 else 2)
    }

    val finalHomeSymbols = remember(homeSymbols, totalSlots, items) {
        val list = homeSymbols.toMutableList()
        while (list.size < totalSlots) {
            val nextAvailable = items.firstOrNull { it.symbol !in list }?.symbol ?: "USD"
            list.add(nextAvailable)
        }
        list
    }

    val upColor = if (colorSchemeMode == "inverted") MaterialTheme.colorScheme.error else Color(0xFF4CAF50)
    val downColor = if (colorSchemeMode == "inverted") Color(0xFF4CAF50) else MaterialTheme.colorScheme.error

    var draggedIndex by remember { mutableStateOf<Int?>(null) }
    var dragOffset by remember { mutableStateOf(Offset.Zero) }
    var replaceSlotIndex by remember { mutableStateOf<Int?>(null) }

    val itemDisplacements = remember { mutableStateMapOf<String, Offset>() }
    var parentCoordinates by remember { mutableStateOf<LayoutCoordinates?>(null) }
    val slotCoordinates = remember { mutableStateListOf<LayoutCoordinates?>().apply { repeat(10) { add(null) } } }

    @Composable
    fun DraggableCardContainer(
        slotIndex: Int,
        symbol: String?,
        shape: RoundedCornerShape,
        modifier: Modifier = Modifier,
        content: @Composable BoxScope.() -> Unit
    ) {
        val isDragging = draggedIndex == slotIndex
        val targetDisplacement = if (isDragging) dragOffset else (itemDisplacements[symbol ?: ""] ?: Offset.Zero)

        val animatedOffset by animateOffsetAsState(
            targetValue = targetDisplacement,
            animationSpec = spring(stiffness = Spring.StiffnessMediumLow, dampingRatio = Spring.DampingRatioLowBouncy),
            label = "CardPosition",
            finishedListener = {
                if (!isDragging && symbol != null) {
                    itemDisplacements.remove(symbol)
                }
            }
        )

        Box(
            modifier = modifier
                .onGloballyPositioned { coords ->
                    if (slotIndex < slotCoordinates.size) {
                        slotCoordinates[slotIndex] = coords
                    }
                }
                .zIndex(if (isDragging) 100f else 1f)
                .graphicsLayer {
                    translationX = animatedOffset.x
                    translationY = animatedOffset.y
                    if (isDragging) {
                        scaleX = 1.08f
                        scaleY = 1.08f
                        shadowElevation = 16.dp.toPx()
                        alpha = 0.95f
                    }
                }
                .then(
                    if (isEditing) {
                        Modifier.border(
                            width = adaptiveDp(1.5f),
                            color = if (isDragging) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.primary.copy(alpha = 0.4f),
                            shape = shape
                        )
                    } else Modifier
                )
        ) {
            content()
            AnimatedVisibility(
                visible = isEditing,
                enter = fadeIn() + scaleIn(initialScale = 0.7f),
                exit = fadeOut() + scaleOut(targetScale = 0.7f),
                modifier = Modifier.align(Alignment.TopEnd)
            ) {
                Box(
                    modifier = Modifier
                        .padding(adaptiveDp(12f))
                        .size(adaptiveDp(24f))
                        .clip(CircleShape)
                        .background(MaterialTheme.colorScheme.primary)
                ) {
                    Icon(
                        imageVector = Icons.Default.DragHandle,
                        contentDescription = "Drag",
                        tint = MaterialTheme.colorScheme.onPrimary,
                        modifier = Modifier.size(adaptiveDp(14f)).align(Alignment.Center)
                    )
                }
            }

            AnimatedVisibility(
                visible = isEditing,
                enter = fadeIn() + scaleIn(initialScale = 0.7f),
                exit = fadeOut() + scaleOut(targetScale = 0.7f),
                modifier = Modifier.align(Alignment.TopStart)
            ) {
                Box(
                    modifier = Modifier
                        .padding(adaptiveDp(12f))
                        .size(adaptiveDp(24f))
                        .clip(CircleShape)
                        .background(MaterialTheme.colorScheme.secondary)
                        .clickable { replaceSlotIndex = slotIndex }
                ) {
                    Icon(
                        imageVector = Icons.Default.SwapHoriz,
                        contentDescription = "Replace",
                        tint = MaterialTheme.colorScheme.onSecondary,
                        modifier = Modifier.size(adaptiveDp(14f)).align(Alignment.Center)
                    )
                }
            }
        }
    }

    @Composable
    fun BentoSlotCard(
        slotIdx: Int,
        rowStyle: String,
        isMerged: Boolean,
        isColored: Boolean,
        containerModifier: Modifier,
        cardModifier: Modifier = Modifier
    ) {
        val symbol = finalHomeSymbols.getOrNull(slotIdx)
        val item = items.find { it.symbol == symbol }
        DraggableCardContainer(
            slotIndex = slotIdx,
            symbol = symbol,
            shape = RoundedCornerShape(adaptiveDp(28f)),
            modifier = containerModifier
        ) {
            RenderCard(
                style = rowStyle,
                item = item,
                isMerged = isMerged,
                onClickItem = onClickItem,
                isEditing = isEditing,
                digitType = digitType,
                colorSchemeMode = colorSchemeMode,
                upColor = upColor,
                downColor = downColor,
                coloredCardsMode = isColored,
                modifier = cardModifier
            )
        }
    }

    Box(
        modifier = modifier
            .fillMaxWidth()
            .onGloballyPositioned { coords -> parentCoordinates = coords }
            .then(
                if (isEditing) {
                    Modifier.pointerInput(finalHomeSymbols, totalSlots) {
                        detectDragGestures(
                            onDragStart = { startPosition ->
                                val activeParentCoords = parentCoordinates
                                if (activeParentCoords != null && activeParentCoords.isAttached) {
                                    for (i in 0 until totalSlots) {
                                        val slotCoords = slotCoordinates[i]
                                        if (slotCoords != null && slotCoords.isAttached &&
                                            activeParentCoords.localBoundingBoxOf(slotCoords).contains(startPosition)
                                        ) {
                                            draggedIndex = i
                                            dragOffset = Offset.Zero
                                            break
                                        }
                                    }
                                }
                            },
                            onDrag = { change, dragAmount ->
                                change.consume()
                                dragOffset += dragAmount

                                val activeParentCoords = parentCoordinates
                                val activeDraggedIndex = draggedIndex
                                if (activeDraggedIndex != null && activeParentCoords != null && activeParentCoords.isAttached) {
                                    val draggedCoords = slotCoordinates[activeDraggedIndex]
                                    if (draggedCoords != null && draggedCoords.isAttached) {
                                        val draggedBounds = activeParentCoords.localBoundingBoxOf(draggedCoords)
                                        val draggedCenter = draggedBounds.center + dragOffset

                                        for (j in 0 until totalSlots) {
                                            if (j == activeDraggedIndex) continue
                                            val otherCoords = slotCoordinates[j] ?: continue
                                            if (!otherCoords.isAttached) continue
                                            val otherBounds = activeParentCoords.localBoundingBoxOf(otherCoords)
                                            if (otherBounds.contains(draggedCenter)) {
                                                val newList = finalHomeSymbols.toMutableList()
                                                val idDragged = newList[activeDraggedIndex]
                                                val idOther = newList[j]
                                                newList[activeDraggedIndex] = idOther
                                                newList[j] = idDragged

                                                // Seed the displaced card's start offset so it glides into the freed slot,
                                                // and shift dragOffset so the dragged card stays glued to the finger.
                                                val jumpOffset = otherBounds.center - draggedBounds.center
                                                itemDisplacements[idOther] = -jumpOffset
                                                dragOffset -= jumpOffset

                                                HapticUtils.vibrate(context, HapticType.LIGHT)
                                                onSymbolsChanged(newList)
                                                draggedIndex = j
                                                break
                                            }
                                        }
                                    }
                                }
                            },
                            onDragEnd = {
                                draggedIndex = null
                                dragOffset = Offset.Zero
                            },
                            onDragCancel = {
                                draggedIndex = null
                                dragOffset = Offset.Zero
                            }
                        )
                    }
                } else Modifier
            )
    ) {
        Column(
            modifier = Modifier.fillMaxWidth(),
            verticalArrangement = Arrangement.spacedBy(adaptiveDp(12f))
        ) {
            rowsConfig.forEachIndexed { rowIndex, rowConfig ->
                AnimatedVisibility(
                    visible = isEditing,
                    enter = fadeIn(motionScheme.defaultEffectsSpec()) + expandVertically(motionScheme.defaultSpatialSpec()),
                    exit = fadeOut(motionScheme.defaultEffectsSpec()) + shrinkVertically(motionScheme.defaultSpatialSpec())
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
                            TextButton(
                                onClick = {
                                    HapticUtils.vibrate(context, HapticType.LIGHT)
                                    onRowColorToggled(rowConfig.id, !rowConfig.isColored)
                                },
                                contentPadding = PaddingValues(horizontal = adaptiveDp(8f), vertical = adaptiveDp(4f)),
                                modifier = Modifier.height(adaptiveDp(28f))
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

                            TextButton(
                                onClick = {
                                    HapticUtils.vibrate(context, HapticType.LIGHT)
                                    onRowMergeToggled(rowConfig.id, !rowConfig.isMerged)
                                },
                                contentPadding = PaddingValues(horizontal = adaptiveDp(8f), vertical = adaptiveDp(4f)),
                                modifier = Modifier.height(adaptiveDp(28f))
                            ) {
                                Icon(
                                    imageVector = if (rowConfig.isMerged) Icons.AutoMirrored.Filled.CallSplit else Icons.AutoMirrored.Filled.CallMerge,
                                    contentDescription = null,
                                    modifier = Modifier.size(adaptiveDp(16f))
                                )
                                Spacer(modifier = Modifier.width(adaptiveDp(4f)))
                                Text(
                                    text = stringResource(if (rowConfig.isMerged) R.string.integration_customize else R.string.separation_customize),
                                    fontSize = adaptiveSp(11f),
                                    fontWeight = FontWeight.Bold
                                )
                            }
                        }
                    }
                }

                val slots = slotIndices.getOrNull(rowIndex) ?: emptyList()
                AnimatedContent(
                    targetState = rowConfig.isMerged,
                    transitionSpec = {
                        (fadeIn(motionScheme.defaultEffectsSpec()) + scaleIn(animationSpec = motionScheme.defaultSpatialSpec(), initialScale = 0.95f))
                            .togetherWith(fadeOut(motionScheme.defaultEffectsSpec()) + scaleOut(animationSpec = motionScheme.defaultSpatialSpec(), targetScale = 0.95f))
                    },
                    label = "RowMergeTransition"
                ) { isMergedState ->
                    val isTv = isTvDevice()
                    if (isTv) {
                        // On TV, row 1 sits as a large side-by-side anchor while rows 2 and 3 stack next to it.
                        if (rowConfig.id == 1) {
                            Row(
                                modifier = Modifier.fillMaxWidth().height(IntrinsicSize.Max),
                                horizontalArrangement = Arrangement.spacedBy(adaptiveDp(16f)),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Box(modifier = Modifier.weight(1.2f).fillMaxHeight()) {
                                    if (isMergedState) {
                                        BentoSlotCard(
                                            slotIdx = slots.getOrNull(0) ?: 0,
                                            rowStyle = rowConfig.style,
                                            isMerged = true,
                                            isColored = rowConfig.isColored,
                                            containerModifier = Modifier.fillMaxSize(),
                                            cardModifier = Modifier.fillMaxSize()
                                        )
                                    } else {
                                        Row(
                                            modifier = Modifier.fillMaxSize().height(IntrinsicSize.Max),
                                            horizontalArrangement = Arrangement.spacedBy(adaptiveDp(12f))
                                        ) {
                                            slots.forEach { slotIdx ->
                                                BentoSlotCard(
                                                    slotIdx = slotIdx,
                                                    rowStyle = rowConfig.style,
                                                    isMerged = false,
                                                    isColored = rowConfig.isColored,
                                                    containerModifier = Modifier.weight(1f).fillMaxHeight(),
                                                    cardModifier = Modifier.fillMaxSize()
                                                )
                                            }
                                        }
                                    }
                                }

                                Column(
                                    modifier = Modifier.weight(1.8f).fillMaxHeight(),
                                    verticalArrangement = Arrangement.spacedBy(adaptiveDp(12f))
                                ) {
                                    rowsConfig.filter { it.id > 1 }.forEach { subRow ->
                                        val subSlots = slotIndices.getOrNull(subRow.id - 1) ?: emptyList()
                                        if (subRow.isMerged) {
                                            BentoSlotCard(
                                                slotIdx = subSlots.getOrNull(0) ?: 0,
                                                rowStyle = subRow.style,
                                                isMerged = true,
                                                isColored = subRow.isColored,
                                                containerModifier = Modifier.fillMaxWidth().weight(1f),
                                                cardModifier = Modifier.fillMaxSize()
                                            )
                                        } else {
                                            Row(
                                                modifier = Modifier.fillMaxWidth().weight(1f).height(IntrinsicSize.Max),
                                                horizontalArrangement = Arrangement.spacedBy(adaptiveDp(12f))
                                            ) {
                                                subSlots.forEach { slotIdx ->
                                                    BentoSlotCard(
                                                        slotIdx = slotIdx,
                                                        rowStyle = subRow.style,
                                                        isMerged = false,
                                                        isColored = subRow.isColored,
                                                        containerModifier = Modifier.weight(1f).fillMaxHeight(),
                                                        cardModifier = Modifier.fillMaxSize()
                                                    )
                                                }
                                            }
                                        }
                                    }
                                }
                            }
                        } else {
                            Spacer(modifier = Modifier.height(0.dp))
                        }
                    } else if (isMergedState) {
                        BentoSlotCard(
                            slotIdx = slots.getOrNull(0) ?: 0,
                            rowStyle = rowConfig.style,
                            isMerged = true,
                            isColored = rowConfig.isColored,
                            containerModifier = Modifier.fillMaxWidth()
                        )
                    } else {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(adaptiveDp(12f))
                        ) {
                            slots.forEach { slotIdx ->
                                BentoSlotCard(
                                    slotIdx = slotIdx,
                                    rowStyle = rowConfig.style,
                                    isMerged = false,
                                    isColored = rowConfig.isColored,
                                    containerModifier = Modifier.weight(1f)
                                )
                            }
                        }
                    }
                }
            }
        }
    }

    replaceSlotIndex?.let { slotIdx ->
        ReplaceHomeSlotDialog(
            availableItems = items.filter { it.symbol !in finalHomeSymbols.take(totalSlots) },
            onSelect = { selectedItem ->
                val newList = finalHomeSymbols.toMutableList()
                if (slotIdx < newList.size) {
                    newList[slotIdx] = selectedItem.symbol
                    onSymbolsChanged(newList)
                }
                replaceSlotIndex = null
            },
            onDismiss = {
                HapticUtils.vibrate(context, HapticType.LIGHT)
                replaceSlotIndex = null
            }
        )
    }
}

@Composable
private fun ReplaceHomeSlotDialog(
    availableItems: List<CurrencyItem>,
    onSelect: (CurrencyItem) -> Unit,
    onDismiss: () -> Unit
) {
    AlertDialog(
        onDismissRequest = onDismiss,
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
                        .heightIn(max = adaptiveDp(280f)),
                    verticalArrangement = Arrangement.spacedBy(adaptiveDp(8f))
                ) {
                    items(availableItems) { item ->
                        Card(
                            colors = CardDefaults.cardColors(
                                containerColor = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.5f)
                            ),
                            shape = RoundedCornerShape(adaptiveDp(12f)),
                            modifier = Modifier
                                .fillMaxWidth()
                                .clickable { onSelect(item) }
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
            TextButton(onClick = onDismiss) {
                Text(stringResource(R.string.cancel), color = MaterialTheme.colorScheme.error)
            }
        }
    )
}
