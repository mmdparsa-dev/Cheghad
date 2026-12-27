package com.mmdparsadev.cheghad.ui.welcome

import android.content.res.Configuration
import androidx.activity.compose.BackHandler
import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInHorizontally
import androidx.compose.animation.slideOutHorizontally
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowForward
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ProgressIndicatorDefaults.drawStopIndicator
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.platform.LocalConfiguration
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.zIndex
import com.mmdparsadev.cheghad.R
import com.mmdparsadev.cheghad.ui.components.adaptiveDp
import com.mmdparsadev.cheghad.ui.components.adaptiveSp
import com.mmdparsadev.cheghad.ui.components.isTvDevice
import com.mmdparsadev.cheghad.ui.rememberTvFocusState
import com.mmdparsadev.cheghad.ui.theme.getFontFamilyForText
import com.mmdparsadev.cheghad.utils.HapticType
import com.mmdparsadev.cheghad.utils.HapticUtils
import java.util.Locale

private const val TOTAL_STEPS = 4

internal data class WelcomeStrings(
    val langHeading: String,
    val langPersian: String,
    val langEnglish: String,
    val featurePricesTitle: String,
    val featurePricesDesc: String,
    val featureChartsTitle: String,
    val featureChartsDesc: String,
    val featureAlertsTitle: String,
    val featureAlertsDesc: String,
    val featureNewsTitle: String,
    val featureNewsDesc: String,
    val customizeTitle: String,
    val themeTitle: String,
    val themeDevice: String,
    val themeDark: String,
    val themeLight: String,
    val calendarTitle: String,
    val calendarGregorian: String,
    val calendarJalali: String,
    val newsTitle: String,
    val yes: String,
    val noThanks: String,
    val readyTitle: String,
    val next: String,
    val back: String,
    val skip: String,
    val finish: String
)

@Composable
private fun rememberWelcomeStrings(langCode: String): WelcomeStrings {
    val context = LocalContext.current
    val configuration = LocalConfiguration.current
    return remember(context, configuration, langCode) {
        val localizedConfig = Configuration(configuration).apply {
            setLocale(Locale.forLanguageTag(langCode))
        }
        val res = context.createConfigurationContext(localizedConfig).resources
        WelcomeStrings(
            langHeading = res.getString(R.string.welcome_lang_heading),
            langPersian = res.getString(R.string.persian),
            langEnglish = res.getString(R.string.english),
            featurePricesTitle = res.getString(R.string.welcome_feature_prices_title),
            featurePricesDesc = res.getString(R.string.welcome_feature_prices_desc),
            featureChartsTitle = res.getString(R.string.welcome_feature_charts_title),
            featureChartsDesc = res.getString(R.string.welcome_feature_charts_desc),
            featureAlertsTitle = res.getString(R.string.welcome_feature_alerts_title),
            featureAlertsDesc = res.getString(R.string.welcome_feature_alerts_desc),
            featureNewsTitle = res.getString(R.string.welcome_feature_news_title),
            featureNewsDesc = res.getString(R.string.welcome_feature_news_desc),
            customizeTitle = res.getString(R.string.welcome_customize_title),
            themeTitle = res.getString(R.string.welcome_theme_title),
            themeDevice = res.getString(R.string.welcome_theme_device),
            themeDark = res.getString(R.string.welcome_theme_dark),
            themeLight = res.getString(R.string.welcome_theme_light),
            calendarTitle = res.getString(R.string.welcome_calendar_title),
            calendarGregorian = res.getString(R.string.calendar_gregorian),
            calendarJalali = res.getString(R.string.calendar_jalali),
            newsTitle = res.getString(R.string.welcome_news_title),
            yes = res.getString(R.string.welcome_yes),
            noThanks = res.getString(R.string.welcome_no_thanks),
            readyTitle = res.getString(R.string.welcome_ready_title),
            next = res.getString(R.string.welcome_next),
            back = res.getString(R.string.welcome_back),
            skip = res.getString(R.string.welcome_skip),
            finish = res.getString(R.string.welcome_finish)
        )
    }
}

