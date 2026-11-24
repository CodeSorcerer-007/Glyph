package com.glyph.qr.ui.scanner

import androidx.camera.core.ExperimentalGetImage
import androidx.camera.core.ImageAnalysis
import androidx.camera.core.ImageProxy
import com.glyph.qr.core.model.BarcodeFormat
import com.google.mlkit.vision.barcode.BarcodeScanning
import com.google.mlkit.vision.barcode.common.Barcode
import com.google.mlkit.vision.common.InputImage

data class ScannedItem(
    val rawValue: String,
    val format: BarcodeFormat,
    val timestamp: Long = System.currentTimeMillis()
)

class CameraScanAnalyzer(
    private val duplicateSuppressionMs: Long = 1500L,
    private val onBarcodeDetected: (ScannedItem) -> Unit
) : ImageAnalysis.Analyzer {

    private val scanner = BarcodeScanning.getClient()
    private var lastScannedValue: String? = null
    private var lastScanTime: Long = 0L

    override fun analyze(imageProxy: ImageProxy) {
        val mediaImage = imageProxy.image
        if (mediaImage == null) {
            imageProxy.close()
            return
        }

        val inputImage = InputImage.fromMediaImage(mediaImage, imageProxy.imageInfo.rotationDegrees)

        scanner.process(inputImage)
            .addOnSuccessListener { barcodes ->
                for (barcode in barcodes) {
                    val raw = barcode.rawValue ?: barcode.displayValue ?: continue
                    val now = System.currentTimeMillis()

                    // Duplicate suppression check
                    if (raw == lastScannedValue && (now - lastScanTime) < duplicateSuppressionMs) {
                        continue
                    }

                    lastScannedValue = raw
                    lastScanTime = now

                    val format = mapMlKitFormat(barcode.format)
                    onBarcodeDetected(ScannedItem(rawValue = raw, format = format))
                    break
                }
            }
            .addOnCompleteListener {
                // Must always close the image proxy to avoid blocking CameraX pipeline
                imageProxy.close()
            }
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
