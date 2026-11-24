package com.glyph.qr.ui.scanner

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.glyph.qr.GlyphApp
import com.glyph.qr.core.model.BarcodeFormat
import com.glyph.qr.data.preferences.UserPreferencesRepository
import com.glyph.qr.data.repository.GlyphRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

data class ScannerUiState(
    val isTorchOn: Boolean = false,
    val isFrontCamera: Boolean = false,
    val zoomLevel: Float = 0f,
    val isBatchMode: Boolean = false,
    val batchScannedItems: List<ScannedItem> = emptyList()
)

class ScannerViewModel(application: Application) : AndroidViewModel(application) {

    private val repository: GlyphRepository = (application as GlyphApp).repository
    val preferences: UserPreferencesRepository = (application as GlyphApp).preferences

    val soundEnabled: StateFlow<Boolean> = preferences.soundEnabled
        .stateIn(viewModelScope, SharingStarted.Eagerly, true)

    val vibrateEnabled: StateFlow<Boolean> = preferences.vibrateEnabled
        .stateIn(viewModelScope, SharingStarted.Eagerly, true)

    private val _uiState = MutableStateFlow(ScannerUiState())
    val uiState: StateFlow<ScannerUiState> = _uiState.asStateFlow()

    fun toggleTorch() {
        _uiState.value = _uiState.value.copy(isTorchOn = !_uiState.value.isTorchOn)
    }

    fun toggleCamera() {
        _uiState.value = _uiState.value.copy(isFrontCamera = !_uiState.value.isFrontCamera)
    }

    fun setZoomLevel(zoom: Float) {
        _uiState.value = _uiState.value.copy(zoomLevel = zoom.coerceIn(0f, 1f))
    }

    fun setBatchMode(enabled: Boolean) {
        _uiState.value = _uiState.value.copy(isBatchMode = enabled)
    }

    fun onBarcodeDetected(item: ScannedItem, onSingleScanSuccess: (ScannedItem) -> Unit) {
        viewModelScope.launch {
            // Save to local database
            repository.saveCode(
                rawValue = item.rawValue,
                format = item.format,
                isGenerated = false
            )

            if (_uiState.value.isBatchMode) {
                val currentList = _uiState.value.batchScannedItems
                // Duplicate suppression in batch mode
                if (currentList.none { it.rawValue == item.rawValue }) {
                    _uiState.value = _uiState.value.copy(
                        batchScannedItems = currentList + item
                    )
                }
            } else {
                onSingleScanSuccess(item)
            }
        }
    }

    fun clearBatch() {
        _uiState.value = _uiState.value.copy(batchScannedItems = emptyList())
    }
}
