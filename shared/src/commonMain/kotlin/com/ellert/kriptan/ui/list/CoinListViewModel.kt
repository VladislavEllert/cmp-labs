package com.ellert.kriptan.ui.list

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.ellert.kriptan.domain.Coin
import com.ellert.kriptan.domain.CoinRepository
import com.ellert.kriptan.domain.LoadError
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

class CoinListViewModel(private val repository: CoinRepository) : ViewModel() {
    private val _state = MutableStateFlow<CoinListState>(CoinListState.Loading)
    val state: StateFlow<CoinListState> = _state.asStateFlow()

    private val paginator = CoinPaginator(repository)
    private var searchQuery = ""
    private var loadingMore = false

    init {
        loadFirstPage()
    }

    fun onRetry() = loadFirstPage()

    fun onSearchQueryChange(query: String) {
        searchQuery = query
        _state.update { current ->
            if (current is CoinListState.Success) current.copy(searchQuery = query, foundCoins = filter()) else current
        }
    }

    fun onLoadMore() {
        if (_state.value !is CoinListState.Success || searchQuery.isNotBlank() || loadingMore || !paginator.canLoadMore()) return
        loadingMore = true
        viewModelScope.launch {
            try {
                updateSuccess { it.copy(isLoadingMore = true, loadMoreError = null) }
                paginator.loadNext()
                updateSuccess { it.copy(foundCoins = filter(), isLoadingMore = false) }
            } catch (e: CancellationException) {
                throw e
            } catch (e: LoadError) {
                updateSuccess { it.copy(isLoadingMore = false, loadMoreError = e) }
            } catch (e: Exception) {
                updateSuccess { it.copy(isLoadingMore = false, loadMoreError = LoadError.Unknown()) }
            } finally {
                loadingMore = false
            }
        }
    }

    private fun loadFirstPage() {
        _state.value = CoinListState.Loading
        viewModelScope.launch {
            try {
                paginator.loadNext()
                _state.value = CoinListState.Success(searchQuery = searchQuery, foundCoins = filter())
            } catch (e: CancellationException) {
                throw e
            } catch (e: LoadError) {
                _state.value = CoinListState.Error(e)
            } catch (e: Exception) {
                _state.value = CoinListState.Error(LoadError.Unknown())
            }
        }
    }

    private fun filter(): List<Coin> {
        val query = searchQuery.trim()
        if (query.isEmpty()) return paginator.coins
        return paginator.coins.filter {
            it.name.contains(query, ignoreCase = true) || it.symbol.contains(query, ignoreCase = true)
        }
    }

    private fun updateSuccess(transform: (CoinListState.Success) -> CoinListState.Success) {
        _state.update { if (it is CoinListState.Success) transform(it) else it }
    }

}
