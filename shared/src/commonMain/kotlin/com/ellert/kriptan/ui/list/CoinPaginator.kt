package com.ellert.kriptan.ui.list

import com.ellert.kriptan.domain.Coin
import com.ellert.kriptan.domain.CoinRepository
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.sync.Mutex
import kotlinx.coroutines.withContext

class CoinPaginator(private val repository: CoinRepository) {
    var coins: List<Coin> = emptyList()
        private set
    private var loadedPages = 0
    private var hasMorePages = true
    private val mutex = Mutex()

    fun canLoadMore() = hasMorePages && !mutex.isLocked

    suspend fun loadNext() {
        if (!hasMorePages || !mutex.tryLock()) return
        try {
            val page = repository.getCoins(page = loadedPages + 1, perPage = PAGE_SIZE)
            coins = withContext(Dispatchers.Default) { (coins + page).distinctBy { it.id } }
            loadedPages++
            hasMorePages = page.size == PAGE_SIZE
        } finally {
            mutex.unlock()
        }
    }

    private companion object {
        const val PAGE_SIZE = 50
    }
}
