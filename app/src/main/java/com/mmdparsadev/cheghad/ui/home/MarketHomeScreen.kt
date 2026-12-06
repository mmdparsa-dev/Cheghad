package com.mmdparsadev.cheghad.ui.home

import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.animateDpAsState
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.scaleIn
import androidx.compose.animation.scaleOut
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.ExperimentalFoundationApi
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.combinedClickable
import androidx.compose.foundation.gestures.detectDragGesturesAfterLongPress
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyListState
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.Sort
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material.icons.filled.KeyboardArrowDown
import androidx.compose.material.icons.filled.Reorder
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.ripple
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.layout.onGloballyPositioned
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.LocalLocale
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.zIndex
import com.mmdparsadev.cheghad.R
import com.mmdparsadev.cheghad.data.models.CurrencyItem
import com.mmdparsadev.cheghad.data.models.CurrencyType
import com.mmdparsadev.cheghad.ui.ExpressiveConnectedButtonGroup
import com.mmdparsadev.cheghad.ui.ExpressivePullToRefreshBox
import com.mmdparsadev.cheghad.ui.components.adaptiveDp
import com.mmdparsadev.cheghad.ui.components.adaptiveSp
import com.mmdparsadev.cheghad.ui.components.isTvDevice
import com.mmdparsadev.cheghad.ui.rememberTvFocusState
import com.mmdparsadev.cheghad.ui.theme.getFontFamilyForText
import com.mmdparsadev.cheghad.ui.viewmodel.CurrencyUiState
import com.mmdparsadev.cheghad.utils.HapticType
import com.mmdparsadev.cheghad.utils.HapticUtils
import com.mmdparsadev.cheghad.utils.formatPercent
import com.mmdparsadev.cheghad.utils.formatPrice
import com.mmdparsadev.cheghad.utils.getLocalizedTitle
import com.mmdparsadev.cheghad.utils.toLocalizedDigits
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import kotlinx.coroutines.yield
import java.text.SimpleDateFormat
import java.util.Date
import kotlin.math.abs
import kotlin.math.roundToInt

