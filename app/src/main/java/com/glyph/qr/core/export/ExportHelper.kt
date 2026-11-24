package com.glyph.qr.core.export

import android.content.ContentValues
import android.content.Context
import android.content.Intent
import android.graphics.Bitmap
import android.graphics.Color
import android.graphics.Paint
import android.graphics.pdf.PdfDocument
import android.net.Uri
import android.os.Build
import android.os.Environment
import android.provider.MediaStore
import androidx.core.content.FileProvider
import androidx.print.PrintHelper
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import java.io.File
import java.io.FileOutputStream

object ExportHelper {

    /**
     * Saves a Bitmap to Android MediaStore Scoped Storage.
     */
    suspend fun saveToGallery(
        context: Context,
        bitmap: Bitmap,
        title: String = "glyph_${System.currentTimeMillis()}"
    ): Uri? = withContext(Dispatchers.IO) {
        val resolver = context.contentResolver
        val contentValues = ContentValues().apply {
            put(MediaStore.Images.Media.DISPLAY_NAME, "$title.png")
            put(MediaStore.Images.Media.MIME_TYPE, "image/png")
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q) {
                put(MediaStore.Images.Media.RELATIVE_PATH, Environment.DIRECTORY_PICTURES + "/Glyph")
                put(MediaStore.Images.Media.IS_PENDING, 1)
            }
        }

        val uri = resolver.insert(MediaStore.Images.Media.EXTERNAL_CONTENT_URI, contentValues) ?: return@withContext null

        try {
            resolver.openOutputStream(uri)?.use { stream ->
                bitmap.compress(Bitmap.CompressFormat.PNG, 100, stream)
            }
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q) {
                contentValues.clear()
                contentValues.put(MediaStore.Images.Media.IS_PENDING, 0)
                resolver.update(uri, contentValues, null, null)
            }
            uri
        } catch (e: Exception) {
            resolver.delete(uri, null, null)
            null
        }
    }

    /**
     * Shares a Bitmap via Android Sharesheet with FileProvider.
     */
    suspend fun shareBitmap(
        context: Context,
        bitmap: Bitmap,
        title: String = "glyph_code"
    ): Unit = withContext(Dispatchers.IO) {
        val cacheDir = File(context.cacheDir, "shared").apply { mkdirs() }
        val file = File(cacheDir, "$title.png")
        FileOutputStream(file).use { out ->
            bitmap.compress(Bitmap.CompressFormat.PNG, 100, out)
        }

        val uri = FileProvider.getUriForFile(context, "${context.packageName}.fileprovider", file)
        val shareIntent = Intent(Intent.ACTION_SEND).apply {
            type = "image/png"
            putExtra(Intent.EXTRA_STREAM, uri)
            addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION)
        }

        val chooser = Intent.createChooser(shareIntent, "Share Code").apply {
            addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
        }
        context.startActivity(chooser)
    }

    /**
     * Prints a Bitmap directly to any physical printer via Android PrintHelper.
     */
    fun printBitmap(context: Context, bitmap: Bitmap, jobName: String = "Glyph Print") {
        val printHelper = PrintHelper(context).apply {
            scaleMode = PrintHelper.SCALE_MODE_FIT
        }
        printHelper.printBitmap(jobName, bitmap)
    }

    /**
     * Generates a multi-item printable PDF sheet using native Android PdfDocument.
     */
    suspend fun exportPdfSheet(
        context: Context,
        bitmaps: List<Bitmap>,
        titles: List<String>,
        fileName: String = "glyph_sheet_${System.currentTimeMillis()}"
    ): File = withContext(Dispatchers.IO) {
        val pdfDoc = PdfDocument()
        val pageWidth = 595 // Standard A4 points (72 dpi)
        val pageHeight = 842

        val pageInfo = PdfDocument.PageInfo.Builder(pageWidth, pageHeight, 1).create()
        val page = pdfDoc.startPage(pageInfo)
        val canvas = page.canvas

        val titlePaint = Paint().apply {
            color = Color.BLACK
            textSize = 20f
            isFakeBoldText = true
            isAntiAlias = true
        }

        val labelPaint = Paint().apply {
            color = Color.DKGRAY
            textSize = 10f
            isAntiAlias = true
        }

        canvas.drawText("Glyph Barcode Export Sheet", 40f, 50f, titlePaint)

        // Draw up to 6 items per page (2 columns x 3 rows)
        val itemWidth = 220
        val itemHeight = 180
        val startX = 50f
        val startY = 80f

        for (i in bitmaps.indices) {
            if (i >= 6) break
            val col = i % 2
            val row = i / 2
            val x = startX + col * (itemWidth + 40)
            val y = startY + row * (itemHeight + 50)

            val bmp = bitmaps[i]
            val scaledBmp = Bitmap.createScaledBitmap(bmp, itemWidth, itemHeight, true)
            canvas.drawBitmap(scaledBmp, x, y, null)

            val title = if (i < titles.size) titles[i] else "Item #${i + 1}"
            canvas.drawText(title, x, y + itemHeight + 16f, labelPaint)
        }

        pdfDoc.finishPage(page)

        val exportDir = File(context.cacheDir, "exports").apply { mkdirs() }
        val pdfFile = File(exportDir, "$fileName.pdf")
        FileOutputStream(pdfFile).use { fos ->
            pdfDoc.writeTo(fos)
        }
        pdfDoc.close()

        pdfFile
    }
}
