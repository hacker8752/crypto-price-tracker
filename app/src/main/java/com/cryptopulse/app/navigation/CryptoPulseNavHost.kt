package com.cryptopulse.app.navigation

import androidx.compose.animation.AnimatedContentTransitionScope
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.Search
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material.icons.filled.Star
import androidx.compose.material.icons.outlined.Home
import androidx.compose.material.icons.outlined.Search
import androidx.compose.material.icons.outlined.Settings
import androidx.compose.material.icons.outlined.StarOutline
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.unit.dp
import androidx.navigation.NavDestination.Companion.hasRoute
import androidx.navigation.NavDestination.Companion.hierarchy
import androidx.navigation.NavGraph.Companion.findStartDestination
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import androidx.navigation.toRoute
import com.cryptopulse.app.presentation.coin.CoinDetailScreen
import com.cryptopulse.app.presentation.home.HomeScreen
import com.cryptopulse.app.presentation.search.SearchScreen
import com.cryptopulse.app.presentation.settings.SettingsScreen
import com.cryptopulse.app.presentation.watchlist.WatchlistScreen

/**
 * Bottom navigation items — only the 4 main tabs.
 * CoinDetail is a push destination (no bottom nav item).
 */
private data class BottomNavItem(
    val label: String,
    val selectedIcon: ImageVector,
    val unselectedIcon: ImageVector,
    val route: Screen,
)

private val bottomNavItems = listOf(
    BottomNavItem("Home", Icons.Filled.Home, Icons.Outlined.Home, Screen.Home),
    BottomNavItem("Search", Icons.Filled.Search, Icons.Outlined.Search, Screen.Search),
    BottomNavItem("Watchlist", Icons.Filled.Star, Icons.Outlined.StarOutline, Screen.Watchlist),
    BottomNavItem("Settings", Icons.Filled.Settings, Icons.Outlined.Settings, Screen.Settings),
)

private const val NAV_ANIMATION_DURATION = 300

@Composable
fun CryptoPulseNavHost() {
    val navController = rememberNavController()
    val navBackStackEntry by navController.currentBackStackEntryAsState()
    val currentDestination = navBackStackEntry?.destination

    // Hide bottom bar on CoinDetail screen for immersive detail experience
    val showBottomBar = currentDestination?.hasRoute<Screen.CoinDetail>() != true

    Scaffold(
        bottomBar = {
            if (showBottomBar) {
                NavigationBar {
                    bottomNavItems.forEach { item ->
                        val selected = currentDestination?.hierarchy?.any {
                            it.hasRoute(item.route::class)
                        } == true

                        NavigationBarItem(
                            selected = selected,
                            onClick = {
                                navController.navigate(item.route) {
                                    popUpTo(navController.graph.findStartDestination().id) {
                                        saveState = true
                                    }
                                    launchSingleTop = true
                                    restoreState = true
                                }
                            },
                            icon = {
                                Icon(
                                    imageVector = if (selected) item.selectedIcon else item.unselectedIcon,
                                    contentDescription = item.label
                                )
                            },
                            label = { Text(item.label) }
                        )
                    }
                }
            }
        }
    ) { innerPadding ->
        NavHost(
            navController = navController,
            startDestination = Screen.Home,
            modifier = Modifier.padding(bottom = innerPadding.calculateBottomPadding()),
            enterTransition = {
                fadeIn(animationSpec = tween(NAV_ANIMATION_DURATION)) +
                    slideIntoContainer(
                        towards = AnimatedContentTransitionScope.SlideDirection.Start,
                        animationSpec = tween(NAV_ANIMATION_DURATION)
                    )
            },
            exitTransition = {
                fadeOut(animationSpec = tween(NAV_ANIMATION_DURATION)) +
                    slideOutOfContainer(
                        towards = AnimatedContentTransitionScope.SlideDirection.Start,
                        animationSpec = tween(NAV_ANIMATION_DURATION)
                    )
            },
            popEnterTransition = {
                fadeIn(animationSpec = tween(NAV_ANIMATION_DURATION)) +
                    slideIntoContainer(
                        towards = AnimatedContentTransitionScope.SlideDirection.End,
                        animationSpec = tween(NAV_ANIMATION_DURATION)
                    )
            },
            popExitTransition = {
                fadeOut(animationSpec = tween(NAV_ANIMATION_DURATION)) +
                    slideOutOfContainer(
                        towards = AnimatedContentTransitionScope.SlideDirection.End,
                        animationSpec = tween(NAV_ANIMATION_DURATION)
                    )
            }
        ) {
            composable<Screen.Home> {
                HomeScreen(
                    onNavigateToCoin = { coinId ->
                        navController.navigate(Screen.CoinDetail(coinId))
                    },
                    onNavigateToSearch = {
                        navController.navigate(Screen.Search) {
                            popUpTo(navController.graph.findStartDestination().id) {
                                saveState = true
                            }
                            launchSingleTop = true
                            restoreState = true
                        }
                    },
                    onNavigateToSettings = {
                        navController.navigate(Screen.Settings) {
                            popUpTo(navController.graph.findStartDestination().id) {
                                saveState = true
                            }
                            launchSingleTop = true
                            restoreState = true
                        }
                    }
                )
            }

            composable<Screen.Search> {
                SearchScreen(
                    onNavigateToCoin = { coinId ->
                        navController.navigate(Screen.CoinDetail(coinId))
                    }
                )
            }

            composable<Screen.Watchlist> {
                WatchlistScreen(
                    onNavigateToCoin = { coinId ->
                        navController.navigate(Screen.CoinDetail(coinId))
                    }
                )
            }

            composable<Screen.CoinDetail> { backStackEntry ->
                CoinDetailScreen(
                    onNavigateBack = { navController.popBackStack() }
                )
            }

            composable<Screen.Settings> {
                SettingsScreen()
            }
        }
    }
}
