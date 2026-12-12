package com.ellert.kriptan.data

import com.ellert.kriptan.data.export.FileExporter
import com.ellert.kriptan.data.export.toCsv
import com.ellert.kriptan.data.storage.KeyValueStore
import com.ellert.kriptan.domain.Coin
import com.ellert.kriptan.domain.FavoritesRepository
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.withContext
import kotlinx.serialization.builtins.ListSerializer
import kotlinx.serialization.json.Json

class StoredFavoritesRepository(
    private val store: KeyValueStore,
    private val exporter: FileExporter,
) : FavoritesRepository {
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

    override suspend fun export(): String = withContext(Dispatchers.Default) {
        exporter.save(EXPORT_FILE_NAME, _favorites.value.toCsv())
    }

    private fun load(): List<Coin> =
        runCatching {
            store.getString(FAVORITES_KEY)?.let { json.decodeFromString(serializer, it) }
        }.getOrNull().orEmpty()

    private companion object {
        const val FAVORITES_KEY = "favorites"
        const val EXPORT_FILE_NAME = "kriptan-favorites.csv"
    }
}
