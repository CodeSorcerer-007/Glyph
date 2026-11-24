package com.glyph.qr.core.encoder

import android.graphics.Bitmap
import android.graphics.Canvas
import android.graphics.Color
import android.graphics.Paint
import android.graphics.Rect
import android.graphics.RectF
import com.glyph.qr.core.model.BarcodeFormat
import com.glyph.qr.core.model.QrErrorCorrection
import com.google.zxing.BinaryBitmap
import com.google.zxing.DecodeHintType
import com.google.zxing.EncodeHintType
import com.google.zxing.MultiFormatReader
import com.google.zxing.MultiFormatWriter
import com.google.zxing.RGBLuminanceSource
import com.google.zxing.common.BitMatrix
import com.google.zxing.common.HybridBinarizer
import java.util.EnumMap

data class QrStyleOptions(
    val foregroundColor: Int = Color.BLACK,
    val backgroundColor: Int = Color.WHITE,
    val errorCorrection: QrErrorCorrection = QrErrorCorrection.HIGH,
    val moduleStyle: ModuleStyle = ModuleStyle.SQUARE,
    val eyeStyle: EyeStyle = EyeStyle.SQUARE,
    val margin: Int = 2,
    val centerLogo: Bitmap? = null,
    val logoSizePercent: Float = 0.20f,
    val captionText: String? = null,
    val captionAbove: Boolean = false
)

enum class ModuleStyle { SQUARE, DOTS, ROUNDED }
enum class EyeStyle { SQUARE, ROUNDED, CIRCLE }

object BarcodeEncoder {

    /**
     * Generates a Bitmap for 1D or 2D barcode format.
     */
    fun encodeBitmap(
        content: String,
        format: BarcodeFormat,
        width: Int = 600,
        height: Int = if (format.is2D) 600 else 240,
        qrStyle: QrStyleOptions = QrStyleOptions(),
        includeText: Boolean = !format.is2D
    ): Bitmap {
        val hints = mutableMapOf<EncodeHintType, Any>()
        hints[EncodeHintType.CHARACTER_SET] = "UTF-8"
        if (format.is2D) {
            hints[EncodeHintType.MARGIN] = qrStyle.margin
        } else {
            hints[EncodeHintType.MARGIN] = maxOf(10, qrStyle.margin * 4)
        }

        if (format == BarcodeFormat.QR_CODE) {
            hints[EncodeHintType.ERROR_CORRECTION] = qrStyle.errorCorrection.toZXingErrorCorrection()
        }

        val writer = MultiFormatWriter()
        val bitMatrix = writer.encode(content, format.toZXingFormat(), width, height, hints)

        return if (format == BarcodeFormat.QR_CODE) {
            renderStyledQr(bitMatrix, qrStyle)
        } else {
            renderBarcode(bitMatrix, content, qrStyle.foregroundColor, qrStyle.backgroundColor, includeText)
        }
    }

    /**
     * Generates a clean SVG string for vector export.
     */
    fun encodeSvg(
        content: String,
        format: BarcodeFormat,
        width: Int = 600,
        height: Int = if (format.is2D) 600 else 240,
        foregroundColorHex: String = "#000000",
        backgroundColorHex: String = "#FFFFFF",
        errorCorrection: QrErrorCorrection = QrErrorCorrection.HIGH
    ): String {
        val hints = mutableMapOf<EncodeHintType, Any>()
        hints[EncodeHintType.CHARACTER_SET] = "UTF-8"
        hints[EncodeHintType.MARGIN] = 2
        if (format == BarcodeFormat.QR_CODE) {
            hints[EncodeHintType.ERROR_CORRECTION] = errorCorrection.toZXingErrorCorrection()
        }

        val bitMatrix = MultiFormatWriter().encode(content, format.toZXingFormat(), width, height, hints)
        val matrixWidth = bitMatrix.width
        val matrixHeight = bitMatrix.height

        val sb = StringBuilder()
        sb.appendLine("""<svg xmlns="http://www.w3.org/2000/svg" viewBox="0 0 $matrixWidth $matrixHeight" width="$width" height="$height">""")
        sb.appendLine("""  <rect width="100%" height="100%" fill="$backgroundColorHex" />""")

        for (y in 0 until matrixHeight) {
            for (x in 0 until matrixWidth) {
                if (bitMatrix.get(x, y)) {
                    sb.appendLine("""  <rect x="$x" y="$y" width="1" height="1" fill="$foregroundColorHex" />""")
                }
            }
        }
        sb.appendLine("</svg>")
        return sb.toString()
    }