@Composable
fun MarketHomeScreen(
    uiState: CurrencyUiState,
    innerPadding: PaddingValues,
    homeScrollState: LazyListState,
    homeItemSymbols: List<String>,
    isEditingHome: Boolean,
    onToggleEditHome: () -> Unit,
    calendarType: String,
    colorSchemeMode: String,
    digitType: String,
    bottomListSortOrder: String,
    onSortOrderSelected: (String) -> Unit,
    isEditingCustomSort: Boolean,
    onToggleEditCustomSort: () -> Unit,
    marketCustomOrder: List<String>,
    onMarketCustomOrderChanged: (List<String>) -> Unit,
    onPersistCustomOrder: (List<String>) -> Unit,
    onHomeSymbolsChanged: (List<String>) -> Unit,
    onRefresh: () -> Unit,
    onCategorySelected: (String) -> Unit,
    onAssetClick: (CurrencyItem) -> Unit,
    onAssetHide: (String) -> Unit
) {
    val context = LocalContext.current
    val coroutineScope = rememberCoroutineScope()
    val density = LocalDensity.current

    var draggedItemId by remember { mutableStateOf<String?>(null) }
    var initialIndex by remember { mutableStateOf<Int?>(null) }
    var totalDragY by remember { mutableFloatStateOf(0f) }
    var itemHeightPx by remember { mutableFloatStateOf(0f) }

    var pointerYInViewport by remember { mutableFloatStateOf(0f) }
    var listViewportHeight by remember { mutableFloatStateOf(0f) }
    var listTopOnScreen by remember { mutableFloatStateOf(0f) }

    val selectedCat = uiState.selectedCategory
    val filteredItems = remember(uiState.items, selectedCat) {
        uiState.items.filter { item ->
            when (selectedCat) {
                "currency" -> item.category == CurrencyType.Currency
                "gold_and_coin" -> item.category == CurrencyType.GoldAndCoin
                "crypto" -> item.category == CurrencyType.Crypto
                else -> true
            }
        }
    }

    val sortedItems = remember(bottomListSortOrder, marketCustomOrder, filteredItems) {
        when (bottomListSortOrder) {
            "profitable" -> filteredItems.sortedByDescending { it.changePercentage }
            "loss-making" -> filteredItems.sortedBy { it.changePercentage }
            "custom" -> {
                val orderMap = marketCustomOrder.withIndex().associate { it.value to it.index }
                filteredItems.sortedBy { orderMap[it.id] ?: Int.MAX_VALUE }
            }
            else -> filteredItems
        }
    }

    val currentSortedItemsState = rememberUpdatedState(sortedItems)
    val currentMarketOrderState = rememberUpdatedState(marketCustomOrder)

    // Keep scrolling smoothly when the user drags an item near the top or bottom edge.
    LaunchedEffect(draggedItemId, pointerYInViewport, listViewportHeight) {
        if (draggedItemId != null && listViewportHeight > 0) {
            val threshold = with(density) { 80.dp.toPx() }
            val maxScrollSpeed = 15f
            while (true) {
                var scrollAmount = 0f
                if (pointerYInViewport < threshold && pointerYInViewport > 0) {
                    scrollAmount = -maxScrollSpeed * ((threshold - pointerYInViewport) / threshold)
                } else if (pointerYInViewport > listViewportHeight - threshold) {
                    scrollAmount = maxScrollSpeed * ((pointerYInViewport - (listViewportHeight - threshold)) / threshold)
                }
                if (scrollAmount != 0f) {
                    homeScrollState.dispatchRawDelta(scrollAmount)
                    totalDragY += scrollAmount
                }
                yield()
                delay(10)
            }
        }
    }

    ExpressivePullToRefreshBox(
        isRefreshing = uiState.isLoading,
        onRefresh = onRefresh,
        modifier = Modifier.fillMaxSize().padding(innerPadding)
    ) {
        LazyColumn(
            state = homeScrollState,
            modifier = Modifier.fillMaxSize().onGloballyPositioned {
                listViewportHeight = it.size.height.toFloat()
                listTopOnScreen = it.localToWindow(Offset.Zero).y
            }
        ) {
            item { Spacer(modifier = Modifier.height(adaptiveDp(16f))) }
            item {
                MarketTopAppBar(
                    uiState = uiState,
                    isEditingHome = isEditingHome,
                    calendarType = calendarType,
                    digitType = digitType,
                    onEditHome = onToggleEditHome,
                    modifier = Modifier.padding(horizontal = adaptiveDp(16f))
                )
            }
            item { Spacer(modifier = Modifier.height(adaptiveDp(16f))) }
            item {
                BentoGrid(
                    items = uiState.items,
                    homeSymbols = homeItemSymbols,
                    isEditing = isEditingHome,
                    colorSchemeMode = colorSchemeMode,
                    digitType = digitType,
                    onSymbolsChanged = onHomeSymbolsChanged,
                    onClickItem = onAssetClick,
                    modifier = Modifier.padding(horizontal = adaptiveDp(16f))
                )
            }
            item { Spacer(modifier = Modifier.height(adaptiveDp(20f))) }
            item {
                CategoryChips(
                    selectedCategory = uiState.selectedCategory,
                    onCategorySelected = { cat ->
                        onCategorySelected(cat)
                        coroutineScope.launch { homeScrollState.animateScrollToItem(6) }
                    },
                    modifier = Modifier.padding(horizontal = adaptiveDp(16f))
                )
            }
            item { Spacer(modifier = Modifier.height(adaptiveDp(16f))) }

            val categoryTitleRes = when (selectedCat) {
                "currency" -> R.string.category_currency
                "gold_and_coin" -> R.string.category_gold_and_coin
                "crypto" -> R.string.category_crypto
                else -> R.string.all_markets
            }

            item(key = "cat_header_$selectedCat") {
                Row(
                    modifier = Modifier.fillMaxWidth().padding(horizontal = adaptiveDp(16f)),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    val title = stringResource(categoryTitleRes)
                    Text(
                        text = title,
                        fontSize = 18.sp,
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.onBackground,
                        fontFamily = getFontFamilyForText(title)
                    )
                    SortOrderMenu(
                        bottomListSortOrder = bottomListSortOrder,
                        isEditingCustomSort = isEditingCustomSort,
                        onSortOrderSelected = onSortOrderSelected,
                        onToggleEditCustomSort = onToggleEditCustomSort
                    )
                }
            }

            item { Spacer(modifier = Modifier.height(12.dp)) }

            itemsIndexed(sortedItems, key = { _, item -> item.id }) { index, item ->
                val isDragging = draggedItemId == item.id
                var itemTopInWindow by remember { mutableFloatStateOf(0f) }

                // Offset compensates for LazyColumn item swaps so the card never jumps under the finger.
                val dragOffset = if (isDragging && itemHeightPx > 0 && initialIndex != null) {
                    totalDragY - (index - initialIndex!!) * itemHeightPx
                } else 0f

                Box(
                    modifier = Modifier
                        .padding(horizontal = adaptiveDp(16f))
                        .zIndex(if (isDragging) 100f else 1f)
                        .graphicsLayer {
                            if (isDragging) {
                                translationY = dragOffset
                                scaleX = 1.06f
                                scaleY = 1.06f
                                shadowElevation = 16.dp.toPx()
                            }
                        }
                        .animateItem()
                ) {
                    AssetListItem(
                        item = item,
                        colorSchemeMode = colorSchemeMode,
                        digitType = digitType,
                        onClick = { onAssetClick(item) },
                        onLongClick = { onAssetHide(item.id) },
                        isReordering = isEditingCustomSort,
                        modifier = Modifier
                            .pointerInput(item.id, isEditingCustomSort, bottomListSortOrder) {
                                if (isEditingCustomSort && bottomListSortOrder == "custom") {
                                    detectDragGesturesAfterLongPress(
                                        onDragStart = { offset ->
                                            HapticUtils.vibrate(context, HapticType.MEDIUM)
                                            draggedItemId = item.id
                                            initialIndex = currentSortedItemsState.value.indexOfFirst { it.id == item.id }
                                            totalDragY = 0f
                                            pointerYInViewport = offset.y + (itemTopInWindow - listTopOnScreen)
                                        },
                                        onDrag = { change, dragAmount ->
                                            change.consume()
                                            totalDragY += dragAmount.y
                                            pointerYInViewport += dragAmount.y

                                            if (itemHeightPx > 0) {
                                                val latestList = currentSortedItemsState.value
                                                val nowIdx = latestList.indexOfFirst { it.id == item.id }
                                                val startIdx = initialIndex ?: nowIdx
                                                val targetIdx = (startIdx + (totalDragY / itemHeightPx).roundToInt())
                                                    .coerceIn(0, latestList.lastIndex)

                                                if (targetIdx != nowIdx) {
                                                    HapticUtils.vibrate(context, HapticType.LIGHT)
                                                    val newList = currentMarketOrderState.value.toMutableList()
                                                    filteredItems.forEach { if (it.id !in newList) newList.add(it.id) }
                                                    val idx1 = newList.indexOf(item.id)
                                                    val idx2 = newList.indexOf(latestList[targetIdx].id)
                                                    if (idx1 != -1 && idx2 != -1) {
                                                        val tmp = newList[idx1]
                                                        newList[idx1] = newList[idx2]
                                                        newList[idx2] = tmp
                                                        onMarketCustomOrderChanged(newList)
                                                    }
                                                }
                                            }
                                        },
                                        onDragEnd = {
                                            onPersistCustomOrder(currentMarketOrderState.value)
                                            draggedItemId = null
                                            initialIndex = null
                                            totalDragY = 0f
                                            pointerYInViewport = 0f
                                            HapticUtils.vibrate(context, HapticType.SUCCESS)
                                        },
                                        onDragCancel = {
                                            draggedItemId = null
                                            initialIndex = null
                                            totalDragY = 0f
                                            pointerYInViewport = 0f
                                        }
                                    )
                                }
                            }
                            .onGloballyPositioned { coords ->
                                itemTopInWindow = coords.localToWindow(Offset.Zero).y
                                if (itemHeightPx == 0f || !isDragging) {
                                    itemHeightPx = coords.size.height.toFloat() + with(density) { 8.dp.toPx() }
                                }
                            }
                    )
                }
                if (index < sortedItems.size - 1) {
                    Spacer(modifier = Modifier.height(8.dp))
                }
            }

            item(key = "market_source_footer") {
                val sourceText = stringResource(R.string.market_footer_source)
                Text(
                    text = sourceText,
                    fontSize = adaptiveSp(12f),
                    fontWeight = FontWeight.Medium,
                    color = MaterialTheme.colorScheme.onBackground.copy(alpha = 0.55f),
                    textAlign = TextAlign.Center,
                    fontFamily = getFontFamilyForText(sourceText),
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(
                            start = adaptiveDp(16f),
                            end = adaptiveDp(16f),
                            top = adaptiveDp(20f),
                            bottom = adaptiveDp(8f)
                        )
                )
            }
            item { Spacer(modifier = Modifier.height(adaptiveDp(16f))) }
        }
    }
}

