package com.ellert.kriptan.ui.navigation

import androidx.compose.animation.slideInHorizontally
import androidx.compose.animation.slideOutHorizontally
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.adaptive.ExperimentalMaterial3AdaptiveApi
import androidx.compose.material3.adaptive.currentWindowAdaptiveInfoV2
import androidx.compose.material3.adaptive.layout.calculatePaneScaffoldDirective
import androidx.compose.material3.adaptive.navigation.BackNavigationBehavior
import androidx.compose.material3.adaptive.navigation3.ListDetailSceneStrategy
import androidx.compose.material3.adaptive.navigation3.rememberListDetailSceneStrategy
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.snapshots.SnapshotStateList
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.lifecycle.compose.collectAsStateWithLifecycle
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
import com.ellert.kriptan.ui.favorites.FavoritesViewModel
import com.ellert.kriptan.ui.list.CoinListScreen
import com.ellert.kriptan.ui.list.CoinListViewModel
import kriptan.shared.generated.resources.Res
import kriptan.shared.generated.resources.select_coin
import org.jetbrains.compose.resources.stringResource

private const val MAX_PANES = 2

@OptIn(ExperimentalMaterial3AdaptiveApi::class)
@Composable
fun AppNavigation(
    backStack: SnapshotStateList<Route>,
    repository: CoinRepository,
    favoritesRepository: FavoritesRepository,
    isDarkTheme: Boolean,
    onToggleTheme: () -> Unit,
    onToggleLanguage: () -> Unit,
) {
    // Two panes from 840 dp. Without the limit a very wide window would get an empty third pane.
    val directive = calculatePaneScaffoldDirective(currentWindowAdaptiveInfoV2()).let {
        it.copy(maxHorizontalPartitions = minOf(it.maxHorizontalPartitions, MAX_PANES))
    }
    // In a narrow window the strategy steps aside and NavDisplay shows one entry at a time.
    val listDetailStrategy = rememberListDetailSceneStrategy<Route>(
        backNavigationBehavior = BackNavigationBehavior.PopLatest,
        directive = directive,
    )
    NavDisplay(
        backStack = backStack,
        // Seen between the panes and during transitions.
        modifier = Modifier.background(MaterialTheme.colorScheme.background),
        onBack = { backStack.removeLastOrNull() },
        sceneStrategies = listOf(listDetailStrategy),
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
            entry<Route.CoinList>(
                metadata = ListDetailSceneStrategy.listPane(detailPlaceholder = { SelectCoinPlaceholder() }),
            ) {
                val listViewModel = viewModel { CoinListViewModel(repository) }
                val state by listViewModel.state.collectAsStateWithLifecycle()
                CoinListScreen(
                    state = state,
                    isDarkTheme = isDarkTheme,
                    onSearchQueryChange = listViewModel::onSearchQueryChange,
                    onCoinClick = backStack::openDetail,
                    onLoadMore = listViewModel::onLoadMore,
                    onRetry = listViewModel::onRetry,
                    onOpenFavorites = backStack::openFavorites,
                    onToggleTheme = onToggleTheme,
                    onToggleLanguage = onToggleLanguage,
                )
            }
            entry<Route.Favorites>(
                metadata = ListDetailSceneStrategy.listPane(detailPlaceholder = { SelectCoinPlaceholder() }),
            ) {
                val favoritesViewModel = viewModel { FavoritesViewModel(favoritesRepository) }
                val favorites by favoritesViewModel.favorites.collectAsStateWithLifecycle()
                val exportResult by favoritesViewModel.exportResult.collectAsStateWithLifecycle()
                FavoritesScreen(
                    favorites = favorites,
                    exportResult = exportResult,
                    onBack = backStack::closeFavorites,
                    onCoinClick = backStack::openDetail,
                    onExport = favoritesViewModel::onExport,
                    onExportResultShown = favoritesViewModel::onExportResultShown,
                )
            }
            entry<Route.CoinDetail>(metadata = ListDetailSceneStrategy.detailPane()) { route ->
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

// With two panes the list stays clickable, so another coin replaces the open one.
private fun SnapshotStateList<Route>.openDetail(coinId: String) {
    val route = Route.CoinDetail(coinId)
    if (lastOrNull() is Route.CoinDetail) this[lastIndex] = route else add(route)
}

private fun SnapshotStateList<Route>.openFavorites() {
    removeAll { it is Route.CoinDetail }
    add(Route.Favorites)
}

// With two panes a coin can be open next to the favorites, it closes together with them.
private fun SnapshotStateList<Route>.closeFavorites() {
    removeAll { it is Route.Favorites || it is Route.CoinDetail }
}

@Composable
private fun SelectCoinPlaceholder() {
    Surface(modifier = Modifier.fillMaxSize()) {
        Box(contentAlignment = Alignment.Center) {
            Text(stringResource(Res.string.select_coin), color = MaterialTheme.colorScheme.onSurfaceVariant)
        }
    }
}
