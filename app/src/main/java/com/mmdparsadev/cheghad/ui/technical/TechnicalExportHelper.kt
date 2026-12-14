package com.mmdparsadev.cheghad.ui.technical

import android.Manifest
import android.content.ContentValues
import android.content.Context
import android.content.Intent
import android.content.pm.PackageManager
import android.graphics.Bitmap
import android.graphics.Paint
import android.graphics.Rect
import android.graphics.RectF
import android.graphics.pdf.PdfDocument
import android.media.MediaScannerConnection
import android.net.Uri
import android.os.Build
import android.os.Environment
import android.provider.MediaStore
import android.text.Layout
import android.text.StaticLayout
import android.text.TextPaint
import android.widget.Toast
import androidx.core.content.ContextCompat
import androidx.core.content.FileProvider
import androidx.core.graphics.withTranslation
import com.mmdparsadev.cheghad.R
import com.mmdparsadev.cheghad.data.models.CandleData
import com.mmdparsadev.cheghad.data.models.ChartTimeframe
import com.mmdparsadev.cheghad.data.models.CurrencyItem
import com.mmdparsadev.cheghad.data.models.EmaPeriod
import com.mmdparsadev.cheghad.utils.formatPrice
import com.mmdparsadev.cheghad.utils.getAssetUnitLabel
import com.mmdparsadev.cheghad.utils.getLocalizedTitle
import com.mmdparsadev.cheghad.utils.toLocalizedDigits
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import java.io.File
import java.io.FileOutputStream
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale
import kotlin.math.max

object TechnicalExportHelper {

    suspend fun exportAsPng(
        context: Context,
        bitmap: Bitmap,
        currency: CurrencyItem,
        timeframe: ChartTimeframe
    ) {
        sharePng(context, bitmap, currency, timeframe)
    }

    suspend fun exportAsPdf(
        context: Context,
        chartBitmap: Bitmap,
        currency: CurrencyItem,
        timeframe: ChartTimeframe,
        candles: List<CandleData>,
        enabledEmas: Set<EmaPeriod> = setOf(EmaPeriod.EMA_200),
        digitType: String = "fa"
    ) {
        sharePdf(context, chartBitmap, currency, timeframe, candles, enabledEmas, digitType)
    }

