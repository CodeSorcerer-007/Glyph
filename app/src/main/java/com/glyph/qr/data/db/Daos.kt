package com.glyph.qr.data.db

import androidx.room.Dao
import androidx.room.Delete
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import androidx.room.Update
import kotlinx.coroutines.flow.Flow

@Dao
interface CodeRecordDao {

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insert(record: CodeRecordEntity): Long

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertAll(records: List<CodeRecordEntity>): List<Long>

    @Update
    suspend fun update(record: CodeRecordEntity)

    @Delete
    suspend fun delete(record: CodeRecordEntity)

    @Query("DELETE FROM code_records WHERE id = :id")
    suspend fun deleteById(id: Long)

    @Query("DELETE FROM code_records WHERE isGenerated = :isGenerated")
    suspend fun deleteByOrigin(isGenerated: Boolean)

    @Query("DELETE FROM code_records")
    suspend fun deleteAll()

    @Query("SELECT * FROM code_records ORDER BY timestamp DESC")
    fun getAllFlow(): Flow<List<CodeRecordEntity>>

    @Query("SELECT * FROM code_records WHERE isGenerated = 0 ORDER BY timestamp DESC")
    fun getScansFlow(): Flow<List<CodeRecordEntity>>

    @Query("SELECT * FROM code_records WHERE isGenerated = 1 ORDER BY timestamp DESC")
    fun getCreationsFlow(): Flow<List<CodeRecordEntity>>

    @Query("SELECT * FROM code_records WHERE isFavorite = 1 ORDER BY timestamp DESC")
    fun getFavoritesFlow(): Flow<List<CodeRecordEntity>>

    @Query("SELECT * FROM code_records WHERE categoryFolder = :category ORDER BY timestamp DESC")
    fun getByCategoryFlow(category: String): Flow<List<CodeRecordEntity>>

    @Query("SELECT * FROM code_records WHERE isGenerated = 0 ORDER BY timestamp DESC LIMIT :limit")
    fun getRecentScansFlow(limit: Int = 10): Flow<List<CodeRecordEntity>>

    @Query("SELECT * FROM code_records WHERE isGenerated = 1 ORDER BY timestamp DESC LIMIT :limit")
    fun getRecentCreationsFlow(limit: Int = 10): Flow<List<CodeRecordEntity>>

    @Query("""
        SELECT * FROM code_records 
        WHERE rawValue LIKE '%' || :query || '%' 
           OR displayTitle LIKE '%' || :query || '%' 
           OR displaySubtitle LIKE '%' || :query || '%' 
           OR notes LIKE '%' || :query || '%'
        ORDER BY timestamp DESC
    """)
    fun searchCodesFlow(query: String): Flow<List<CodeRecordEntity>>

    @Query("UPDATE code_records SET isFavorite = :isFavorite WHERE id = :id")
    suspend fun setFavorite(id: Long, isFavorite: Boolean)

    @Query("UPDATE code_records SET categoryFolder = :category WHERE id = :id")
    suspend fun setCategory(id: Long, category: String)

    @Query("SELECT DISTINCT categoryFolder FROM code_records")
    fun getDistinctCategoriesFlow(): Flow<List<String>>

    @Query("SELECT * FROM code_records WHERE id = :id LIMIT 1")
    suspend fun getById(id: Long): CodeRecordEntity?
}

@Dao
interface BatchSessionDao {
    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insert(session: BatchSessionEntity): Long

    @Query("SELECT * FROM batch_sessions ORDER BY timestamp DESC")
    fun getAllSessionsFlow(): Flow<List<BatchSessionEntity>>

    @Query("DELETE FROM batch_sessions WHERE id = :id")
    suspend fun deleteById(id: Long)
}
