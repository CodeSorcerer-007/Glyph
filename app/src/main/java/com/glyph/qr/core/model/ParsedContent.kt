package com.glyph.qr.core.model

/**
 * Structured content parsed from decoded QR/barcode data.
 */
sealed class ParsedContent {
    abstract val rawValue: String
    abstract val displayTitle: String
    abstract val displaySubtitle: String

    data class Url(
        override val rawValue: String,
        val url: String,
        val domain: String
    ) : ParsedContent() {
        override val displayTitle: String get() = "Website URL"
        override val displaySubtitle: String get() = domain
    }

    data class Wifi(
        override val rawValue: String,
        val ssid: String,
        val password: String?,
        val encryption: WifiEncryption,
        val isHidden: Boolean
    ) : ParsedContent() {
        override val displayTitle: String get() = "Wi-Fi Network"
        override val displaySubtitle: String get() = ssid
    }

    data class Contact(
        override val rawValue: String,
        val name: String,
        val phones: List<String> = emptyList(),
        val emails: List<String> = emptyList(),
        val addresses: List<String> = emptyList(),
        val organization: String? = null,
        val website: String? = null,
        val note: String? = null
    ) : ParsedContent() {
        val address: String? get() = addresses.firstOrNull()
        override val displayTitle: String get() = "Contact Card"
        override val displaySubtitle: String get() = name
    }

    data class Email(
        override val rawValue: String,
        val to: String,
        val cc: String? = null,
        val bcc: String? = null,
        val subject: String? = null,
        val body: String? = null
    ) : ParsedContent() {
        override val displayTitle: String get() = "Email Message"
        override val displaySubtitle: String get() = to
    }

    data class Sms(
        override val rawValue: String,
        val phoneNumber: String,
        val message: String? = null
    ) : ParsedContent() {
        override val displayTitle: String get() = "SMS Message"
        override val displaySubtitle: String get() = phoneNumber
    }

    data class Phone(
        override val rawValue: String,
        val phoneNumber: String
    ) : ParsedContent() {
        override val displayTitle: String get() = "Phone Number"
        override val displaySubtitle: String get() = phoneNumber
    }

    data class Geo(
        override val rawValue: String,
        val latitude: Double,
        val longitude: Double,
        val query: String? = null
    ) : ParsedContent() {
        override val displayTitle: String get() = "Geographic Location"
        override val displaySubtitle: String get() = "%.4f, %.4f".format(latitude, longitude)
    }

    data class CalendarEvent(
        override val rawValue: String,
        val title: String,
        val description: String? = null,
        val location: String? = null,
        val start: String? = null,
        val end: String? = null
    ) : ParsedContent() {
        override val displayTitle: String get() = "Calendar Event"
        override val displaySubtitle: String get() = title
    }

    data class UpiPayment(
        override val rawValue: String,
        val vpa: String,
        val payeeName: String?,
        val amount: String?,
        val currency: String,
        val note: String?
    ) : ParsedContent() {
        override val displayTitle: String get() = "UPI Payment"
        override val displaySubtitle: String get() = amount?.let { "$currency $it to $vpa" } ?: vpa
    }

    data class Product(
        override val rawValue: String,
        val format: BarcodeFormat,
        val checkDigitValid: Boolean
    ) : ParsedContent() {
        override val displayTitle: String get() = "Retail Product (${format.displayName})"
        override val displaySubtitle: String get() = rawValue
    }

    data class Text(
        override val rawValue: String
    ) : ParsedContent() {
        override val displayTitle: String get() = "Plain Text"
        override val displaySubtitle: String get() = if (rawValue.length > 50) rawValue.take(47) + "..." else rawValue
    }
}
