package com.mmdparsadev.cheghad.ui.settings

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Category
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.Newspaper
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material.icons.filled.SystemUpdate
import androidx.compose.material.icons.filled.Tune
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.ListItemDefaults
import androidx.compose.material3.LocalContentColor
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.SegmentedListItem
import androidx.compose.material3.Switch
import androidx.compose.material3.SwitchDefaults
import androidx.compose.material3.Text
import androidx.compose.material3.ripple
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.scale
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalUriHandler
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextDecoration
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.zIndex
import com.mmdparsadev.cheghad.BuildConfig
import com.mmdparsadev.cheghad.R
import com.mmdparsadev.cheghad.data.models.NewsCategory
import com.mmdparsadev.cheghad.ui.ExpressiveConnectedButtonGroup
import com.mmdparsadev.cheghad.ui.components.adaptiveDp
import com.mmdparsadev.cheghad.ui.components.adaptiveSp
import com.mmdparsadev.cheghad.ui.components.isTvDevice
import com.mmdparsadev.cheghad.ui.rememberTvFocusState
import com.mmdparsadev.cheghad.utils.HapticType
import com.mmdparsadev.cheghad.utils.HapticUtils

@Composable
fun SettingsCard(
    title: String,
    icon: ImageVector,
    modifier: Modifier = Modifier,
    subtitle: String? = null,
    content: @Composable ColumnScope.() -> Unit
) {
    Card(
        modifier = modifier.fillMaxWidth(),
        shape = RoundedCornerShape(adaptiveDp(28f)),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        elevation = CardDefaults.cardElevation(defaultElevation = adaptiveDp(2f))
    ) {
        Column(modifier = Modifier.padding(adaptiveDp(16f))) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                modifier = Modifier.fillMaxWidth()
            ) {
                Box(
                    modifier = Modifier
                        .size(adaptiveDp(38f))
                        .clip(RoundedCornerShape(adaptiveDp(10f)))
                        .background(MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.7f)),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = icon,
                        contentDescription = null,
                        tint = MaterialTheme.colorScheme.primary,
                        modifier = Modifier.size(adaptiveDp(20f))
                    )
                }
                Spacer(modifier = Modifier.width(adaptiveDp(12f)))
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = title,
                        fontSize = adaptiveSp(16f),
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.onSurface
                    )
                    if (subtitle != null) {
                        Spacer(modifier = Modifier.height(adaptiveDp(2f)))
                        Text(
                            text = subtitle,
                            fontSize = adaptiveSp(11f),
                            color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.6f)
                        )
                    }
                }
            }
            Spacer(modifier = Modifier.height(adaptiveDp(14f)))
            content()
        }
    }
}

@Composable
fun SettingsSwitchRow(
    title: String,
    isChecked: Boolean,
    onCheckedChange: (Boolean) -> Unit,
    modifier: Modifier = Modifier,
    description: String? = null,
    badgeColor: Color? = null
) {
    SegmentedSwitchListItem(
        title = title,
        isChecked = isChecked,
        index = 0,
        count = 1,
        onCheckedChange = onCheckedChange,
        modifier = modifier,
        description = description,
        badgeColor = badgeColor
    )
}

@Composable
internal fun SegmentedSwitchListItem(
    title: String,
    isChecked: Boolean,
    index: Int,
    count: Int,
    onCheckedChange: (Boolean) -> Unit,
    modifier: Modifier = Modifier,
    description: String? = null,
    badgeColor: Color? = null,
    isTv: Boolean = isTvDevice()
) {
    val context = LocalContext.current
    val itemShapes = ListItemDefaults.segmentedShapes(index = index, count = count)
    (val interactionSource, val isFocused, val scale, val borderWidth, val borderColor) = rememberTvFocusState(
        isTv = isTv,
        focusedScale = 1.02f,
        focusedBorderWidth = adaptiveDp(2.5f),
        unfocusedBorderWidth = 0.dp,
        unfocusedBorderColor = Color.Transparent
    )
    val itemModifier = modifier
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
                                width = borderWidth,
                                color = borderColor,
                                shape = itemShapes.focusedShape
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
        checked = isChecked,
        onCheckedChange = { checked ->
            HapticUtils.vibrate(context, HapticType.LIGHT)
            onCheckedChange(checked)
        },
        shapes = itemShapes,
        colors = ListItemDefaults.segmentedColors(
            containerColor = if (isFocused) {
                MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.6f)
            } else {
                MaterialTheme.colorScheme.surfaceContainerLow
            },
            selectedContainerColor = if (isFocused) {
                MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.78f)
            } else {
                MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.42f)
            },
            selectedContentColor = MaterialTheme.colorScheme.onSurface,
            selectedLeadingContentColor = MaterialTheme.colorScheme.onSurface,
            selectedTrailingContentColor = MaterialTheme.colorScheme.primary
        ),
        interactionSource = if (isTv) interactionSource else null,
        modifier = itemModifier,
        leadingContent = if (badgeColor != null) {
            {
                Box(
                    modifier = Modifier
                        .size(adaptiveDp(10f))
                        .clip(CircleShape)
                        .background(badgeColor)
                )
            }
        } else {
            null
        },
        trailingContent = {
            Switch(
                checked = isChecked,
                onCheckedChange = null,
                thumbContent = if (isChecked) {
                    {
                        Icon(
                            imageVector = Icons.Filled.Check,
                            contentDescription = null,
                            modifier = Modifier.size(SwitchDefaults.IconSize)
                        )
                    }
                } else {
                    null
                },
                colors = SwitchDefaults.colors()
            )
        },
        supportingContent = if (description != null) {
            {
                Text(
                    text = description,
                    style = MaterialTheme.typography.bodySmall,
                    fontSize = adaptiveSp(11f),
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
        } else {
            null
        }
    ) {
        Text(
            text = title,
            style = MaterialTheme.typography.bodyLarge,
            fontSize = adaptiveSp(14f),
            fontWeight = if (isChecked) FontWeight.SemiBold else FontWeight.Medium
        )
    }
}

