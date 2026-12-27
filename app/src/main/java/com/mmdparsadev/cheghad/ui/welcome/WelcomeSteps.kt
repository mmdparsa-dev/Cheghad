package com.mmdparsadev.cheghad.ui.welcome

import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInVertically
import androidx.compose.animation.slideOutVertically
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.selection.selectableGroup
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.automirrored.rounded.ArrowForward
import androidx.compose.material.icons.rounded.DarkMode
import androidx.compose.material.icons.rounded.LightMode
import androidx.compose.material3.FilledTonalIconButton
import androidx.compose.material3.Icon
import androidx.compose.material3.ListItemDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.RadioButton
import androidx.compose.material3.RadioButtonDefaults
import androidx.compose.material3.SegmentedListItem
import androidx.compose.material3.Text
import androidx.compose.material3.ToggleButtonDefaults
import androidx.compose.material3.carousel.CarouselDefaults
import androidx.compose.material3.carousel.HorizontalMultiBrowseCarousel
import androidx.compose.material3.carousel.rememberCarouselState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.zIndex
import com.mmdparsadev.cheghad.ui.ExpressiveConnectedButtonGroup
import com.mmdparsadev.cheghad.ui.components.adaptiveDp
import com.mmdparsadev.cheghad.ui.components.adaptiveSp
import com.mmdparsadev.cheghad.ui.components.isTvDevice
import com.mmdparsadev.cheghad.ui.rememberTvFocusState
import com.mmdparsadev.cheghad.ui.theme.getFontFamilyForText
import com.mmdparsadev.cheghad.utils.HapticType
import com.mmdparsadev.cheghad.utils.HapticUtils
import kotlinx.coroutines.launch

@Composable
internal fun WelcomeLanguageStep(
    strings: WelcomeStrings,
    selectedLang: String,
    onLanguageSelected: (String) -> Unit,
    modifier: Modifier = Modifier
) {
    val context = LocalContext.current
    val isTv = isTvDevice()
    val fontFamily = getFontFamilyForText()
    val options = listOf(
        "fa" to strings.langPersian,
        "en" to strings.langEnglish
    )

    BoxWithConstraints(modifier = modifier.fillMaxSize()) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .heightIn(min = maxHeight)
                .verticalScroll(rememberScrollState()),
            horizontalAlignment = Alignment.Start,
            verticalArrangement = Arrangement.SpaceBetween
        ) {
            Text(
                text = strings.langHeading,
                fontSize = if (isTv) 34.sp else adaptiveSp(42f),
                lineHeight = if (isTv) 42.sp else adaptiveSp(50f),
                fontWeight = FontWeight.Black,
                color = MaterialTheme.colorScheme.onBackground,
                fontFamily = fontFamily,
                textAlign = TextAlign.Start,
                modifier = Modifier.padding(top = if (isTv) 16.dp else adaptiveDp(36f))
            )

            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(
                        top = if (isTv) 16.dp else adaptiveDp(28f),
                        bottom = if (isTv) 20.dp else adaptiveDp(48f)
                    )
                    .selectableGroup(),
                verticalArrangement = Arrangement.spacedBy(ListItemDefaults.SegmentedGap)
            ) {
                options.forEachIndexed { index, [code, label] ->
                    val isSelected = selectedLang == code
                    val itemShapes =
                        ListItemDefaults.segmentedShapes(index = index, count = options.size)
                    (val interactionSource, val isFocused, val scale, val borderWidth, val borderColor) = rememberTvFocusState(
                        isTv = isTv,
                        focusedScale = 1.02f,
                        focusedBorderWidth = 2.5.dp,
                        unfocusedBorderWidth = 0.dp,
                        unfocusedBorderColor = Color.Transparent
                    )

                    val itemModifier = Modifier
                        .fillMaxWidth()
                        .then(
                            if (isTv) {
                                Modifier
                                    .zIndex(if (isFocused) 2f else 0f)
                                    .graphicsLayer {
                                        scaleX = scale
                                        scaleY = scale
                                    }
                                    .then(
                                        if (isFocused) {
                                            Modifier.border(
                                                borderWidth,
                                                borderColor,
                                                itemShapes.focusedShape
                                            )
                                        } else {
                                            Modifier
                                        }
                                    )
                            } else {
                                Modifier
                            }
                        )

                    SegmentedListItem(
                        selected = isSelected,
                        onClick = {
                            HapticUtils.vibrate(context, HapticType.LIGHT)
                            onLanguageSelected(code)
                        },
                        shapes = itemShapes,
                        colors = ListItemDefaults.segmentedColors(
                            containerColor = MaterialTheme.colorScheme.surfaceContainerLow,
                            selectedContainerColor = MaterialTheme.colorScheme.secondaryContainer,
                            contentColor = MaterialTheme.colorScheme.onSurface,
                            selectedContentColor = MaterialTheme.colorScheme.onSecondaryContainer,
                            leadingContentColor = MaterialTheme.colorScheme.onSurfaceVariant,
                            selectedLeadingContentColor = MaterialTheme.colorScheme.primary
                        ),
                        interactionSource = if (isTv) interactionSource else null,
                        modifier = itemModifier,
                        leadingContent = {
                            RadioButton(
                                selected = isSelected,
                                onClick = null,
                                colors = RadioButtonDefaults.colors(
                                    selectedColor = MaterialTheme.colorScheme.primary,
                                    unselectedColor = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            )
                        },
                        content = {
                            Text(
                                text = label,
                                fontSize = if (isTv) 18.sp else adaptiveSp(16f),
                                fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Medium,
                                fontFamily = fontFamily,
                                modifier = Modifier.padding(vertical = adaptiveDp(6f))
                            )
                        }
                    )
                }
            }
        }
    }
}

