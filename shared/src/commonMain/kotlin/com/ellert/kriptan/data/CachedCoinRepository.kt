package com.ellert.kriptan.data

import com.ellert.kriptan.data.storage.KeyValueStore
import com.ellert.kriptan.domain.Coin
import com.ellert.kriptan.domain.CoinDetail
import com.ellert.kriptan.domain.CoinRepository
import com.ellert.kriptan.domain.LoadError
import kotlinx.serialization.DeserializationStrategy
import kotlinx.serialization.SerializationStrategy
import kotlinx.serialization.builtins.ListSerializer
import kotlinx.serialization.json.Json

// Keeps every successful answer and returns it only when the network is unreachable.
// API errors (limit, server, bad data) are passed through: a cache must not hide them.
class CachedCoinRepository(
    private val network: CoinRepository,
    private val store: KeyValueStore,
) : CoinRepository {
    private val json = Json { ignoreUnknownKeys = true }
    private val coinsSerializer = ListSerializer(Coin.serializer())

    override suspend fun getCoins(page: Int, perPage: Int): List<Coin> {
        val key = marketsKey(page, perPage)
        return try {
            network.getCoins(page, perPage).also { coins -> save(key, coinsSerializer, coins) }
        } catch (error: LoadError) {
            if (!error.isOffline()) throw error
            read(key, coinsSerializer) ?: throw error
        }
    }

    override suspend fun getCoinDetail(id: String): CoinDetail {
        val key = detailKey(id)
        return try {
            network.getCoinDetail(id).also { detail -> save(key, CoinDetail.serializer(), detail) }
        } catch (error: LoadError) {
            if (!error.isOffline()) throw error
            read(key, CoinDetail.serializer()) ?: throw error
        }
    }

    private fun <T> save(key: String, serializer: SerializationStrategy<T>, value: T) {
        // A broken disk must not break a successful request.
        runCatching { store.putString(key, json.encodeToString(serializer, value)) }
    }

    private fun <T> read(key: String, serializer: DeserializationStrategy<T>): T? =
        runCatching { store.getString(key)?.let { json.decodeFromString(serializer, it) } }.getOrNull()

    private fun LoadError.isOffline() = this is LoadError.NoConnection || this is LoadError.Timeout

    private fun marketsKey(page: Int, perPage: Int) = "cache.markets.$page.$perPage"

    private fun detailKey(id: String) = "cache.detail.$id"
}