@Composable
internal fun SegmentedSettingsCard(
    title: String,
    icon: ImageVector,
    options: List<Pair<String, Int>>,
    selectedOption: String,
    onOptionSelected: (String) -> Unit
) {
    SettingsCard(title = title, icon = icon) {
        ExpressiveConnectedButtonGroup(
            itemsCount = options.size,
            selectedIndex = options.indexOfFirst { it.first == selectedOption }.coerceAtLeast(0),
            onSelect = { onOptionSelected(options[it].first) }
        ) { index, isSelected ->
            Text(
                text = stringResource(options[index].second),
                fontSize = adaptiveSp(12f),
                fontWeight = if (isSelected) FontWeight.ExtraBold else FontWeight.Medium
            )
        }
    }
}

@Composable
internal fun SettingsNewsAndFooterSection(
    isTv: Boolean,
    disabledNewsCategories: Set<String>,
    onDisabledNewsCategoriesChanged: (Set<String>) -> Unit,
    onShowAgenciesSheetChanged: (Boolean) -> Unit,
    downloadBetaVersions: Boolean,
    onDownloadBetaVersionsChanged: (Boolean) -> Unit,
    isCheckingUpdates: Boolean,
    onCheckForUpdates: () -> Unit
) {
    SettingsCard(
        title = stringResource(R.string.settings_news_categories_title),
        subtitle = stringResource(R.string.settings_news_categories_subtitle),
        icon = Icons.Default.Category
    ) {
        val categories = listOf(
            NewsCategory.Economic to R.string.news_category_economic,
            NewsCategory.CurrencyGold to R.string.news_category_currency,
            NewsCategory.Bourse to R.string.news_category_bourse,
            NewsCategory.Crypto to R.string.news_category_crypto,
            NewsCategory.World to R.string.news_category_world
        )

        Column(
            verticalArrangement = Arrangement.spacedBy(ListItemDefaults.SegmentedGap)
        ) {
            categories.forEachIndexed { index, [cat, titleRes] ->
                val isChecked = !disabledNewsCategories.contains(cat.name)
                SegmentedSwitchListItem(
                    title = stringResource(titleRes),
                    isChecked = isChecked,
                    index = index,
                    count = categories.size,
                    isTv = isTv,
                    onCheckedChange = { checked ->
                        val newSet =
                            if (checked) disabledNewsCategories - cat.name else disabledNewsCategories + cat.name
                        onDisabledNewsCategoriesChanged(newSet)
                    }
                )
            }
        }
    }

    Spacer(modifier = Modifier.height(16.dp))

    SettingsCard(
        title = stringResource(R.string.settings_news_agencies_title),
        subtitle = stringResource(R.string.settings_news_agencies_subtitle),
        icon = Icons.Default.Newspaper
    ) {
        SettingsActionFilledButton(
            text = stringResource(R.string.settings_manage_agencies),
            icon = Icons.Default.Tune,
            isTv = isTv,
            onClick = { onShowAgenciesSheetChanged(true) }
        )
    }

    if (BuildConfig.ENABLE_SELF_UPDATE) {
        Spacer(modifier = Modifier.height(20.dp))

        SettingsCard(
            title = stringResource(R.string.settings_update_check_title),
            subtitle = stringResource(R.string.version_label, BuildConfig.VERSION_NAME),
            icon = Icons.Default.SystemUpdate
        ) {
            Column {
                SegmentedSwitchListItem(
                    title = stringResource(R.string.settings_update_beta_title),
                    description = stringResource(R.string.settings_update_beta_subtitle),
                    isChecked = downloadBetaVersions,
                    index = 0,
                    count = 1,
                    isTv = isTv,
                    onCheckedChange = onDownloadBetaVersionsChanged
                )

                Spacer(modifier = Modifier.height(adaptiveDp(16f)))

                SettingsActionFilledButton(
                    text = if (isCheckingUpdates) {
                        stringResource(R.string.settings_update_checking)
                    } else {
                        stringResource(R.string.settings_update_check_btn)
                    },
                    icon = Icons.Default.Refresh,
                    isTv = isTv,
                    isLoading = isCheckingUpdates,
                    onClick = onCheckForUpdates
                )
            }
        }
    }

    Spacer(modifier = Modifier.height(16.dp))

    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(20.dp),
        colors = CardDefaults.cardColors(
            containerColor = MaterialTheme.colorScheme.surfaceVariant.copy(
                alpha = 0.3f
            )
        ),
        elevation = CardDefaults.cardElevation(defaultElevation = 0.dp)
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(20.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Text(
                text = "چقد • Cheghad",
                fontSize = 16.sp,
                fontWeight = FontWeight.Bold,
                color = MaterialTheme.colorScheme.primary
            )
            Spacer(modifier = Modifier.height(4.dp))
            Text(
                text = stringResource(R.string.app_description),
                fontSize = 11.sp,
                color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.6f)
            )
            Spacer(modifier = Modifier.height(12.dp))
            HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.4f))
            Spacer(modifier = Modifier.height(12.dp))
            Text(
                text = stringResource(R.string.version_label, BuildConfig.VERSION_NAME),
                fontSize = 12.sp,
                fontWeight = FontWeight.Medium,
                color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.5f)
            )
        }
    }

    val uriHandler = LocalUriHandler.current

    Spacer(modifier = Modifier.height(adaptiveDp(24f)))

    Column(
        modifier = Modifier.fillMaxWidth(),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Text(
            text = stringResource(R.string.settings_footer_made_by),
            fontSize = adaptiveSp(12f),
            color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.6f),
            fontWeight = FontWeight.Medium
        )
        Spacer(modifier = Modifier.height(adaptiveDp(4f)))
        (val interactionSource, val isFocused, val scale, val borderWidth, val borderColor) = rememberTvFocusState(
            isTv = isTv,
            focusedScale = 1.08f,
            focusedBorderWidth = 2.dp,
            unfocusedBorderWidth = 0.dp,
            unfocusedBorderColor = Color.Transparent
        )
        Text(
            text = stringResource(R.string.settings_footer_github),
            fontSize = adaptiveSp(11f),
            color = MaterialTheme.colorScheme.primary.copy(alpha = if (isFocused) 1f else 0.8f),
            textDecoration = TextDecoration.Underline,
            modifier = Modifier
                .scale(scale)
                .clip(RoundedCornerShape(8.dp))
                .then(
                    if (isFocused) {
                        Modifier.border(
                            borderWidth,
                            borderColor,
                            RoundedCornerShape(8.dp)
                        )
                    } else Modifier
                )
                .clickable(
                    interactionSource = interactionSource,
                    indication = ripple(bounded = true)
                ) {
                    uriHandler.openUri("https://github.com/mmdparsa-dev/Cheghad")
                }
                .padding(horizontal = 8.dp, vertical = 4.dp)
        )
    }
}

