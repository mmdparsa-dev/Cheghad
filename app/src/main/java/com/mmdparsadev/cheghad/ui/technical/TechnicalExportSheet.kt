package com.mmdparsadev.cheghad.ui.technical

import android.content.Context
import android.graphics.Bitmap
import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInHorizontally
import androidx.compose.animation.slideOutHorizontally
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.ChevronLeft
import androidx.compose.material.icons.filled.FileDownload
import androidx.compose.material.icons.filled.Image
import androidx.compose.material.icons.filled.PictureAsPdf
import androidx.compose.material.icons.filled.Share
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.SheetValue
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.rememberBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.scale
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.mmdparsadev.cheghad.R
import com.mmdparsadev.cheghad.data.models.CandleData
import com.mmdparsadev.cheghad.data.models.ChartDrawing
import com.mmdparsadev.cheghad.data.models.ChartTimeframe
import com.mmdparsadev.cheghad.data.models.CurrencyItem
import com.mmdparsadev.cheghad.data.models.EmaPeriod
import com.mmdparsadev.cheghad.ui.TvFocusableIconButton
import com.mmdparsadev.cheghad.ui.rememberTvFocusState
import com.mmdparsadev.cheghad.ui.theme.getFontFamilyForText
import com.mmdparsadev.cheghad.utils.getLocalizedTitle
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext

enum class ExportFormat {
    PNG, PDF
}

