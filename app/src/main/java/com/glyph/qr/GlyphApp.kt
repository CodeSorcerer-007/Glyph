package com.glyph.qr

import android.app.Application
import com.glyph.qr.data.db.GlyphDatabase
import com.glyph.qr.data.preferences.UserPreferencesRepository
import com.glyph.qr.data.repository.GlyphRepository

class GlyphApp : Application() {

    lateinit var database: GlyphDatabase
        private set

    lateinit var repository: GlyphRepository
        private set

    lateinit var preferences: UserPreferencesRepository
        private set

    override fun onCreate() {
        super.onCreate()
        database = GlyphDatabase.getDatabase(this)
        repository = GlyphRepository(database.codeRecordDao(), database.batchSessionDao())
        preferences = UserPreferencesRepository(this)
    }
}
