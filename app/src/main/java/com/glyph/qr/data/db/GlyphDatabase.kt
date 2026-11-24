package com.glyph.qr.data.db

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase
import androidx.room.TypeConverters

@Database(
    entities = [CodeRecordEntity::class, BatchSessionEntity::class],
    version = 1,
    exportSchema = false
)
@TypeConverters(Converters::class)
abstract class GlyphDatabase : RoomDatabase() {

    abstract fun codeRecordDao(): CodeRecordDao
    abstract fun batchSessionDao(): BatchSessionDao

    companion object {
        @Volatile
        private var INSTANCE: GlyphDatabase? = null

        fun getDatabase(context: Context): GlyphDatabase {
            return INSTANCE ?: synchronized(this) {
                val instance = Room.databaseBuilder(
                    context.applicationContext,
                    GlyphDatabase::class.java,
                    "glyph_database.db"
                ).fallbackToDestructiveMigration().build()
                INSTANCE = instance
                instance
            }
        }
    }
}
