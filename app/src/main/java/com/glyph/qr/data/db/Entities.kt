package com.glyph.qr.data.db

import androidx.room.Entity
import androidx.room.Index
import androidx.room.PrimaryKey
import com.glyph.qr.core.model.BarcodeFormat

@Entity(
    tableName = "code_records",
    indices = [
        Index("timestamp"),
        Index("isFavorite"),
        Index("categoryFolder"),
        Index("isGenerated")
    ]
)
data class CodeRecordEntity(
    @PrimaryKey(autoGenerate = true)
    val id: Long = 0,
    val rawValue: String,
    val format: BarcodeFormat,
    val parsedType: String,
    val displayTitle: String,
    val displaySubtitle: String,
    val isGenerated: Boolean,
    val isFavorite: Boolean = false,
    val categoryFolder: String = "General",
    val timestamp: Long = System.currentTimeMillis(),
    val notes: String? = null
)

@Entity(tableName = "batch_sessions")
data class BatchSessionEntity(
    @PrimaryKey(autoGenerate = true)
    val id: Long = 0,
    val sessionName: String,
    val isScanSession: Boolean,
    val totalCount: Int,
    val timestamp: Long = System.currentTimeMillis()
)