    suspend fun sharePng(
        context: Context,
        bitmap: Bitmap,
        currency: CurrencyItem,
        timeframe: ChartTimeframe
    ) {
        try {
            val uri = withContext(Dispatchers.IO) {
                val exportDir = File(context.cacheDir, "exports").apply { mkdirs() }
                val timeStamp = SimpleDateFormat("yyyyMMdd_HHmmss", Locale.US).format(Date())
                val file = File(
                    exportDir,
                    "Cheghad_${currency.symbol}_${timeframe.titleEn}_$timeStamp.png"
                )

                FileOutputStream(file).use { out ->
                    bitmap.compress(Bitmap.CompressFormat.PNG, 100, out)
                }

                FileProvider.getUriForFile(
                    context,
                    "${context.packageName}.provider",
                    file
                )
            }

            withContext(Dispatchers.Main) {
                val isEnglish = context.getString(R.string.tech_lang_code) == "en"
                val localizedTitle = getLocalizedTitle(currency.symbol, currency.title)
                val tfTitle = timeframe.localizedTitle(isEnglish)

                val shareIntent = Intent(Intent.ACTION_SEND).apply {
                    type = "image/png"
                    putExtra(Intent.EXTRA_STREAM, uri)
                    putExtra(
                        Intent.EXTRA_SUBJECT,
                        context.getString(
                            R.string.tech_share_png_subject,
                            localizedTitle,
                            currency.symbol
                        )
                    )
                    putExtra(
                        Intent.EXTRA_TEXT,
                        context.getString(
                            R.string.tech_share_png_body,
                            localizedTitle,
                            currency.symbol,
                            tfTitle
                        )
                    )
                    addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION)
                }

                val chooser = Intent.createChooser(
                    shareIntent,
                    context.getString(R.string.tech_share_png_chooser)
                )
                chooser.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
                context.startActivity(chooser)
            }
        } catch (e: Exception) {
            withContext(Dispatchers.Main) {
                Toast.makeText(
                    context,
                    context.getString(R.string.tech_share_png_error, e.localizedMessage ?: ""),
                    Toast.LENGTH_SHORT
                ).show()
            }
        }
    }

    suspend fun savePngToDevice(
        context: Context,
        bitmap: Bitmap,
        currency: CurrencyItem,
        timeframe: ChartTimeframe
    ): Uri? {
        val timeStamp = SimpleDateFormat("yyyyMMdd_HHmmss", Locale.US).format(Date())
        val fileName = "Cheghad_${currency.symbol}_${timeframe.titleEn}_$timeStamp.png"

        return try {
            val (uri, toastMsg) = withContext(Dispatchers.IO) {
                if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q) {
                    val contentValues = ContentValues().apply {
                        put(MediaStore.MediaColumns.DISPLAY_NAME, fileName)
                        put(MediaStore.MediaColumns.MIME_TYPE, "image/png")
                        put(
                            MediaStore.MediaColumns.RELATIVE_PATH,
                            "${Environment.DIRECTORY_PICTURES}/Cheghad"
                        )
                        put(MediaStore.MediaColumns.IS_PENDING, 1)
                    }
                    val resolver = context.contentResolver
                    val inserted =
                        resolver.insert(MediaStore.Images.Media.EXTERNAL_CONTENT_URI, contentValues)
                    if (inserted != null) {
                        resolver.openOutputStream(inserted)?.use { out ->
                            bitmap.compress(Bitmap.CompressFormat.PNG, 100, out)
                        }
                        contentValues.clear()
                        contentValues.put(MediaStore.MediaColumns.IS_PENDING, 0)
                        resolver.update(inserted, contentValues, null, null)
                        inserted to context.getString(R.string.tech_save_png_gallery_ok, fileName)
                    } else {
                        savePngToExternalLegacy(context, bitmap, fileName)
                    }
                } else {
                    savePngToExternalLegacy(context, bitmap, fileName)
                }
            }
            withContext(Dispatchers.Main) {
                Toast.makeText(context, toastMsg, Toast.LENGTH_LONG).show()
            }
            uri
        } catch (e: Exception) {
            withContext(Dispatchers.Main) {
                Toast.makeText(
                    context,
                    context.getString(R.string.tech_save_png_error, e.localizedMessage ?: ""),
                    Toast.LENGTH_SHORT
                ).show()
            }
            null
        }
    }

    private fun resolveLegacyDir(context: Context, envType: String): Pair<File, Boolean> {
        val hasPerm = ContextCompat.checkSelfPermission(
            context,
            Manifest.permission.WRITE_EXTERNAL_STORAGE
        ) == PackageManager.PERMISSION_GRANTED
        if (hasPerm) {
            val publicDir = Environment.getExternalStoragePublicDirectory(envType)
            if (publicDir != null) {
                return File(publicDir, "Cheghad").apply { mkdirs() } to true
            }
        }
        val appDir = context.getExternalFilesDir(envType) ?: File(context.filesDir, envType)
        return File(appDir, "Cheghad").apply { mkdirs() } to false
    }

    private fun savePngToExternalLegacy(
        context: Context,
        bitmap: Bitmap,
        fileName: String
    ): Pair<Uri, String> {
        val (targetDir, isPublic) = resolveLegacyDir(context, Environment.DIRECTORY_PICTURES)
        val file = File(targetDir, fileName)

        FileOutputStream(file).use { out ->
            bitmap.compress(Bitmap.CompressFormat.PNG, 100, out)
        }
        if (isPublic) {
            MediaScannerConnection.scanFile(
                context,
                arrayOf(file.absolutePath),
                arrayOf("image/png"),
                null
            )
        }
        return Uri.fromFile(file) to context.getString(R.string.tech_save_png_dir_ok, file.name)
    }

    suspend fun sharePdf(
        context: Context,
        chartBitmap: Bitmap,
        currency: CurrencyItem,
        timeframe: ChartTimeframe,
        candles: List<CandleData>,
        enabledEmas: Set<EmaPeriod> = setOf(EmaPeriod.EMA_200),
        digitType: String = "fa"
    ) {
        try {
            val uri = withContext(Dispatchers.IO) {
                val pdfDocument = createPdfDocument(
                    context,
                    chartBitmap,
                    currency,
                    timeframe,
                    candles,
                    enabledEmas,
                    digitType
                )
                try {
                    val exportDir = File(context.cacheDir, "exports").apply { mkdirs() }
                    val timeStamp = SimpleDateFormat("yyyyMMdd_HHmmss", Locale.US).format(Date())
                    val file =
                        File(exportDir, "Cheghad_Technical_${currency.symbol}_$timeStamp.pdf")

                    FileOutputStream(file).use { out ->
                        pdfDocument.writeTo(out)
                    }

                    FileProvider.getUriForFile(
                        context,
                        "${context.packageName}.provider",
                        file
                    )
                } finally {
                    pdfDocument.close()
                }
            }

            withContext(Dispatchers.Main) {
                val localizedTitle = getLocalizedTitle(currency.symbol, currency.title)
                val shareIntent = Intent(Intent.ACTION_SEND).apply {
                    type = "application/pdf"
                    putExtra(Intent.EXTRA_STREAM, uri)
                    putExtra(
                        Intent.EXTRA_SUBJECT,
                        context.getString(
                            R.string.tech_share_pdf_subject,
                            localizedTitle,
                            currency.symbol
                        )
                    )
                    putExtra(
                        Intent.EXTRA_TEXT,
                        context.getString(R.string.tech_share_pdf_body, localizedTitle)
                    )
                    addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION)
                }

                val chooser = Intent.createChooser(
                    shareIntent,
                    context.getString(R.string.tech_share_pdf_chooser)
                )
                chooser.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
                context.startActivity(chooser)
            }
        } catch (e: Exception) {
            withContext(Dispatchers.Main) {
                Toast.makeText(
                    context,
                    context.getString(R.string.tech_share_pdf_error, e.localizedMessage ?: ""),
                    Toast.LENGTH_SHORT
                ).show()
            }
        }
    }

    suspend fun savePdfToDevice(
        context: Context,
        chartBitmap: Bitmap,
        currency: CurrencyItem,
        timeframe: ChartTimeframe,
        candles: List<CandleData>,
        enabledEmas: Set<EmaPeriod> = setOf(EmaPeriod.EMA_200),
        digitType: String = "fa"
    ): Uri? {
        val timeStamp = SimpleDateFormat("yyyyMMdd_HHmmss", Locale.US).format(Date())
        val fileName = "Cheghad_Technical_${currency.symbol}_$timeStamp.pdf"

        return try {
            val (uri, toastMsg) = withContext(Dispatchers.IO) {
                val pdfDocument = createPdfDocument(
                    context,
                    chartBitmap,
                    currency,
                    timeframe,
                    candles,
                    enabledEmas,
                    digitType
                )
                try {
                    if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q) {
                        val contentValues = ContentValues().apply {
                            put(MediaStore.MediaColumns.DISPLAY_NAME, fileName)
                            put(MediaStore.MediaColumns.MIME_TYPE, "application/pdf")
                            put(
                                MediaStore.MediaColumns.RELATIVE_PATH,
                                "${Environment.DIRECTORY_DOWNLOADS}/Cheghad"
                            )
                            put(MediaStore.MediaColumns.IS_PENDING, 1)
                        }
                        val resolver = context.contentResolver
                        val inserted = resolver.insert(
                            MediaStore.Downloads.EXTERNAL_CONTENT_URI,
                            contentValues
                        )
                        if (inserted != null) {
                            resolver.openOutputStream(inserted)?.use { out ->
                                pdfDocument.writeTo(out)
                            }
                            contentValues.clear()
                            contentValues.put(MediaStore.MediaColumns.IS_PENDING, 0)
                            resolver.update(inserted, contentValues, null, null)
                            inserted to context.getString(
                                R.string.tech_save_pdf_downloads_ok,
                                fileName
                            )
                        } else {
                            writePdfToExternalLegacy(context, pdfDocument, fileName)
                        }
                    } else {
                        writePdfToExternalLegacy(context, pdfDocument, fileName)
                    }
                } finally {
                    pdfDocument.close()
                }
            }
            withContext(Dispatchers.Main) {
                Toast.makeText(context, toastMsg, Toast.LENGTH_LONG).show()
            }
            uri
        } catch (e: Exception) {
            withContext(Dispatchers.Main) {
                Toast.makeText(
                    context,
                    context.getString(R.string.tech_save_pdf_error, e.localizedMessage ?: ""),
                    Toast.LENGTH_SHORT
                ).show()
            }
            null
        }
    }

    private fun writePdfToExternalLegacy(
        context: Context,
        pdfDocument: PdfDocument,
        fileName: String
    ): Pair<Uri, String> {
        val (targetDir, isPublic) = resolveLegacyDir(context, Environment.DIRECTORY_DOWNLOADS)
        val file = File(targetDir, fileName)
        FileOutputStream(file).use { out ->
            pdfDocument.writeTo(out)
        }
        if (isPublic) {
            MediaScannerConnection.scanFile(
                context,
                arrayOf(file.absolutePath),
                arrayOf("application/pdf"),
                null
            )
        }
        return Uri.fromFile(file) to context.getString(R.string.tech_save_pdf_dir_ok, file.name)
    }

    private fun createPdfDocument(
        context: Context,
        chartBitmap: Bitmap,
        currency: CurrencyItem,
        timeframe: ChartTimeframe,
        candles: List<CandleData>,
        enabledEmas: Set<EmaPeriod> = setOf(EmaPeriod.EMA_200),
        digitType: String = "fa"
    ): PdfDocument {
        val pdfDocument = PdfDocument()
        val pageWidth = 842
        val pageHeight = 595
        val pageInfo = PdfDocument.PageInfo.Builder(pageWidth, pageHeight, 1).create()
        val page = pdfDocument.startPage(pageInfo)
        val canvas = page.canvas

        val bgPaint = Paint().apply { color = android.graphics.Color.WHITE }
        canvas.drawRect(0f, 0f, pageWidth.toFloat(), pageHeight.toFloat(), bgPaint)

        val headerPaint = Paint().apply { color = android.graphics.Color.rgb(24, 32, 54) }
        canvas.drawRect(0f, 0f, pageWidth.toFloat(), 70f, headerPaint)

        val textPaint = Paint().apply {
            color = android.graphics.Color.WHITE
            textSize = 20f
            isFakeBoldText = true
            isAntiAlias = true
        }
        canvas.drawText(context.getString(R.string.tech_pdf_header_title), 30f, 42f, textPaint)

        val subTextPaint = Paint().apply {
            color = android.graphics.Color.rgb(200, 210, 230)
            textSize = 12f
            isAntiAlias = true
            textAlign = Paint.Align.RIGHT
        }
        val dateStr = SimpleDateFormat("yyyy/MM/dd - HH:mm", Locale.getDefault()).format(Date())
        canvas.drawText(
            context.getString(R.string.tech_pdf_report_date, dateStr),
            pageWidth - 30f,
            42f,
            subTextPaint
        )

        val assetPaint = Paint().apply {
            color = android.graphics.Color.rgb(30, 41, 59)
            textSize = 18f
            isFakeBoldText = true
            isAntiAlias = true
        }
        val localizedTitle = getLocalizedTitle(currency.symbol, currency.title)
        canvas.drawText("$localizedTitle (${currency.symbol})", 30f, 102f, assetPaint)

        val metaTextPaint = TextPaint().apply {
            color = android.graphics.Color.rgb(100, 116, 139)
            textSize = 11.5f
            isAntiAlias = true
        }
        val unitLabel = getAssetUnitLabel(context, currency.symbol)
        val priceWithUnit = "${formatPrice(currency.currentPrice, digitType)} $unitLabel"
        val latestCandle = candles.lastOrNull()
        val activeEmas =
            if (enabledEmas.isEmpty()) listOf(EmaPeriod.EMA_200) else EmaPeriod.entries.filter { it in enabledEmas }
        val emaSummary = activeEmas.joinToString(" | ") { period ->
            val valStr =
                latestCandle?.let { period.extractFrom(it) }?.let { formatPrice(it, digitType) }
                    ?: "-"
            "${period.label}: $valStr"
        }
        val rsiStr = latestCandle?.rsi?.let {
            String.format(Locale.US, "%.1f", it).toLocalizedDigits(digitType)
        } ?: "-"
        val isEnglish = context.getString(R.string.tech_lang_code) == "en"
        val metaLine = context.getString(
            R.string.tech_pdf_meta_line,
            priceWithUnit,
            timeframe.localizedTitle(isEnglish),
            emaSummary,
            rsiStr
        )

        val metaLayout = StaticLayout.Builder
            .obtain(metaLine, 0, metaLine.length, metaTextPaint, pageWidth - 60)
            .setAlignment(Layout.Alignment.ALIGN_NORMAL)
            .setIncludePad(false)
            .build()
        canvas.withTranslation(30f, 112f) {
            metaLayout.draw(this)
        }

        val chartTop = max(142f, 112f + metaLayout.height + 10f)
        val chartLeft = 30f
        val chartRight = pageWidth - 30f
        val chartBottom = 490f

        val chartDestRect = RectF(chartLeft, chartTop, chartRight, chartBottom)
        val chartBorderPaint = Paint().apply {
            color = android.graphics.Color.rgb(226, 232, 240)
            style = Paint.Style.STROKE
            strokeWidth = 2f
            isAntiAlias = true
        }
        canvas.drawRoundRect(chartDestRect, 12f, 12f, chartBorderPaint)

        val srcRect = Rect(0, 0, chartBitmap.width, chartBitmap.height)
        canvas.drawBitmap(chartBitmap, srcRect, chartDestRect, Paint(Paint.FILTER_BITMAP_FLAG))

        val footerPaint = Paint().apply {
            color = android.graphics.Color.rgb(148, 163, 184)
            textSize = 10f
            isAntiAlias = true
        }
        canvas.drawText(context.getString(R.string.tech_pdf_footer_source), 30f, 530f, footerPaint)
        canvas.drawText(
            context.getString(R.string.tech_pdf_footer_disclaimer),
            30f,
            550f,
            footerPaint
        )

        pdfDocument.finishPage(page)
        return pdfDocument
    }
}
