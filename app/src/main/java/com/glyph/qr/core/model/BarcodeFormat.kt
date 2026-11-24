package com.glyph.qr.core.model

import com.google.zxing.BarcodeFormat as ZXingFormat

/**
 * Universal barcode formats supported by Glyph.
 */
enum class BarcodeFormat(val displayName: String, val is2D: Boolean) {
    // 2D Formats
    QR_CODE("QR Code", true),
    DATA_MATRIX("Data Matrix", true),
    AZTEC("Aztec", true),
    PDF_417("PDF 417", true),

    // 1D Linear Formats
    EAN_13("EAN-13", false),
    EAN_8("EAN-8", false),
    UPC_A("UPC-A", false),
    UPC_E("UPC-E", false),
    CODE_128("Code 128", false),
    CODE_39("Code 39", false),
    CODE_93("Code 93", false),
    CODABAR("Codabar", false),
    ITF("ITF (Interleaved 2 of 5)", false);

    fun toZXingFormat(): ZXingFormat = when (this) {
        QR_CODE -> ZXingFormat.QR_CODE
        DATA_MATRIX -> ZXingFormat.DATA_MATRIX
        AZTEC -> ZXingFormat.AZTEC
        PDF_417 -> ZXingFormat.PDF_417
        EAN_13 -> ZXingFormat.EAN_13
        EAN_8 -> ZXingFormat.EAN_8
        UPC_A -> ZXingFormat.UPC_A
        UPC_E -> ZXingFormat.UPC_E
        CODE_128 -> ZXingFormat.CODE_128
        CODE_39 -> ZXingFormat.CODE_39
        CODE_93 -> ZXingFormat.CODE_93
        CODABAR -> ZXingFormat.CODABAR
        ITF -> ZXingFormat.ITF
    }

    companion object {
        fun fromZXingFormat(format: ZXingFormat): BarcodeFormat? = when (format) {
            ZXingFormat.QR_CODE -> QR_CODE
            ZXingFormat.DATA_MATRIX -> DATA_MATRIX
            ZXingFormat.AZTEC -> AZTEC
            ZXingFormat.PDF_417 -> PDF_417
            ZXingFormat.EAN_13 -> EAN_13
            ZXingFormat.EAN_8 -> EAN_8
            ZXingFormat.UPC_A -> UPC_A
            ZXingFormat.UPC_E -> UPC_E
            ZXingFormat.CODE_128 -> CODE_128
            ZXingFormat.CODE_39 -> CODE_39
            ZXingFormat.CODE_93 -> CODE_93
            ZXingFormat.CODABAR -> CODABAR
            ZXingFormat.ITF -> ITF
            else -> null
        }
    }
}

enum class QrErrorCorrection(val label: String, val levelChar: Char) {
    LOW("L (7%)", 'L'),
    MEDIUM("M (15%)", 'M'),
    QUARTILE("Q (25%)", 'Q'),
    HIGH("H (30%)", 'H');

    fun toZXingErrorCorrection(): com.google.zxing.qrcode.decoder.ErrorCorrectionLevel = when (this) {
        LOW -> com.google.zxing.qrcode.decoder.ErrorCorrectionLevel.L
        MEDIUM -> com.google.zxing.qrcode.decoder.ErrorCorrectionLevel.M
        QUARTILE -> com.google.zxing.qrcode.decoder.ErrorCorrectionLevel.Q
        HIGH -> com.google.zxing.qrcode.decoder.ErrorCorrectionLevel.H
    }
}

enum class WifiEncryption(val display: String, val rawValue: String) {
    WPA("WPA/WPA2/WPA3", "WPA"),
    WEP("WEP", "WEP"),
    OPEN("Open (None)", "nopass")
}
