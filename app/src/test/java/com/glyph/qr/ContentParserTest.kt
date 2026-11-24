package com.glyph.qr

import com.glyph.qr.core.model.BarcodeFormat
import com.glyph.qr.core.model.ParsedContent
import com.glyph.qr.core.parser.ContentParser
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config

@RunWith(RobolectricTestRunner::class)
@Config(sdk = [34])
class ContentParserTest {

    @Test
    fun testParseWifi() {
        val raw = "WIFI:S:MyNetwork;T:WPA;P:Pass1234;H:false;;"
        val result = ContentParser.parse(raw, BarcodeFormat.QR_CODE)
        assertTrue(result is ParsedContent.Wifi)
        val wifi = result as ParsedContent.Wifi
        assertEquals("MyNetwork", wifi.ssid)
        assertEquals("Pass1234", wifi.password)
    }

    @Test
    fun testParseUrl() {
        val raw = "https://glyph.app/features?id=12"
        val result = ContentParser.parse(raw, BarcodeFormat.QR_CODE)
        assertTrue(result is ParsedContent.Url)
        val url = result as ParsedContent.Url
        assertEquals("https://glyph.app/features?id=12", url.url)
        assertEquals("glyph.app", url.domain)
    }

    @Test
    fun testParseUpi() {
        val raw = "upi://pay?pa=store@upi&pn=GlyphStore&am=50.00&cu=INR&tn=Coffee"
        val result = ContentParser.parse(raw, BarcodeFormat.QR_CODE)
        assertTrue(result is ParsedContent.UpiPayment)
        val upi = result as ParsedContent.UpiPayment
        assertEquals("store@upi", upi.vpa)
        assertEquals("GlyphStore", upi.payeeName)
        assertEquals("50.00", upi.amount)
    }

    @Test
    fun testParseRetailProduct() {
        val raw = "4006381333931"
        val result = ContentParser.parse(raw, BarcodeFormat.EAN_13)
        assertTrue(result is ParsedContent.Product)
        val prod = result as ParsedContent.Product
        assertTrue(prod.checkDigitValid)
        assertEquals(BarcodeFormat.EAN_13, prod.format)
    }

    @Test
    fun testParsePlainText() {
        val raw = "Simple plain text string without URL structure"
        val result = ContentParser.parse(raw, BarcodeFormat.QR_CODE)
        assertTrue(result is ParsedContent.Text)
        assertEquals(raw, (result as ParsedContent.Text).rawValue)
    }
}
