package com.ellert.kriptan.ui.navigation

sealed interface Route {
    data object CoinList : Route
    data object Favorites : Route
    data class CoinDetail(val coinId: String) : Route
}

// Routes are saved as strings, so the back stack survives a tablet rotation or process recreation.
fun Route.toSavedString(): String = when (this) {
    Route.CoinList -> "list"
    Route.Favorites -> "favorites"
    is Route.CoinDetail -> "detail:$coinId"
}

fun routeFromSavedString(value: String): Route = when {
    value == "favorites" -> Route.Favorites
    value.startsWith("detail:") -> Route.CoinDetail(value.removePrefix("detail:"))
    else -> Route.CoinList
}
