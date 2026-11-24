package com.glyph.qr.core.parser

import android.net.Uri
import com.glyph.qr.core.model.BarcodeFormat
import com.glyph.qr.core.model.ParsedContent
import com.glyph.qr.core.model.WifiEncryption
import com.glyph.qr.core.validator.BarcodeValidator

object ContentParser {

    fun parse(rawValue: String, format: BarcodeFormat): ParsedContent {
        val trimmed = rawValue.trim()

        // 1. Check for Wi-Fi format: WIFI:S:...;T:...;P:...;H:...;;
        if (trimmed.startsWith("WIFI:", ignoreCase = true)) {
            val wifi = parseWifi(trimmed)
            if (wifi != null) return wifi
        }

        // 2. Check for UPI payment QR: upi://pay?...
        if (trimmed.startsWith("upi://pay", ignoreCase = true)) {
            val upi = parseUpi(trimmed)
            if (upi != null) return upi
        }

        // 3. Check for vCard: BEGIN:VCARD
        if (trimmed.contains("BEGIN:VCARD", ignoreCase = true)) {
            val contact = parseVCard(trimmed)
            if (contact != null) return contact
        }

        // 4. Check for MeCard: MECARD:
        if (trimmed.startsWith("MECARD:", ignoreCase = true)) {
            val contact = parseMeCard(trimmed)
            if (contact != null) return contact
        }

        // 5. Check for Calendar: BEGIN:VCALENDAR or BEGIN:VEVENT
        if (trimmed.contains("BEGIN:VCALENDAR", ignoreCase = true) || trimmed.contains("BEGIN:VEVENT", ignoreCase = true)) {
            val event = parseCalendarEvent(trimmed)
            if (event != null) return event
        }

        // 6. Check for URL
        if (trimmed.startsWith("http://", ignoreCase = true) ||
            trimmed.startsWith("https://", ignoreCase = true) ||
            (trimmed.contains(".") && !trimmed.contains(" ") && (trimmed.startsWith("www.", ignoreCase = true) || trimmed.contains(".com") || trimmed.contains(".org") || trimmed.contains(".net") || trimmed.contains(".io") || trimmed.contains(".app") || trimmed.contains(".dev")))
        ) {
            val fullUrl = if (!trimmed.startsWith("http://", ignoreCase = true) && !trimmed.startsWith("https://", ignoreCase = true)) {
                "https://$trimmed"
            } else trimmed

            val domain = try {
                Uri.parse(fullUrl).host ?: fullUrl
            } catch (e: Exception) {
                fullUrl
            }
            return ParsedContent.Url(rawValue = rawValue, url = fullUrl, domain = domain)
        }

        // 7. Check for Email: mailto: or MATMSG:
        if (trimmed.startsWith("mailto:", ignoreCase = true) || trimmed.startsWith("MATMSG:", ignoreCase = true)) {
            val email = parseEmail(trimmed)
            if (email != null) return email
        }
        if (trimmed.contains("@") && !trimmed.contains(" ") && trimmed.contains(".")) {
            return ParsedContent.Email(rawValue = rawValue, to = trimmed)
        }

        // 8. Check for SMS: smsto: or sms:
        if (trimmed.startsWith("smsto:", ignoreCase = true) || trimmed.startsWith("sms:", ignoreCase = true)) {
            val sms = parseSms(trimmed)
            if (sms != null) return sms
        }

        // 9. Check for Tel: tel:
        if (trimmed.startsWith("tel:", ignoreCase = true)) {
            val phone = trimmed.substringAfter("tel:").trim()
            return ParsedContent.Phone(rawValue = rawValue, phoneNumber = phone)
        }

        // 10. Check for Geo: geo:
        if (trimmed.startsWith("geo:", ignoreCase = true)) {
            val geo = parseGeo(trimmed)
            if (geo != null) return geo
        }

        // 11. Check if 1D Product Barcode
        if (!format.is2D && (format == BarcodeFormat.EAN_13 || format == BarcodeFormat.EAN_8 || format == BarcodeFormat.UPC_A || format == BarcodeFormat.UPC_E)) {
            val validation = BarcodeValidator.validate(format, trimmed)
            return ParsedContent.Product(rawValue = rawValue, format = format, checkDigitValid = validation.isValid)
        }

        // Fallback to Plain Text
        return ParsedContent.Text(rawValue = rawValue)
    }

