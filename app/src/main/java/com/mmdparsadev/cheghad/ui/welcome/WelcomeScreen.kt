package com.mmdparsadev.cheghad.ui.welcome

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.TrendingUp
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.DarkMode
import androidx.compose.material.icons.filled.LightMode
import androidx.compose.material.icons.filled.SettingsSuggest
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.RadioButton
import androidx.compose.material3.RadioButtonDefaults
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.zIndex
import com.mmdparsadev.cheghad.R
import com.mmdparsadev.cheghad.ui.ExpressiveConnectedButtonGroup
import com.mmdparsadev.cheghad.ui.components.adaptiveDp
import com.mmdparsadev.cheghad.ui.components.adaptiveSp
import com.mmdparsadev.cheghad.ui.components.isTvDevice
import com.mmdparsadev.cheghad.ui.rememberTvFocusState
import com.mmdparsadev.cheghad.ui.theme.getFontFamilyForText
import com.mmdparsadev.cheghad.utils.HapticType
import com.mmdparsadev.cheghad.utils.HapticUtils

@Composable
fun WelcomeScreen(onComplete: (lang: String, theme: String) -> Unit) {
    val context = LocalContext.current
    val isTv = isTvDevice()
    var selectedLang by remember { mutableStateOf("fa") }
    var selectedTheme by remember { mutableStateOf("system") }
    val scrollState = rememberScrollState()

    Scaffold(
        containerColor = MaterialTheme.colorScheme.background
    ) { innerPadding ->
        BoxWithConstraints(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
                .then(if (!isTv) Modifier.navigationBarsPadding() else Modifier),
            contentAlignment = Alignment.Center
        ) {
            val cardMaxHeight = maxHeight - adaptiveDp(if (isTv) 16f else 32f)
            Card(
                modifier = Modifier
                    .then(
                        if (isTv) Modifier
                            .widthIn(max = 580.dp)
                            .fillMaxWidth(0.75f)
                        else Modifier.fillMaxWidth(0.92f)
                    )
                    .heightIn(max = cardMaxHeight)
                    .padding(if (isTv) 8.dp else adaptiveDp(16f)),
                shape = RoundedCornerShape(adaptiveDp(32f)),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                elevation = CardDefaults.cardElevation(defaultElevation = adaptiveDp(6f)),
                border = BorderStroke(adaptiveDp(1f), MaterialTheme.colorScheme.outlineVariant)
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .verticalScroll(scrollState)
                        .padding(if (isTv) 20.dp else adaptiveDp(28f)),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    Box(
                        modifier = Modifier
                            .size(if (isTv) 52.dp else adaptiveDp(80f))
                            .clip(CircleShape)
                            .background(MaterialTheme.colorScheme.primaryContainer),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            imageVector = Icons.AutoMirrored.Filled.TrendingUp,
                            contentDescription = null,
                            tint = MaterialTheme.colorScheme.primary,
                            modifier = Modifier.size(if (isTv) 28.dp else adaptiveDp(44f))
                        )
                    }

                    Spacer(modifier = Modifier.height(if (isTv) 10.dp else adaptiveDp(20f)))

                    Text(
                        text = "چقد",
                        fontSize = adaptiveSp(28f),
                        fontWeight = FontWeight.ExtraBold,
                        color = MaterialTheme.colorScheme.onSurface,
                        fontFamily = getFontFamilyForText("چقد")
                    )

                    Spacer(modifier = Modifier.height(adaptiveDp(6f)))

                    val welcomeTitle = stringResource(R.string.welcome_title)
                    Text(
                        text = welcomeTitle,
                        fontSize = adaptiveSp(16f),
                        fontWeight = FontWeight.SemiBold,
                        color = MaterialTheme.colorScheme.primary,
                        fontFamily = getFontFamilyForText(welcomeTitle)
                    )

                    Spacer(modifier = Modifier.height(adaptiveDp(6f)))

                    val welcomeDesc = stringResource(R.string.welcome_desc)
                    Text(
                        text = welcomeDesc,
                        fontSize = adaptiveSp(13f),
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        textAlign = TextAlign.Center,
                        fontFamily = getFontFamilyForText(welcomeDesc)
                    )

                    Spacer(modifier = Modifier.height(if (isTv) 10.dp else adaptiveDp(28f)))

                    Text(
                        text = "زبان مورد نظر خود را انتخاب کنید / Select Language",
                        fontSize = adaptiveSp(12f),
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.8f)
                    )

                    Spacer(modifier = Modifier.height(if (isTv) 8.dp else adaptiveDp(12f)))

                    if (isTv) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(12.dp)
                        ) {
                            LanguageOptionCard(
                                flag = "🇮🇷",
                                title = stringResource(R.string.persian),
                                subtitle = "فارسی",
                                selected = selectedLang == "fa",
                                onSelect = {
                                    HapticUtils.vibrate(context, HapticType.LIGHT)
                                    selectedLang = "fa"
                                },
                                modifier = Modifier.weight(1f)
                            )
                            LanguageOptionCard(
                                flag = "🇬🇧",
                                title = stringResource(R.string.english),
                                subtitle = "English",
                                selected = selectedLang == "en",
                                onSelect = {
                                    HapticUtils.vibrate(context, HapticType.LIGHT)
                                    selectedLang = "en"
                                },
                                modifier = Modifier.weight(1f)
                            )
                        }
                    } else {
                        LanguageOptionCard(
                            flag = "🇮🇷",
                            title = stringResource(R.string.persian),
                            subtitle = "فارسی",
                            selected = selectedLang == "fa",
                            onSelect = {
                                HapticUtils.vibrate(context, HapticType.LIGHT)
                                selectedLang = "fa"
                            }
                        )

                        Spacer(modifier = Modifier.height(adaptiveDp(12f)))

                        LanguageOptionCard(
                            flag = "🇬🇧",
                            title = stringResource(R.string.english),
                            subtitle = "English",
                            selected = selectedLang == "en",
                            onSelect = {
                                HapticUtils.vibrate(context, HapticType.LIGHT)
                                selectedLang = "en"
                            }
                        )
                    }

                    Spacer(modifier = Modifier.height(adaptiveDp(20f)))
                    Text(
                        text = "پوسته / Theme",
                        fontSize = adaptiveSp(12f),
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.8f)
                    )
                    Spacer(modifier = Modifier.height(adaptiveDp(12f)))

                    val themeOptions =
                        listOf("system" to "سیستم", "light" to "روشن", "dark" to "تاریک")
                    val themeIcons = listOf(
                        Icons.Default.SettingsSuggest,
                        Icons.Default.LightMode,
                        Icons.Default.DarkMode
                    )

                    ExpressiveConnectedButtonGroup(
                        itemsCount = themeOptions.size,
                        selectedIndex = themeOptions.indexOfFirst { it.first == selectedTheme }
                            .coerceAtLeast(0),
                        onSelect = { selectedTheme = themeOptions[it].first }
                    ) { index, isSelected ->
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.Center
                        ) {
                            Icon(
                                imageVector = themeIcons[index],
                                contentDescription = null,
                                tint = if (isSelected) MaterialTheme.colorScheme.onPrimary else MaterialTheme.colorScheme.onSurfaceVariant,
                                modifier = Modifier.size(adaptiveDp(16f))
                            )
                            Spacer(modifier = Modifier.width(adaptiveDp(6f)))
                            Text(
                                text = themeOptions[index].second,
                                fontSize = adaptiveSp(12f),
                                fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Medium
                            )
                        }
                    }

                    Spacer(modifier = Modifier.height(if (isTv) 12.dp else adaptiveDp(28f)))

                    val continueLabel = stringResource(R.string.continue_btn)
                    val continueFocus = rememberTvFocusState(
                        isTv = isTv,
                        focusedScale = 1.03f,
                        focusedBorderWidth = 2.5.dp,
                        unfocusedBorderWidth = 0.dp,
                        focusedBorderColor = MaterialTheme.colorScheme.inversePrimary,
                        unfocusedBorderColor = Color.Transparent
                    )
                    Button(
                        onClick = {
                            HapticUtils.vibrate(context, HapticType.LIGHT)
                            onComplete(selectedLang, selectedTheme)
                        },
                        interactionSource = continueFocus.interactionSource,
                        border = if (continueFocus.isFocused) BorderStroke(
                            continueFocus.borderWidth,
                            continueFocus.borderColor
                        ) else null,
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(adaptiveDp(52f))
                            .zIndex(if (continueFocus.isFocused) 2f else 0f)
                            .graphicsLayer {
                                scaleX = continueFocus.scale
                                scaleY = continueFocus.scale
                            },
                        shape = RoundedCornerShape(adaptiveDp(20f)),
                        elevation = ButtonDefaults.buttonElevation(defaultElevation = adaptiveDp(2f))
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.Center
                        ) {
                            Text(
                                text = continueLabel,
                                fontSize = adaptiveSp(16f),
                                fontWeight = FontWeight.Bold,
                                fontFamily = getFontFamilyForText(continueLabel)
                            )
                            Spacer(modifier = Modifier.width(adaptiveDp(8f)))
                            Icon(
                                imageVector = Icons.Default.CheckCircle,
                                contentDescription = null,
                                modifier = Modifier.size(adaptiveDp(20f))
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun LanguageOptionCard(
    flag: String,
    title: String,
    subtitle: String,
    selected: Boolean,
    onSelect: () -> Unit,
    modifier: Modifier = Modifier
) {
    val isTv = isTvDevice()
    val cardFocus = rememberTvFocusState(
        isTv = isTv,
        focusedScale = 1.03f,
        focusedBorderWidth = 2.5.dp,
        unfocusedBorderWidth = if (selected) adaptiveDp(2f) else adaptiveDp(1f),
        unfocusedBorderColor = if (selected) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.outlineVariant.copy(
            alpha = 0.5f
        )
    )
    Card(
        onClick = onSelect,
        interactionSource = cardFocus.interactionSource,
        shape = RoundedCornerShape(adaptiveDp(24f)),
        colors = CardDefaults.cardColors(
            containerColor = when {
                cardFocus.isFocused -> MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.65f)
                selected -> MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.4f)
                else -> Color.Transparent
            }
        ),
        border = BorderStroke(cardFocus.borderWidth, cardFocus.borderColor),
        modifier = modifier
            .fillMaxWidth()
            .zIndex(if (cardFocus.isFocused) 2f else 0f)
            .graphicsLayer {
                scaleX = cardFocus.scale
                scaleY = cardFocus.scale
            }
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = adaptiveDp(18f), vertical = adaptiveDp(12f)),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Text(flag, fontSize = adaptiveSp(22f))
                Spacer(modifier = Modifier.width(adaptiveDp(14f)))
                Column {
                    Text(
                        text = title,
                        fontSize = adaptiveSp(16f),
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.onSurface,
                        fontFamily = getFontFamilyForText(title)
                    )
                    Text(
                        text = subtitle,
                        fontSize = adaptiveSp(12f),
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        fontFamily = getFontFamilyForText(subtitle)
                    )
                }
            }
            RadioButton(
                selected = selected,
                onClick = null,
                colors = RadioButtonDefaults.colors(selectedColor = MaterialTheme.colorScheme.primary)
            )
        }
    }
}
