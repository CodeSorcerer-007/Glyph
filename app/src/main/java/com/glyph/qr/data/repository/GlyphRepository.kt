package com.glyph.qr.data.repository

import com.glyph.qr.core.model.BarcodeFormat
import com.glyph.qr.core.model.ParsedContent
import com.glyph.qr.core.parser.ContentParser
import com.glyph.qr.data.db.BatchSessionDao
import com.glyph.qr.data.db.BatchSessionEntity
import com.glyph.qr.data.db.CodeRecordDao
import com.glyph.qr.data.db.CodeRecordEntity
import kotlinx.coroutines.flow.Flow
import org.json.JSONArray
import org.json.JSONObject

class GlyphRepository(
    private val codeDao: CodeRecordDao,
    private val batchSessionDao: BatchSessionDao
) {

    fun getAllCodesFlow(): Flow<List<CodeRecordEntity>> = codeDao.getAllFlow()
    fun getScansFlow(): Flow<List<CodeRecordEntity>> = codeDao.getScansFlow()
    fun getCreationsFlow(): Flow<List<CodeRecordEntity>> = codeDao.getCreationsFlow()
    fun getFavoritesFlow(): Flow<List<CodeRecordEntity>> = codeDao.getFavoritesFlow()
    fun getByCategoryFlow(category: String): Flow<List<CodeRecordEntity>> = codeDao.getByCategoryFlow(category)
    fun getRecentScansFlow(limit: Int = 10): Flow<List<CodeRecordEntity>> = codeDao.getRecentScansFlow(limit)
    fun getRecentCreationsFlow(limit: Int = 10): Flow<List<CodeRecordEntity>> = codeDao.getRecentCreationsFlow(limit)
    fun searchCodesFlow(query: String): Flow<List<CodeRecordEntity>> = codeDao.searchCodesFlow(query)
    fun getDistinctCategoriesFlow(): Flow<List<String>> = codeDao.getDistinctCategoriesFlow()

    suspend fun saveCode(
        rawValue: String,
        format: BarcodeFormat,
        isGenerated: Boolean,
        categoryFolder: String = "General",
        notes: String? = null
    ): Long {
        val parsed = ContentParser.parse(rawValue, format)
        val entity = CodeRecordEntity(
            rawValue = rawValue,
            format = format,
            parsedType = when (parsed) {
                is ParsedContent.Url -> "URL"
                is ParsedContent.Wifi -> "WIFI"
                is ParsedContent.Contact -> "CONTACT"
                is ParsedContent.Email -> "EMAIL"
                is ParsedContent.Sms -> "SMS"
                is ParsedContent.Phone -> "PHONE"
                is ParsedContent.Geo -> "GEO"
                is ParsedContent.CalendarEvent -> "CALENDAR"
                is ParsedContent.UpiPayment -> "UPI"
                is ParsedContent.Product -> "PRODUCT"
                is ParsedContent.Text -> "TEXT"
            },
            displayTitle = parsed.displayTitle,
            displaySubtitle = parsed.displaySubtitle,
            isGenerated = isGenerated,
            categoryFolder = categoryFolder,
            notes = notes
        )
        return codeDao.insert(entity)
    }

    suspend fun toggleFavorite(id: Long, current: Boolean) {
        codeDao.setFavorite(id, !current)
    }

    suspend fun updateCategory(id: Long, category: String) {
        codeDao.setCategory(id, category)
    }

    suspend fun deleteCode(record: CodeRecordEntity) {
        codeDao.delete(record)
    }

    suspend fun deleteById(id: Long) {
        codeDao.deleteById(id)
    }

    suspend fun deleteAll() {
        codeDao.deleteAll()
    }

    suspend fun getCodeById(id: Long): CodeRecordEntity? = codeDao.getById(id)

    // Batch sessions
    fun getAllBatchSessionsFlow(): Flow<List<BatchSessionEntity>> = batchSessionDao.getAllSessionsFlow()

    suspend fun createBatchSession(name: String, isScanSession: Boolean, count: Int): Long {
        return batchSessionDao.insert(
            BatchSessionEntity(sessionName = name, isScanSession = isScanSession, totalCount = count)
        )
    }

    suspend fun deleteBatchSession(id: Long) {
        batchSessionDao.deleteById(id)
    }

    /**
     * Export all user data as clean JSON.
     */
    suspend fun exportDataAsJson(records: List<CodeRecordEntity>): String {
        val jsonArray = JSONArray()
        for (item in records) {
            val obj = JSONObject()
            obj.put("rawValue", item.rawValue)
            obj.put("format", item.format.name)
            obj.put("parsedType", item.parsedType)
            obj.put("displayTitle", item.displayTitle)
            obj.put("displaySubtitle", item.displaySubtitle)
            obj.put("isGenerated", item.isGenerated)
            obj.put("isFavorite", item.isFavorite)
            obj.put("categoryFolder", item.categoryFolder)
            obj.put("timestamp", item.timestamp)
            obj.put("notes", item.notes ?: "")
            jsonArray.put(obj)
        }
        val root = JSONObject()
        root.put("app", "Glyph")
        root.put("version", "1.0.0")
        root.put("exportTime", System.currentTimeMillis())
        root.put("records", jsonArray)
        return root.toString(2)
    }

    /**
     * Restore user data from JSON backup.
     */
    suspend fun importDataFromJson(jsonStr: String): Int {
        val root = JSONObject(jsonStr)
        val jsonArray = root.getJSONArray("records")
        val entities = mutableListOf<CodeRecordEntity>()
        for (i in 0 until jsonArray.length()) {
            val obj = jsonArray.getJSONObject(i)
            val formatStr = obj.optString("format", "QR_CODE")
            val format = try { BarcodeFormat.valueOf(formatStr) } catch (_: Exception) { BarcodeFormat.QR_CODE }
            entities.add(
                CodeRecordEntity(
                    rawValue = obj.getString("rawValue"),
                    format = format,
                    parsedType = obj.optString("parsedType", "TEXT"),
                    displayTitle = obj.optString("displayTitle", "Imported Code"),
                    displaySubtitle = obj.optString("displaySubtitle", ""),
                    isGenerated = obj.optBoolean("isGenerated", false),
                    isFavorite = obj.optBoolean("isFavorite", false),
                    categoryFolder = obj.optString("categoryFolder", "General"),
                    timestamp = obj.optLong("timestamp", System.currentTimeMillis()),
                    notes = obj.optString("notes").ifEmpty { null }
                )
            )
        }
        if (entities.isNotEmpty()) {
            codeDao.insertAll(entities)
        }
        return entities.size
    }
}
