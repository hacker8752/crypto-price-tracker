package com.cryptopulse.app.presentation.watchlist

import androidx.compose.animation.animateColorAsState
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.outlined.StarOutline
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.SwipeToDismissBox
import androidx.compose.material3.SwipeToDismissBoxValue
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.pulltorefresh.PullToRefreshBox
import androidx.compose.material3.rememberSwipeToDismissBoxState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.cryptopulse.app.presentation.components.CoinListItem
import com.cryptopulse.app.presentation.components.EmptyStateView
import com.cryptopulse.app.presentation.components.ErrorStateView
import com.cryptopulse.app.presentation.components.HomeLoadingSkeleton
import com.cryptopulse.app.presentation.components.previewBitcoin
import com.cryptopulse.app.presentation.components.previewEthereum
import com.cryptopulse.app.presentation.theme.CryptoPulseTheme
import com.cryptopulse.app.presentation.theme.LossRed
import kotlinx.coroutines.launch

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun WatchlistScreen(
    onNavigateToCoin: (String) -> Unit = {},
    viewModel: WatchlistViewModel = hiltViewModel(),
) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()
    val snackbarHostState = remember { SnackbarHostState() }
    val scope = rememberCoroutineScope()

    Scaffold(
        topBar = {
            TopAppBar(
                title = {
                    Text(
                        text = "Watchlist",
                        style = MaterialTheme.typography.titleLarge,
                        fontWeight = FontWeight.Bold,
                    )
                }
            )
        },
        snackbarHost = { SnackbarHost(snackbarHostState) },
    ) { innerPadding ->
        Box(modifier = Modifier.padding(innerPadding)) {
            when (val state = uiState) {
                is WatchlistUiState.Loading -> {
                    HomeLoadingSkeleton()
                }

                is WatchlistUiState.Empty -> {
                    EmptyStateView(
                        icon = Icons.Outlined.StarOutline,
                        title = "Your watchlist is empty",
                        message = "Search for coins and add them to your watchlist",
                        modifier = Modifier.fillMaxSize(),
                    )
                }

                is WatchlistUiState.Success -> {
                    PullToRefreshBox(
                        isRefreshing = state.isRefreshing,
                        onRefresh = viewModel::refresh,
                    ) {
                        LazyColumn(modifier = Modifier.fillMaxSize()) {
                            items(
                                items = state.coins,
                                key = { it.id },
                            ) { coin ->
                                val dismissState = rememberSwipeToDismissBoxState(
                                    confirmValueChange = { value ->
                                        if (value == SwipeToDismissBoxValue.EndToStart) {
                                            viewModel.removeFromWatchlist(coin.id)
                                            scope.launch {
                                                snackbarHostState.showSnackbar(
                                                    "${coin.name} removed from watchlist"
                                                )
                                            }
                                            true
                                        } else false
                                    }
                                )

                                SwipeToDismissBox(
                                    state = dismissState,
                                    backgroundContent = {
                                        val color by animateColorAsState(
                                            targetValue = when (dismissState.targetValue) {
                                                SwipeToDismissBoxValue.EndToStart -> LossRed.copy(alpha = 0.2f)
                                                else -> Color.Transparent
                                            },
                                            label = "dismiss_bg"
                                        )
                                        Box(
                                            modifier = Modifier
                                                .fillMaxSize()
                                                .background(color)
                                                .padding(end = 24.dp),
                                            contentAlignment = Alignment.CenterEnd,
                                        ) {
                                            Icon(
                                                Icons.Filled.Delete,
                                                contentDescription = "Remove from watchlist",
                                                tint = LossRed,
                                            )
                                        }
                                    },
                                    enableDismissFromStartToEnd = false,
                                ) {
                                    CoinListItem(
                                        asset = coin,
                                        onClick = { onNavigateToCoin(coin.id) },
                                    )
                                }
                                HorizontalDivider(
                                    modifier = Modifier.padding(horizontal = 16.dp),
                                    color = MaterialTheme.colorScheme.outlineVariant,
                                )
                            }
                        }
                    }
                }

                is WatchlistUiState.Error -> {
                    ErrorStateView(
                        error = state.error,
                        onRetry = viewModel::refresh,
                        modifier = Modifier.fillMaxSize(),
                    )
                }
            }
        }
    }
}

@Preview(showBackground = true)
@Composable
private fun WatchlistSuccessPreview() {
    CryptoPulseTheme {
        val mockState = WatchlistUiState.Success(
            coins = listOf(previewBitcoin, previewEthereum),
        )
        // Preview only — cannot use hiltViewModel
    }
}

@Preview(showBackground = true)
@Composable
private fun WatchlistEmptyPreview() {
    CryptoPulseTheme {
        EmptyStateView(
            icon = Icons.Outlined.StarOutline,
            title = "Your watchlist is empty",
            message = "Search for coins and add them to your watchlist",
            modifier = Modifier.fillMaxSize(),
        )
    }
}
