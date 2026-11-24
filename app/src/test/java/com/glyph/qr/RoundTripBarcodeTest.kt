package com.glyph.qr

import com.glyph.qr.core.encoder.BarcodeEncoder
import com.glyph.qr.core.encoder.EyeStyle
import com.glyph.qr.core.encoder.ModuleStyle
import com.glyph.qr.core.encoder.QrStyleOptions
import com.glyph.qr.core.model.BarcodeFormat
import com.glyph.qr.core.model.QrErrorCorrection
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertTrue
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config

@RunWith(RobolectricTestRunner::class)
@Config(sdk = [34])
class RoundTripBarcodeTest {

    @Test
    fun testQrCodeRoundTripSimple() {
        val input = "https://glyph.app/download"
        val bitmap = BarcodeEncoder.encodeBitmap(
            content = input,
            format = BarcodeFormat.QR_CODE,
            width = 400,
            height = 400
        )
        assertNotNull(bitmap)

        // Test auto-detect format
        val decodedAuto = BarcodeEncoder.verifyRoundtrip(bitmap)
        assertNotNull("Decoder must read generated QR code", decodedAuto)
        assertEquals(input, decodedAuto)

        // Test explicit format
        val decodedExplicit = BarcodeEncoder.verifyRoundtrip(bitmap, BarcodeFormat.QR_CODE)
        assertEquals(input, decodedExplicit)
    }

    @Test
    fun testQrCodeRoundTripUnicode() {
        val input = "Glyph 🚀 2026 现代条形码"
        val bitmap = BarcodeEncoder.encodeBitmap(
            content = input,
            format = BarcodeFormat.QR_CODE,
            width = 450,
            height = 450
        )
        assertNotNull(bitmap)

        val decoded = BarcodeEncoder.verifyRoundtrip(bitmap, BarcodeFormat.QR_CODE)
        assertEquals(input, decoded)
    }

    @Test
    fun testQrCodeAllErrorCorrectionLevels() {
        val input = "ERROR_CORRECTION_TEST_DATA"
        QrErrorCorrection.values().forEach { ec ->
            val bitmap = BarcodeEncoder.encodeBitmap(
                content = input,
                format = BarcodeFormat.QR_CODE,
                width = 400,
                height = 400,
                qrStyle = QrStyleOptions(errorCorrection = ec)
            )
            val decoded = BarcodeEncoder.verifyRoundtrip(bitmap, BarcodeFormat.QR_CODE)
            assertEquals("Failed for level $ec", input, decoded)
        }
    }

    @Test
    fun testQrCodeStyledRoundTrip() {
        val input = "STYLED_QR_CODE_123"
        val bitmap = BarcodeEncoder.encodeBitmap(
            content = input,
            format = BarcodeFormat.QR_CODE,
            width = 500,
            height = 500,
            qrStyle = QrStyleOptions(
                foregroundColor = android.graphics.Color.BLACK,
                backgroundColor = android.graphics.Color.WHITE,
                moduleStyle = ModuleStyle.SQUARE,
                eyeStyle = EyeStyle.SQUARE,
                errorCorrection = QrErrorCorrection.HIGH
            )
        )
        val decoded = BarcodeEncoder.verifyRoundtrip(bitmap, BarcodeFormat.QR_CODE)
        assertEquals(input, decoded)
    }

    @Test
    fun testCode128RoundTrip() {
        val input = "GLYPH-128-PROD"
        val bitmap = BarcodeEncoder.encodeBitmap(
            content = input,
            format = BarcodeFormat.CODE_128,
            width = 600,
            height = 200,
            includeText = false
        )
        assertNotNull(bitmap)

        val decoded = BarcodeEncoder.verifyRoundtrip(bitmap, BarcodeFormat.CODE_128)
        assertEquals(input, decoded)
    }

    @Test
    fun testCode39RoundTrip() {
        val input = "CODE39-TEST"
        val bitmap = BarcodeEncoder.encodeBitmap(
            content = input,
            format = BarcodeFormat.CODE_39,
            width = 600,
            height = 200,
            includeText = false
        )
        val decoded = BarcodeEncoder.verifyRoundtrip(bitmap, BarcodeFormat.CODE_39)
        assertEquals(input, decoded)
    }

    @Test
    fun testEan13RoundTrip() {
        val input = "4006381333931"
        val bitmap = BarcodeEncoder.encodeBitmap(
            content = input,
            format = BarcodeFormat.EAN_13,
            width = 500,
            height = 200,
            includeText = false
        )
        val decoded = BarcodeEncoder.verifyRoundtrip(bitmap, BarcodeFormat.EAN_13)
        assertEquals(input, decoded)
    }

    @Test
    fun testEan8RoundTrip() {
        val input = "96385074"
        val bitmap = BarcodeEncoder.encodeBitmap(
            content = input,
            format = BarcodeFormat.EAN_8,
            width = 400,
            height = 200,
            includeText = false
        )
        val decoded = BarcodeEncoder.verifyRoundtrip(bitmap, BarcodeFormat.EAN_8)
        assertEquals(input, decoded)
    }

    @Test
    fun testUpcARoundTrip() {
        val input = "012345678905"
        val bitmap = BarcodeEncoder.encodeBitmap(
            content = input,
            format = BarcodeFormat.UPC_A,
            width = 500,
            height = 200,
            includeText = false
        )
        val decoded = BarcodeEncoder.verifyRoundtrip(bitmap, BarcodeFormat.UPC_A)
        assertEquals(input, decoded)
    }

    @Test
    fun testItfRoundTrip() {
        val input = "12345678"
        val bitmap = BarcodeEncoder.encodeBitmap(
            content = input,
            format = BarcodeFormat.ITF,
            width = 500,
            height = 200,
            includeText = false
        )
        val decoded = BarcodeEncoder.verifyRoundtrip(bitmap, BarcodeFormat.ITF)
        assertEquals(input, decoded)
    }

    @Test
    fun testDataMatrixRoundTrip() {
        val input = "DATA-MATRIX-GLYPH"
        val bitmap = BarcodeEncoder.encodeBitmap(
            content = input,
            format = BarcodeFormat.DATA_MATRIX,
            width = 400,
            height = 400
        )
        val decoded = BarcodeEncoder.verifyRoundtrip(bitmap, BarcodeFormat.DATA_MATRIX)
        assertEquals(input, decoded)
    }

    @Test
    fun testAztecRoundTrip() {
        val input = "AZTEC-GLYPH-2026"
        val bitmap = BarcodeEncoder.encodeBitmap(
            content = input,
            format = BarcodeFormat.AZTEC,
            width = 400,
            height = 400
        )
        val decoded = BarcodeEncoder.verifyRoundtrip(bitmap, BarcodeFormat.AZTEC)
        assertEquals(input, decoded)
    }

    @Test
    fun testPdf417RoundTrip() {
        val input = "PDF417-TRANSPORT-BOARDING"
        val bitmap = BarcodeEncoder.encodeBitmap(
            content = input,
            format = BarcodeFormat.PDF_417,
            width = 600,
            height = 250
        )
        val decoded = BarcodeEncoder.verifyRoundtrip(bitmap, BarcodeFormat.PDF_417)
        assertEquals(input, decoded)
    }

    @Test
    fun testSvgVectorOutputCorrectness() {
        val svg = BarcodeEncoder.encodeSvg(
            content = "SVG-TEST-GLYPH",
            format = BarcodeFormat.QR_CODE
        )
        assertTrue(svg.startsWith("<svg"))
        assertTrue(svg.contains("xmlns=\"http://www.w3.org/2000/svg\""))
        assertTrue(svg.contains("</svg>"))
    }
}
