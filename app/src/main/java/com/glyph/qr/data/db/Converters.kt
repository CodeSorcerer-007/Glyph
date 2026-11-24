package com.glyph.qr.data.db

import androidx.room.TypeConverter
import com.glyph.qr.core.model.BarcodeFormat

class Converters {
    @TypeConverter
    fun fromBarcodeFormat(format: BarcodeFormat): String = format.name

    @TypeConverter
    fun toBarcodeFormat(value: String): BarcodeFormat = try {
        BarcodeFormat.valueOf(value)
    } catch (_: Exception) {
        BarcodeFormat.QR_CODE
    }
}