@Composable
fun WelcomeScreen(
    onComplete: (
        lang: String,
        theme: String,
        calendarType: String,
        newsEnabled: Boolean
    ) -> Unit,
    onThemePreview: ((String) -> Unit)? = null
) {
    val context = LocalContext.current
    val isTv = isTvDevice()
    val motionScheme = MaterialTheme.motionScheme

    var currentStep by rememberSaveable { mutableIntStateOf(0) }
    var selectedLang by rememberSaveable { mutableStateOf("fa") }
    var selectedTheme by rememberSaveable { mutableStateOf("system") }
    var selectedCalendar by rememberSaveable { mutableStateOf("jalali") }
    var newsEnabled by rememberSaveable { mutableStateOf(true) }

    val strings = rememberWelcomeStrings(selectedLang)
    val layoutDirection = if (selectedLang == "fa") LayoutDirection.Rtl else LayoutDirection.Ltr

    val targetProgress = when (currentStep) {
        0 -> 0.02f
        1 -> 1f / 3f
        2 -> 2f / 3f
        else -> 1f
    }
    val animatedProgress by animateFloatAsState(
        targetValue = targetProgress,
        animationSpec = motionScheme.defaultSpatialSpec(),
        label = "welcomeProgress"
    )

    BackHandler(enabled = currentStep > 0) {
        currentStep = (currentStep - 1).coerceAtLeast(0)
    }

    CompositionLocalProvider(LocalLayoutDirection provides layoutDirection) {
        Scaffold(
            containerColor = MaterialTheme.colorScheme.background
        ) { innerPadding ->
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(innerPadding)
                    .then(if (!isTv) Modifier.navigationBarsPadding() else Modifier),
                contentAlignment = Alignment.Center
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxSize()
                        .then(if (isTv) Modifier.widthIn(max = 760.dp) else Modifier)
                        .padding(
                            horizontal = if (isTv) 48.dp else adaptiveDp(24f),
                            vertical = if (isTv) 20.dp else adaptiveDp(16f)
                        )
                ) {
                    val primaryColor = MaterialTheme.colorScheme.primary
                    val progressTrackHeight = adaptiveDp(4f)
                    val progressGapSize =
                        if (currentStep == TOTAL_STEPS - 1) 0.dp else adaptiveDp(4f)
                    LinearProgressIndicator(
                        progress = { animatedProgress },
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(
                                top = adaptiveDp(8f),
                                bottom = if (isTv) 12.dp else adaptiveDp(20f)
                            )
                            .height(progressTrackHeight),
                        color = primaryColor,
                        trackColor = MaterialTheme.colorScheme.primaryContainer,
                        strokeCap = StrokeCap.Round,
                        gapSize = progressGapSize,
                        drawStopIndicator = {
                            if (currentStep < TOTAL_STEPS - 1) {
                                drawStopIndicator(
                                    drawScope = this,
                                    stopSize = progressTrackHeight,
                                    color = primaryColor,
                                    strokeCap = StrokeCap.Round
                                )
                            }
                        }
                    )

                    AnimatedContent(
                        targetState = currentStep,
                        modifier = Modifier
                            .weight(1f)
                            .fillMaxWidth(),
                        transitionSpec = {
                            val dir = if (targetState > initialState) 1 else -1
                            (slideInHorizontally(motionScheme.defaultSpatialSpec()) { it / 4 * dir } +
                                    fadeIn(motionScheme.defaultEffectsSpec())) togetherWith
                                    (slideOutHorizontally(motionScheme.fastSpatialSpec()) { -it / 4 * dir } +
                                            fadeOut(motionScheme.fastEffectsSpec()))
                        },
                        label = "welcomeStepTransition"
                    ) { step ->
                        when (step) {
                            0 -> WelcomeLanguageStep(
                                strings = strings,
                                selectedLang = selectedLang,
                                onLanguageSelected = { lang ->
                                    selectedLang = lang
                                    selectedCalendar = if (lang == "fa") "jalali" else "gregorian"
                                }
                            )

                            1 -> WelcomeFeaturesStep(strings = strings)
                            2 -> WelcomeCustomizeStep(
                                strings = strings,
                                selectedTheme = selectedTheme,
                                selectedCalendar = selectedCalendar,
                                newsEnabled = newsEnabled,
                                onThemeSelected = { mode ->
                                    selectedTheme = mode
                                    onThemePreview?.invoke(mode)
                                },
                                onCalendarSelected = { selectedCalendar = it },
                                onNewsEnabledSelected = { newsEnabled = it }
                            )

                            else -> WelcomeReadyStep(strings = strings)
                        }
                    }

                    WelcomeBottomBar(
                        currentStep = currentStep,
                        strings = strings,
                        isTv = isTv,
                        onBack = {
                            HapticUtils.vibrate(context, HapticType.LIGHT)
                            currentStep = (currentStep - 1).coerceAtLeast(0)
                        },
                        onSkip = {
                            HapticUtils.vibrate(context, HapticType.LIGHT)
                            currentStep = 3
                        },
                        onNext = {
                            if (currentStep < TOTAL_STEPS - 1) {
                                HapticUtils.vibrate(context, HapticType.MEDIUM)
                                currentStep++
                            } else {
                                HapticUtils.vibrate(context, HapticType.SUCCESS)
                                onComplete(
                                    selectedLang,
                                    selectedTheme,
                                    selectedCalendar,
                                    newsEnabled
                                )
                            }
                        }
                    )
                }
            }
        }
    }
}

