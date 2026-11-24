package com.glyph.qr.ui.create

import android.app.Application
import android.graphics.Bitmap
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.glyph.qr.GlyphApp
import com.glyph.qr.core.encoder.BarcodeEncoder
import com.glyph.qr.core.encoder.PayloadEncoders
import com.glyph.qr.core.model.BarcodeFormat
import com.glyph.qr.core.model.WifiEncryption
import com.glyph.qr.core.validator.BarcodeValidator
import com.glyph.qr.data.repository.GlyphRepository
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext

enum class QrContentType(val displayName: String) {
    URL("Website URL"),
    TEXT("Plain Text"),
    WIFI("Wi-Fi Network"),
    CONTACT("Contact Card"),
    UPI("UPI Payment"),
    EMAIL("Email"),
    SMS("SMS"),
    PHONE("Phone Number"),
    CALENDAR("Calendar Event"),
    GEO("Geo Location")
}

data class GeneratorUiState(
    val is2DSelected: Boolean = true,
    val selectedQrType: QrContentType = QrContentType.URL,
    val selectedBarcodeFormat: BarcodeFormat = BarcodeFormat.CODE_128,

    // Dynamic Form Fields
    val inputUrl: String = "https://glyph.app",
    val inputText: String = "Hello from Glyph",
    val wifiSsid: String = "MyHomeNetwork",
    val wifiPassword: String = "",
    val wifiEncryption: WifiEncryption = WifiEncryption.WPA,
    val wifiHidden: Boolean = false,

    val contactName: String = "Jane Doe",
    val contactPhone: String = "+1 555 0199",
    val contactEmail: String = "jane.doe@example.com",
    val contactOrg: String = "Glyph Inc",

    val upiVpa: String = "merchant@upi",
    val upiName: String = "Merchant Store",
    val upiAmount: String = "150.00",
    val upiNote: String = "Payment for goods",

    val emailTo: String = "support@example.com",
    val emailSubject: String = "Inquiry",
    val emailBody: String = "Hello,",

    val smsPhone: String = "+1 555 0199",
    val smsMessage: String = "Meeting at 3 PM",

    val phoneInput: String = "+1 555 0199",

    val calTitle: String = "Product Launch",
    val calLocation: String = "San Francisco",
    val calDescription: String = "Glyph 1.0 release",

    val geoLat: String = "37.7749",
    val geoLng: String = "-122.4194",

    // 1D Barcode input
    val barcodeInput: String = "GLYPH-2026",
    val barcodeValidationError: String? = null,
    val calculatedCheckDigit: String? = null,

    // Live Render Preview
    val previewBitmap: Bitmap? = null,
    val encodedPayload: String = "",
    val isGenerating: Boolean = false
)

class GeneratorViewModel(application: Application) : AndroidViewModel(application) {

    private val repository: GlyphRepository = (application as GlyphApp).repository

    private val _uiState = MutableStateFlow(GeneratorUiState())
    val uiState: StateFlow<GeneratorUiState> = _uiState.asStateFlow()

    init {
        updatePreview()
    }

    fun selectTab(is2D: Boolean) {
        _uiState.value = _uiState.value.copy(is2DSelected = is2D)
        updatePreview()
    }

    fun selectQrType(type: QrContentType) {
        _uiState.value = _uiState.value.copy(selectedQrType = type)
        updatePreview()
    }

    fun selectBarcodeFormat(format: BarcodeFormat) {
        val sampleInput = when (format) {
            BarcodeFormat.EAN_13 -> "400638133393"
            BarcodeFormat.EAN_8 -> "9638507"
            BarcodeFormat.UPC_A -> "01234567890"
            BarcodeFormat.UPC_E -> "0123456"
            BarcodeFormat.ITF -> "12345678"
            BarcodeFormat.CODE_39 -> "GLYPH-39"
            BarcodeFormat.CODABAR -> "A12345B"
            else -> "GLYPH-2026"
        }
        _uiState.value = _uiState.value.copy(
            selectedBarcodeFormat = format,
            barcodeInput = sampleInput
        )
        updatePreview()
    }

    fun updateField(block: GeneratorUiState.() -> GeneratorUiState) {
        _uiState.value = _uiState.value.block()
        updatePreview()
    }

