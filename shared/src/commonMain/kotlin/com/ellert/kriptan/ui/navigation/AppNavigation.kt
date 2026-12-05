package com.ellert.kriptan.ui.navigation

import androidx.compose.animation.slideInHorizontally
import androidx.compose.animation.slideOutHorizontally
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.key
import androidx.compose.runtime.remember
import androidx.compose.runtime.snapshots.SnapshotStateList
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.lifecycle.ViewModelStore
import androidx.lifecycle.ViewModelStoreOwner
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.LocalViewModelStoreOwner
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.lifecycle.viewmodel.navigation3.rememberViewModelStoreNavEntryDecorator
import androidx.navigation3.runtime.entryProvider
import androidx.navigation3.runtime.rememberSaveableStateHolderNavEntryDecorator
import androidx.navigation3.ui.NavDisplay
import com.ellert.kriptan.domain.CoinRepository
import com.ellert.kriptan.domain.FavoritesRepository
import com.ellert.kriptan.ui.detail.CoinDetailScreen
import com.ellert.kriptan.ui.detail.CoinDetailViewModel
import com.ellert.kriptan.ui.favorites.FavoritesScreen
import com.ellert.kriptan.ui.list.CoinListScreen
import com.ellert.kriptan.ui.list.CoinListViewModel

// Below this width the detail screen replaces the list; above it both are visible.
private val WideLayoutMinWidth = 840.dp

@Composable
fun AppNavigation(
    backStack: SnapshotStateList<Route>,
    repository: CoinRepository,
    favoritesRepository: FavoritesRepository,
    isDarkTheme: Boolean,
    onToggleTheme: () -> Unit,
    onToggleLanguage: () -> Unit,
) {
    BoxWithConstraints(modifier = Modifier.fillMaxSize()) {
        if (maxWidth >= WideLayoutMinWidth) {
            WideContent(
                backStack = backStack,
                repository = repository,
                favoritesRepository = favoritesRepository,
                isDarkTheme = isDarkTheme,
                onToggleTheme = onToggleTheme,
                onToggleLanguage = onToggleLanguage,
            )
        } else {
            NarrowContent(
                backStack = backStack,
                repository = repository,
                favoritesRepository = favoritesRepository,
                isDarkTheme = isDarkTheme,
                onToggleTheme = onToggleTheme,
                onToggleLanguage = onToggleLanguage,
            )
        }
    }
}

@Composable
private fun NarrowContent(
    backStack: SnapshotStateList<Route>,
    repository: CoinRepository,
    favoritesRepository: FavoritesRepository,
    isDarkTheme: Boolean,
    onToggleTheme: () -> Unit,
    onToggleLanguage: () -> Unit,
) {
    NavDisplay(
        backStack = backStack,
        onBack = { backStack.removeLastOrNull() },
        // Each entry gets its own ViewModelStore, cleared when the entry leaves the back stack.
        entryDecorators = listOf(
            rememberSaveableStateHolderNavEntryDecorator(),
            rememberViewModelStoreNavEntryDecorator(),
        ),
        transitionSpec = {
            slideInHorizontally { width -> width } togetherWith slideOutHorizontally { width -> -width / 3 }
        },
        popTransitionSpec = {
            slideInHorizontally { width -> -width / 3 } togetherWith slideOutHorizontally { width -> width }
        },
        predictivePopTransitionSpec = {
            slideInHorizontally { width -> -width / 3 } togetherWith slideOutHorizontally { width -> width }
        },
        entryProvider = entryProvider {
            entry<Route.CoinList> {
                val listViewModel = viewModel { CoinListViewModel(repository) }
                val state by listViewModel.state.collectAsStateWithLifecycle()
                CoinListScreen(
                    state = state,
                    isDarkTheme = isDarkTheme,
                    onSearchQueryChange = listViewModel::onSearchQueryChange,
                    onCoinClick = { coinId -> backStack.add(Route.CoinDetail(coinId)) },
                    onLoadMore = listViewModel::onLoadMore,
                    onRetry = listViewModel::onRetry,
                    onOpenFavorites = { backStack.add(Route.Favorites) },
                    onToggleTheme = onToggleTheme,
                    onToggleLanguage = onToggleLanguage,
                )
            }
            entry<Route.Favorites> {
                val favorites by favoritesRepository.favorites.collectAsStateWithLifecycle()
                FavoritesScreen(
                    favorites = favorites,
                    onBack = { backStack.removeLastOrNull() },
                    onCoinClick = { coinId -> backStack.add(Route.CoinDetail(coinId)) },
                )
            }
            entry<Route.CoinDetail> { route ->
                val detailViewModel = viewModel {
                    CoinDetailViewModel(route.coinId, repository, favoritesRepository)
                }
                val state by detailViewModel.state.collectAsStateWithLifecycle()
                val isFavorite by detailViewModel.isFavorite.collectAsStateWithLifecycle()
                CoinDetailScreen(
                    state = state,
                    isFavorite = isFavorite,
                    onToggleFavorite = detailViewModel::onToggleFavorite,
                    onBack = { backStack.removeLastOrNull() },
                    onRetry = detailViewModel::onRetry,
                )
            }
        },
    )
}

