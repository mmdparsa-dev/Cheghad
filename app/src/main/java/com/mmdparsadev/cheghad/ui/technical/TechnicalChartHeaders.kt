package com.mmdparsadev.cheghad.ui.technical

import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.tween
import androidx.compose.animation.expandVertically
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.shrinkVertically
import androidx.compose.animation.slideInVertically
import androidx.compose.animation.slideOutVertically
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.Brush
import androidx.compose.material.icons.filled.Fullscreen
import androidx.compose.material.icons.filled.FullscreenExit
import androidx.compose.material.icons.filled.ScreenRotation
import androidx.compose.material.icons.filled.Share
import androidx.compose.material.icons.filled.StayCurrentLandscape
import androidx.compose.material.icons.filled.StayCurrentPortrait
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.mmdparsadev.cheghad.R
import com.mmdparsadev.cheghad.data.models.ChartTimeframe
import com.mmdparsadev.cheghad.data.models.CurrencyItem
import com.mmdparsadev.cheghad.data.models.DrawingToolType
import com.mmdparsadev.cheghad.data.models.EmaPeriod
import com.mmdparsadev.cheghad.ui.TvFocusableIconButton
import com.mmdparsadev.cheghad.ui.theme.getFontFamilyForText
import com.mmdparsadev.cheghad.utils.getLocalizedTitle

