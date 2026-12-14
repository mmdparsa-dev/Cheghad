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
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.Sort
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material.icons.filled.KeyboardArrowDown
import androidx.compose.material.icons.filled.KeyboardArrowUp
import androidx.compose.material.icons.filled.Reorder
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.ripple
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.scale
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalLocale
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.zIndex
import com.mmdparsadev.cheghad.R
import com.mmdparsadev.cheghad.data.models.CurrencyItem
import com.mmdparsadev.cheghad.ui.ExpressiveConnectedButtonGroup
import com.mmdparsadev.cheghad.ui.TvFocusableIconButton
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
import java.text.SimpleDateFormat
import java.util.Date
import kotlin.math.abs

@Composable
internal fun SortOrderMenu(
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
    val isTv = isTvDevice()
    val sortFocus = rememberTvFocusState(
        isTv = isTv,
        focusedScale = 1.05f,
        focusedBorderWidth = 2.dp,
        unfocusedBorderWidth = 1.dp,
        unfocusedBorderColor = if (isSortActive) MaterialTheme.colorScheme.primary.copy(alpha = 0.5f)
        else MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.6f)
    )

    Row(
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        if (bottomListSortOrder == "custom") {
            TvFocusableIconButton(
                onClick = onToggleEditCustomSort,
                isTv = isTv,
                modifier = Modifier
                    .size(34.dp)
                    .background(
                        if (isEditingCustomSort) MaterialTheme.colorScheme.primaryContainer else MaterialTheme.colorScheme.surfaceContainerHigh,
                        CircleShape
                    )
            ) {
                Icon(
                    imageVector = Icons.Default.Edit,
                    contentDescription = "Edit Custom Sort",
                    tint = if (isEditingCustomSort) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurfaceVariant,
                    modifier = Modifier.size(16.dp)
                )
            }
        }

        Box {
            Surface(
                onClick = { isSortMenuExpanded = true },
                interactionSource = sortFocus.interactionSource,
                shape = CircleShape,
                color = when {
                    sortFocus.isFocused -> MaterialTheme.colorScheme.primaryContainer
                    isSortActive -> MaterialTheme.colorScheme.primaryContainer
                    else -> MaterialTheme.colorScheme.surfaceContainerHigh
                },
                contentColor = if (isSortActive || sortFocus.isFocused) MaterialTheme.colorScheme.onPrimaryContainer else MaterialTheme.colorScheme.primary,
                tonalElevation = 2.dp,
                border = BorderStroke(sortFocus.borderWidth, sortFocus.borderColor),
                modifier = Modifier.scale(sortFocus.scale)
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
                        color = if (isSortActive || sortFocus.isFocused) MaterialTheme.colorScheme.onPrimaryContainer else MaterialTheme.colorScheme.onSurface,
                        fontFamily = getFontFamilyForText(currentSortText)
                    )
                    Icon(
                        imageVector = Icons.Default.KeyboardArrowDown,
                        contentDescription = null,
                        tint = if (isSortActive) MaterialTheme.colorScheme.onPrimaryContainer.copy(
                            alpha = 0.7f
                        ) else MaterialTheme.colorScheme.onSurfaceVariant,
                        modifier = Modifier
                            .size(18.dp)
                            .graphicsLayer { rotationZ = rotationAngle }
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
                                    if (isSelected) Modifier.background(
                                        MaterialTheme.colorScheme.primaryContainer.copy(
                                            alpha = 0.45f
                                        )
                                    )
                                    else Modifier
                                )
                        )
                    }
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
                    listOf(
                        "Farvardin",
                        "Ordibehesht",
                        "Khordad",
                        "Tir",
                        "Mordad",
                        "Shahrivar",
                        "Mehr",
                        "Aban",
                        "Azar",
                        "Dey",
                        "Bahman",
                        "Esfand"
                    )
                } else {
                    listOf(
                        "فروردین",
                        "اردیبهشت",
                        "خرداد",
                        "تیر",
                        "مرداد",
                        "شهریور",
                        "مهر",
                        "آبان",
                        "آذر",
                        "دی",
                        "بهمن",
                        "اسفند"
                    )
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
                        Modifier.border(
                            editFocus.borderWidth,
                            editFocus.borderColor,
                            RoundedCornerShape(editCornerRadius)
                        )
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
                        .togetherWith(
                            scaleOut(motionScheme.fastEffectsSpec()) + fadeOut(
                                motionScheme.fastEffectsSpec()
                            )
                        )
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
    isReordering: Boolean = false,
    canMoveUp: Boolean = false,
    canMoveDown: Boolean = false,
    onMoveUp: () -> Unit = {},
    onMoveDown: () -> Unit = {}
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
            .then(
                if (!isReordering) {
                    Modifier.combinedClickable(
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
                } else Modifier
            )
            .padding(horizontal = adaptiveDp(24f), vertical = adaptiveDp(14f)),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.weight(1f)) {
            if (isReordering && !isTv) {
                Icon(
                    imageVector = Icons.Default.Reorder,
                    contentDescription = "Reorder",
                    tint = MaterialTheme.colorScheme.primary,
                    modifier = Modifier
                        .padding(end = adaptiveDp(12f))
                        .size(adaptiveDp(20f))
                )
            }
            Box(
                modifier = Modifier
                    .size(adaptiveDp(40f))
                    .clip(CircleShape)
                    .background(MaterialTheme.colorScheme.secondaryContainer),
                contentAlignment = Alignment.Center
            ) {
                Text(
                    item.symbol.take(3),
                    fontSize = adaptiveSp(10f),
                    fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.onSecondaryContainer
                )
            }
            Spacer(modifier = Modifier.width(adaptiveDp(12f)))
            Column {
                Text(
                    getLocalizedTitle(item.symbol, item.title),
                    fontSize = adaptiveSp(14f),
                    fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.onBackground
                )
                Text(
                    item.symbol,
                    fontSize = adaptiveSp(12f),
                    color = MaterialTheme.colorScheme.onBackground.copy(alpha = 0.6f)
                )
            }
        }
        Row(verticalAlignment = Alignment.CenterVertically) {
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
                val upColor =
                    if (colorSchemeMode == "inverted") MaterialTheme.colorScheme.error else Color(
                        0xFF4CAF50
                    )
                val downColor =
                    if (colorSchemeMode == "inverted") Color(0xFF4CAF50) else MaterialTheme.colorScheme.error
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
            if (isReordering && isTv) {
                Spacer(modifier = Modifier.width(8.dp))
                TvFocusableIconButton(
                    onClick = onMoveUp,
                    enabled = canMoveUp,
                    isTv = true,
                    modifier = Modifier.size(34.dp)
                ) {
                    Icon(
                        imageVector = Icons.Default.KeyboardArrowUp,
                        contentDescription = "Move Up",
                        tint = if (canMoveUp) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.outline.copy(
                            alpha = 0.4f
                        ),
                        modifier = Modifier.size(20.dp)
                    )
                }
                TvFocusableIconButton(
                    onClick = onMoveDown,
                    enabled = canMoveDown,
                    isTv = true,
                    modifier = Modifier.size(34.dp)
                ) {
                    Icon(
                        imageVector = Icons.Default.KeyboardArrowDown,
                        contentDescription = "Move Down",
                        tint = if (canMoveDown) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.outline.copy(
                            alpha = 0.4f
                        ),
                        modifier = Modifier.size(20.dp)
                    )
                }
            }
        }
    }
}
