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
import androidx.compose.material.icons.automirrored.filled.ArrowForwardIos
import androidx.compose.material.icons.filled.Category
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.Newspaper
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material.icons.filled.SystemUpdate
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedCard
import androidx.compose.material3.Surface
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
import androidx.compose.ui.graphics.Shape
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
    subtitle: String? = null,
    content: @Composable ColumnScope.() -> Unit
) {
    Card(
        modifier = Modifier.fillMaxWidth(),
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
    badgeColor: Color? = null,
    shape: Shape = RoundedCornerShape(adaptiveDp(18f))
) {
    val context = LocalContext.current
    val isTv = isTvDevice()
    val tvFocus = rememberTvFocusState(
        isTv = isTv,
        focusedScale = 1.015f,
        focusedBorderWidth = adaptiveDp(2.5f),
        unfocusedBorderWidth = if (isChecked) adaptiveDp(1.5f) else adaptiveDp(1f),
        unfocusedBorderColor = if (isChecked) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.outlineVariant.copy(
            alpha = 0.6f
        )
    )
    OutlinedCard(
        onClick = {
            HapticUtils.vibrate(context, HapticType.LIGHT)
            onCheckedChange(!isChecked)
        },
        interactionSource = tvFocus.interactionSource,
        modifier = modifier
            .fillMaxWidth()
            .zIndex(if (tvFocus.isFocused) 2f else 0f)
            .graphicsLayer {
                scaleX = tvFocus.scale
                scaleY = tvFocus.scale
            },
        shape = shape,
        colors = CardDefaults.outlinedCardColors(
            containerColor = when {
                tvFocus.isFocused -> MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.55f)
                isChecked -> MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.35f)
                else -> MaterialTheme.colorScheme.surface
            }
        ),
        border = BorderStroke(tvFocus.borderWidth, tvFocus.borderColor)
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = adaptiveDp(16f), vertical = adaptiveDp(12f)),
            verticalAlignment = Alignment.CenterVertically
        ) {
            if (badgeColor != null) {
                Box(
                    modifier = Modifier
                        .size(adaptiveDp(10f))
                        .clip(CircleShape)
                        .background(badgeColor)
                )
                Spacer(modifier = Modifier.width(adaptiveDp(10f)))
            }

            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = title,
                    style = MaterialTheme.typography.bodyLarge,
                    fontSize = adaptiveSp(14f),
                    fontWeight = if (isChecked) FontWeight.SemiBold else FontWeight.Medium,
                    color = if (isChecked) MaterialTheme.colorScheme.onSurface else MaterialTheme.colorScheme.onSurface.copy(
                        alpha = 0.8f
                    )
                )
                if (description != null) {
                    Spacer(modifier = Modifier.height(adaptiveDp(2f)))
                    Text(
                        text = description,
                        style = MaterialTheme.typography.bodySmall,
                        fontSize = adaptiveSp(11f),
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }

            Spacer(modifier = Modifier.width(adaptiveDp(12f)))

            Switch(
                checked = isChecked,
                onCheckedChange = if (isTv) null else {
                    {
                        HapticUtils.vibrate(context, HapticType.LIGHT)
                        onCheckedChange(it)
                    }
                },
                thumbContent = if (isChecked) {
                    {
                        Icon(
                            imageVector = Icons.Filled.Check,
                            contentDescription = null,
                            modifier = Modifier.size(SwitchDefaults.IconSize)
                        )
                    }
                } else null,
                colors = SwitchDefaults.colors()
            )
        }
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

        categories.forEachIndexed { index, (cat, titleRes) ->
            val isChecked = !disabledNewsCategories.contains(cat.name)
            val shape = when (index) {
                0 -> RoundedCornerShape(
                    topStart = adaptiveDp(18f),
                    topEnd = adaptiveDp(18f),
                    bottomStart = adaptiveDp(4f),
                    bottomEnd = adaptiveDp(4f)
                )

                categories.lastIndex -> RoundedCornerShape(
                    topStart = adaptiveDp(4f),
                    topEnd = adaptiveDp(4f),
                    bottomStart = adaptiveDp(18f),
                    bottomEnd = adaptiveDp(18f)
                )

                else -> RoundedCornerShape(adaptiveDp(4f))
            }
            SettingsSwitchRow(
                title = stringResource(titleRes),
                isChecked = isChecked,
                shape = shape,
                onCheckedChange = { checked ->
                    val newSet =
                        if (checked) disabledNewsCategories - cat.name else disabledNewsCategories + cat.name
                    onDisabledNewsCategoriesChanged(newSet)
                }
            )
            if (index < categories.lastIndex) {
                Spacer(modifier = Modifier.height(adaptiveDp(3f)))
            }
        }
    }

    Spacer(modifier = Modifier.height(16.dp))

    SettingsCard(
        title = stringResource(R.string.settings_news_agencies_title),
        subtitle = stringResource(R.string.settings_news_agencies_subtitle),
        icon = Icons.Default.Newspaper
    ) {
        val manageAgenciesFocus = rememberTvFocusState(
            isTv = isTv,
            focusedScale = 1.02f,
            focusedBorderWidth = adaptiveDp(2.5f),
            unfocusedBorderWidth = adaptiveDp(1f),
            unfocusedBorderColor = MaterialTheme.colorScheme.primary.copy(alpha = 0.3f)
        )
        Surface(
            onClick = { onShowAgenciesSheetChanged(true) },
            interactionSource = manageAgenciesFocus.interactionSource,
            modifier = Modifier
                .fillMaxWidth()
                .scale(manageAgenciesFocus.scale)
                .clip(RoundedCornerShape(adaptiveDp(24f))),
            shape = RoundedCornerShape(adaptiveDp(24f)),
            color = if (manageAgenciesFocus.isFocused) MaterialTheme.colorScheme.primaryContainer.copy(
                alpha = 0.55f
            ) else MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.3f),
            border = BorderStroke(manageAgenciesFocus.borderWidth, manageAgenciesFocus.borderColor)
        ) {
            Row(
                modifier = Modifier.padding(
                    horizontal = adaptiveDp(16f),
                    vertical = adaptiveDp(12f)
                ),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Text(
                    text = stringResource(R.string.settings_manage_agencies),
                    fontSize = adaptiveSp(13f),
                    fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.primary
                )
                Icon(
                    imageVector = Icons.AutoMirrored.Filled.ArrowForwardIos,
                    contentDescription = null,
                    tint = MaterialTheme.colorScheme.primary,
                    modifier = Modifier.size(adaptiveDp(14f))
                )
            }
        }
    }

    if (BuildConfig.ENABLE_SELF_UPDATE) {
        Spacer(modifier = Modifier.height(20.dp))

        SettingsCard(
            title = stringResource(R.string.settings_update_check_title),
            subtitle = stringResource(R.string.version_label, BuildConfig.VERSION_NAME),
            icon = Icons.Default.SystemUpdate
        ) {
            Column {
                SettingsSwitchRow(
                    title = stringResource(R.string.settings_update_beta_title),
                    description = stringResource(R.string.settings_update_beta_subtitle),
                    isChecked = downloadBetaVersions,
                    onCheckedChange = onDownloadBetaVersionsChanged
                )

                Spacer(modifier = Modifier.height(adaptiveDp(16f)))

                val checkUpdateFocus = rememberTvFocusState(
                    isTv = isTv,
                    focusedScale = 1.02f,
                    focusedBorderWidth = 2.5.dp,
                    unfocusedBorderWidth = 1.dp,
                    unfocusedBorderColor = MaterialTheme.colorScheme.primary.copy(alpha = 0.4f)
                )
                Surface(
                    onClick = onCheckForUpdates,
                    interactionSource = checkUpdateFocus.interactionSource,
                    modifier = Modifier
                        .fillMaxWidth()
                        .scale(checkUpdateFocus.scale)
                        .clip(RoundedCornerShape(16.dp)),
                    shape = RoundedCornerShape(16.dp),
                    color = if (checkUpdateFocus.isFocused) MaterialTheme.colorScheme.primaryContainer.copy(
                        alpha = 0.6f
                    ) else MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.35f),
                    border = BorderStroke(
                        checkUpdateFocus.borderWidth,
                        checkUpdateFocus.borderColor
                    )
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 16.dp, vertical = 14.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            if (isCheckingUpdates) {
                                CircularProgressIndicator(
                                    modifier = Modifier.size(18.dp),
                                    strokeWidth = 2.dp,
                                    color = MaterialTheme.colorScheme.primary
                                )
                            } else {
                                Icon(
                                    imageVector = Icons.Default.Refresh,
                                    contentDescription = null,
                                    tint = MaterialTheme.colorScheme.primary,
                                    modifier = Modifier.size(20.dp)
                                )
                            }
                            Spacer(modifier = Modifier.width(12.dp))
                            Text(
                                text = if (isCheckingUpdates) stringResource(R.string.settings_update_checking) else stringResource(
                                    R.string.settings_update_check_btn
                                ),
                                fontSize = 13.sp,
                                fontWeight = FontWeight.Bold,
                                color = MaterialTheme.colorScheme.onSurface
                            )
                        }

                        Icon(
                            imageVector = Icons.AutoMirrored.Filled.ArrowForwardIos,
                            contentDescription = null,
                            tint = MaterialTheme.colorScheme.onSurfaceVariant,
                            modifier = Modifier.size(14.dp)
                        )
                    }
                }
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
        val githubFocus = rememberTvFocusState(
            isTv = isTv,
            focusedScale = 1.08f,
            focusedBorderWidth = 2.dp,
            unfocusedBorderWidth = 0.dp,
            unfocusedBorderColor = Color.Transparent
        )
        Text(
            text = stringResource(R.string.settings_footer_github),
            fontSize = adaptiveSp(11f),
            color = MaterialTheme.colorScheme.primary.copy(alpha = if (githubFocus.isFocused) 1f else 0.8f),
            textDecoration = TextDecoration.Underline,
            modifier = Modifier
                .scale(githubFocus.scale)
                .clip(RoundedCornerShape(8.dp))
                .then(
                    if (githubFocus.isFocused) {
                        Modifier.border(
                            githubFocus.borderWidth,
                            githubFocus.borderColor,
                            RoundedCornerShape(8.dp)
                        )
                    } else Modifier
                )
                .clickable(
                    interactionSource = githubFocus.interactionSource,
                    indication = ripple(bounded = true)
                ) {
                    uriHandler.openUri("https://github.com/mmdparsa-dev/Cheghad")
                }
                .padding(horizontal = 8.dp, vertical = 4.dp)
        )
    }
}