@Composable
private fun SortOrderMenu(
    bottomListSortOrder: String,
    isEditingCustomSort: Boolean,
    onSortOrderSelected: (String) -> Unit,
    onToggleEditCustomSort: () -> Unit
) {
    val motionScheme = MaterialTheme.motionScheme
    var isSortMenuExpanded by remember { mutableStateOf(false) }
    val currentSortStringRes = when (bottomListSortOrder) {
        "profitable" -> R.string.sort_profitable
        "loss-making" -> R.string.sort_loss_making
        "custom" -> R.string.sort_custom
        else -> R.string.sort_default
    }
    val currentSortText = stringResource(currentSortStringRes)
    val rotationAngle by animateFloatAsState(
        targetValue = if (isSortMenuExpanded) 180f else 0f,
        animationSpec = motionScheme.defaultSpatialSpec(),
        label = "SortArrowRotation"
    )
    val isSortActive = bottomListSortOrder != "default"

    Box {
        Surface(
            onClick = { isSortMenuExpanded = true },
            shape = CircleShape,
            color = if (isSortActive) MaterialTheme.colorScheme.primaryContainer else MaterialTheme.colorScheme.surfaceContainerHigh,
            contentColor = if (isSortActive) MaterialTheme.colorScheme.onPrimaryContainer else MaterialTheme.colorScheme.primary,
            tonalElevation = 2.dp,
            border = BorderStroke(
                1.dp,
                if (isSortActive) MaterialTheme.colorScheme.primary.copy(alpha = 0.5f)
                else MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.6f)
            )
        ) {
            Row(
                modifier = Modifier.padding(horizontal = 14.dp, vertical = 8.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                Icon(
                    imageVector = Icons.AutoMirrored.Filled.Sort,
                    contentDescription = "Sort",
                    tint = MaterialTheme.colorScheme.primary,
                    modifier = Modifier.size(16.dp)
                )
                Text(
                    text = currentSortText,
                    fontSize = 12.sp,
                    fontWeight = FontWeight.Bold,
                    color = if (isSortActive) MaterialTheme.colorScheme.onPrimaryContainer else MaterialTheme.colorScheme.onSurface,
                    fontFamily = getFontFamilyForText(currentSortText)
                )
                if (bottomListSortOrder == "custom") {
                    Surface(
                        onClick = onToggleEditCustomSort,
                        shape = CircleShape,
                        color = if (isEditingCustomSort) MaterialTheme.colorScheme.primary.copy(alpha = 0.2f) else Color.Transparent,
                        modifier = Modifier.size(24.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Default.Edit,
                            contentDescription = "Edit Custom Sort",
                            tint = if (isEditingCustomSort) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurfaceVariant,
                            modifier = Modifier.padding(5.dp).size(14.dp)
                        )
                    }
                }
                Icon(
                    imageVector = Icons.Default.KeyboardArrowDown,
                    contentDescription = null,
                    tint = if (isSortActive) MaterialTheme.colorScheme.onPrimaryContainer.copy(alpha = 0.7f) else MaterialTheme.colorScheme.onSurfaceVariant,
                    modifier = Modifier.size(18.dp).graphicsLayer { rotationZ = rotationAngle }
                )
            }
        }

        MaterialTheme(shapes = MaterialTheme.shapes.copy(extraSmall = RoundedCornerShape(20.dp))) {
            DropdownMenu(
                expanded = isSortMenuExpanded,
                onDismissRequest = { isSortMenuExpanded = false },
                modifier = Modifier
                    .background(MaterialTheme.colorScheme.surfaceContainerHigh)
                    .width(180.dp)
            ) {
                listOf(
                    "default" to R.string.sort_default,
                    "profitable" to R.string.sort_profitable,
                    "loss-making" to R.string.sort_loss_making,
                    "custom" to R.string.sort_custom
                ).forEach { (mode, stringRes) ->
                    val isSelected = bottomListSortOrder == mode
                    val itemText = stringResource(stringRes)
                    DropdownMenuItem(
                        text = {
                            Text(
                                text = itemText,
                                fontSize = 13.sp,
                                fontWeight = if (isSelected) FontWeight.ExtraBold else FontWeight.Medium,
                                color = if (isSelected) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurface,
                                fontFamily = getFontFamilyForText(itemText)
                            )
                        },
                        onClick = {
                            onSortOrderSelected(mode)
                            isSortMenuExpanded = false
                        },
                        leadingIcon = {
                            if (isSelected) {
                                Icon(
                                    imageVector = Icons.Default.Check,
                                    contentDescription = "Selected",
                                    tint = MaterialTheme.colorScheme.primary,
                                    modifier = Modifier.size(18.dp)
                                )
                            } else {
                                Spacer(modifier = Modifier.size(18.dp))
                            }
                        },
                        modifier = Modifier
                            .padding(horizontal = 6.dp, vertical = 2.dp)
                            .clip(RoundedCornerShape(12.dp))
                            .then(
                                if (isSelected) Modifier.background(MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.45f))
                                else Modifier
                            )
                    )
                }
            }
        }
    }
}

