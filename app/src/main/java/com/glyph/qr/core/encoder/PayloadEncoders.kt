package com.glyph.qr.core.encoder

import android.net.Uri
import com.glyph.qr.core.model.WifiEncryption
import java.net.URLEncoder

/**
 * Encodes structured data into industry-standard payload strings.
 */
object PayloadEncoders {

    fun encodeWifi(
        ssid: String,
        password: String?,
        encryption: WifiEncryption = WifiEncryption.WPA,
        isHidden: Boolean = false
    ): String {
        val cleanSsid = ssid.replace("\\", "\\\\").replace(";", "\\;").replace(":", "\\:")
        val cleanPass = (password ?: "").replace("\\", "\\\\").replace(";", "\\;").replace(":", "\\:")
        val enc = encryption.rawValue
        val hiddenStr = if (isHidden) "H:true;" else ""
        return "WIFI:S:$cleanSsid;T:$enc;P:$cleanPass;$hiddenStr;"
    }

    fun encodeVCard(
        fullName: String,
        phone: String? = null,
        email: String? = null,
        organization: String? = null,
        address: String? = null,
        website: String? = null,
        note: String? = null
    ): String {
        val sb = StringBuilder()
        sb.appendLine("BEGIN:VCARD")
        sb.appendLine("VERSION:3.0")
        sb.appendLine("FN:$fullName")
        val names = fullName.trim().split(" ")
        if (names.size > 1) {
            sb.appendLine("N:${names.last()};${names.first()};;;")
        } else {
            sb.appendLine("N:$fullName;;;;")
        }
        if (!phone.isNullOrBlank()) sb.appendLine("TEL;TYPE=CELL:$phone")
        if (!email.isNullOrBlank()) sb.appendLine("EMAIL:$email")
        if (!organization.isNullOrBlank()) sb.appendLine("ORG:$organization")
        if (!address.isNullOrBlank()) sb.appendLine("ADR:;;$address;;;;")
        if (!website.isNullOrBlank()) sb.appendLine("URL:$website")
        if (!note.isNullOrBlank()) sb.appendLine("NOTE:$note")
        sb.append("END:VCARD")
        return sb.toString()
    }

    fun encodeUpi(
        vpa: String,
        payeeName: String? = null,
        amount: String? = null,
        currency: String = "INR",
        note: String? = null
    ): String {
        val uriBuilder = Uri.parse("upi://pay").buildUpon()
            .appendQueryParameter("pa", vpa.trim())

        if (!payeeName.isNullOrBlank()) {
            uriBuilder.appendQueryParameter("pn", payeeName.trim())
        }
        if (!amount.isNullOrBlank()) {
            uriBuilder.appendQueryParameter("am", amount.trim())
        }
        uriBuilder.appendQueryParameter("cu", currency)
        if (!note.isNullOrBlank()) {
            uriBuilder.appendQueryParameter("tn", note.trim())
        }
        return uriBuilder.build().toString()
    }

    fun encodeCalendarEvent(
        title: String,
        description: String? = null,
        location: String? = null,
        startIso: String? = null,
        endIso: String? = null
    ): String {
        val sb = StringBuilder()
        sb.appendLine("BEGIN:VCALENDAR")
        sb.appendLine("VERSION:2.0")
        sb.appendLine("BEGIN:VEVENT")
        sb.appendLine("SUMMARY:$title")
        if (!description.isNullOrBlank()) sb.appendLine("DESCRIPTION:$description")
        if (!location.isNullOrBlank()) sb.appendLine("LOCATION:$location")
        if (!startIso.isNullOrBlank()) sb.appendLine("DTSTART:$startIso")
        if (!endIso.isNullOrBlank()) sb.appendLine("DTEND:$endIso")
        sb.appendLine("END:VEVENT")
        sb.append("END:VCALENDAR")
        return sb.toString()
    }

    fun encodeEmail(
        to: String,
        subject: String? = null,
        body: String? = null,
        cc: String? = null,
        bcc: String? = null
    ): String {
        val params = mutableListOf<String>()
        if (!subject.isNullOrBlank()) params.add("subject=" + URLEncoder.encode(subject, "UTF-8").replace("+", "%20"))
        if (!body.isNullOrBlank()) params.add("body=" + URLEncoder.encode(body, "UTF-8").replace("+", "%20"))
        if (!cc.isNullOrBlank()) params.add("cc=" + URLEncoder.encode(cc, "UTF-8").replace("+", "%20"))
        if (!bcc.isNullOrBlank()) params.add("bcc=" + URLEncoder.encode(bcc, "UTF-8").replace("+", "%20"))

        val query = if (params.isNotEmpty()) "?" + params.joinToString("&") else ""
        return "mailto:$to$query"
    }

    fun encodeSms(phoneNumber: String, message: String? = null): String {
        return if (!message.isNullOrBlank()) {
            "smsto:$phoneNumber:$message"
        } else {
            "smsto:$phoneNumber"
        }
    }

    fun encodeGeo(latitude: Double, longitude: Double, query: String? = null): String {
        val base = "geo:$latitude,$longitude"
        return if (!query.isNullOrBlank()) {
            "$base?q=" + URLEncoder.encode(query, "UTF-8")
        } else base
    }

    fun encodeTel(phoneNumber: String): String = "tel:${phoneNumber.trim()}"
}
