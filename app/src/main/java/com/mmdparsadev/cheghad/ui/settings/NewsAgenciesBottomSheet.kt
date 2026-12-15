package com.mmdparsadev.cheghad.ui.settings

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.BottomSheetDefaults
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.ButtonGroup
import androidx.compose.material3.ButtonGroupDefaults
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.FilledTonalButton
import androidx.compose.material3.ListItemDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.SheetValue
import androidx.compose.material3.Text
import androidx.compose.material3.rememberBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.scale
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.zIndex
import com.mmdparsadev.cheghad.R
import com.mmdparsadev.cheghad.data.repository.NewsRepository
import com.mmdparsadev.cheghad.ui.components.adaptiveDp
import com.mmdparsadev.cheghad.ui.components.adaptiveSp
import com.mmdparsadev.cheghad.ui.components.isTvDevice
import com.mmdparsadev.cheghad.ui.rememberTvFocusState
import com.mmdparsadev.cheghad.utils.HapticType
import com.mmdparsadev.cheghad.utils.HapticUtils

@Composable
fun NewsAgenciesBottomSheet(
    disabledNewsAgencies: Set<String>,
    onDisabledNewsAgenciesChanged: (Set<String>) -> Unit,
    onDismiss: () -> Unit
) {
    val context = LocalContext.current
    val isTv = isTvDevice()

    ModalBottomSheet(
        onDismissRequest = onDismiss,
        sheetState = rememberBottomSheetState(
            initialValue = SheetValue.Hidden,
            enabledValues = setOf(SheetValue.Hidden, SheetValue.Expanded)
        ),
        dragHandle = { BottomSheetDefaults.DragHandle() },
        containerColor = MaterialTheme.colorScheme.surface,
        tonalElevation = adaptiveDp(8f)
    ) {
        Box(
            modifier = Modifier.fillMaxWidth(),
            contentAlignment = Alignment.Center
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .then(if (isTv) Modifier.widthIn(max = 640.dp) else Modifier)
                    .padding(horizontal = adaptiveDp(20f))
                    .padding(bottom = adaptiveDp(32f))
                    .verticalScroll(rememberScrollState())
            ) {
                Text(
                    text = stringResource(R.string.settings_news_agencies_title),
                    fontSize = adaptiveSp(20f),
                    fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.onSurface,
                    modifier = Modifier.padding(bottom = adaptiveDp(4f))
                )
                Text(
                    text = stringResource(R.string.settings_news_agencies_subtitle),
                    fontSize = adaptiveSp(12f),
                    color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.6f),
                    modifier = Modifier.padding(bottom = adaptiveDp(20f))
                )

                val agencies = NewsRepository.AGENCIES
                val isEnglish = stringResource(R.string.tech_lang_code) == "en"

                val enableAllLabel = stringResource(R.string.settings_news_enable_all)
                val disableAllLabel = stringResource(R.string.settings_news_disable_all)
                val enableAllFocus = rememberTvFocusState(
                    isTv = isTv,
                    focusedScale = 1.03f,
                    focusedBorderWidth = adaptiveDp(2.5f),
                    unfocusedBorderWidth = 0.dp,
                    unfocusedBorderColor = Color.Transparent
                )
                val disableAllFocus = rememberTvFocusState(
                    isTv = isTv,
                    focusedScale = 1.03f,
                    focusedBorderWidth = adaptiveDp(2.5f),
                    unfocusedBorderWidth = 0.dp,
                    focusedBorderColor = MaterialTheme.colorScheme.error,
                    unfocusedBorderColor = Color.Transparent
                )
                val buttonLabelSize = if (isTv) 13.sp else adaptiveSp(11f)
                val buttonMinHeight = if (isTv) 48.dp else 40.dp

                ButtonGroup(
                    overflowIndicator = { menuState ->
                        ButtonGroupDefaults.OverflowIndicator(menuState = menuState)
                    },
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(bottom = adaptiveDp(16f)),
                    horizontalArrangement = Arrangement.spacedBy(ButtonGroupDefaults.ConnectedSpaceBetween)
                ) {
                    customItem(
                        buttonGroupContent = {
                            FilledTonalButton(
                                onClick = {
                                    HapticUtils.vibrate(context, HapticType.MEDIUM)
                                    onDisabledNewsAgenciesChanged(emptySet())
                                },
                                interactionSource = enableAllFocus.interactionSource,
                                shape = ButtonGroupDefaults.connectedLeadingButtonShape,
                                border = if (enableAllFocus.isFocused) {
                                    BorderStroke(
                                        enableAllFocus.borderWidth,
                                        enableAllFocus.borderColor
                                    )
                                } else {
                                    null
                                },
                                contentPadding = PaddingValues(horizontal = adaptiveDp(10f)),
                                modifier = Modifier
                                    .weight(1f)
                                    .heightIn(min = buttonMinHeight)
                                    .zIndex(if (enableAllFocus.isFocused) 2f else 0f)
                                    .scale(enableAllFocus.scale)
                                    .animateWidth(enableAllFocus.interactionSource)
                            ) {
                                Text(
                                    text = enableAllLabel,
                                    fontSize = buttonLabelSize,
                                    maxLines = 1,
                                    softWrap = false,
                                    overflow = TextOverflow.Ellipsis
                                )
                            }
                        },
                        menuContent = { state ->
                            DropdownMenuItem(
                                text = { Text(enableAllLabel) },
                                onClick = {
                                    HapticUtils.vibrate(context, HapticType.MEDIUM)
                                    onDisabledNewsAgenciesChanged(emptySet())
                                    state.dismiss()
                                }
                            )
                        }
                    )
                    customItem(
                        buttonGroupContent = {
                            FilledTonalButton(
                                onClick = {
                                    HapticUtils.vibrate(context, HapticType.MEDIUM)
                                    onDisabledNewsAgenciesChanged(agencies.map { it.id }.toSet())
                                },
                                interactionSource = disableAllFocus.interactionSource,
                                shape = ButtonGroupDefaults.connectedTrailingButtonShape,
                                border = if (disableAllFocus.isFocused) {
                                    BorderStroke(
                                        disableAllFocus.borderWidth,
                                        disableAllFocus.borderColor
                                    )
                                } else {
                                    null
                                },
                                contentPadding = PaddingValues(horizontal = adaptiveDp(10f)),
                                colors = ButtonDefaults.filledTonalButtonColors(
                                    containerColor = MaterialTheme.colorScheme.errorContainer.copy(
                                        alpha = 0.5f
                                    ),
                                    contentColor = MaterialTheme.colorScheme.error
                                ),
                                modifier = Modifier
                                    .weight(1f)
                                    .heightIn(min = buttonMinHeight)
                                    .zIndex(if (disableAllFocus.isFocused) 2f else 0f)
                                    .scale(disableAllFocus.scale)
                                    .animateWidth(disableAllFocus.interactionSource)
                            ) {
                                Text(
                                    text = disableAllLabel,
                                    fontSize = buttonLabelSize,
                                    maxLines = 1,
                                    softWrap = false,
                                    overflow = TextOverflow.Ellipsis
                                )
                            }
                        },
                        menuContent = { state ->
                            DropdownMenuItem(
                                text = { Text(disableAllLabel) },
                                onClick = {
                                    HapticUtils.vibrate(context, HapticType.MEDIUM)
                                    onDisabledNewsAgenciesChanged(agencies.map { it.id }.toSet())
                                    state.dismiss()
                                }
                            )
                        }
                    )
                }

                Column(
                    verticalArrangement = Arrangement.spacedBy(ListItemDefaults.SegmentedGap)
                ) {
                    agencies.forEachIndexed { index, agency ->
                        val isChecked = !disabledNewsAgencies.contains(agency.id)
                        SegmentedSwitchListItem(
                            title = if (isEnglish) agency.nameEn else agency.nameFa,
                            isChecked = isChecked,
                            index = index,
                            count = agencies.size,
                            badgeColor = agency.brandColor,
                            isTv = isTv,
                            onCheckedChange = { checked ->
                                val newSet =
                                    if (checked) disabledNewsAgencies - agency.id else disabledNewsAgencies + agency.id
                                onDisabledNewsAgenciesChanged(newSet)
                            }
                        )
                    }
                }
            }
        }
    }
}
