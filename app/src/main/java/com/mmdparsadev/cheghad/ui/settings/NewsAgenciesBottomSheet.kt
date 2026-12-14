package com.mmdparsadev.cheghad.ui.settings

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.BottomSheetDefaults
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.FilledTonalButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.SheetValue
import androidx.compose.material3.Text
import androidx.compose.material3.rememberBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.mmdparsadev.cheghad.R
import com.mmdparsadev.cheghad.data.repository.NewsRepository
import com.mmdparsadev.cheghad.ui.components.adaptiveDp
import com.mmdparsadev.cheghad.ui.components.adaptiveSp
import com.mmdparsadev.cheghad.ui.components.isTvDevice
import com.mmdparsadev.cheghad.utils.HapticType
import com.mmdparsadev.cheghad.utils.HapticUtils

@Composable
fun NewsAgenciesBottomSheet(
    digitType: String,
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

                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(bottom = adaptiveDp(16f)),
                    horizontalArrangement = Arrangement.spacedBy(adaptiveDp(8f))
                ) {
                    FilledTonalButton(
                        onClick = {
                            HapticUtils.vibrate(context, HapticType.MEDIUM)
                            onDisabledNewsAgenciesChanged(emptySet())
                        },
                        modifier = Modifier.weight(1f),
                        contentPadding = PaddingValues(0.dp)
                    ) {
                        Text(
                            stringResource(R.string.settings_news_enable_all),
                            fontSize = adaptiveSp(11f)
                        )
                    }
                    FilledTonalButton(
                        onClick = {
                            HapticUtils.vibrate(context, HapticType.MEDIUM)
                            onDisabledNewsAgenciesChanged(agencies.map { it.id }.toSet())
                        },
                        modifier = Modifier.weight(1f),
                        contentPadding = PaddingValues(0.dp),
                        colors = ButtonDefaults.filledTonalButtonColors(
                            containerColor = MaterialTheme.colorScheme.errorContainer.copy(alpha = 0.5f),
                            contentColor = MaterialTheme.colorScheme.error
                        )
                    ) {
                        Text(
                            stringResource(R.string.settings_news_disable_all),
                            fontSize = adaptiveSp(11f)
                        )
                    }
                }

                agencies.forEachIndexed { index, agency ->
                    val isChecked = !disabledNewsAgencies.contains(agency.id)
                    val shape = when (index) {
                        0 -> RoundedCornerShape(
                            topStart = adaptiveDp(18f),
                            topEnd = adaptiveDp(18f),
                            bottomStart = adaptiveDp(4f),
                            bottomEnd = adaptiveDp(4f)
                        )

                        agencies.lastIndex -> RoundedCornerShape(
                            topStart = adaptiveDp(4f),
                            topEnd = adaptiveDp(4f),
                            bottomStart = adaptiveDp(18f),
                            bottomEnd = adaptiveDp(18f)
                        )

                        else -> RoundedCornerShape(adaptiveDp(4f))
                    }
                    SettingsSwitchRow(
                        title = if (isEnglish) agency.nameEn else agency.nameFa,
                        isChecked = isChecked,
                        badgeColor = agency.brandColor,
                        shape = shape,
                        onCheckedChange = { checked ->
                            val newSet =
                                if (checked) disabledNewsAgencies - agency.id else disabledNewsAgencies + agency.id
                            onDisabledNewsAgenciesChanged(newSet)
                        }
                    )
                    if (index < agencies.lastIndex) {
                        Spacer(modifier = Modifier.height(adaptiveDp(3f)))
                    }
                }
            }
        }
    }
}
