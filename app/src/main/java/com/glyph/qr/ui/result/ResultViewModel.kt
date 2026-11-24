package com.glyph.qr.ui.result

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.glyph.qr.GlyphApp
import com.glyph.qr.core.model.BarcodeFormat
import com.glyph.qr.core.model.ParsedContent
import com.glyph.qr.core.parser.ContentParser
import com.glyph.qr.data.preferences.UserPreferencesRepository
import com.glyph.qr.data.repository.GlyphRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

data class ResultUiState(
    val rawValue: String = "",
    val format: BarcodeFormat = BarcodeFormat.QR_CODE,
    val parsedContent: ParsedContent = ParsedContent.Text(""),
    val isFavorite: Boolean = false,
    val currentCategory: String = "General",
    val showUrlWarningDialog: Boolean = false,
    val isSaved: Boolean = true
)

class ResultViewModel(application: Application) : AndroidViewModel(application) {

    private val repository: GlyphRepository = (application as GlyphApp).repository
    val preferences: UserPreferencesRepository = (application as GlyphApp).preferences

    val confirmUrlsSetting: StateFlow<Boolean> = preferences.confirmUrls
        .stateIn(viewModelScope, SharingStarted.Eagerly, true)

    private val _uiState = MutableStateFlow(ResultUiState())
    val uiState: StateFlow<ResultUiState> = _uiState.asStateFlow()

    fun initResult(rawValue: String, format: BarcodeFormat) {
        val parsed = ContentParser.parse(rawValue, format)
        _uiState.value = _uiState.value.copy(
            rawValue = rawValue,
            format = format,
            parsedContent = parsed
        )

        // Save or ensure recorded
        viewModelScope.launch {
            repository.saveCode(
                rawValue = rawValue,
                format = format,
                isGenerated = false,
                categoryFolder = _uiState.value.currentCategory
            )
        }
    }

    fun toggleFavorite() {
        val next = !_uiState.value.isFavorite
        _uiState.value = _uiState.value.copy(isFavorite = next)
    }

    fun updateCategory(newCategory: String) {
        _uiState.value = _uiState.value.copy(currentCategory = newCategory)
        viewModelScope.launch {
            repository.saveCode(
                rawValue = _uiState.value.rawValue,
                format = _uiState.value.format,
                isGenerated = false,
                categoryFolder = newCategory
            )
        }
    }

    fun showUrlDialog(show: Boolean) {
        _uiState.value = _uiState.value.copy(showUrlWarningDialog = show)
    }
}
