package com.glyph.qr.core.decoder

import android.content.Context
import android.graphics.Bitmap
import android.graphics.BitmapFactory
import android.net.Uri
import com.glyph.qr.core.encoder.BarcodeEncoder
import com.glyph.qr.core.model.BarcodeFormat
import com.glyph.qr.core.model.ParsedContent
import com.glyph.qr.core.parser.ContentParser
import com.google.mlkit.vision.barcode.BarcodeScanning
import com.google.mlkit.vision.barcode.common.Barcode
import com.google.mlkit.vision.common.InputImage
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.suspendCancellableCoroutine
import kotlinx.coroutines.withContext
import kotlin.coroutines.resume

data class DecodedResult(
    val rawValue: String,
    val format: BarcodeFormat,
    val parsedContent: ParsedContent
)

object ImageBarcodeDecoder {

    /**
     * Decodes QR or Barcode from an image Uri using ML Kit with ZXing fallback.
     */
    suspend fun decodeFromUri(context: Context, uri: Uri): List<DecodedResult> = withContext(Dispatchers.IO) {
        val inputStream = context.contentResolver.openInputStream(uri) ?: return@withContext emptyList()
        val bitmap = BitmapFactory.decodeStream(inputStream) ?: return@withContext emptyList()
        decodeFromBitmap(bitmap)
    }

    /**
     * Decodes QR or Barcode from a Bitmap.
     */
    suspend fun decodeFromBitmap(bitmap: Bitmap): List<DecodedResult> = withContext(Dispatchers.Default) {
        val results = mutableListOf<DecodedResult>()

        try {
            val image = InputImage.fromBitmap(bitmap, 0)
            val scanner = BarcodeScanning.getClient()

            val mlkitBarcodes = suspendCancellableCoroutine<List<Barcode>> { cont ->
                scanner.process(image)
                    .addOnSuccessListener { barcodes ->
                        cont.resume(barcodes)
                    }
                    .addOnFailureListener {
                        cont.resume(emptyList())
                    }
            }

            for (barcode in mlkitBarcodes) {
                val raw = barcode.rawValue ?: barcode.displayValue ?: continue
                val format = mapMlKitFormat(barcode.format)
                val parsed = ContentParser.parse(raw, format)
                results.add(DecodedResult(rawValue = raw, format = format, parsedContent = parsed))
            }
        } catch (_: Exception) {}

        // Fallback to ZXing if ML Kit found nothing
        if (results.isEmpty()) {
            val zxingRaw = BarcodeEncoder.verifyRoundtrip(bitmap)
            if (zxingRaw != null) {
                val parsed = ContentParser.parse(zxingRaw, BarcodeFormat.QR_CODE)
                results.add(DecodedResult(rawValue = zxingRaw, format = BarcodeFormat.QR_CODE, parsedContent = parsed))
            }
        }

        results
    }

    private fun mapMlKitFormat(mlkitFormat: Int): BarcodeFormat = when (mlkitFormat) {
        Barcode.FORMAT_QR_CODE -> BarcodeFormat.QR_CODE
        Barcode.FORMAT_DATA_MATRIX -> BarcodeFormat.DATA_MATRIX
        Barcode.FORMAT_AZTEC -> BarcodeFormat.AZTEC
        Barcode.FORMAT_PDF417 -> BarcodeFormat.PDF_417
        Barcode.FORMAT_EAN_13 -> BarcodeFormat.EAN_13
        Barcode.FORMAT_EAN_8 -> BarcodeFormat.EAN_8
        Barcode.FORMAT_UPC_A -> BarcodeFormat.UPC_A
        Barcode.FORMAT_UPC_E -> BarcodeFormat.UPC_E
        Barcode.FORMAT_CODE_128 -> BarcodeFormat.CODE_128
        Barcode.FORMAT_CODE_39 -> BarcodeFormat.CODE_39
        Barcode.FORMAT_CODE_93 -> BarcodeFormat.CODE_93
        Barcode.FORMAT_CODABAR -> BarcodeFormat.CODABAR
        Barcode.FORMAT_ITF -> BarcodeFormat.ITF
        else -> BarcodeFormat.QR_CODE
    }
}
