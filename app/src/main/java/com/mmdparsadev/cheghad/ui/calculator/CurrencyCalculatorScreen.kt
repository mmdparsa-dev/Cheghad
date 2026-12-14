package com.mmdparsadev.cheghad.ui.calculator

import android.content.Context
import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.SizeTransform
import androidx.compose.animation.core.CubicBezierEasing
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInHorizontally
import androidx.compose.animation.slideInVertically
import androidx.compose.animation.slideOutHorizontally
import androidx.compose.animation.slideOutVertically
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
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
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.History
import androidx.compose.material3.BottomSheetDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.FilledTonalIconButton
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButtonDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.SheetValue
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.rememberBottomSheetState
import androidx.compose.material3.ripple
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.scale
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalLocale
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.core.content.edit
import com.mmdparsadev.cheghad.R
import com.mmdparsadev.cheghad.data.models.CurrencyItem
import com.mmdparsadev.cheghad.ui.ExpressiveConnectedButtonGroup
import com.mmdparsadev.cheghad.ui.TvFocusableIconButton
import com.mmdparsadev.cheghad.ui.components.adaptiveSp
import com.mmdparsadev.cheghad.ui.components.isTvDevice
import com.mmdparsadev.cheghad.ui.rememberTvFocusState
import com.mmdparsadev.cheghad.utils.HapticType
import com.mmdparsadev.cheghad.utils.HapticUtils
import com.mmdparsadev.cheghad.utils.formatPrice
import com.mmdparsadev.cheghad.utils.getLocalizedTitle
import com.mmdparsadev.cheghad.utils.isIndexAsset
import com.mmdparsadev.cheghad.utils.parseTargetPrice
import com.mmdparsadev.cheghad.utils.toLocalizedDigits
import kotlinx.coroutines.launch
import kotlinx.serialization.json.Json

