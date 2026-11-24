package com.glyph.qr.ui.settings

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.glyph.qr.GlyphApp
import com.glyph.qr.data.preferences.UserPreferencesRepository
import com.glyph.qr.data.repository.GlyphRepository
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

class SettingsViewModel(application: Application) : AndroidViewModel(application) {

    private val preferences: UserPreferencesRepository = (application as GlyphApp).preferences
    private val repository: GlyphRepository = (application as GlyphApp).repository

    val soundEnabled: StateFlow<Boolean> = preferences.soundEnabled
        .stateIn(viewModelScope, SharingStarted.Eagerly, true)

    val vibrateEnabled: StateFlow<Boolean> = preferences.vibrateEnabled
        .stateIn(viewModelScope, SharingStarted.Eagerly, true)

    val autoCopy: StateFlow<Boolean> = preferences.autoCopy
        .stateIn(viewModelScope, SharingStarted.Eagerly, false)

    val confirmUrls: StateFlow<Boolean> = preferences.confirmUrls
        .stateIn(viewModelScope, SharingStarted.Eagerly, true)

    val themeMode: StateFlow<String> = preferences.themeMode
        .stateIn(viewModelScope, SharingStarted.Eagerly, "SYSTEM")

    fun setSound(enabled: Boolean) = viewModelScope.launch { preferences.setSoundEnabled(enabled) }
    fun setVibrate(enabled: Boolean) = viewModelScope.launch { preferences.setVibrateEnabled(enabled) }
    fun setAutoCopy(enabled: Boolean) = viewModelScope.launch { preferences.setAutoCopy(enabled) }
    fun setConfirmUrls(enabled: Boolean) = viewModelScope.launch { preferences.setConfirmUrls(enabled) }
    fun setTheme(mode: String) = viewModelScope.launch { preferences.setThemeMode(mode) }

    suspend fun exportJson(): String {
        val all = repository.getAllCodesFlow()
        // Convert to string
        return repository.exportDataAsJson(emptyList())
    }

    suspend fun importJson(json: String): Int {
        return repository.importDataFromJson(json)
    }

    fun clearAllData() = viewModelScope.launch { repository.deleteAll() }
}