@Composable
internal fun TechnicalExportModalSheet(
    context: Context,
    coroutineScope: CoroutineScope,
    selectedExportFormat: ExportFormat?,
    onSelectFormat: (ExportFormat?) -> Unit,
    onDismiss: () -> Unit,
    currentCurrency: CurrencyItem,
    selectedTimeframe: ChartTimeframe?,
    activeExportTimeframe: ChartTimeframe,
    candles: List<CandleData>,
    enabledEmas: Set<EmaPeriod>,
    showRsi: Boolean,
    isDarkTheme: Boolean,
    drawings: List<ChartDrawing>,
    bullishColor: Color,
    bearishColor: Color,
    digitType: String,
    isEnglish: Boolean,
    isTv: Boolean
) {
    val exportSheetState = rememberBottomSheetState(
        initialValue = SheetValue.Hidden,
        enabledValues = setOf(SheetValue.Hidden, SheetValue.Expanded)
    )

    fun runExportAction(action: suspend (Bitmap) -> Unit) {
        val candlesSnap = candles
        val emasSnap = enabledEmas
        val rsiSnap = showRsi
        val darkSnap = isDarkTheme
        val drawingsSnap = drawings
        val bullSnap = bullishColor
        val bearSnap = bearishColor
        val digitSnap = digitType
        onDismiss()
        coroutineScope.launch {
            val bmp = withContext(Dispatchers.Default) {
                renderChartToBitmap(
                    candles = candlesSnap,
                    enabledEmas = emasSnap,
                    showRsi = rsiSnap,
                    isDark = darkSnap,
                    drawings = drawingsSnap,
                    bullishColor = bullSnap,
                    bearishColor = bearSnap,
                    digitType = digitSnap
                )
            }
            action(bmp)
        }
    }

    ModalBottomSheet(
        onDismissRequest = onDismiss,
        sheetState = exportSheetState,
        containerColor = MaterialTheme.colorScheme.surface
    ) {
        Box(
            modifier = Modifier.fillMaxWidth(),
            contentAlignment = Alignment.Center
        ) {
            AnimatedContent(
                targetState = selectedExportFormat,
                modifier = Modifier
                    .fillMaxWidth()
                    .verticalScroll(rememberScrollState())
                    .then(if (isTv) Modifier.widthIn(max = 600.dp) else Modifier),
                transitionSpec = {
                    if (targetState != null) {
                        (slideInHorizontally(
                            animationSpec = tween(
                                300,
                                easing = FastOutSlowInEasing
                            )
                        ) { it / 2 } + fadeIn(tween(300)))
                            .togetherWith(
                                slideOutHorizontally(
                                    animationSpec = tween(
                                        250,
                                        easing = FastOutSlowInEasing
                                    )
                                ) { -it / 2 } + fadeOut(tween(200)))
                    } else {
                        (slideInHorizontally(
                            animationSpec = tween(
                                300,
                                easing = FastOutSlowInEasing
                            )
                        ) { -it / 2 } + fadeIn(tween(300)))
                            .togetherWith(
                                slideOutHorizontally(
                                    animationSpec = tween(
                                        250,
                                        easing = FastOutSlowInEasing
                                    )
                                ) { it / 2 } + fadeOut(tween(200)))
                    }
                },
                label = "exportAnim"
            ) { format ->
                when (format) {
                    null -> {
                        Column(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(horizontal = 24.dp, vertical = 16.dp)
                        ) {
                            val exportTitle = stringResource(R.string.tech_export_sheet_title)
                            Text(
                                text = exportTitle,
                                fontSize = 18.sp,
                                fontWeight = FontWeight.Bold,
                                color = MaterialTheme.colorScheme.onSurface,
                                fontFamily = getFontFamilyForText(exportTitle)
                            )
                            val exportTf =
                                (selectedTimeframe ?: activeExportTimeframe).localizedTitle(
                                    isEnglish
                                )
                            Text(
                                text = stringResource(
                                    R.string.tech_export_sheet_subtitle,
                                    getLocalizedTitle(
                                        currentCurrency.symbol,
                                        currentCurrency.title
                                    ),
                                    currentCurrency.symbol,
                                    exportTf
                                ),
                                fontSize = 12.sp,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                            Spacer(modifier = Modifier.height(20.dp))
                            ExportOptionCard(
                                title = stringResource(R.string.tech_export_png_title),
                                subtitle = stringResource(R.string.tech_export_png_desc),
                                icon = Icons.Default.Image,
                                containerColor = MaterialTheme.colorScheme.surfaceContainerHigh,
                                borderColor = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.5f),
                                iconBgColor = MaterialTheme.colorScheme.primaryContainer,
                                iconTint = MaterialTheme.colorScheme.onPrimaryContainer,
                                isTv = isTv,
                                showTrailingChevron = true,
                                onClick = { onSelectFormat(ExportFormat.PNG) }
                            )
                            Spacer(modifier = Modifier.height(12.dp))
                            ExportOptionCard(
                                title = stringResource(R.string.tech_export_pdf_title),
                                subtitle = stringResource(R.string.tech_export_pdf_desc),
                                icon = Icons.Default.PictureAsPdf,
                                containerColor = MaterialTheme.colorScheme.surfaceContainerHigh,
                                borderColor = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.5f),
                                iconBgColor = MaterialTheme.colorScheme.secondaryContainer,
                                iconTint = MaterialTheme.colorScheme.onSecondaryContainer,
                                isTv = isTv,
                                showTrailingChevron = true,
                                onClick = { onSelectFormat(ExportFormat.PDF) }
                            )
                            Spacer(modifier = Modifier.height(20.dp))
                        }
                    }

                    ExportFormat.PNG -> {
                        ExportFormatActionsColumn(
                            title = stringResource(R.string.tech_export_png_sheet_title),
                            subtitle = stringResource(R.string.tech_export_choose_how),
                            shareSubtitle = stringResource(R.string.tech_export_share_png_desc),
                            saveSubtitle = stringResource(R.string.tech_export_save_png_desc),
                            shareContainerColor = MaterialTheme.colorScheme.primaryContainer.copy(
                                alpha = 0.4f
                            ),
                            shareBorderColor = MaterialTheme.colorScheme.primary.copy(alpha = 0.5f),
                            shareIconBgColor = MaterialTheme.colorScheme.primary,
                            shareIconTint = MaterialTheme.colorScheme.onPrimary,
                            isTv = isTv,
                            onBack = { onSelectFormat(null) },
                            onShare = {
                                val currencySnap = currentCurrency
                                val tfSnap = activeExportTimeframe
                                runExportAction { bmp ->
                                    TechnicalExportHelper.sharePng(
                                        context,
                                        bmp,
                                        currencySnap,
                                        tfSnap
                                    )
                                }
                            },
                            onSave = {
                                val currencySnap = currentCurrency
                                val tfSnap = activeExportTimeframe
                                runExportAction { bmp ->
                                    TechnicalExportHelper.savePngToDevice(
                                        context,
                                        bmp,
                                        currencySnap,
                                        tfSnap
                                    )
                                }
                            }
                        )
                    }

                    ExportFormat.PDF -> {
                        ExportFormatActionsColumn(
                            title = stringResource(R.string.tech_export_pdf_title),
                            subtitle = stringResource(R.string.tech_export_choose_how_pdf),
                            shareSubtitle = stringResource(R.string.tech_export_share_pdf_desc),
                            saveSubtitle = stringResource(R.string.tech_export_save_pdf_desc),
                            shareContainerColor = MaterialTheme.colorScheme.secondaryContainer.copy(
                                alpha = 0.4f
                            ),
                            shareBorderColor = MaterialTheme.colorScheme.secondary.copy(alpha = 0.5f),
                            shareIconBgColor = MaterialTheme.colorScheme.secondary,
                            shareIconTint = MaterialTheme.colorScheme.onSecondary,
                            isTv = isTv,
                            onBack = { onSelectFormat(null) },
                            onShare = {
                                val currencySnap = currentCurrency
                                val tfSnap = activeExportTimeframe
                                val candlesSnap = candles
                                val emasSnap = enabledEmas
                                val digitSnap = digitType
                                runExportAction { bmp ->
                                    TechnicalExportHelper.sharePdf(
                                        context,
                                        bmp,
                                        currencySnap,
                                        tfSnap,
                                        candlesSnap,
                                        emasSnap,
                                        digitSnap
                                    )
                                }
                            },
                            onSave = {
                                val currencySnap = currentCurrency
                                val tfSnap = activeExportTimeframe
                                val candlesSnap = candles
                                val emasSnap = enabledEmas
                                val digitSnap = digitType
                                runExportAction { bmp ->
                                    TechnicalExportHelper.savePdfToDevice(
                                        context,
                                        bmp,
                                        currencySnap,
                                        tfSnap,
                                        candlesSnap,
                                        emasSnap,
                                        digitSnap
                                    )
                                }
                            }
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun ExportFormatActionsColumn(
    title: String,
    subtitle: String,
    shareSubtitle: String,
    saveSubtitle: String,
    shareContainerColor: Color,
    shareBorderColor: Color,
    shareIconBgColor: Color,
    shareIconTint: Color,
    isTv: Boolean,
    onBack: () -> Unit,
    onShare: () -> Unit,
    onSave: () -> Unit
) {
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 24.dp, vertical = 16.dp)
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically
        ) {
            TvFocusableIconButton(onClick = onBack, isTv = isTv) {
                Icon(
                    imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                    contentDescription = stringResource(R.string.tech_back),
                    tint = MaterialTheme.colorScheme.onSurface
                )
            }
            Spacer(modifier = Modifier.width(6.dp))
            Column {
                Text(
                    text = title,
                    fontSize = 17.sp,
                    fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.onSurface,
                    fontFamily = getFontFamilyForText(title)
                )
                Text(
                    text = subtitle,
                    fontSize = 11.sp,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
        }
        Spacer(modifier = Modifier.height(20.dp))
        ExportOptionCard(
            title = stringResource(R.string.tech_export_share),
            subtitle = shareSubtitle,
            icon = Icons.Default.Share,
            containerColor = shareContainerColor,
            borderColor = shareBorderColor,
            iconBgColor = shareIconBgColor,
            iconTint = shareIconTint,
            isTv = isTv,
            onClick = onShare
        )
        Spacer(modifier = Modifier.height(12.dp))
        ExportOptionCard(
            title = stringResource(R.string.tech_export_save_files),
            subtitle = saveSubtitle,
            icon = Icons.Default.FileDownload,
            containerColor = MaterialTheme.colorScheme.surfaceContainerHigh,
            borderColor = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.5f),
            iconBgColor = MaterialTheme.colorScheme.surfaceVariant,
            iconTint = MaterialTheme.colorScheme.onSurfaceVariant,
            isTv = isTv,
            onClick = onSave
        )
        Spacer(modifier = Modifier.height(20.dp))
    }
}

@Composable
private fun ExportOptionCard(
    title: String,
    subtitle: String,
    icon: ImageVector,
    containerColor: Color,
    borderColor: Color,
    iconBgColor: Color,
    iconTint: Color,
    isTv: Boolean,
    showTrailingChevron: Boolean = false,
    onClick: () -> Unit
) {
    val tvFocus = rememberTvFocusState(
        isTv = isTv,
        focusedScale = 1.02f,
        unfocusedBorderColor = borderColor
    )
    Surface(
        onClick = onClick,
        interactionSource = tvFocus.interactionSource,
        shape = RoundedCornerShape(16.dp),
        color = if (tvFocus.isFocused) MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.5f) else containerColor,
        border = BorderStroke(tvFocus.borderWidth, tvFocus.borderColor),
        modifier = Modifier
            .fillMaxWidth()
            .scale(tvFocus.scale)
    ) {
        Row(
            modifier = Modifier.padding(16.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Box(
                modifier = Modifier
                    .size(44.dp)
                    .clip(RoundedCornerShape(12.dp))
                    .background(iconBgColor),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    icon,
                    contentDescription = if (showTrailingChevron) null else title,
                    tint = iconTint
                )
            }
            Spacer(modifier = Modifier.width(14.dp))
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = title,
                    fontSize = if (isTv) 15.sp else 14.sp,
                    fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.onSurface,
                    fontFamily = getFontFamilyForText(title)
                )
                Text(
                    text = subtitle,
                    fontSize = if (isTv) 12.sp else 11.sp,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
            if (showTrailingChevron) {
                Icon(
                    imageVector = Icons.Default.ChevronLeft,
                    contentDescription = null,
                    tint = MaterialTheme.colorScheme.onSurfaceVariant,
                    modifier = Modifier.size(20.dp)
                )
            }
        }
    }
}
