package com.glyph.qr.ui.home

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.glyph.qr.GlyphApp
import com.glyph.qr.core.model.BarcodeFormat
import com.glyph.qr.data.db.CodeRecordEntity
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

data class HomeUiState(
    val searchQuery: String = "",
    val searchResults: List<CodeRecordEntity> = emptyList(),
    val isSearching: Boolean = false
)

class HomeViewModel(application: Application) : AndroidViewModel(application) {

    private val repository = (application as GlyphApp).repository

    val recentScans: StateFlow<List<CodeRecordEntity>> = repository.getRecentScansFlow(6)
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val recentCreations: StateFlow<List<CodeRecordEntity>> = repository.getRecentCreationsFlow(6)
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val favorites: StateFlow<List<CodeRecordEntity>> = repository.getFavoritesFlow()
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    private val _searchQuery = MutableStateFlow("")
    val searchQuery: StateFlow<String> = _searchQuery.asStateFlow()

    private val _searchResults = MutableStateFlow<List<CodeRecordEntity>>(emptyList())
    val searchResults: StateFlow<List<CodeRecordEntity>> = _searchResults.asStateFlow()

    fun updateSearchQuery(query: String) {
        _searchQuery.value = query
        if (query.isBlank()) {
            _searchResults.value = emptyList()
        } else {
            viewModelScope.launch {
                repository.searchCodesFlow(query).collect { results ->
                    _searchResults.value = results
                }
            }
        }
    }

    fun toggleFavorite(record: CodeRecordEntity) {
        viewModelScope.launch {
            repository.toggleFavorite(record.id, record.isFavorite)
        }
    }

    fun saveDirectCode(raw: String, format: BarcodeFormat) {
        viewModelScope.launch {
            repository.saveCode(rawValue = raw, format = format, isGenerated = false)
        }
    }
}
