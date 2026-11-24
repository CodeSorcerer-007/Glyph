package com.glyph.qr.data.preferences

import android.content.Context
import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.booleanPreferencesKey
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

val Context.dataStore: DataStore<Preferences> by preferencesDataStore(name = "glyph_settings")

class UserPreferencesRepository(private val context: Context) {

    private object Keys {
        val SOUND_ENABLED = booleanPreferencesKey("sound_enabled")
        val VIBRATE_ENABLED = booleanPreferencesKey("vibrate_enabled")
        val AUTO_COPY = booleanPreferencesKey("auto_copy")
        val CONFIRM_URLS = booleanPreferencesKey("confirm_urls")
        val THEME_MODE = stringPreferencesKey("theme_mode")
        val DUP_SUPPRESSION = booleanPreferencesKey("dup_suppression")
    }

    val soundEnabled: Flow<Boolean> = context.dataStore.data.map { it[Keys.SOUND_ENABLED] ?: true }
    val vibrateEnabled: Flow<Boolean> = context.dataStore.data.map { it[Keys.VIBRATE_ENABLED] ?: true }
    val autoCopy: Flow<Boolean> = context.dataStore.data.map { it[Keys.AUTO_COPY] ?: false }
    val confirmUrls: Flow<Boolean> = context.dataStore.data.map { it[Keys.CONFIRM_URLS] ?: true }
    val themeMode: Flow<String> = context.dataStore.data.map { it[Keys.THEME_MODE] ?: "SYSTEM" }
    val duplicateSuppression: Flow<Boolean> = context.dataStore.data.map { it[Keys.DUP_SUPPRESSION] ?: true }

    suspend fun setSoundEnabled(enabled: Boolean) {
        context.dataStore.edit { it[Keys.SOUND_ENABLED] = enabled }
    }

    suspend fun setVibrateEnabled(enabled: Boolean) {
        context.dataStore.edit { it[Keys.VIBRATE_ENABLED] = enabled }
    }

    suspend fun setAutoCopy(enabled: Boolean) {
        context.dataStore.edit { it[Keys.AUTO_COPY] = enabled }
    }

    suspend fun setConfirmUrls(enabled: Boolean) {
        context.dataStore.edit { it[Keys.CONFIRM_URLS] = enabled }
    }

    suspend fun setThemeMode(mode: String) {
        context.dataStore.edit { it[Keys.THEME_MODE] = mode }
    }

    suspend fun setDuplicateSuppression(enabled: Boolean) {
        context.dataStore.edit { it[Keys.DUP_SUPPRESSION] = enabled }
    }
}