@Composable
private fun WelcomeBottomBar(
    currentStep: Int,
    strings: WelcomeStrings,
    isTv: Boolean,
    onBack: () -> Unit,
    onSkip: () -> Unit,
    onNext: () -> Unit
) {
    val fontFamily = getFontFamilyForText()
    val actionLabel = if (currentStep == TOTAL_STEPS - 1) strings.finish else strings.next

    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(top = adaptiveDp(12f), bottom = if (isTv) 4.dp else adaptiveDp(8f)),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.SpaceBetween
    ) {
        if (currentStep > 0) {
            WelcomeTextAction(
                label = strings.back,
                isTv = isTv,
                onClick = onBack
            )
        } else {
            Spacer(modifier = Modifier.width(1.dp))
        }

        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(adaptiveDp(6f))
        ) {
            if (currentStep == 2) {
                WelcomeTextAction(
                    label = strings.skip,
                    isTv = isTv,
                    onClick = onSkip
                )
            }

            (val interactionSource, val isFocused, val scale, val borderWidth, val borderColor) = rememberTvFocusState(
                isTv = isTv,
                focusedScale = 1.05f,
                focusedBorderWidth = 2.5.dp,
                unfocusedBorderWidth = 0.dp,
                focusedBorderColor = MaterialTheme.colorScheme.inversePrimary,
                unfocusedBorderColor = Color.Transparent
            )

            Button(
                onClick = onNext,
                interactionSource = interactionSource,
                shape = CircleShape,
                border = if (isFocused) BorderStroke(borderWidth, borderColor) else null,
                contentPadding = PaddingValues(
                    horizontal = if (isTv) 22.dp else adaptiveDp(20f),
                    vertical = if (isTv) 12.dp else adaptiveDp(12f)
                ),
                elevation = ButtonDefaults.buttonElevation(defaultElevation = 0.dp),
                modifier = Modifier
                    .zIndex(if (isFocused) 2f else 0f)
                    .graphicsLayer {
                        scaleX = scale
                        scaleY = scale
                    }
            ) {
                Icon(
                    imageVector = Icons.AutoMirrored.Rounded.ArrowForward,
                    contentDescription = null,
                    modifier = Modifier.size(if (isTv) 20.dp else adaptiveDp(18f))
                )
                Spacer(modifier = Modifier.width(adaptiveDp(8f)))
                Text(
                    text = actionLabel,
                    fontSize = if (isTv) 15.sp else adaptiveSp(14f),
                    fontWeight = FontWeight.Bold,
                    fontFamily = fontFamily,
                    maxLines = 1
                )
            }
        }
    }
}

@Composable
private fun WelcomeTextAction(
    label: String,
    isTv: Boolean,
    onClick: () -> Unit
) {
    (val interactionSource, val isFocused, val scale, val borderWidth, val borderColor) = rememberTvFocusState(
        isTv = isTv,
        focusedScale = 1.05f,
        focusedBorderWidth = 2.dp,
        unfocusedBorderWidth = 0.dp,
        unfocusedBorderColor = Color.Transparent
    )
    TextButton(
        onClick = onClick,
        interactionSource = interactionSource,
        shape = CircleShape,
        border = if (isFocused) BorderStroke(borderWidth, borderColor) else null,
        modifier = Modifier
            .zIndex(if (isFocused) 2f else 0f)
            .graphicsLayer {
                scaleX = scale
                scaleY = scale
            }
    ) {
        Text(
            text = label,
            fontSize = if (isTv) 15.sp else adaptiveSp(14f),
            fontWeight = FontWeight.SemiBold,
            color = MaterialTheme.colorScheme.primary,
            fontFamily = getFontFamilyForText(),
            maxLines = 1
        )
    }
}
