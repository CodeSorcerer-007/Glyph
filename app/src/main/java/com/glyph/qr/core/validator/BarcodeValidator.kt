package com.glyph.qr.core.validator

import com.glyph.qr.core.model.BarcodeFormat

data class ValidationResult(
    val isValid: Boolean,
    val errorMessage: String? = null,
    val calculatedCheckDigit: String? = null
)

/**
 * Validates barcode input strings according to specification rules:
 * EAN-13, EAN-8, UPC-A, UPC-E, Code 128, Code 39, Code 93, Codabar, ITF.
 */
object BarcodeValidator {

    fun validate(format: BarcodeFormat, value: String): ValidationResult {
        if (value.isBlank()) {
            return ValidationResult(isValid = false, errorMessage = "Input cannot be empty")
        }

        return when (format) {
            BarcodeFormat.QR_CODE -> ValidationResult(isValid = true)
            BarcodeFormat.DATA_MATRIX -> ValidationResult(isValid = true)
            BarcodeFormat.AZTEC -> ValidationResult(isValid = true)
            BarcodeFormat.PDF_417 -> ValidationResult(isValid = true)

            BarcodeFormat.EAN_13 -> validateEan13(value)
            BarcodeFormat.EAN_8 -> validateEan8(value)
            BarcodeFormat.UPC_A -> validateUpcA(value)
            BarcodeFormat.UPC_E -> validateUpcE(value)
            BarcodeFormat.CODE_128 -> validateCode128(value)
            BarcodeFormat.CODE_39 -> validateCode39(value)
            BarcodeFormat.CODE_93 -> validateCode93(value)
            BarcodeFormat.CODABAR -> validateCodabar(value)
            BarcodeFormat.ITF -> validateItf(value)
        }
    }

    /**
     * EAN-13: Exactly 12 digits (check digit will be computed) or 13 digits (check digit verified).
     */
    fun validateEan13(value: String): ValidationResult {
        if (!value.all { it.isDigit() }) {
            return ValidationResult(isValid = false, errorMessage = "EAN-13 must contain only digits")
        }
        if (value.length == 12) {
            val cd = calculateEan13CheckDigit(value)
            return ValidationResult(isValid = true, calculatedCheckDigit = cd.toString())
        }
        if (value.length == 13) {
            val payload = value.substring(0, 12)
            val expected = calculateEan13CheckDigit(payload)
            val actual = value[12].digitToInt()
            return if (expected == actual) {
                ValidationResult(isValid = true, calculatedCheckDigit = expected.toString())
            } else {
                ValidationResult(
                    isValid = false,
                    errorMessage = "Invalid EAN-13 check digit. Expected $expected, got $actual",
                    calculatedCheckDigit = expected.toString()
                )
            }
        }
        return ValidationResult(isValid = false, errorMessage = "EAN-13 must be 12 or 13 digits (got ${value.length})")
    }

    fun calculateEan13CheckDigit(twelveDigits: String): Int {
        var sum = 0
        for (i in 0 until 12) {
            val digit = twelveDigits[i].digitToInt()
            sum += if (i % 2 == 0) digit else digit * 3
        }
        val mod = sum % 10
        return if (mod == 0) 0 else 10 - mod
    }

    /**
     * EAN-8: Exactly 7 digits (computes check digit) or 8 digits (verifies check digit).
     */
    fun validateEan8(value: String): ValidationResult {
        if (!value.all { it.isDigit() }) {
            return ValidationResult(isValid = false, errorMessage = "EAN-8 must contain only digits")
        }
        if (value.length == 7) {
            val cd = calculateEan8CheckDigit(value)
            return ValidationResult(isValid = true, calculatedCheckDigit = cd.toString())
        }
        if (value.length == 8) {
            val payload = value.substring(0, 7)
            val expected = calculateEan8CheckDigit(payload)
            val actual = value[7].digitToInt()
            return if (expected == actual) {
                ValidationResult(isValid = true, calculatedCheckDigit = expected.toString())
            } else {
                ValidationResult(
                    isValid = false,
                    errorMessage = "Invalid EAN-8 check digit. Expected $expected, got $actual",
                    calculatedCheckDigit = expected.toString()
                )
            }
        }
        return ValidationResult(isValid = false, errorMessage = "EAN-8 must be 7 or 8 digits (got ${value.length})")
    }