@Composable
fun CurrencyCalculatorScreen(
    items: List<CurrencyItem>,
    digitType: String,
    innerPadding: PaddingValues
) {
    val context = LocalContext.current
    val currentLocale = LocalLocale.current.platformLocale
    val isTv = isTvDevice()
    val convertibleItems = remember(items) { items.filter { !isIndexAsset(it.symbol) } }
    val usdTomanRate = remember(items) {
        items.find { it.symbol.equals("USD", ignoreCase = true) }?.currentPrice ?: 0.0
    }

    var calcSelectedItemId by rememberSaveable {
        mutableStateOf(
            convertibleItems.firstOrNull()?.id ?: ""
        )
    }
    val selectedItem =
        convertibleItems.find { it.id == calcSelectedItemId } ?: convertibleItems.firstOrNull()

    var quantityInput by rememberSaveable { mutableStateOf("1") }
    var tomanInput by rememberSaveable { mutableStateOf("") }
    var calculationMode by rememberSaveable { mutableIntStateOf(0) }

    val calcPrefs =
        remember(context) { context.getSharedPreferences("calculator_prefs", Context.MODE_PRIVATE) }
    var historyJson by rememberSaveable {
        mutableStateOf(
            calcPrefs.getString("calc_history", "[]") ?: "[]"
        )
    }
    val historyList = remember(historyJson) {
        try {
            Json.decodeFromString<List<CalculationHistoryItem>>(historyJson)
        } catch (_: Exception) {
            emptyList()
        }
    }

    val quantity = parseTargetPrice(quantityInput) ?: 0.0
    val unitPriceToman = resolveTomanUnitPrice(selectedItem, usdTomanRate)
    val totalToman = quantity * unitPriceToman
    val tomanEntered = parseTargetPrice(tomanInput) ?: 0.0

    val updateHistoryJson: (String) -> Unit = { encoded ->
        historyJson = encoded
        calcPrefs.edit { putString("calc_history", encoded) }
    }

    val addToHistory: (String, String, String, Int) -> Unit = { symbol, amount, result, mode ->
        val newItem = CalculationHistoryItem(symbol, amount, result, mode)
        val current = historyList.toMutableList()
        current.add(0, newItem)
        if (current.size > 20) current.removeAt(current.size - 1)
        updateHistoryJson(Json.encodeToString(current))
    }

    val scope = rememberCoroutineScope()
    val sheetState = rememberBottomSheetState(
        initialValue = SheetValue.Hidden,
        enabledValues = setOf(SheetValue.Hidden, SheetValue.Expanded)
    )
    var showHistorySheet by remember { mutableStateOf(false) }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .padding(innerPadding)
            .verticalScroll(rememberScrollState()),
        contentAlignment = Alignment.TopCenter
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .then(
                    if (isTv) Modifier
                        .widthIn(max = 880.dp)
                        .padding(horizontal = 32.dp, vertical = 16.dp)
                    else Modifier.padding(16.dp)
                ),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(vertical = 8.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = stringResource(R.string.calc_title),
                        fontSize = adaptiveSp(20f),
                        fontWeight = FontWeight.ExtraBold,
                        color = MaterialTheme.colorScheme.primary
                    )
                    Spacer(modifier = Modifier.height(2.dp))
                    Text(
                        text = stringResource(R.string.calc_subtitle),
                        fontSize = adaptiveSp(13f),
                        color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.6f)
                    )
                }

                Spacer(modifier = Modifier.width(8.dp))

                val latestItem = historyList.firstOrNull()
                val historyFocus = rememberTvFocusState(
                    isTv = isTv,
                    focusedScale = 1.06f,
                    focusedBorderWidth = 2.dp,
                    unfocusedBorderWidth = 0.dp,
                    unfocusedBorderColor = Color.Transparent
                )
                Box(
                    modifier = Modifier
                        .scale(historyFocus.scale)
                        .clip(CircleShape)
                        .background(
                            if (historyFocus.isFocused) MaterialTheme.colorScheme.primaryContainer.copy(
                                alpha = 0.65f
                            )
                            else MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.3f)
                        )
                        .then(
                            if (historyFocus.isFocused) {
                                Modifier.border(
                                    historyFocus.borderWidth,
                                    historyFocus.borderColor,
                                    CircleShape
                                )
                            } else Modifier
                        )
                        .clickable(
                            interactionSource = historyFocus.interactionSource,
                            indication = ripple(bounded = true)
                        ) { showHistorySheet = true }
                        .padding(horizontal = 12.dp, vertical = 6.dp)
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(
                            imageVector = Icons.Default.History,
                            contentDescription = "History",
                            tint = MaterialTheme.colorScheme.primary,
                            modifier = Modifier.size(18.dp)
                        )
                        Spacer(modifier = Modifier.width(6.dp))
                        AnimatedContent(
                            targetState = latestItem,
                            transitionSpec = {
                                (slideInVertically { it } + fadeIn()).togetherWith(
                                    slideOutVertically { -it } + fadeOut())
                            },
                            label = "HistoryCapsuleAnim"
                        ) { item ->
                            if (item != null) {
                                val displayText = if (item.mode == 0) {
                                    "${item.amount.toLocalizedDigits(digitType)} ${item.assetSymbol}"
                                } else {
                                    formatPrice(parseTargetPrice(item.amount) ?: 0.0, digitType)
                                }
                                Text(
                                    text = displayText,
                                    fontSize = 11.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = MaterialTheme.colorScheme.primary,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis,
                                    modifier = Modifier.widthIn(max = 80.dp)
                                )
                            } else {
                                Text(
                                    text = stringResource(R.string.history_title),
                                    fontSize = 11.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = MaterialTheme.colorScheme.primary
                                )
                            }
                        }
                    }
                }
            }

            if (showHistorySheet) {
                ModalBottomSheet(
                    onDismissRequest = { showHistorySheet = false },
                    sheetState = sheetState,
                    dragHandle = { BottomSheetDefaults.DragHandle() }
                ) {
                    Box(
                        modifier = Modifier.fillMaxWidth(),
                        contentAlignment = Alignment.TopCenter
                    ) {
                        Column(
                            modifier = Modifier
                                .fillMaxWidth()
                                .then(if (isTv) Modifier.widthIn(max = 680.dp) else Modifier)
                                .padding(horizontal = 24.dp)
                                .padding(bottom = 32.dp)
                        ) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Text(
                                    text = stringResource(R.string.history_title),
                                    style = MaterialTheme.typography.titleLarge,
                                    fontWeight = FontWeight.Bold
                                )
                                if (historyList.isNotEmpty()) {
                                    val clearFocus = rememberTvFocusState(
                                        isTv = isTv,
                                        focusedScale = 1.05f,
                                        focusedBorderWidth = 2.dp,
                                        unfocusedBorderWidth = 0.dp,
                                        unfocusedBorderColor = Color.Transparent
                                    )
                                    TextButton(
                                        onClick = {
                                            HapticUtils.vibrate(context, HapticType.LIGHT)
                                            updateHistoryJson("[]")
                                            scope.launch {
                                                sheetState.hide()
                                                showHistorySheet = false
                                            }
                                        },
                                        interactionSource = clearFocus.interactionSource,
                                        border = if (clearFocus.isFocused) BorderStroke(
                                            clearFocus.borderWidth,
                                            clearFocus.borderColor
                                        ) else null,
                                        modifier = Modifier.scale(clearFocus.scale)
                                    ) {
                                        Text(
                                            stringResource(R.string.clear_history),
                                            color = MaterialTheme.colorScheme.error
                                        )
                                    }
                                }
                            }

                            Spacer(modifier = Modifier.height(16.dp))

                            if (historyList.isEmpty()) {
                                Box(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .height(150.dp),
                                    contentAlignment = Alignment.Center
                                ) {
                                    Text(
                                        text = stringResource(R.string.history_empty),
                                        color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.5f)
                                    )
                                }
                            } else {
                                LazyColumn(
                                    modifier = Modifier.fillMaxWidth(),
                                    verticalArrangement = Arrangement.spacedBy(8.dp)
                                ) {
                                    items(historyList) { historyItem ->
                                        CalculationHistoryCard(
                                            historyItem = historyItem,
                                            digitType = digitType,
                                            datePattern = "HH:mm - yyyy/MM/dd",
                                            locale = currentLocale
                                        )
                                    }
                                }
                            }
                        }
                    }
                }
            }

            val modeLabels = listOf(
                stringResource(R.string.calc_mode_asset_to_toman),
                stringResource(R.string.calc_mode_toman_to_asset)
            )
            ExpressiveConnectedButtonGroup(
                itemsCount = modeLabels.size,
                selectedIndex = calculationMode,
                onSelect = { calculationMode = it },
                height = 48.dp
            ) { index, isSelected ->
                Text(
                    text = modeLabels[index],
                    fontSize = 12.sp,
                    fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Medium
                )
            }

            AnimatedContent(
                targetState = calculationMode,
                transitionSpec = {
                    val emphasizedEasing = CubicBezierEasing(0.2f, 0.0f, 0.0f, 1.0f)
                    if (targetState > initialState) {
                        (slideInHorizontally(
                            tween(
                                300,
                                easing = emphasizedEasing
                            )
                        ) { (it * 0.1f).toInt() } + fadeIn(tween(300)))
                            .togetherWith(
                                slideOutHorizontally(
                                    tween(
                                        300,
                                        easing = emphasizedEasing
                                    )
                                ) { -(it * 0.1f).toInt() } + fadeOut(tween(150)))
                    } else {
                        (slideInHorizontally(
                            tween(
                                300,
                                easing = emphasizedEasing
                            )
                        ) { -(it * 0.1f).toInt() } + fadeIn(tween(300)))
                            .togetherWith(
                                slideOutHorizontally(
                                    tween(
                                        300,
                                        easing = emphasizedEasing
                                    )
                                ) { (it * 0.1f).toInt() } + fadeOut(tween(150)))
                    }.using(SizeTransform(clip = false))
                },
                label = "CalculatorModeTransition"
            ) { mode ->
                if (mode == 0) {
                    Card(
                        modifier = Modifier.fillMaxWidth(),
                        shape = RoundedCornerShape(24.dp),
                        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                        elevation = CardDefaults.cardElevation(defaultElevation = 6.dp)
                    ) {
                        Column(modifier = Modifier.padding(20.dp)) {
                            Text(
                                text = stringResource(R.string.calc_select_asset),
                                style = MaterialTheme.typography.titleSmall,
                                color = MaterialTheme.colorScheme.primary,
                                fontWeight = FontWeight.Bold
                            )
                            Spacer(modifier = Modifier.height(12.dp))

                            ExpressiveConnectedButtonGroup(
                                itemsCount = convertibleItems.size,
                                selectedIndex = convertibleItems.indexOf(selectedItem)
                                    .coerceAtLeast(0),
                                onSelect = { index ->
                                    calcSelectedItemId = convertibleItems[index].id
                                },
                                scrollable = true,
                                height = 44.dp,
                                spacing = 4.dp
                            ) { index, isSelected ->
                                val item = convertibleItems[index]
                                val itemTitle = getLocalizedTitle(item.symbol, item.title)
                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.Center
                                ) {
                                    Box(
                                        modifier = Modifier
                                            .size(22.dp)
                                            .clip(CircleShape)
                                            .background(
                                                if (isSelected) MaterialTheme.colorScheme.onPrimary.copy(
                                                    alpha = 0.22f
                                                ) else MaterialTheme.colorScheme.primaryContainer
                                            ),
                                        contentAlignment = Alignment.Center
                                    ) {
                                        Text(
                                            text = item.symbol.take(3),
                                            fontSize = 8.sp,
                                            fontWeight = FontWeight.Bold,
                                            color = if (isSelected) MaterialTheme.colorScheme.onPrimary else MaterialTheme.colorScheme.onPrimaryContainer
                                        )
                                    }
                                    Spacer(modifier = Modifier.width(8.dp))
                                    Text(
                                        text = itemTitle,
                                        fontSize = 12.sp,
                                        fontWeight = if (isSelected) FontWeight.ExtraBold else FontWeight.Medium
                                    )
                                }
                            }

                            Spacer(modifier = Modifier.height(20.dp))

                            OutlinedTextField(
                                value = quantityInput,
                                onValueChange = { quantityInput = it },
                                label = { Text("${stringResource(R.string.calc_amount)} (${selectedItem?.symbol ?: ""})") },
                                modifier = Modifier.fillMaxWidth(),
                                singleLine = true,
                                shape = RoundedCornerShape(24.dp),
                                colors = OutlinedTextFieldDefaults.colors(
                                    unfocusedBorderColor = MaterialTheme.colorScheme.outline.copy(
                                        alpha = 0.3f
                                    ),
                                    focusedBorderColor = MaterialTheme.colorScheme.primary
                                ),
                                keyboardOptions = KeyboardOptions(
                                    keyboardType = KeyboardType.Number,
                                    imeAction = ImeAction.Done
                                )
                            )

                            Spacer(modifier = Modifier.height(20.dp))

                            Box(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .clip(RoundedCornerShape(24.dp))
                                    .background(
                                        Brush.horizontalGradient(
                                            colors = listOf(
                                                MaterialTheme.colorScheme.primary,
                                                MaterialTheme.colorScheme.primary.copy(alpha = 0.8f)
                                            )
                                        )
                                    )
                                    .padding(20.dp)
                            ) {
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Column(modifier = Modifier.weight(1f)) {
                                        Text(
                                            stringResource(R.string.calc_total_value),
                                            fontSize = 12.sp,
                                            color = MaterialTheme.colorScheme.onPrimary.copy(alpha = 0.8f)
                                        )
                                        Spacer(modifier = Modifier.height(4.dp))
                                        AnimatedContent(
                                            targetState = totalToman,
                                            transitionSpec = {
                                                (slideInVertically { it } + fadeIn()).togetherWith(
                                                    slideOutVertically { -it } + fadeOut())
                                            },
                                            label = "ResultAnimation"
                                        ) { value ->
                                            Text(
                                                text = formatCalculatorToman(
                                                    value,
                                                    digitType,
                                                    stringResource(R.string.currency_toman)
                                                ),
                                                fontSize = 24.sp,
                                                fontWeight = FontWeight.ExtraBold,
                                                color = MaterialTheme.colorScheme.onPrimary
                                            )
                                        }
                                    }
                                    val saveBtnFocus = rememberTvFocusState(
                                        isTv = isTv,
                                        focusedScale = 1.12f,
                                        focusedBorderWidth = 2.dp,
                                        unfocusedBorderWidth = 0.dp,
                                        focusedBorderColor = MaterialTheme.colorScheme.onPrimary,
                                        unfocusedBorderColor = Color.Transparent
                                    )
                                    FilledTonalIconButton(
                                        onClick = {
                                            if (quantityInput.isNotEmpty() && !totalToman.isInfinite() && !totalToman.isNaN()) {
                                                HapticUtils.vibrate(context, HapticType.MEDIUM)
                                                addToHistory(
                                                    selectedItem?.symbol ?: "",
                                                    quantityInput,
                                                    formatPrice(totalToman, digitType),
                                                    0
                                                )
                                            }
                                        },
                                        interactionSource = saveBtnFocus.interactionSource,
                                        colors = IconButtonDefaults.filledTonalIconButtonColors(
                                            containerColor = MaterialTheme.colorScheme.onPrimary.copy(
                                                alpha = if (saveBtnFocus.isFocused) 0.4f else 0.2f
                                            ),
                                            contentColor = MaterialTheme.colorScheme.onPrimary
                                        ),
                                        modifier = Modifier
                                            .scale(saveBtnFocus.scale)
                                            .then(
                                                if (saveBtnFocus.isFocused) {
                                                    Modifier.border(
                                                        saveBtnFocus.borderWidth,
                                                        saveBtnFocus.borderColor,
                                                        CircleShape
                                                    )
                                                } else Modifier
                                            )
                                    ) {
                                        Icon(Icons.Default.Add, contentDescription = "Save")
                                    }
                                }
                            }
                        }
                    }
                } else {
                    Card(
                        modifier = Modifier.fillMaxWidth(),
                        shape = RoundedCornerShape(24.dp),
                        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                        elevation = CardDefaults.cardElevation(defaultElevation = 6.dp)
                    ) {
                        Column(modifier = Modifier.padding(20.dp)) {
                            Text(
                                text = stringResource(R.string.calc_toman_amount),
                                style = MaterialTheme.typography.titleSmall,
                                color = MaterialTheme.colorScheme.primary,
                                fontWeight = FontWeight.Bold
                            )
                            Spacer(modifier = Modifier.height(12.dp))

                            OutlinedTextField(
                                value = tomanInput,
                                onValueChange = { tomanInput = it },
                                label = { Text(stringResource(R.string.calc_toman_hint)) },
                                modifier = Modifier.fillMaxWidth(),
                                singleLine = true,
                                shape = RoundedCornerShape(24.dp),
                                trailingIcon = {
                                    if (tomanInput.isNotEmpty()) {
                                        TvFocusableIconButton(
                                            onClick = {
                                                HapticUtils.vibrate(context, HapticType.MEDIUM)
                                                addToHistory("", tomanInput, tomanInput, 1)
                                            },
                                            isTv = isTv
                                        ) {
                                            Icon(Icons.Default.Add, contentDescription = "Save")
                                        }
                                    }
                                },
                                colors = OutlinedTextFieldDefaults.colors(
                                    unfocusedBorderColor = MaterialTheme.colorScheme.outline.copy(
                                        alpha = 0.3f
                                    ),
                                    focusedBorderColor = MaterialTheme.colorScheme.primary
                                ),
                                keyboardOptions = KeyboardOptions(
                                    keyboardType = KeyboardType.Number,
                                    imeAction = ImeAction.Done
                                )
                            )

                            Spacer(modifier = Modifier.height(24.dp))
                            Text(
                                text = stringResource(R.string.calc_equivalents),
                                fontSize = 14.sp,
                                fontWeight = FontWeight.Bold,
                                color = MaterialTheme.colorScheme.onSurface
                            )
                            Spacer(modifier = Modifier.height(12.dp))

                            val isTomanOverflow = tomanEntered.isInfinite() || tomanEntered.isNaN()
                            convertibleItems.forEach { item ->
                                val itemTomanPrice = resolveTomanUnitPrice(item, usdTomanRate)
                                val calculatedAmount =
                                    if (itemTomanPrice > 0.0) tomanEntered / itemTomanPrice else 0.0
                                Row(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .padding(vertical = 6.dp)
                                        .clip(RoundedCornerShape(12.dp))
                                        .background(
                                            MaterialTheme.colorScheme.surfaceVariant.copy(
                                                alpha = 0.3f
                                            )
                                        )
                                        .padding(14.dp),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Row(verticalAlignment = Alignment.CenterVertically) {
                                        Box(
                                            modifier = Modifier
                                                .size(28.dp)
                                                .clip(CircleShape)
                                                .background(MaterialTheme.colorScheme.secondaryContainer),
                                            contentAlignment = Alignment.Center
                                        ) {
                                            Text(
                                                item.symbol.take(3),
                                                fontSize = 9.sp,
                                                fontWeight = FontWeight.Bold,
                                                color = MaterialTheme.colorScheme.onSecondaryContainer
                                            )
                                        }
                                        Spacer(modifier = Modifier.width(10.dp))
                                        Text(
                                            getLocalizedTitle(item.symbol, item.title),
                                            fontWeight = FontWeight.SemiBold,
                                            fontSize = 14.sp
                                        )
                                    }
                                    AnimatedContent(
                                        targetState = calculatedAmount,
                                        transitionSpec = {
                                            (slideInVertically { it } + fadeIn()).togetherWith(
                                                slideOutVertically { -it } + fadeOut())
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
                            }

                            if (historyList.isNotEmpty()) {
                                Spacer(modifier = Modifier.height(24.dp))
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Text(
                                        text = stringResource(R.string.history_title),
                                        fontSize = 16.sp,
                                        fontWeight = FontWeight.Bold
                                    )
                                    TextButton(onClick = {
                                        HapticUtils.vibrate(context, HapticType.MEDIUM)
                                        updateHistoryJson("[]")
                                    }) {
                                        Text(
                                            stringResource(R.string.clear_history),
                                            fontSize = 12.sp
                                        )
                                    }
                                }
                                Spacer(modifier = Modifier.height(8.dp))

                                historyList.forEach { historyItem ->
                                    CalculationHistoryCard(
                                        historyItem = historyItem,
                                        digitType = digitType,
                                        datePattern = "HH:mm",
                                        locale = currentLocale,
                                        modifier = Modifier.padding(vertical = 4.dp)
                                    )
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}