    private fun parseWifi(raw: String): ParsedContent.Wifi? {
        try {
            var ssid = ""
            var password: String? = null
            var encryption = WifiEncryption.OPEN
            var isHidden = false

            val content = raw.substringAfter("WIFI:").trimEnd(';')
            val tokens = content.split("(?<!\\\\);".toRegex())
            for (token in tokens) {
                val parts = token.split(":", limit = 2)
                if (parts.size == 2) {
                    val key = parts[0].trim().uppercase()
                    val value = parts[1].replace("\\;", ";").replace("\\:", ":").replace("\\\\", "\\")
                    when (key) {
                        "S" -> ssid = value
                        "P" -> password = value
                        "T" -> encryption = when (value.uppercase()) {
                            "WPA", "WPA2", "WPA3", "WPA/WPA2" -> WifiEncryption.WPA
                            "WEP" -> WifiEncryption.WEP
                            else -> WifiEncryption.OPEN
                        }
                        "H" -> isHidden = value.equals("true", ignoreCase = true)
                    }
                }
            }
            if (ssid.isNotEmpty()) {
                return ParsedContent.Wifi(rawValue = raw, ssid = ssid, password = password, encryption = encryption, isHidden = isHidden)
            }
        } catch (_: Exception) {}
        return null
    }

    private fun parseUpi(raw: String): ParsedContent.UpiPayment? {
        try {
            val uri = Uri.parse(raw)
            val vpa = uri.getQueryParameter("pa") ?: return null
            val name = uri.getQueryParameter("pn")
            val amount = uri.getQueryParameter("am")
            val currency = uri.getQueryParameter("cu") ?: "INR"
            val note = uri.getQueryParameter("tn")
            return ParsedContent.UpiPayment(rawValue = raw, vpa = vpa, payeeName = name, amount = amount, currency = currency, note = note)
        } catch (_: Exception) {}
        return null
    }

    private fun parseVCard(raw: String): ParsedContent.Contact? {
        try {
            var name = ""
            val phones = mutableListOf<String>()
            val emails = mutableListOf<String>()
            val addresses = mutableListOf<String>()
            var org: String? = null
            var note: String? = null
            var url: String? = null

            val lines = raw.lines()
            for (line in lines) {
                val trimmed = line.trim()
                val parts = trimmed.split(":", limit = 2)
                if (parts.size == 2) {
                    val key = parts[0].uppercase()
                    val value = parts[1].replace("\\n", "\n").replace("\\;", ";")
                    when {
                        key.startsWith("FN") -> if (name.isEmpty()) name = value
                        key.startsWith("N") && name.isEmpty() -> {
                            val names = value.split(";").filter { it.isNotBlank() }
                            name = names.reversed().joinToString(" ")
                        }
                        key.startsWith("TEL") -> phones.add(value)
                        key.startsWith("EMAIL") -> emails.add(value)
                        key.startsWith("ADR") -> addresses.add(value.replace(";", ", ").trim(',', ' '))
                        key.startsWith("ORG") -> org = value
                        key.startsWith("NOTE") -> note = value
                        key.startsWith("URL") -> url = value
                    }
                }
            }
            if (name.isNotEmpty() || phones.isNotEmpty() || emails.isNotEmpty()) {
                return ParsedContent.Contact(
                    rawValue = raw,
                    name = name.ifEmpty { "Unknown Contact" },
                    phones = phones,
                    emails = emails,
                    addresses = addresses,
                    organization = org,
                    note = note,
                    website = url
                )
            }
        } catch (_: Exception) {}
        return null
    }