    fun calculateEan8CheckDigit(sevenDigits: String): Int {
        var sum = 0
        for (i in 0 until 7) {
            val digit = sevenDigits[i].digitToInt()
            sum += if (i % 2 == 0) digit * 3 else digit
        }
        val mod = sum % 10
        return if (mod == 0) 0 else 10 - mod
    }

    /**
     * UPC-A: Exactly 11 digits (computes check digit) or 12 digits (verifies check digit).
     */
    fun validateUpcA(value: String): ValidationResult {
        if (!value.all { it.isDigit() }) {
            return ValidationResult(isValid = false, errorMessage = "UPC-A must contain only digits")
        }
        if (value.length == 11) {
            val cd = calculateUpcACheckDigit(value)
            return ValidationResult(isValid = true, calculatedCheckDigit = cd.toString())
        }
        if (value.length == 12) {
            val payload = value.substring(0, 11)
            val expected = calculateUpcACheckDigit(payload)
            val actual = value[11].digitToInt()
            return if (expected == actual) {
                ValidationResult(isValid = true, calculatedCheckDigit = expected.toString())
            } else {
                ValidationResult(
                    isValid = false,
                    errorMessage = "Invalid UPC-A check digit. Expected $expected, got $actual",
                    calculatedCheckDigit = expected.toString()
                )
            }
        }
        return ValidationResult(isValid = false, errorMessage = "UPC-A must be 11 or 12 digits (got ${value.length})")
    }

    fun calculateUpcACheckDigit(elevenDigits: String): Int {
        var sum = 0
        for (i in 0 until 11) {
            val digit = elevenDigits[i].digitToInt()
            sum += if (i % 2 == 0) digit * 3 else digit
        }
        val mod = sum % 10
        return if (mod == 0) 0 else 10 - mod
    }

    /**
     * UPC-E: 6, 7, or 8 digits.
     */
    fun validateUpcE(value: String): ValidationResult {
        if (!value.all { it.isDigit() }) {
            return ValidationResult(isValid = false, errorMessage = "UPC-E must contain only digits")
        }
        if (value.length !in 6..8) {
            return ValidationResult(isValid = false, errorMessage = "UPC-E must be 6, 7, or 8 digits")
        }
        return ValidationResult(isValid = true)
    }

    /**
     * Code 39: Uppercase letters, digits, and - . $ / + % space.
     */
    private val CODE_39_CHARS = "0123456789ABCDEFGHIJKLMNOPQRSTUVWXYZ-. $/+%"
    fun validateCode39(value: String): ValidationResult {
        val uppercase = value.uppercase()
        val invalidChars = uppercase.filter { it !in CODE_39_CHARS }
        return if (invalidChars.isEmpty()) {
            ValidationResult(isValid = true)
        } else {
            ValidationResult(isValid = false, errorMessage = "Code 39 invalid characters: '$invalidChars'")
        }
    }

    /**
     * Code 93: Standard ASCII subset.
     */
    fun validateCode93(value: String): ValidationResult {
        val invalid = value.any { it.code > 127 }
        return if (!invalid) {
            ValidationResult(isValid = true)
        } else {
            ValidationResult(isValid = false, errorMessage = "Code 93 only supports standard ASCII characters")
        }
    }

    /**
     * Code 128: Standard ASCII (0-127).
     */
    fun validateCode128(value: String): ValidationResult {
        val invalid = value.any { it.code > 127 }
        return if (!invalid) {
            ValidationResult(isValid = true)
        } else {
            ValidationResult(isValid = false, errorMessage = "Code 128 only supports standard ASCII characters")
        }
    }

    /**
     * Codabar: Digits and - $ : / . + with start/stop characters A, B, C, D.
     */
    private val CODABAR_CHARS = "0123456789-$:/.+ABCD"
    fun validateCodabar(value: String): ValidationResult {
        val upper = value.uppercase()
        val invalidChars = upper.filter { it !in CODABAR_CHARS }
        return if (invalidChars.isEmpty()) {
            ValidationResult(isValid = true)
        } else {
            ValidationResult(isValid = false, errorMessage = "Codabar invalid characters: '$invalidChars'")
        }
    }

    /**
     * ITF (Interleaved 2 of 5): Digits only, typically even number of digits.
     */
    fun validateItf(value: String): ValidationResult {
        if (!value.all { it.isDigit() }) {
            return ValidationResult(isValid = false, errorMessage = "ITF must contain only numeric digits")
        }
        if (value.length % 2 != 0) {
            return ValidationResult(isValid = false, errorMessage = "ITF requires an even number of digits (got ${value.length})")
        }
        return ValidationResult(isValid = true)
    }
}