@Composable
internal fun TechnicalTopHeaderSection(
    currentCurrency: CurrencyItem,
    displayPrice: Double,
    currentUnitLabel: String,
    selectedTimeframe: ChartTimeframe?,
    enabledEmas: Set<EmaPeriod>,
    showEmaMenu: Boolean,
    showRsi: Boolean,
    showDrawToolsInLandscape: Boolean,
    activeTool: DrawingToolType,
    isFullScreen: Boolean,
    isLandscape: Boolean,
    isEffectiveLandscape: Boolean,
    hideSecondaryPanels: Boolean,
    isDarkTheme: Boolean,
    isTv: Boolean,
    isEnglish: Boolean,
    digitType: String,
    onSelectTimeframe: (ChartTimeframe) -> Unit,
    onToggleEmaPeriod: (EmaPeriod) -> Unit,
    onApplyEmaPreset: (Set<EmaPeriod>) -> Unit,
    onToggleHeaderEma: () -> Unit,
    onShowEmaMenu: (Boolean) -> Unit,
    onToggleRsi: () -> Unit,
    onToggleDrawToolsInLandscape: () -> Unit,
    onToggleFullScreen: (Boolean) -> Unit,
    onToggleLandscape: (Boolean) -> Unit,
    onShowExportSheet: () -> Unit,
    onBack: () -> Unit
) {
    val emaHeaderColor = Color(0xFF2196F3)
    val rsiColor = Color(0xFF7C4DFF)
    val hasAnyEma = enabledEmas.isNotEmpty()

    val animatedEmaBg by animateColorAsState(
        targetValue = if (hasAnyEma) emaHeaderColor.copy(alpha = 0.22f) else MaterialTheme.colorScheme.surfaceVariant.copy(
            alpha = 0.5f
        ),
        animationSpec = tween(300, easing = FastOutSlowInEasing),
        label = "emaBg"
    )
    val animatedEmaBorder by animateColorAsState(
        targetValue = if (hasAnyEma) emaHeaderColor else Color.Transparent,
        animationSpec = tween(300, easing = FastOutSlowInEasing),
        label = "emaBorder"
    )
    val animatedRsiBg by animateColorAsState(
        targetValue = if (showRsi) rsiColor.copy(alpha = 0.25f) else MaterialTheme.colorScheme.surfaceVariant.copy(
            alpha = 0.5f
        ),
        animationSpec = tween(300, easing = FastOutSlowInEasing),
        label = "rsiBg"
    )
    val animatedRsiBorder by animateColorAsState(
        targetValue = if (showRsi) rsiColor else Color.Transparent,
        animationSpec = tween(300, easing = FastOutSlowInEasing),
        label = "rsiBorder"
    )

    if (isEffectiveLandscape) {
        Surface(
            modifier = Modifier.fillMaxWidth(),
            color = MaterialTheme.colorScheme.surface,
            tonalElevation = 2.dp
        ) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 6.dp, vertical = 3.dp),
                horizontalArrangement = Arrangement.spacedBy(6.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                IconButton(
                    onClick = { if (isLandscape) onToggleLandscape(false) else onBack() },
                    modifier = Modifier.size(32.dp)
                ) {
                    Icon(
                        imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                        contentDescription = stringResource(R.string.tech_back),
                        tint = MaterialTheme.colorScheme.onSurface,
                        modifier = Modifier.size(18.dp)
                    )
                }

                Column(modifier = Modifier.widthIn(min = 72.dp, max = 160.dp)) {
                    Text(
                        text = currentCurrency.symbol,
                        fontSize = 12.sp,
                        fontWeight = FontWeight.ExtraBold,
                        color = MaterialTheme.colorScheme.onSurface,
                        maxLines = 1
                    )
                    AnimatedPriceText(
                        price = displayPrice,
                        symbol = currentCurrency.symbol,
                        digitType = digitType,
                        suffix = " $currentUnitLabel",
                        fontSize = 11.sp,
                        fontWeight = FontWeight.Bold,
                        defaultColor = MaterialTheme.colorScheme.primary
                    )
                }

                TechnicalTimeframeChipsRow(
                    compact = true,
                    selectedTimeframe = selectedTimeframe,
                    isTv = isTv,
                    isEnglish = isEnglish,
                    onSelectTimeframe = onSelectTimeframe,
                    modifier = Modifier.weight(1f)
                )

                Surface(
                    onClick = onToggleDrawToolsInLandscape,
                    shape = RoundedCornerShape(8.dp),
                    color = if (showDrawToolsInLandscape || activeTool != DrawingToolType.NONE) {
                        MaterialTheme.colorScheme.primaryContainer
                    } else {
                        MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.5f)
                    },
                    border = BorderStroke(
                        1.dp,
                        if (showDrawToolsInLandscape || activeTool != DrawingToolType.NONE) {
                            MaterialTheme.colorScheme.primary
                        } else Color.Transparent
                    ),
                    modifier = Modifier.size(30.dp)
                ) {
                    Box(contentAlignment = Alignment.Center) {
                        Icon(
                            imageVector = Icons.Default.Brush,
                            contentDescription = stringResource(R.string.tech_drawing_tools),
                            tint = if (showDrawToolsInLandscape || activeTool != DrawingToolType.NONE) {
                                MaterialTheme.colorScheme.primary
                            } else {
                                MaterialTheme.colorScheme.onSurfaceVariant
                            },
                            modifier = Modifier.size(16.dp)
                        )
                    }
                }

                TechnicalHeaderEmaAndRsiControls(
                    compact = true,
                    openMenuFromEma = true,
                    enabledEmas = enabledEmas,
                    showEmaMenu = showEmaMenu,
                    showRsi = showRsi,
                    hasAnyEma = hasAnyEma,
                    emaHeaderColor = emaHeaderColor,
                    rsiColor = rsiColor,
                    animatedEmaBg = animatedEmaBg,
                    animatedEmaBorder = animatedEmaBorder,
                    animatedRsiBg = animatedRsiBg,
                    animatedRsiBorder = animatedRsiBorder,
                    isDarkTheme = isDarkTheme,
                    isTv = isTv,
                    digitType = digitType,
                    onToggleEmaPeriod = onToggleEmaPeriod,
                    onApplyPreset = onApplyEmaPreset,
                    onToggleHeaderEma = onToggleHeaderEma,
                    onShowEmaMenu = onShowEmaMenu,
                    onToggleRsi = onToggleRsi
                )

                if (isLandscape) {
                    IconButton(
                        onClick = { onToggleLandscape(false) },
                        modifier = Modifier.size(32.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Default.StayCurrentPortrait,
                            contentDescription = stringResource(R.string.tech_portrait_mode),
                            tint = MaterialTheme.colorScheme.primary,
                            modifier = Modifier.size(18.dp)
                        )
                    }
                }

                IconButton(
                    onClick = onShowExportSheet,
                    modifier = Modifier.size(32.dp)
                ) {
                    Icon(
                        imageVector = Icons.Default.Share,
                        contentDescription = stringResource(R.string.tech_export_chart),
                        tint = MaterialTheme.colorScheme.primary,
                        modifier = Modifier.size(18.dp)
                    )
                }
            }
        }
    } else {
        AnimatedContent(
            targetState = isFullScreen,
            transitionSpec = {
                (fadeIn(animationSpec = tween(300)) + slideInVertically(animationSpec = tween(300)) { -it / 2 })
                    .togetherWith(
                        fadeOut(animationSpec = tween(200)) + slideOutVertically(
                            animationSpec = tween(200)
                        ) { -it / 2 })
            },
            label = "headerAnim"
        ) { full ->
            if (full) {
                Surface(
                    modifier = Modifier.fillMaxWidth(),
                    color = MaterialTheme.colorScheme.surface,
                    tonalElevation = 2.dp
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(
                                horizontal = if (isTv) 12.dp else 8.dp,
                                vertical = if (isTv) 6.dp else 4.dp
                            ),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            TvFocusableIconButton(
                                onClick = {
                                    onToggleFullScreen(false)
                                    if (isLandscape) onToggleLandscape(false)
                                },
                                isTv = isTv,
                                modifier = Modifier.size(if (isTv) 40.dp else 36.dp)
                            ) {
                                Icon(
                                    imageVector = Icons.Default.FullscreenExit,
                                    contentDescription = stringResource(R.string.tech_exit_fullscreen),
                                    tint = MaterialTheme.colorScheme.primary
                                )
                            }
                            val localizedTitle =
                                getLocalizedTitle(currentCurrency.symbol, currentCurrency.title)
                            Text(
                                text = localizedTitle,
                                fontWeight = FontWeight.Bold,
                                fontSize = if (isTv) 15.sp else 13.sp,
                                color = MaterialTheme.colorScheme.onSurface,
                                fontFamily = getFontFamilyForText(localizedTitle)
                            )
                            Spacer(modifier = Modifier.width(6.dp))
                            Text(
                                text = "(${currentCurrency.symbol})",
                                fontSize = if (isTv) 12.sp else 11.sp,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                            Spacer(modifier = Modifier.width(8.dp))
                            AnimatedPriceText(
                                price = displayPrice,
                                symbol = currentCurrency.symbol,
                                digitType = digitType,
                                suffix = " $currentUnitLabel",
                                fontSize = if (isTv) 14.sp else 12.sp,
                                fontWeight = FontWeight.Bold,
                                defaultColor = MaterialTheme.colorScheme.primary
                            )
                        }

                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(if (isTv) 6.dp else 2.dp)
                        ) {
                            TechnicalHeaderEmaAndRsiControls(
                                compact = true,
                                openMenuFromEma = true,
                                enabledEmas = enabledEmas,
                                showEmaMenu = showEmaMenu,
                                showRsi = showRsi,
                                hasAnyEma = hasAnyEma,
                                emaHeaderColor = emaHeaderColor,
                                rsiColor = rsiColor,
                                animatedEmaBg = animatedEmaBg,
                                animatedEmaBorder = animatedEmaBorder,
                                animatedRsiBg = animatedRsiBg,
                                animatedRsiBorder = animatedRsiBorder,
                                isDarkTheme = isDarkTheme,
                                isTv = isTv,
                                digitType = digitType,
                                onToggleEmaPeriod = onToggleEmaPeriod,
                                onApplyPreset = onApplyEmaPreset,
                                onToggleHeaderEma = onToggleHeaderEma,
                                onShowEmaMenu = onShowEmaMenu,
                                onToggleRsi = onToggleRsi
                            )

                            if (!isTv) {
                                IconButton(
                                    onClick = { onToggleLandscape(!isLandscape) },
                                    modifier = Modifier.size(32.dp)
                                ) {
                                    Icon(
                                        imageVector = if (isLandscape) Icons.Default.StayCurrentPortrait else Icons.Default.StayCurrentLandscape,
                                        contentDescription = if (isLandscape) stringResource(R.string.tech_portrait_mode) else stringResource(
                                            R.string.tech_landscape_view
                                        ),
                                        tint = MaterialTheme.colorScheme.primary,
                                        modifier = Modifier.size(18.dp)
                                    )
                                }
                            }

                            TvFocusableIconButton(
                                onClick = onShowExportSheet,
                                isTv = isTv,
                                modifier = Modifier.size(if (isTv) 38.dp else 32.dp)
                            ) {
                                Icon(
                                    imageVector = Icons.Default.Share,
                                    contentDescription = stringResource(R.string.tech_export_chart),
                                    tint = MaterialTheme.colorScheme.primary,
                                    modifier = Modifier.size(if (isTv) 20.dp else 18.dp)
                                )
                            }
                        }
                    }
                }
            } else {
                Surface(
                    modifier = Modifier.fillMaxWidth(),
                    color = MaterialTheme.colorScheme.background,
                    tonalElevation = 1.dp
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(
                                horizontal = if (isTv) 12.dp else 8.dp,
                                vertical = if (isTv) 8.dp else 6.dp
                            ),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            modifier = Modifier.weight(1f)
                        ) {
                            TvFocusableIconButton(
                                onClick = {
                                    if (isLandscape) onToggleLandscape(false)
                                    onBack()
                                },
                                isTv = isTv
                            ) {
                                Icon(
                                    imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                                    contentDescription = stringResource(R.string.tech_back),
                                    tint = MaterialTheme.colorScheme.onBackground
                                )
                            }
                            Spacer(modifier = Modifier.width(if (isTv) 6.dp else 0.dp))
                            Column {
                                val localizedTitle =
                                    getLocalizedTitle(currentCurrency.symbol, currentCurrency.title)
                                Text(
                                    text = localizedTitle,
                                    fontSize = if (isTv) 17.sp else 15.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = MaterialTheme.colorScheme.onBackground,
                                    fontFamily = getFontFamilyForText(localizedTitle),
                                    maxLines = 1
                                )
                                Row(verticalAlignment = Alignment.CenterVertically) {
                                    Text(
                                        text = currentCurrency.symbol,
                                        fontSize = if (isTv) 12.sp else 11.sp,
                                        color = MaterialTheme.colorScheme.onBackground.copy(alpha = 0.6f),
                                        fontWeight = FontWeight.Medium
                                    )
                                    Spacer(modifier = Modifier.width(4.dp))
                                    Text(
                                        text = "•",
                                        fontSize = 10.sp,
                                        color = MaterialTheme.colorScheme.onBackground.copy(alpha = 0.4f)
                                    )
                                    Spacer(modifier = Modifier.width(4.dp))
                                    val tfLabel = selectedTimeframe?.localizedTitle(isEnglish)
                                        ?: stringResource(R.string.tech_custom_zoom)
                                    Text(
                                        text = tfLabel,
                                        fontSize = if (isTv) 12.sp else 11.sp,
                                        color = MaterialTheme.colorScheme.primary,
                                        fontWeight = FontWeight.SemiBold,
                                        fontFamily = getFontFamilyForText(tfLabel)
                                    )
                                }
                            }
                        }

                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(if (isTv) 6.dp else 2.dp)
                        ) {
                            TechnicalHeaderEmaAndRsiControls(
                                compact = false,
                                openMenuFromEma = false,
                                enabledEmas = enabledEmas,
                                showEmaMenu = showEmaMenu,
                                showRsi = showRsi,
                                hasAnyEma = hasAnyEma,
                                emaHeaderColor = emaHeaderColor,
                                rsiColor = rsiColor,
                                animatedEmaBg = animatedEmaBg,
                                animatedEmaBorder = animatedEmaBorder,
                                animatedRsiBg = animatedRsiBg,
                                animatedRsiBorder = animatedRsiBorder,
                                isDarkTheme = isDarkTheme,
                                isTv = isTv,
                                digitType = digitType,
                                onToggleEmaPeriod = onToggleEmaPeriod,
                                onApplyPreset = onApplyEmaPreset,
                                onToggleHeaderEma = onToggleHeaderEma,
                                onShowEmaMenu = onShowEmaMenu,
                                onToggleRsi = onToggleRsi
                            )

                            if (!isTv) {
                                IconButton(
                                    onClick = { onToggleLandscape(!isLandscape) },
                                    modifier = Modifier.size(34.dp)
                                ) {
                                    Icon(
                                        imageVector = Icons.Default.ScreenRotation,
                                        contentDescription = stringResource(R.string.tech_landscape_view),
                                        tint = MaterialTheme.colorScheme.primary,
                                        modifier = Modifier.size(18.dp)
                                    )
                                }
                            }

                            TvFocusableIconButton(
                                onClick = { onToggleFullScreen(true) },
                                isTv = isTv,
                                modifier = Modifier.size(if (isTv) 38.dp else 34.dp)
                            ) {
                                Icon(
                                    imageVector = Icons.Default.Fullscreen,
                                    contentDescription = stringResource(R.string.tech_fullscreen),
                                    tint = MaterialTheme.colorScheme.primary
                                )
                            }

                            TvFocusableIconButton(
                                onClick = onShowExportSheet,
                                isTv = isTv,
                                modifier = Modifier.size(if (isTv) 38.dp else 34.dp)
                            ) {
                                Icon(
                                    imageVector = Icons.Default.Share,
                                    contentDescription = stringResource(R.string.tech_export_chart),
                                    tint = MaterialTheme.colorScheme.primary
                                )
                            }
                        }
                    }
                }
            }
        }
    }

    if (!isEffectiveLandscape) {
        TechnicalTimeframeChipsRow(
            compact = false,
            selectedTimeframe = selectedTimeframe,
            isTv = isTv,
            isEnglish = isEnglish,
            onSelectTimeframe = onSelectTimeframe,
            modifier = Modifier.fillMaxWidth()
        )
    }

    if (!isEffectiveLandscape) {
        AnimatedVisibility(
            visible = !hideSecondaryPanels,
            enter = expandVertically(
                animationSpec = tween(
                    260,
                    easing = FastOutSlowInEasing
                )
            ) + fadeIn(tween(220)),
            exit = shrinkVertically(
                animationSpec = tween(
                    220,
                    easing = FastOutSlowInEasing
                )
            ) + fadeOut(tween(160))
        ) {
            MultiEmaTogglesBar(
                enabledEmas = enabledEmas,
                isDarkTheme = isDarkTheme,
                isTv = isTv,
                onToggleEmaPeriod = onToggleEmaPeriod,
                onApplyEmaPreset = onApplyEmaPreset
            )
        }
    }
}