    private fun parseMeCard(raw: String): ParsedContent.Contact? {
        try {
            var name = ""
            val phones = mutableListOf<String>()
            val emails = mutableListOf<String>()
            var address: String? = null
            var note: String? = null

            val content = raw.substringAfter("MECARD:").trimEnd(';')
            val fields = content.split("(?<!\\\\);".toRegex())
            for (field in fields) {
                val parts = field.split(":", limit = 2)
                if (parts.size == 2) {
                    val key = parts[0].uppercase()
                    val value = parts[1]
                    when (key) {
                        "N" -> name = value.replace(",", " ")
                        "TEL" -> phones.add(value)
                        "EMAIL" -> emails.add(value)
                        "ADR" -> address = value
                        "NOTE" -> note = value
                    }
                }
            }
            if (name.isNotEmpty() || phones.isNotEmpty() || emails.isNotEmpty()) {
                return ParsedContent.Contact(
                    rawValue = raw,
                    name = name.ifEmpty { "Unknown Contact" },
                    phones = phones,
                    emails = emails,
                    addresses = address?.let { listOf(it) } ?: emptyList(),
                    note = note
                )
            }
        } catch (_: Exception) {}
        return null
    }

    private fun parseCalendarEvent(raw: String): ParsedContent.CalendarEvent? {
        try {
            var summary = ""
            var desc: String? = null
            var loc: String? = null
            var start: String? = null
            var end: String? = null

            for (line in raw.lines()) {
                val trimmed = line.trim()
                val parts = trimmed.split(":", limit = 2)
                if (parts.size == 2) {
                    val key = parts[0].uppercase()
                    val value = parts[1]
                    when {
                        key.startsWith("SUMMARY") -> summary = value
                        key.startsWith("DESCRIPTION") -> desc = value
                        key.startsWith("LOCATION") -> loc = value
                        key.startsWith("DTSTART") -> start = value
                        key.startsWith("DTEND") -> end = value
                    }
                }
            }
            if (summary.isNotEmpty()) {
                return ParsedContent.CalendarEvent(
                    rawValue = raw,
                    title = summary,
                    description = desc,
                    location = loc,
                    start = start,
                    end = end
                )
            }
        } catch (_: Exception) {}
        return null
    }

    private fun parseEmail(raw: String): ParsedContent.Email? {
        try {
            if (raw.startsWith("mailto:", ignoreCase = true)) {
                val uri = Uri.parse(raw)
                val to = uri.schemeSpecificPart.substringBefore("?")
                val subject = uri.getQueryParameter("subject")
                val body = uri.getQueryParameter("body")
                val cc = uri.getQueryParameter("cc")
                val bcc = uri.getQueryParameter("bcc")
                return ParsedContent.Email(rawValue = raw, to = to, cc = cc, bcc = bcc, subject = subject, body = body)
            }
            if (raw.startsWith("MATMSG:", ignoreCase = true)) {
                val to = raw.substringAfter("TO:").substringBefore(";").trim()
                val sub = raw.substringAfter("SUB:").substringBefore(";").trim()
                val body = raw.substringAfter("BODY:").substringBefore(";").trim()
                return ParsedContent.Email(rawValue = raw, to = to, subject = sub.ifEmpty { null }, body = body.ifEmpty { null })
            }
        } catch (_: Exception) {}
        return null
    }

    private fun parseSms(raw: String): ParsedContent.Sms? {
        try {
            val prefix = if (raw.startsWith("smsto:", ignoreCase = true)) "smsto:" else "sms:"
            val content = raw.substringAfter(prefix)
            val parts = content.split(":", limit = 2)
            val phone = parts[0].trim()
            val msg = if (parts.size > 1) parts[1].trim() else null
            return ParsedContent.Sms(rawValue = raw, phoneNumber = phone, message = msg)
        } catch (_: Exception) {}
        return null
    }

    private fun parseGeo(raw: String): ParsedContent.Geo? {
        try {
            val content = raw.substringAfter("geo:").trim()
            val coordsPart = content.substringBefore("?")
            val query = if (content.contains("?q=")) content.substringAfter("?q=") else null
            val coords = coordsPart.split(",")
            if (coords.size >= 2) {
                val lat = coords[0].toDouble()
                val lng = coords[1].toDouble()
                return ParsedContent.Geo(rawValue = raw, latitude = lat, longitude = lng, query = query)
            }
        } catch (_: Exception) {}
        return null
    }
}
