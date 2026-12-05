package com.ellert.kriptan.data

import com.ellert.kriptan.data.storage.KeyValueStore
import com.ellert.kriptan.domain.Coin
import com.ellert.kriptan.domain.FavoritesRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.serialization.builtins.ListSerializer
import kotlinx.serialization.json.Json

class StoredFavoritesRepository(private val store: KeyValueStore) : FavoritesRepository {
    private val json = Json { ignoreUnknownKeys = true }
    private val serializer = ListSerializer(Coin.serializer())
    private val _favorites = MutableStateFlow(load())
    override val favorites: StateFlow<List<Coin>> = _favorites.asStateFlow()

    override fun toggle(coin: Coin) {
        val current = _favorites.value
        val updated = if (current.any { it.id == coin.id }) {
            current.filterNot { it.id == coin.id }
        } else {
            current + coin
        }
        _favorites.value = updated
        runCatching { store.putString(FAVORITES_KEY, json.encodeToString(serializer, updated)) }
    }

    private fun load(): List<Coin> =
        runCatching {
            store.getString(FAVORITES_KEY)?.let { json.decodeFromString(serializer, it) }
        }.getOrNull().orEmpty()

    private companion object {
        const val FAVORITES_KEY = "favorites"
    }
}
