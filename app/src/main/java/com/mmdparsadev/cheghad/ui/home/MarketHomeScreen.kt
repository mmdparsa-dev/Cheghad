package com.mmdparsadev.cheghad.ui.home

import androidx.compose.foundation.gestures.detectDragGesturesAfterLongPress
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyListState
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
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
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.layout.onGloballyPositioned
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.zIndex
import com.mmdparsadev.cheghad.R
import com.mmdparsadev.cheghad.data.models.CurrencyItem
import com.mmdparsadev.cheghad.data.models.CurrencyType
import com.mmdparsadev.cheghad.ui.ExpressivePullToRefreshBox
import com.mmdparsadev.cheghad.ui.components.adaptiveDp
import com.mmdparsadev.cheghad.ui.components.adaptiveSp
import com.mmdparsadev.cheghad.ui.components.isTvDevice
import com.mmdparsadev.cheghad.ui.theme.getFontFamilyForText
import com.mmdparsadev.cheghad.ui.viewmodel.CurrencyUiState
import com.mmdparsadev.cheghad.utils.HapticType
import com.mmdparsadev.cheghad.utils.HapticUtils
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import kotlinx.coroutines.yield
import kotlin.math.roundToInt
import kotlin.time.Duration.Companion.milliseconds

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
    val isTv = isTvDevice()
    val horizontalPad = if (isTv) 28.dp else adaptiveDp(16f)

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
                val orderMap = marketCustomOrder.withIndex()
                    .associate { (val index, val value) -> value to index }
                filteredItems.sortedBy { orderMap[it.id] ?: Int.MAX_VALUE }
            }

            else -> filteredItems
        }
    }

    val currentSortedItemsState = rememberUpdatedState(sortedItems)
    val currentMarketOrderState = rememberUpdatedState(marketCustomOrder)

    LaunchedEffect(draggedItemId, pointerYInViewport, listViewportHeight) {
        if (draggedItemId != null && listViewportHeight > 0) {
            val threshold = with(density) { 80.dp.toPx() }
            val maxScrollSpeed = 15f
            while (true) {
                var scrollAmount = 0f
                if (pointerYInViewport < threshold && pointerYInViewport > 0) {
                    scrollAmount = -maxScrollSpeed * ((threshold - pointerYInViewport) / threshold)
                } else if (pointerYInViewport > listViewportHeight - threshold) {
                    scrollAmount =
                        maxScrollSpeed * ((pointerYInViewport - (listViewportHeight - threshold)) / threshold)
                }
                if (scrollAmount != 0f) {
                    homeScrollState.dispatchRawDelta(scrollAmount)
                    totalDragY += scrollAmount
                }
                yield()
                delay(10.milliseconds)
            }
        }
    }

    ExpressivePullToRefreshBox(
        isRefreshing = uiState.isLoading,
        onRefresh = onRefresh,
        modifier = Modifier
            .fillMaxSize()
            .padding(innerPadding)
    ) {
        LazyColumn(
            state = homeScrollState,
            modifier = Modifier
                .fillMaxSize()
                .onGloballyPositioned {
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
                    modifier = Modifier.padding(horizontal = horizontalPad)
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
                    modifier = Modifier.padding(horizontal = horizontalPad)
                )
            }
            item { Spacer(modifier = Modifier.height(adaptiveDp(20f))) }
            item {
                CategoryChips(
                    selectedCategory = uiState.selectedCategory,
                    onCategorySelected = { cat ->
                        onCategorySelected(cat)
                        coroutineScope.launch {
                            val headerIdx = homeScrollState.layoutInfo.visibleItemsInfo
                                .firstOrNull { (it.key as? String)?.startsWith("cat_header_") == true }
                                ?.index ?: 7
                            homeScrollState.animateScrollToItem(headerIdx)
                        }
                    },
                    modifier = Modifier.padding(horizontal = horizontalPad)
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
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = horizontalPad),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    val title = stringResource(categoryTitleRes)
                    Text(
                        text = title,
                        fontSize = 18.sp,
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.onBackground,
                        fontFamily = getFontFamilyForText()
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

            fun moveSortedItem(fromIdx: Int, toIdx: Int) {
                if (fromIdx !in sortedItems.indices || toIdx !in sortedItems.indices) return
                val newList = currentMarketOrderState.value.toMutableList()
                filteredItems.forEach { if (it.id !in newList) newList.add(it.id) }
                val idx1 = newList.indexOf(sortedItems[fromIdx].id)
                val idx2 = newList.indexOf(sortedItems[toIdx].id)
                if (idx1 != -1 && idx2 != -1) {
                    val tmp = newList[idx1]
                    newList[idx1] = newList[idx2]
                    newList[idx2] = tmp
                    HapticUtils.vibrate(context, HapticType.LIGHT)
                    onMarketCustomOrderChanged(newList)
                    onPersistCustomOrder(newList)
                }
            }

            if (isTv && !(isEditingCustomSort && bottomListSortOrder == "custom")) {
                val tvRows = sortedItems.chunked(2)
                itemsIndexed(
                    tvRows,
                    key = { _, row -> row.joinToString("_") { it.id } }) { rowIdx, pair ->
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = horizontalPad),
                        horizontalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        pair.forEach { item ->
                            Box(modifier = Modifier.weight(1f)) {
                                AssetListItem(
                                    item = item,
                                    colorSchemeMode = colorSchemeMode,
                                    digitType = digitType,
                                    onClick = { onAssetClick(item) },
                                    onLongClick = { onAssetHide(item.id) }
                                )
                            }
                        }
                        if (pair.size == 1) {
                            Spacer(modifier = Modifier.weight(1f))
                        }
                    }
                    if (rowIdx < tvRows.lastIndex) {
                        Spacer(modifier = Modifier.height(10.dp))
                    }
                }
            } else {
                itemsIndexed(sortedItems, key = { _, item -> item.id }) { index, item ->
                    val isDragging = draggedItemId == item.id
                    var itemTopInWindow by remember { mutableFloatStateOf(0f) }

                    val dragOffset = if (isDragging && itemHeightPx > 0 && initialIndex != null) {
                        totalDragY - (index - initialIndex!!) * itemHeightPx
                    } else 0f

                    Box(
                        modifier = Modifier
                            .padding(horizontal = horizontalPad)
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
                            isReordering = isEditingCustomSort && bottomListSortOrder == "custom",
                            canMoveUp = index > 0,
                            canMoveDown = index < sortedItems.lastIndex,
                            onMoveUp = { moveSortedItem(index, index - 1) },
                            onMoveDown = { moveSortedItem(index, index + 1) },
                            modifier = Modifier
                                .pointerInput(
                                    item.id,
                                    isEditingCustomSort,
                                    bottomListSortOrder,
                                    isTv
                                ) {
                                    if (!isTv && isEditingCustomSort && bottomListSortOrder == "custom") {
                                        detectDragGesturesAfterLongPress(
                                            onDragStart = { offset ->
                                                HapticUtils.vibrate(context, HapticType.MEDIUM)
                                                draggedItemId = item.id
                                                initialIndex =
                                                    currentSortedItemsState.value.indexOfFirst { it.id == item.id }
                                                totalDragY = 0f
                                                pointerYInViewport =
                                                    offset.y + (itemTopInWindow - listTopOnScreen)
                                            },
                                            onDrag = { change, dragAmount ->
                                                change.consume()
                                                totalDragY += dragAmount.y
                                                pointerYInViewport += dragAmount.y

                                                if (itemHeightPx > 0) {
                                                    val latestList = currentSortedItemsState.value
                                                    val nowIdx =
                                                        latestList.indexOfFirst { it.id == item.id }
                                                    val startIdx = initialIndex ?: nowIdx
                                                    val targetIdx =
                                                        (startIdx + (totalDragY / itemHeightPx).roundToInt())
                                                            .coerceIn(0, latestList.lastIndex)

                                                    if (targetIdx != nowIdx) {
                                                        HapticUtils.vibrate(
                                                            context,
                                                            HapticType.LIGHT
                                                        )
                                                        val newList =
                                                            currentMarketOrderState.value.toMutableList()
                                                        filteredItems.forEach {
                                                            if (it.id !in newList) newList.add(
                                                                it.id
                                                            )
                                                        }
                                                        val idx1 = newList.indexOf(item.id)
                                                        val idx2 =
                                                            newList.indexOf(latestList[targetIdx].id)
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
                                        itemHeightPx =
                                            coords.size.height.toFloat() + with(density) { 8.dp.toPx() }
                                    }
                                }
                        )
                    }
                    if (index < sortedItems.size - 1) {
                        Spacer(modifier = Modifier.height(8.dp))
                    }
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
                    fontFamily = getFontFamilyForText(),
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