@Composable
private fun WideContent(
    backStack: SnapshotStateList<Route>,
    repository: CoinRepository,
    favoritesRepository: FavoritesRepository,
    isDarkTheme: Boolean,
    onToggleTheme: () -> Unit,
    onToggleLanguage: () -> Unit,
) {
    // There is no NavDisplay in this layout, so the system back button is handled here.
    SystemBackHandler(enabled = backStack.size > 1) { backStack.removeLastOrNull() }
    val owner = remember { PaneViewModelStoreOwner() }
    DisposableEffect(owner) { onDispose { owner.viewModelStore.clear() } }
    CompositionLocalProvider(LocalViewModelStoreOwner provides owner) {
        val listViewModel = viewModel { CoinListViewModel(repository) }
        val listState by listViewModel.state.collectAsStateWithLifecycle()
        val favorites by favoritesRepository.favorites.collectAsStateWithLifecycle()
        val contentRoute = backStack.lastOrNull { it is Route.CoinList || it is Route.Favorites } ?: Route.CoinList
        val detailRoute = backStack.lastOrNull() as? Route.CoinDetail
        val openDetail: (String) -> Unit = { coinId ->
            val route = Route.CoinDetail(coinId)
            if (detailRoute == null) {
                backStack.add(route)
            } else {
                backStack[backStack.lastIndex] = route
            }
        }

        Row(modifier = Modifier.fillMaxSize()) {
            Box(modifier = Modifier.weight(1f)) {
                when (contentRoute) {
                    is Route.CoinList -> CoinListScreen(
                        state = listState,
                        isDarkTheme = isDarkTheme,
                        onSearchQueryChange = listViewModel::onSearchQueryChange,
                        onCoinClick = openDetail,
                        onLoadMore = listViewModel::onLoadMore,
                        onRetry = listViewModel::onRetry,
                        onOpenFavorites = {
                            backStack.removeAll { it is Route.CoinDetail }
                            if (backStack.lastOrNull() !is Route.Favorites) backStack.add(Route.Favorites)
                        },
                        onToggleTheme = onToggleTheme,
                        onToggleLanguage = onToggleLanguage,
                    )
                    is Route.Favorites -> FavoritesScreen(
                        favorites = favorites,
                        onBack = { backStack.removeAll { it is Route.Favorites || it is Route.CoinDetail } },
                        onCoinClick = openDetail,
                    )
                    else -> Unit
                }
            }
            if (detailRoute != null) {
                Box(modifier = Modifier.weight(1f)) {
                    key(detailRoute.coinId) {
                        val detailViewModel = viewModel(key = "detail:${detailRoute.coinId}") {
                            CoinDetailViewModel(detailRoute.coinId, repository, favoritesRepository)
                        }
                        val state by detailViewModel.state.collectAsStateWithLifecycle()
                        val isFavorite by detailViewModel.isFavorite.collectAsStateWithLifecycle()
                        CoinDetailScreen(
                            state = state,
                            isFavorite = isFavorite,
                            onToggleFavorite = detailViewModel::onToggleFavorite,
                            onBack = { backStack.removeLastOrNull() },
                            onRetry = detailViewModel::onRetry,
                        )
                    }
                }
            }
        }
    }
}

private class PaneViewModelStoreOwner : ViewModelStoreOwner {
    override val viewModelStore: ViewModelStore = ViewModelStore()
}
