package com.glyph.qr

import com.glyph.qr.core.encoder.PayloadEncoders
import com.glyph.qr.core.model.WifiEncryption
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config

@RunWith(RobolectricTestRunner::class)
@Config(sdk = [34])
class PayloadEncodersTest {

    @Test
    fun testWifiEncoding() {
        val payload = PayloadEncoders.encodeWifi(
            ssid = "CoffeeShop_5G",
            password = "SecretPassword123!",
            encryption = WifiEncryption.WPA,
            isHidden = false
        )
        assertEquals("WIFI:S:CoffeeShop_5G;T:WPA;P:SecretPassword123!;;", payload)

        val hiddenPayload = PayloadEncoders.encodeWifi(
            ssid = "SecretNet",
            password = "pwd",
            encryption = WifiEncryption.WPA,
            isHidden = true
        )
        assertEquals("WIFI:S:SecretNet;T:WPA;P:pwd;H:true;;", hiddenPayload)
    }

    @Test
    fun testVCardEncoding() {
        val vcard = PayloadEncoders.encodeVCard(
            fullName = "Bruce Wayne",
            phone = "+1-555-0199",
            email = "bruce@wayneenterprises.com",
            organization = "Wayne Enterprises"
        )
        assertTrue(vcard.contains("BEGIN:VCARD"))
        assertTrue(vcard.contains("VERSION:3.0"))
        assertTrue(vcard.contains("FN:Bruce Wayne"))
        assertTrue(vcard.contains("TEL;TYPE=CELL:+1-555-0199"))
        assertTrue(vcard.contains("EMAIL:bruce@wayneenterprises.com"))
        assertTrue(vcard.contains("ORG:Wayne Enterprises"))
        assertTrue(vcard.contains("END:VCARD"))
    }

    @Test
    fun testUpiEncoding() {
        val upi = PayloadEncoders.encodeUpi(
            vpa = "merchant@bank",
            payeeName = "Glyph Store",
            amount = "250.00",
            currency = "INR",
            note = "Invoice #901"
        )
        assertTrue(upi.startsWith("upi://pay"))
        assertTrue(upi.contains("pa=merchant%40bank") || upi.contains("pa=merchant@bank"))
        assertTrue(upi.contains("pn=Glyph+Store") || upi.contains("pn=Glyph%20Store"))
        assertTrue(upi.contains("am=250.00"))
        assertTrue(upi.contains("cu=INR"))
    }

    @Test
    fun testEmailEncoding() {
        val email = PayloadEncoders.encodeEmail(
            to = "dev@glyph.app",
            subject = "Feedback",
            body = "Great app!"
        )
        assertTrue(email.startsWith("mailto:dev@glyph.app"))
        assertTrue(email.contains("subject=Feedback"))
        assertTrue(email.contains("body=Great%20app%21"))
    }

    @Test
    fun testSmsEncoding() {
        val sms = PayloadEncoders.encodeSms("+15551234", "See you tomorrow")
        assertEquals("smsto:+15551234:See you tomorrow", sms)
    }

    @Test
    fun testCalendarEncoding() {
        val event = PayloadEncoders.encodeCalendarEvent(
            title = "Team Sprint Planning",
            description = "Q4 Roadmap",
            location = "Room 302"
        )
        assertTrue(event.contains("BEGIN:VCALENDAR"))
        assertTrue(event.contains("BEGIN:VEVENT"))
        assertTrue(event.contains("SUMMARY:Team Sprint Planning"))
        assertTrue(event.contains("END:VEVENT"))
    }
}
