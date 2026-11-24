package com.glyph.qr

import com.glyph.qr.core.model.BarcodeFormat
import com.glyph.qr.core.validator.BarcodeValidator
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class BarcodeValidatorTest {

    @Test
    fun testEan13CheckDigitCalculation() {
        // 4006381333931 is a valid Stabilo Boss marker EAN-13
        val cd = BarcodeValidator.calculateEan13CheckDigit("400638133393")
        assertEquals(1, cd)

        // Valid 13-digit EAN-13
        val validResult = BarcodeValidator.validateEan13("4006381333931")
        assertTrue(validResult.isValid)

        // Invalid 13-digit EAN-13
        val invalidResult = BarcodeValidator.validateEan13("4006381333932")
        assertFalse(invalidResult.isValid)
        assertEquals("1", invalidResult.calculatedCheckDigit)

        // Valid 12-digit input (computes 13th check digit)
        val twelveDigitResult = BarcodeValidator.validateEan13("400638133393")
        assertTrue(twelveDigitResult.isValid)
        assertEquals("1", twelveDigitResult.calculatedCheckDigit)
    }

    @Test
    fun testEan8CheckDigitCalculation() {
        // 96385074 is a valid EAN-8
        val cd = BarcodeValidator.calculateEan8CheckDigit("9638507")
        assertEquals(4, cd)

        val validResult = BarcodeValidator.validateEan8("96385074")
        assertTrue(validResult.isValid)

        val invalidResult = BarcodeValidator.validateEan8("96385079")
        assertFalse(invalidResult.isValid)
    }

    @Test
    fun testUpcACheckDigitCalculation() {
        // 012345678905 is a valid UPC-A
        val cd = BarcodeValidator.calculateUpcACheckDigit("01234567890")
        assertEquals(5, cd)

        val validResult = BarcodeValidator.validateUpcA("012345678905")
        assertTrue(validResult.isValid)

        val invalidResult = BarcodeValidator.validateUpcA("012345678901")
        assertFalse(invalidResult.isValid)
    }

    @Test
    fun testCode39Validation() {
        assertTrue(BarcodeValidator.validateCode39("HELLO-123.ABC").isValid)
        assertFalse(BarcodeValidator.validateCode39("hello#123").isValid) // Lowercase / # not allowed
    }

    @Test
    fun testItfValidation() {
        // ITF requires even number of numeric digits
        assertTrue(BarcodeValidator.validateItf("123456").isValid)
        assertFalse(BarcodeValidator.validateItf("12345").isValid) // Odd length
        assertFalse(BarcodeValidator.validateItf("12345A").isValid) // Non-digit
    }

    @Test
    fun testCode128Validation() {
        assertTrue(BarcodeValidator.validateCode128("Glyph-Standard-128").isValid)
    }
}
