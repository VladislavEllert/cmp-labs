package com.ellert.kriptan.domain

import kotlinx.coroutines.flow.StateFlow

// The screen observes the list, so a coin starred on the detail screen is immediately there.
interface FavoritesRepository {
    val favorites: StateFlow<List<Coin>>

    fun toggle(coin: Coin)

    // Saves the list as a CSV file and returns the path to it.
    suspend fun export(): String
}