@Composable
fun MarketTopAppBar(
    uiState: CurrencyUiState,
    isEditingHome: Boolean,
    onEditHome: () -> Unit,
    modifier: Modifier = Modifier,
    calendarType: String = "jalali",
    digitType: String = "fa"
) {
    val motionScheme = MaterialTheme.motionScheme
    val currentLocale = LocalLocale.current.platformLocale
    val formattedToday = remember(calendarType, digitType, currentLocale) {
        val isEng = currentLocale.language == "en"
        val dateText = if (calendarType == "jalali") {
            try {
                val uLocale = android.icu.util.ULocale("fa_IR@calendar=persian")
                val cal = android.icu.util.Calendar.getInstance(uLocale)
                val year = cal.get(android.icu.util.Calendar.YEAR)
                val month = cal.get(android.icu.util.Calendar.MONTH) + 1
                val day = cal.get(android.icu.util.Calendar.DAY_OF_MONTH)
                val monthNames = if (isEng) {
                    listOf("Farvardin", "Ordibehesht", "Khordad", "Tir", "Mordad", "Shahrivar", "Mehr", "Aban", "Azar", "Dey", "Bahman", "Esfand")
                } else {
                    listOf("فروردین", "اردیبهشت", "خرداد", "تیر", "مرداد", "شهریور", "مهر", "آبان", "آذر", "دی", "بهمن", "اسفند")
                }
                "$day ${monthNames[month - 1]} $year"
            } catch (_: Exception) {
                SimpleDateFormat("yyyy/MM/dd", currentLocale).format(Date())
            }
        } else {
            SimpleDateFormat("d MMMM yyyy", currentLocale).format(Date())
        }
        dateText.toLocalizedDigits(digitType)
    }

    Row(
        modifier = modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Column {
            val appTitle = stringResource(R.string.app_name)
            val liveMarketStr = stringResource(R.string.live_market)
            Text(
                text = appTitle,
                fontSize = adaptiveSp(20f),
                fontWeight = FontWeight.Bold,
                color = MaterialTheme.colorScheme.onBackground,
                fontFamily = getFontFamilyForText(appTitle)
            )
            val timeDisplay = if (uiState.lastUpdatedTime.isNotEmpty()) {
                "$formattedToday • ${uiState.lastUpdatedTime.toLocalizedDigits(digitType)}"
            } else {
                "$formattedToday • $liveMarketStr"
            }
            Text(
                text = timeDisplay,
                fontSize = adaptiveSp(10f),
                fontWeight = FontWeight.Bold,
                color = MaterialTheme.colorScheme.primary.copy(alpha = 0.7f),
                letterSpacing = 1.sp,
                fontFamily = getFontFamilyForText(timeDisplay)
            )
        }

        val editCornerRadius by animateDpAsState(
            targetValue = if (isEditingHome) adaptiveDp(22f) else adaptiveDp(12f),
            animationSpec = motionScheme.defaultSpatialSpec(),
            label = "EditShapeAnim"
        )
        val editBgColor by animateColorAsState(
            targetValue = if (isEditingHome) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.primaryContainer,
            animationSpec = motionScheme.defaultEffectsSpec(),
            label = "EditBgColorAnim"
        )
        val editFocus = rememberTvFocusState(
            isTv = isTvDevice(),
            focusedScale = 1.08f,
            focusedBorderWidth = 2.dp,
            unfocusedBorderWidth = 0.dp,
            unfocusedBorderColor = Color.Transparent
        )

        Box(
            modifier = Modifier
                .size(adaptiveDp(44f))
                .zIndex(if (editFocus.isFocused) 2f else 0f)
                .graphicsLayer {
                    scaleX = editFocus.scale
                    scaleY = editFocus.scale
                }
                .clip(RoundedCornerShape(editCornerRadius))
                .background(editBgColor)
                .then(
                    if (editFocus.isFocused) {
                        Modifier.border(editFocus.borderWidth, editFocus.borderColor, RoundedCornerShape(editCornerRadius))
                    } else Modifier
                )
                .clickable(
                    interactionSource = editFocus.interactionSource,
                    indication = ripple(bounded = true),
                    onClick = onEditHome
                ),
            contentAlignment = Alignment.Center
        ) {
            AnimatedContent(
                targetState = isEditingHome,
                transitionSpec = {
                    (scaleIn(motionScheme.defaultSpatialSpec()) + fadeIn(motionScheme.fastEffectsSpec()))
                        .togetherWith(scaleOut(motionScheme.fastEffectsSpec()) + fadeOut(motionScheme.fastEffectsSpec()))
                },
                label = "EditAnim"
            ) { editing ->
                Icon(
                    imageVector = if (editing) Icons.Default.Check else Icons.Default.Edit,
                    contentDescription = "Edit Home",
                    tint = if (editing) MaterialTheme.colorScheme.onPrimary else MaterialTheme.colorScheme.onPrimaryContainer,
                    modifier = Modifier.size(adaptiveDp(24f))
                )
            }
        }
    }
}

