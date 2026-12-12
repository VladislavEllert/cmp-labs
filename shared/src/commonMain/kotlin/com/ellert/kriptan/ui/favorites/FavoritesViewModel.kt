package com.ellert.kriptan.ui.favorites

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.ellert.kriptan.domain.Coin
import com.ellert.kriptan.domain.FavoritesRepository
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

class FavoritesViewModel(private val repository: FavoritesRepository) : ViewModel() {
    val favorites: StateFlow<List<Coin>> = repository.favorites

    private val _exportResult = MutableStateFlow<ExportResult?>(null)
    val exportResult: StateFlow<ExportResult?> = _exportResult.asStateFlow()

    fun onExport() {
        viewModelScope.launch {
            _exportResult.value = try {
                ExportResult.Saved(repository.export())
            } catch (e: CancellationException) {
                throw e
            } catch (e: Exception) {
                ExportResult.Failed
            }
        }
    }

    fun onExportResultShown() {
        _exportResult.value = null
    }
}
