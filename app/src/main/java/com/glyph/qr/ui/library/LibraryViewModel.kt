package com.glyph.qr.ui.library

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.glyph.qr.GlyphApp
import com.glyph.qr.data.db.CodeRecordEntity
import com.glyph.qr.data.repository.GlyphRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

enum class LibraryTab { ALL, SCANNED, GENERATED, FAVORITES }

class LibraryViewModel(application: Application) : AndroidViewModel(application) {

    private val repository: GlyphRepository = (application as GlyphApp).repository

    private val _selectedTab = MutableStateFlow(LibraryTab.ALL)
    val selectedTab: StateFlow<LibraryTab> = _selectedTab.asStateFlow()

    private val _selectedCategory = MutableStateFlow("All")
    val selectedCategory: StateFlow<String> = _selectedCategory.asStateFlow()

    private val _searchQuery = MutableStateFlow("")
    val searchQuery: StateFlow<String> = _searchQuery.asStateFlow()

    val categories: StateFlow<List<String>> = repository.getDistinctCategoriesFlow()
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), listOf("General", "Personal", "Work", "Payments"))

    val codeRecords: StateFlow<List<CodeRecordEntity>> = combine(
        repository.getAllCodesFlow(),
        _selectedTab,
        _selectedCategory,
        _searchQuery
    ) { all, tab, cat, query ->
        all.filter { record ->
            // Tab filter
            val tabMatch = when (tab) {
                LibraryTab.ALL -> true
                LibraryTab.SCANNED -> !record.isGenerated
                LibraryTab.GENERATED -> record.isGenerated
                LibraryTab.FAVORITES -> record.isFavorite
            }

            // Category filter
            val catMatch = if (cat == "All") true else record.categoryFolder == cat

            // Query filter
            val queryMatch = if (query.isBlank()) true else {
                record.rawValue.contains(query, ignoreCase = true) ||
                record.displayTitle.contains(query, ignoreCase = true) ||
                record.displaySubtitle.contains(query, ignoreCase = true)
            }

            tabMatch && catMatch && queryMatch
        }
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    fun selectTab(tab: LibraryTab) {
        _selectedTab.value = tab
    }

    fun selectCategory(cat: String) {
        _selectedCategory.value = cat
    }

    fun setSearchQuery(query: String) {
        _searchQuery.value = query
    }

    fun toggleFavorite(record: CodeRecordEntity) {
        viewModelScope.launch {
            repository.toggleFavorite(record.id, record.isFavorite)
        }
    }

    fun deleteRecord(record: CodeRecordEntity) {
        viewModelScope.launch {
            repository.deleteCode(record)
        }
    }

    fun deleteAll() {
        viewModelScope.launch {
            repository.deleteAll()
        }
    }

    suspend fun exportJson(): String {
        return repository.exportDataAsJson(codeRecords.value)
    }

    suspend fun importJson(json: String): Int {
        return repository.importDataFromJson(json)
    }
}