@Composable
fun CategoryChips(
    selectedCategory: String,
    onCategorySelected: (String) -> Unit,
    modifier: Modifier = Modifier
) {
    val categories = listOf("all", "currency", "gold_and_coin", "crypto")
    val context = LocalContext.current
    val categoryLabels = listOf(
        R.string.all_markets,
        R.string.category_currency,
        R.string.category_gold_and_coin,
        R.string.category_crypto
    )
    val selectedIndex = categories.indexOf(selectedCategory).coerceAtLeast(0)

    ExpressiveConnectedButtonGroup(
        modifier = modifier,
        itemsCount = categories.size,
        selectedIndex = selectedIndex,
        onSelect = {
            HapticUtils.vibrate(context, HapticType.LIGHT)
            onCategorySelected(categories[it])
        },
        spacing = 4.dp,
        height = 42.dp
    ) { index, isSelected ->
        Text(
            text = stringResource(categoryLabels[index]),
            fontSize = 12.sp,
            fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Medium
        )
    }
}

@OptIn(ExperimentalFoundationApi::class)
@Composable
fun AssetListItem(
    item: CurrencyItem,
    modifier: Modifier = Modifier,
    colorSchemeMode: String = "standard",
    digitType: String = "fa",
    onClick: () -> Unit = {},
    onLongClick: () -> Unit = {},
    isReordering: Boolean = false
) {
    val context = LocalContext.current
    val isTv = isTvDevice()
    val tvFocus = rememberTvFocusState(
        isTv = isTv,
        focusedScale = 1.02f,
        focusedBorderWidth = adaptiveDp(2.5f),
        unfocusedBorderWidth = adaptiveDp(1f),
        unfocusedBorderColor = MaterialTheme.colorScheme.outlineVariant
    )
    Row(
        modifier = modifier
            .fillMaxWidth()
            .zIndex(if (tvFocus.isFocused) 4f else 0f)
            .graphicsLayer {
                scaleX = tvFocus.scale
                scaleY = tvFocus.scale
            }
            .clip(CircleShape)
            .background(
                if (tvFocus.isFocused) MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.7f)
                else MaterialTheme.colorScheme.surface
            )
            .border(tvFocus.borderWidth, tvFocus.borderColor, CircleShape)
            .combinedClickable(
                enabled = !isReordering,
                interactionSource = tvFocus.interactionSource,
                indication = ripple(bounded = true),
                onClick = {
                    HapticUtils.vibrate(context, HapticType.LIGHT)
                    onClick()
                },
                onLongClick = {
                    HapticUtils.vibrate(context, HapticType.MEDIUM)
                    onLongClick()
                }
            )
            .padding(horizontal = adaptiveDp(24f), vertical = adaptiveDp(14f)),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.weight(1f)) {
            if (isReordering) {
                Icon(
                    imageVector = Icons.Default.Reorder,
                    contentDescription = "Reorder",
                    tint = MaterialTheme.colorScheme.primary,
                    modifier = Modifier.padding(end = adaptiveDp(12f)).size(adaptiveDp(20f))
                )
            }
            Box(
                modifier = Modifier
                    .size(adaptiveDp(40f))
                    .clip(CircleShape)
                    .background(MaterialTheme.colorScheme.secondaryContainer),
                contentAlignment = Alignment.Center
            ) {
                Text(item.symbol.take(3), fontSize = adaptiveSp(10f), fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.onSecondaryContainer)
            }
            Spacer(modifier = Modifier.width(adaptiveDp(12f)))
            Column {
                Text(getLocalizedTitle(item.symbol, item.title), fontSize = adaptiveSp(14f), fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.onBackground)
                Text(item.symbol, fontSize = adaptiveSp(12f), color = MaterialTheme.colorScheme.onBackground.copy(alpha = 0.6f))
            }
        }
        Column(horizontalAlignment = Alignment.End) {
            Text(
                text = formatPrice(item.currentPrice, digitType, item.symbol),
                fontSize = adaptiveSp(14f),
                fontWeight = FontWeight.Bold,
                color = MaterialTheme.colorScheme.onBackground
            )
            val isZeroChange = abs(item.changePercentage) < 0.001
            val isDark = MaterialTheme.colorScheme.background.red < 0.5f
            val isNegative = item.changePercentage < 0
            val upColor = if (colorSchemeMode == "inverted") MaterialTheme.colorScheme.error else Color(0xFF4CAF50)
            val downColor = if (colorSchemeMode == "inverted") Color(0xFF4CAF50) else MaterialTheme.colorScheme.error
            val color = when {
                isZeroChange -> if (isDark) Color.LightGray else Color.Gray
                isNegative -> downColor
                else -> upColor
            }
            Text(
                text = formatPercent(item.changePercentage, digitType),
                fontSize = adaptiveSp(12f),
                fontWeight = FontWeight.Bold,
                color = color
            )
        }
    }
}