@Composable
internal fun WelcomeFeaturesStep(
    strings: WelcomeStrings,
    modifier: Modifier = Modifier
) {
    val isTv = isTvDevice()
    val fontFamily = getFontFamilyForText()
    val motionScheme = MaterialTheme.motionScheme
    val features = WelcomeFeature.entries
    val carouselState = rememberCarouselState { features.size }
    val activeIndex = carouselState.currentItem.coerceIn(features.indices)
    val coroutineScope = rememberCoroutineScope()

    val titles = listOf(
        strings.featurePricesTitle,
        strings.featureChartsTitle,
        strings.featureAlertsTitle,
        strings.featureNewsTitle
    )
    val descriptions = listOf(
        strings.featurePricesDesc,
        strings.featureChartsDesc,
        strings.featureAlertsDesc,
        strings.featureNewsDesc
    )

    BoxWithConstraints(modifier = modifier.fillMaxSize()) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .heightIn(min = maxHeight)
                .verticalScroll(rememberScrollState()),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center
        ) {
            AnimatedContent(
                targetState = activeIndex,
                transitionSpec = {
                    (fadeIn(motionScheme.defaultEffectsSpec()) +
                            slideInVertically(motionScheme.defaultSpatialSpec()) { it / 3 }) togetherWith
                            (fadeOut(motionScheme.fastEffectsSpec()) +
                                    slideOutVertically(motionScheme.fastSpatialSpec()) { -it / 3 })
                },
                label = "welcomeFeatureHeader"
            ) { index ->
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = adaptiveDp(12f)),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    Text(
                        text = titles[index],
                        fontSize = if (isTv) 32.sp else adaptiveSp(38f),
                        fontWeight = FontWeight.Black,
                        color = MaterialTheme.colorScheme.onBackground,
                        fontFamily = fontFamily,
                        textAlign = TextAlign.Center
                    )
                    Spacer(modifier = Modifier.height(adaptiveDp(10f)))
                    Text(
                        text = descriptions[index],
                        fontSize = if (isTv) 15.sp else adaptiveSp(14f),
                        fontWeight = FontWeight.Medium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        fontFamily = fontFamily,
                        textAlign = TextAlign.Center,
                        minLines = 2,
                        maxLines = 2,
                        overflow = TextOverflow.Ellipsis
                    )
                }
            }

            Spacer(modifier = Modifier.height(if (isTv) 20.dp else adaptiveDp(32f)))

            HorizontalMultiBrowseCarousel(
                state = carouselState,
                preferredItemWidth = if (isTv) 320.dp else 268.dp,
                itemSpacing = adaptiveDp(10f),
                flingBehavior = CarouselDefaults.multiBrowseFlingBehavior(state = carouselState),
                contentPadding = PaddingValues(horizontal = adaptiveDp(4f)),
                modifier = Modifier
                    .fillMaxWidth()
                    .height(if (isTv) 190.dp else adaptiveDp(224f))
            ) { itemIndex ->
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .maskClip(MaterialTheme.shapes.extraLarge)
                ) {
                    WelcomeCarouselPreview(feature = features[itemIndex])
                }
            }

            if (isTv) {
                Spacer(modifier = Modifier.height(14.dp))
                Row(
                    horizontalArrangement = Arrangement.spacedBy(12.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    FilledTonalIconButton(
                        onClick = {
                            val prev = (activeIndex - 1).coerceAtLeast(0)
                            coroutineScope.launch { carouselState.animateScrollToItem(prev) }
                        },
                        enabled = activeIndex > 0
                    ) {
                        Icon(
                            imageVector = Icons.AutoMirrored.Rounded.ArrowBack,
                            contentDescription = strings.back
                        )
                    }
                    FilledTonalIconButton(
                        onClick = {
                            val next = (activeIndex + 1).coerceAtMost(features.lastIndex)
                            coroutineScope.launch { carouselState.animateScrollToItem(next) }
                        },
                        enabled = activeIndex < features.lastIndex
                    ) {
                        Icon(
                            imageVector = Icons.AutoMirrored.Rounded.ArrowForward,
                            contentDescription = strings.next
                        )
                    }
                }
            }
        }
    }
}

