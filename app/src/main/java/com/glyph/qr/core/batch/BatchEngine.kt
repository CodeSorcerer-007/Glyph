package com.glyph.qr.core.batch

import android.content.Context
import android.graphics.Bitmap
import com.glyph.qr.core.encoder.BarcodeEncoder
import com.glyph.qr.core.encoder.QrStyleOptions
import com.glyph.qr.core.model.BarcodeFormat
import com.glyph.qr.core.validator.BarcodeValidator
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import java.io.ByteArrayOutputStream
import java.io.File
import java.io.FileOutputStream
import java.util.zip.ZipEntry
import java.util.zip.ZipOutputStream

data class BatchItem(
    val id: Int,
    val value: String,
    val format: BarcodeFormat,
    val isValid: Boolean,
    val errorMessage: String? = null,
    val bitmap: Bitmap? = null
)

data class BatchSummary(
    val totalRecords: Int,
    val successRecords: Int,
    val failedRecords: Int,
    val items: List<BatchItem>
)

object BatchEngine {

    suspend fun parseAndValidate(
        lines: List<String>,
        format: BarcodeFormat
    ): List<BatchItem> = withContext(Dispatchers.Default) {
        lines.mapIndexed { index, line ->
            val clean = line.trim()
            if (clean.isBlank()) {
                BatchItem(
                    id = index + 1,
                    value = clean,
                    format = format,
                    isValid = false,
                    errorMessage = "Empty line"
                )
            } else {
                val validation = BarcodeValidator.validate(format, clean)
                BatchItem(
                    id = index + 1,
                    value = clean,
                    format = format,
                    isValid = validation.isValid,
                    errorMessage = validation.errorMessage
                )
            }
        }
    }

    suspend fun generateBatch(
        items: List<BatchItem>,
        qrStyle: QrStyleOptions = QrStyleOptions()
    ): BatchSummary = withContext(Dispatchers.Default) {
        var successCount = 0
        var failCount = 0
        val results = mutableListOf<BatchItem>()

        for (item in items) {
            if (!item.isValid) {
                failCount++
                results.add(item)
                continue
            }

            try {
                val bitmap = BarcodeEncoder.encodeBitmap(
                    content = item.value,
                    format = item.format,
                    qrStyle = qrStyle
                )
                successCount++
                results.add(item.copy(bitmap = bitmap))
            } catch (e: Exception) {
                failCount++
                results.add(
                    item.copy(
                        isValid = false,
                        errorMessage = "Generation error: ${e.localizedMessage ?: "Unknown"}"
                    )
                )
            }
        }

        BatchSummary(
            totalRecords = items.size,
            successRecords = successCount,
            failedRecords = failCount,
            items = results
        )
    }

    suspend fun exportBatchToZip(
        context: Context,
        summary: BatchSummary,
        fileNamePrefix: String = "glyph_batch"
    ): File = withContext(Dispatchers.IO) {
        val exportDir = File(context.cacheDir, "exports").apply { mkdirs() }
        val zipFile = File(exportDir, "${fileNamePrefix}_${System.currentTimeMillis()}.zip")

        ZipOutputStream(FileOutputStream(zipFile)).use { zos ->
            // Add a CSV summary manifest
            val manifestSb = StringBuilder()
            manifestSb.appendLine("Index,Value,Format,Status,Filename")

            summary.items.forEachIndexed { i, item ->
                val safeVal = item.value.replace("\"", "\"\"")
                if (item.bitmap != null) {
                    val entryName = "code_${i + 1}_${item.format.name.lowercase()}.png"
                    manifestSb.appendLine("${i + 1},\"$safeVal\",${item.format.displayName},SUCCESS,$entryName")

                    val entry = ZipEntry(entryName)
                    zos.putNextEntry(entry)
                    val baos = ByteArrayOutputStream()
                    item.bitmap.compress(Bitmap.CompressFormat.PNG, 100, baos)
                    zos.write(baos.toByteArray())
                    zos.closeEntry()
                } else {
                    manifestSb.appendLine("${i + 1},\"$safeVal\",${item.format.displayName},FAILED: ${item.errorMessage ?: ""},")
                }
            }

            // Write CSV manifest into the zip
            val manifestEntry = ZipEntry("batch_summary.csv")
            zos.putNextEntry(manifestEntry)
            zos.write(manifestSb.toString().toByteArray(Charsets.UTF_8))
            zos.closeEntry()
        }

        zipFile
    }
}
