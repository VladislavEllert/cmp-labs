package com.ellert.kriptan

import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.key
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.listSaver
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.runtime.snapshots.SnapshotStateList
import androidx.compose.runtime.toMutableStateList
import com.ellert.kriptan.data.CachedCoinRepository
import com.ellert.kriptan.data.NetworkCoinRepository
import com.ellert.kriptan.data.StoredFavoritesRepository
import com.ellert.kriptan.data.export.FileExporter
import com.ellert.kriptan.data.network.CoinGeckoApi
import com.ellert.kriptan.data.network.createHttpClient
import com.ellert.kriptan.data.storage.KeyValueStore
import com.ellert.kriptan.ui.locale.LocalAppLocale
import com.ellert.kriptan.ui.navigation.AppNavigation
import com.ellert.kriptan.ui.navigation.Route
import com.ellert.kriptan.ui.navigation.routeFromSavedString
import com.ellert.kriptan.ui.navigation.toSavedString
import com.ellert.kriptan.ui.theme.KriptanTheme

private const val THEME_KEY = "settings.theme.dark"
private const val LANGUAGE_KEY = "settings.language"

private val BackStackSaver = listSaver<SnapshotStateList<Route>, String>(
    save = { stack -> stack.map { it.toSavedString() } },
    restore = { saved -> saved.map { routeFromSavedString(it) }.toMutableStateList() },
)

@Composable
fun App(storage: KeyValueStore, fileExporter: FileExporter) {
    // One client for the whole app: its connection pool is reused by every request.
    val httpClient = remember { createHttpClient(BuildKonfig.COINGECKO_BASE_URL) }
    DisposableEffect(httpClient) { onDispose { httpClient.close() } }
    val repository = remember(storage) {
        CachedCoinRepository(NetworkCoinRepository(CoinGeckoApi(httpClient)), storage)
    }
    val favoritesRepository = remember(storage, fileExporter) {
        StoredFavoritesRepository(storage, fileExporter)
    }
    val backStack = rememberSaveable(saver = BackStackSaver) {
        mutableStateListOf<Route>(Route.CoinList)
    }
    var isDarkTheme by remember(storage) {
        mutableStateOf(storage.getString(THEME_KEY)?.toBooleanStrictOrNull() ?: true)
    }
    var language by remember(storage) { mutableStateOf(storage.getString(LANGUAGE_KEY) ?: "ru") }

    CompositionLocalProvider(LocalAppLocale provides language) {
        // Resources read the locale once per composition, so a new language needs a fresh subtree.
        key(language) {
            KriptanTheme(darkTheme = isDarkTheme) {
                AppNavigation(
                    backStack = backStack,
                    repository = repository,
                    favoritesRepository = favoritesRepository,
                    isDarkTheme = isDarkTheme,
                    onToggleTheme = {
                        isDarkTheme = !isDarkTheme
                        storage.putString(THEME_KEY, isDarkTheme.toString())
                    },
                    onToggleLanguage = {
                        language = if (language == "ru") "en" else "ru"
                        storage.putString(LANGUAGE_KEY, language)
                    },
                )
            }
        }
    }
}