    /**
     * Independent Round-Trip Decoder Verification:
     * Takes an encoded Bitmap and independently decodes it to verify data integrity.
     */
    fun verifyRoundtrip(bitmap: Bitmap, expectedFormat: BarcodeFormat? = null): String? {
        return try {
            val width = bitmap.width
            val height = bitmap.height
            val pixels = IntArray(width * height)
            bitmap.getPixels(pixels, 0, width, 0, 0, width, height)

            val source = RGBLuminanceSource(width, height, pixels)
            val hints = EnumMap<DecodeHintType, Any>(DecodeHintType::class.java)
            hints[DecodeHintType.TRY_HARDER] = java.lang.Boolean.TRUE
            hints[DecodeHintType.CHARACTER_SET] = "UTF-8"
            if (expectedFormat != null) {
                hints[DecodeHintType.POSSIBLE_FORMATS] = listOf(expectedFormat.toZXingFormat())
            } else {
                hints[DecodeHintType.POSSIBLE_FORMATS] = com.google.zxing.BarcodeFormat.values().toList()
            }

            val reader = MultiFormatReader()
            try {
                reader.decode(BinaryBitmap(HybridBinarizer(source)), hints).text
            } catch (_: Exception) {
                try {
                    reader.decode(BinaryBitmap(com.google.zxing.common.GlobalHistogramBinarizer(source)), hints).text
                } catch (_: Exception) {
                    val pad = 30
                    val paddedW = width + pad * 2
                    val paddedH = height + pad * 2
                    val paddedPixels = IntArray(paddedW * paddedH)
                    java.util.Arrays.fill(paddedPixels, Color.WHITE)
                    for (y in 0 until height) {
                        System.arraycopy(pixels, y * width, paddedPixels, (y + pad) * paddedW + pad, width)
                    }
                    val paddedSource = RGBLuminanceSource(paddedW, paddedH, paddedPixels)
                    try {
                        reader.decode(BinaryBitmap(com.google.zxing.common.GlobalHistogramBinarizer(paddedSource)), hints).text
                    } catch (_: Exception) {
                        reader.decode(BinaryBitmap(HybridBinarizer(paddedSource)), hints).text
                    }
                }
            }
        } catch (e: Exception) {
            null
        }
    }

    private fun renderBarcode(
        matrix: BitMatrix,
        content: String,
        fgColor: Int,
        bgColor: Int,
        includeText: Boolean
    ): Bitmap {
        val width = matrix.width
        val height = matrix.height
        val textHeight = if (includeText) 40 else 0
        val totalHeight = height + textHeight

        val pixels = IntArray(width * totalHeight)
        java.util.Arrays.fill(pixels, bgColor)

        for (y in 0 until height) {
            val offset = y * width
            for (x in 0 until width) {
                if (matrix.get(x, y)) {
                    pixels[offset + x] = fgColor
                }
            }
        }

        val bitmap = Bitmap.createBitmap(width, totalHeight, Bitmap.Config.ARGB_8888)
        bitmap.setPixels(pixels, 0, width, 0, 0, width, totalHeight)

        if (includeText) {
            val canvas = Canvas(bitmap)
            val textPaint = Paint().apply {
                color = fgColor
                textSize = 28f
                isAntiAlias = true
                textAlign = Paint.Align.CENTER
            }
            canvas.drawText(content, (width / 2).toFloat(), totalHeight - 10f, textPaint)
        }

        return bitmap
    }

    private fun renderStyledQr(matrix: BitMatrix, style: QrStyleOptions): Bitmap {
        val width = matrix.width
        val height = matrix.height
        val captionExtraHeight = if (!style.captionText.isNullOrBlank()) 50 else 0
        val totalHeight = height + captionExtraHeight

        val bitmap = Bitmap.createBitmap(width, totalHeight, Bitmap.Config.ARGB_8888)
        val pixels = IntArray(width * totalHeight)
        java.util.Arrays.fill(pixels, style.backgroundColor)

        val offsetY = if (!style.captionText.isNullOrBlank() && style.captionAbove) 45 else 0

        for (y in 0 until height) {
            val destY = y + offsetY
            if (destY in 0 until totalHeight) {
                val rowOffset = destY * width
                for (x in 0 until width) {
                    if (matrix.get(x, y)) {
                        pixels[rowOffset + x] = style.foregroundColor
                    }
                }
            }
        }
        bitmap.setPixels(pixels, 0, width, 0, 0, width, totalHeight)

        val canvas = Canvas(bitmap)

        // Center Logo Insertion
        if (style.centerLogo != null) {
            val logoSize = (width * style.logoSizePercent).toInt()
            val logoLeft = (width - logoSize) / 2
            val logoTop = ((height - logoSize) / 2) + offsetY

            // Draw white/background padding badge behind logo for scannability
            val badgePaint = Paint().apply {
                color = style.backgroundColor
                setStyle(Paint.Style.FILL)
                isAntiAlias = true
            }
            val padding = 8f
            canvas.drawRoundRect(
                RectF(logoLeft - padding, (logoTop - padding).toFloat(), (logoLeft + logoSize + padding).toFloat(), (logoTop + logoSize + padding).toFloat()),
                12f, 12f, badgePaint
            )

            val scaledLogo = Bitmap.createScaledBitmap(style.centerLogo, logoSize, logoSize, true)
            canvas.drawBitmap(scaledLogo, logoLeft.toFloat(), logoTop.toFloat(), null)
        }

        // Caption text
        if (!style.captionText.isNullOrBlank()) {
            val textPaint = Paint().apply {
                color = style.foregroundColor
                textSize = 28f
                isAntiAlias = true
                textAlign = Paint.Align.CENTER
            }
            val textY = if (style.captionAbove) 32f else (totalHeight - 14f)
            canvas.drawText(style.captionText, (width / 2).toFloat(), textY, textPaint)
        }

        return bitmap
    }
}
