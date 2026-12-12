package com.ellert.kriptan.ui.favorites

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarDuration
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import com.ellert.kriptan.domain.Coin
import com.ellert.kriptan.ui.common.CoinRow
import com.ellert.kriptan.ui.theme.Dimens
import kriptan.shared.generated.resources.Res
import kriptan.shared.generated.resources.back
import kriptan.shared.generated.resources.export_failed
import kriptan.shared.generated.resources.export_favorites
import kriptan.shared.generated.resources.export_saved
import kriptan.shared.generated.resources.favorites
import kriptan.shared.generated.resources.favorites_empty
import kriptan.shared.generated.resources.ic_arrow_back
import kriptan.shared.generated.resources.ic_download
import org.jetbrains.compose.resources.painterResource
import org.jetbrains.compose.resources.stringResource

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun FavoritesScreen(
    favorites: List<Coin>,
    exportResult: ExportResult?,
    onBack: () -> Unit,
    onCoinClick: (String) -> Unit,
    onExport: () -> Unit,
    onExportResultShown: () -> Unit,
) {
    val snackbarHostState = remember { SnackbarHostState() }
    val exportMessage = when (exportResult) {
        is ExportResult.Saved -> stringResource(Res.string.export_saved, exportResult.path)
        ExportResult.Failed -> stringResource(Res.string.export_failed)
        null -> null
    }
    LaunchedEffect(exportMessage) {
        if (exportMessage != null) {
            snackbarHostState.showSnackbar(
                message = exportMessage,
                withDismissAction = true,
                duration = SnackbarDuration.Long,
            )
            onExportResultShown()
        }
    }
    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text(stringResource(Res.string.favorites), fontWeight = FontWeight.Bold) },
                navigationIcon = {
                    IconButton(onClick = onBack) {
                        Icon(painterResource(Res.drawable.ic_arrow_back), stringResource(Res.string.back))
                    }
                },
                actions = {
                    IconButton(onClick = onExport, enabled = favorites.isNotEmpty()) {
                        Icon(painterResource(Res.drawable.ic_download), stringResource(Res.string.export_favorites))
                    }
                },
            )
        },
        snackbarHost = { SnackbarHost(snackbarHostState) },
    ) { padding ->
        if (favorites.isEmpty()) {
            Box(modifier = Modifier.fillMaxSize().padding(padding), contentAlignment = Alignment.Center) {
                Text(
                    text = stringResource(Res.string.favorites_empty),
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    textAlign = TextAlign.Center,
                    modifier = Modifier.padding(Dimens.SpacingLarge),
                )
            }
        } else {
            LazyColumn(modifier = Modifier.fillMaxSize().padding(padding)) {
                items(favorites, key = { it.id }) { coin ->
                    CoinRow(coin = coin, onClick = { onCoinClick(coin.id) })
                }
            }
        }
    }
}
