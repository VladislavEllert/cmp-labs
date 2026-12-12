package com.ellert.kriptan.ui.detail

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.ellert.kriptan.domain.CoinDetail
import com.ellert.kriptan.domain.CoinRepository
import com.ellert.kriptan.domain.FavoritesRepository
import com.ellert.kriptan.domain.LoadError
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

// Lives as long as its back stack entry: "back" clears it, and viewModelScope cancels the request.
class CoinDetailViewModel(
    private val coinId: String,
    private val repository: CoinRepository,
    private val favorites: FavoritesRepository,
) : ViewModel() {
    private val _state = MutableStateFlow<CoinDetailState>(CoinDetailState.Loading)
    val state: StateFlow<CoinDetailState> = _state.asStateFlow()
    val isFavorite: StateFlow<Boolean> = favorites.favorites
        .map { coins -> coins.any { it.id == coinId } }
        .stateIn(viewModelScope, SharingStarted.Eagerly, favorites.favorites.value.any { it.id == coinId })

    init {
        load()
    }

    fun onRetry() = load()

    fun onToggleFavorite() {
        val detail = (_state.value as? CoinDetailState.Success)?.detail ?: return
        favorites.toggle(detail.coin)
    }

    private fun load() {
        _state.value = CoinDetailState.Loading
        viewModelScope.launch {
            _state.value = try {
                CoinDetailState.Success(repository.getCoinDetail(coinId))
            } catch (e: CancellationException) {
                throw e
            } catch (e: LoadError) {
                // Without the network a favorite can still show the data saved when it was starred.
                val favorite = if (e is LoadError.NoConnection || e is LoadError.Timeout) {
                    favorites.favorites.value.firstOrNull { it.id == coinId }
                } else {
                    null
                }
                if (favorite != null) CoinDetailState.Success(CoinDetail(favorite, description = null))
                else CoinDetailState.Error(e)
            } catch (e: Exception) {
                CoinDetailState.Error(LoadError.Unknown())
            }
        }
    }
}