@Composable
private fun SettingsActionFilledButton(
    text: String,
    icon: ImageVector,
    isTv: Boolean,
    onClick: () -> Unit,
    isLoading: Boolean = false
) {
    val context = LocalContext.current
    (val interactionSource, val isFocused, val scale, val borderWidth, val borderColor) = rememberTvFocusState(
        isTv = isTv,
        focusedScale = 1.025f,
        focusedBorderWidth = adaptiveDp(2.5f),
        unfocusedBorderWidth = 0.dp,
        focusedBorderColor = MaterialTheme.colorScheme.inversePrimary,
        unfocusedBorderColor = Color.Transparent
    )
    Button(
        onClick = {
            if (!isLoading) {
                HapticUtils.vibrate(context, HapticType.LIGHT)
                onClick()
            }
        },
        shapes = ButtonDefaults.shapes(),
        border = if (isFocused) {
            BorderStroke(borderWidth, borderColor)
        } else {
            null
        },
        contentPadding = ButtonDefaults.ButtonWithIconContentPadding,
        interactionSource = if (isTv) interactionSource else null,
        modifier = Modifier
            .fillMaxWidth()
            .then(
                if (isTv) {
                    Modifier
                        .zIndex(if (isFocused) 2f else 0f)
                        .scale(scale)
                } else {
                    Modifier
                }
            )
    ) {
        if (isLoading) {
            CircularProgressIndicator(
                modifier = Modifier.size(ButtonDefaults.IconSize),
                strokeWidth = 2.dp,
                color = LocalContentColor.current
            )
        } else {
            Icon(
                imageVector = icon,
                contentDescription = null,
                modifier = Modifier.size(ButtonDefaults.IconSize)
            )
        }
        Spacer(Modifier.size(ButtonDefaults.IconSpacing))
        Text(
            text = text,
            fontSize = adaptiveSp(13f),
            fontWeight = FontWeight.Bold
        )
    }
}