    fun updatePreview() {
        viewModelScope.launch {
            val state = _uiState.value
            val payload = buildPayload(state)
            val format = if (state.is2DSelected) BarcodeFormat.QR_CODE else state.selectedBarcodeFormat

            // Validate format if 1D
            val validation = BarcodeValidator.validate(format, payload)
            if (!validation.isValid && !state.is2DSelected) {
                _uiState.value = state.copy(
                    encodedPayload = payload,
                    barcodeValidationError = validation.errorMessage,
                    calculatedCheckDigit = validation.calculatedCheckDigit,
                    previewBitmap = null
                )
                return@launch
            }

            try {
                val fullPayload = if (validation.calculatedCheckDigit != null && (format == BarcodeFormat.EAN_13 && payload.length == 12 || format == BarcodeFormat.EAN_8 && payload.length == 7 || format == BarcodeFormat.UPC_A && payload.length == 11)) {
                    payload + validation.calculatedCheckDigit
                } else payload

                val bitmap = withContext(Dispatchers.Default) {
                    BarcodeEncoder.encodeBitmap(
                        content = fullPayload,
                        format = format,
                        width = 600,
                        height = if (format.is2D) 600 else 240
                    )
                }

                _uiState.value = state.copy(
                    encodedPayload = fullPayload,
                    barcodeValidationError = null,
                    calculatedCheckDigit = validation.calculatedCheckDigit,
                    previewBitmap = bitmap
                )
            } catch (e: Exception) {
                _uiState.value = state.copy(
                    encodedPayload = payload,
                    barcodeValidationError = e.message ?: "Encoding error",
                    previewBitmap = null
                )
            }
        }
    }

    private fun buildPayload(state: GeneratorUiState): String {
        if (!state.is2DSelected) {
            return state.barcodeInput.trim()
        }

        return when (state.selectedQrType) {
            QrContentType.URL -> state.inputUrl.trim()
            QrContentType.TEXT -> state.inputText
            QrContentType.WIFI -> PayloadEncoders.encodeWifi(
                ssid = state.wifiSsid,
                password = state.wifiPassword.ifEmpty { null },
                encryption = state.wifiEncryption,
                isHidden = state.wifiHidden
            )
            QrContentType.CONTACT -> PayloadEncoders.encodeVCard(
                fullName = state.contactName,
                phone = state.contactPhone.ifEmpty { null },
                email = state.contactEmail.ifEmpty { null },
                organization = state.contactOrg.ifEmpty { null }
            )
            QrContentType.UPI -> PayloadEncoders.encodeUpi(
                vpa = state.upiVpa,
                payeeName = state.upiName.ifEmpty { null },
                amount = state.upiAmount.ifEmpty { null },
                note = state.upiNote.ifEmpty { null }
            )
            QrContentType.EMAIL -> PayloadEncoders.encodeEmail(
                to = state.emailTo,
                subject = state.emailSubject.ifEmpty { null },
                body = state.emailBody.ifEmpty { null }
            )
            QrContentType.SMS -> PayloadEncoders.encodeSms(
                phoneNumber = state.smsPhone,
                message = state.smsMessage.ifEmpty { null }
            )
            QrContentType.PHONE -> PayloadEncoders.encodeTel(state.phoneInput)
            QrContentType.CALENDAR -> PayloadEncoders.encodeCalendarEvent(
                title = state.calTitle,
                description = state.calDescription.ifEmpty { null },
                location = state.calLocation.ifEmpty { null }
            )
            QrContentType.GEO -> {
                val lat = state.geoLat.toDoubleOrNull() ?: 0.0
                val lng = state.geoLng.toDoubleOrNull() ?: 0.0
                PayloadEncoders.encodeGeo(lat, lng)
            }
        }
    }

    fun saveToLibrary(onSaved: () -> Unit) {
        val state = _uiState.value
        val format = if (state.is2DSelected) BarcodeFormat.QR_CODE else state.selectedBarcodeFormat
        viewModelScope.launch {
            repository.saveCode(
                rawValue = state.encodedPayload,
                format = format,
                isGenerated = true,
                categoryFolder = if (state.is2DSelected) state.selectedQrType.displayName else "Products"
            )
            onSaved()
        }
    }
}