@Composable
internal fun WelcomeCustomizeStep(
    strings: WelcomeStrings,
    selectedTheme: String,
    selectedCalendar: String,
    newsEnabled: Boolean,
    onThemeSelected: (String) -> Unit,
    onCalendarSelected: (String) -> Unit,
    onNewsEnabledSelected: (Boolean) -> Unit,
    modifier: Modifier = Modifier
) {
    val context = LocalContext.current
    val isTv = isTvDevice()
    val fontFamily = getFontFamilyForText()

    val toggleColors = ToggleButtonDefaults.colors(
        containerColor = MaterialTheme.colorScheme.secondaryContainer,
        contentColor = MaterialTheme.colorScheme.onSecondaryContainer,
        checkedContainerColor = MaterialTheme.colorScheme.secondary,
        checkedContentColor = MaterialTheme.colorScheme.onSecondary
    )

    val themeOptions = listOf(
        "system" to strings.themeDevice,
        "dark" to strings.themeDark,
        "light" to strings.themeLight
    )
    val calendarOptions = listOf(
        "gregorian" to strings.calendarGregorian,
        "jalali" to strings.calendarJalali
    )
    val newsOptions = listOf(
        true to strings.yes,
        false to strings.noThanks
    )

    Column(
        modifier = modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState()),
        horizontalAlignment = Alignment.Start
    ) {
        Spacer(modifier = Modifier.height(if (isTv) 16.dp else adaptiveDp(32f)))

        Text(
            text = strings.customizeTitle,
            fontSize = if (isTv) 34.sp else adaptiveSp(42f),
            lineHeight = if (isTv) 42.sp else adaptiveSp(50f),
            fontWeight = FontWeight.Black,
            color = MaterialTheme.colorScheme.onBackground,
            fontFamily = fontFamily,
            textAlign = TextAlign.Start
        )

        Spacer(modifier = Modifier.height(if (isTv) 20.dp else adaptiveDp(36f)))

        CustomizeSectionLabel(text = strings.themeTitle)
        Spacer(modifier = Modifier.height(adaptiveDp(10f)))
        ExpressiveConnectedButtonGroup(
            itemsCount = themeOptions.size,
            selectedIndex = themeOptions.indexOfFirst { it.first == selectedTheme }
                .coerceAtLeast(0),
            height = if (isTv) 50.dp else adaptiveDp(50f),
            colors = toggleColors,
            onSelect = { index ->
                HapticUtils.vibrate(context, HapticType.LIGHT)
                onThemeSelected(themeOptions[index].first)
            }
        ) { index, isSelected ->
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.Center
            ) {
                when (themeOptions[index].first) {
                    "dark" -> {
                        Icon(
                            imageVector = Icons.Rounded.DarkMode,
                            contentDescription = null,
                            modifier = Modifier.size(adaptiveDp(16f))
                        )
                        Spacer(modifier = Modifier.width(adaptiveDp(6f)))
                    }

                    "light" -> {
                        Icon(
                            imageVector = Icons.Rounded.LightMode,
                            contentDescription = null,
                            modifier = Modifier.size(adaptiveDp(16f))
                        )
                        Spacer(modifier = Modifier.width(adaptiveDp(6f)))
                    }
                }
                Text(
                    text = themeOptions[index].second,
                    fontSize = if (isTv) 14.sp else adaptiveSp(13f),
                    fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Medium,
                    fontFamily = fontFamily,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
            }
        }

        Spacer(modifier = Modifier.height(if (isTv) 18.dp else adaptiveDp(24f)))

        CustomizeSectionLabel(text = strings.calendarTitle)
        Spacer(modifier = Modifier.height(adaptiveDp(10f)))
        ExpressiveConnectedButtonGroup(
            itemsCount = calendarOptions.size,
            selectedIndex = calendarOptions.indexOfFirst { it.first == selectedCalendar }
                .coerceAtLeast(0),
            height = if (isTv) 50.dp else adaptiveDp(50f),
            colors = toggleColors,
            onSelect = { index ->
                HapticUtils.vibrate(context, HapticType.LIGHT)
                onCalendarSelected(calendarOptions[index].first)
            }
        ) { index, isSelected ->
            Text(
                text = calendarOptions[index].second,
                fontSize = if (isTv) 14.sp else adaptiveSp(13f),
                fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Medium,
                fontFamily = fontFamily,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
        }

        Spacer(modifier = Modifier.height(if (isTv) 18.dp else adaptiveDp(24f)))

        CustomizeSectionLabel(text = strings.newsTitle)
        Spacer(modifier = Modifier.height(adaptiveDp(10f)))
        ExpressiveConnectedButtonGroup(
            itemsCount = newsOptions.size,
            selectedIndex = newsOptions.indexOfFirst { it.first == newsEnabled }.coerceAtLeast(0),
            height = if (isTv) 50.dp else adaptiveDp(50f),
            colors = toggleColors,
            onSelect = { index ->
                HapticUtils.vibrate(context, HapticType.LIGHT)
                onNewsEnabledSelected(newsOptions[index].first)
            }
        ) { index, isSelected ->
            Text(
                text = newsOptions[index].second,
                fontSize = if (isTv) 14.sp else adaptiveSp(13f),
                fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Medium,
                fontFamily = fontFamily,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
        }

        Spacer(modifier = Modifier.height(if (isTv) 16.dp else adaptiveDp(32f)))
    }
}

@Composable
private fun CustomizeSectionLabel(text: String) {
    Text(
        text = text,
        fontSize = adaptiveSp(18f),
        fontWeight = FontWeight.ExtraBold,
        color = MaterialTheme.colorScheme.onBackground,
        fontFamily = getFontFamilyForText()
    )
}

@Composable
internal fun WelcomeReadyStep(
    strings: WelcomeStrings,
    modifier: Modifier = Modifier
) {
    val isTv = isTvDevice()
    Box(
        modifier = modifier.fillMaxSize(),
        contentAlignment = Alignment.CenterStart
    ) {
        Text(
            text = strings.readyTitle,
            fontSize = if (isTv) 58.sp else adaptiveSp(76f),
            lineHeight = if (isTv) 66.sp else adaptiveSp(86f),
            fontWeight = FontWeight.Black,
            color = MaterialTheme.colorScheme.onBackground,
            fontFamily = getFontFamilyForText(),
            textAlign = TextAlign.Start
        )
    }
}
