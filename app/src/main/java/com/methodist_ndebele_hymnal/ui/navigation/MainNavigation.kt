package com.methodist_ndebele_hymnal.ui.navigation

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.slideInVertically
import androidx.compose.animation.slideOutVertically
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Favorite
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material.icons.outlined.FavoriteBorder
import androidx.compose.material.icons.outlined.Home
import androidx.compose.material.icons.outlined.Settings
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.NavigationBarItemDefaults
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.testTag
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavGraph.Companion.findStartDestination
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import androidx.navigation.navArgument
import com.methodist_ndebele_hymnal.ui.screens.FavoritesScreen
import com.methodist_ndebele_hymnal.ui.screens.HomeScreen
import com.methodist_ndebele_hymnal.ui.screens.HymnDetailScreen
import com.methodist_ndebele_hymnal.ui.screens.MoreSettingsScreen
import com.methodist_ndebele_hymnal.ui.screens.SplashScreen
import com.methodist_ndebele_hymnal.ui.viewmodel.HymnViewModel

sealed class Screen(
    val route: String,
    val title: String,
    val selectedIcon: ImageVector,
    val unselectedIcon: ImageVector
) {
    data object Splash : Screen(
        route = "splash",
        title = "Splash",
        selectedIcon = Icons.Filled.Home,
        unselectedIcon = Icons.Outlined.Home
    )

    data object Home : Screen(
        route = "home",
        title = "Hymns",
        selectedIcon = Icons.Filled.Home,
        unselectedIcon = Icons.Outlined.Home
    )

    data object Favorites : Screen(
        route = "favorites",
        title = "Favorites",
        selectedIcon = Icons.Filled.Favorite,
        unselectedIcon = Icons.Outlined.FavoriteBorder
    )

    data object Settings : Screen(
        route = "settings",
        title = "Settings",
        selectedIcon = Icons.Filled.Settings,
        unselectedIcon = Icons.Outlined.Settings
    )

    data object HymnDetail : Screen(
        route = "hymn_detail/{collectionId}/{hymnNumber}",
        title = "Hymn Detail",
        selectedIcon = Icons.Filled.Home,
        unselectedIcon = Icons.Outlined.Home
    ) {
        fun createRoute(collectionId: String, hymnNumber: Int): String =
            "hymn_detail/$collectionId/$hymnNumber"
    }
}

val bottomNavItems = listOf(
    Screen.Home,
    Screen.Favorites,
    Screen.Settings
)

@Composable
fun MainApp(
    viewModel: HymnViewModel = viewModel()
) {
    val navController = rememberNavController()
    val navBackStackEntry by navController.currentBackStackEntryAsState()
    val currentRoute = navBackStackEntry?.destination?.route
    val activeCollectionId by viewModel.activeCollectionId.collectAsStateWithLifecycle()

    val isTopLevelDestination = currentRoute in bottomNavItems.map { it.route }

    Scaffold(
        modifier = Modifier.fillMaxSize(),
        bottomBar = {
            AnimatedVisibility(
                visible = isTopLevelDestination,
                enter = slideInVertically(initialOffsetY = { it }),
                exit = slideOutVertically(targetOffsetY = { it })
            ) {
                NavigationBar(
                    containerColor = MaterialTheme.colorScheme.surface,
                    contentColor = MaterialTheme.colorScheme.onSurface,
                    modifier = Modifier.testTag("bottom_navigation_bar")
                ) {
                    bottomNavItems.forEach { screen ->
                        val selected = currentRoute == screen.route
                        NavigationBarItem(
                            selected = selected,
                            onClick = {
                                if (currentRoute != screen.route) {
                                    navController.navigate(screen.route) {
                                        popUpTo(navController.graph.findStartDestination().id) {
                                            saveState = true
                                        }
                                        launchSingleTop = true
                                        restoreState = true
                                    }
                                }
                            },
                            icon = {
                                Icon(
                                    imageVector = if (selected) screen.selectedIcon else screen.unselectedIcon,
                                    contentDescription = screen.title
                                )
                            },
                            label = { Text(screen.title) },
                            colors = NavigationBarItemDefaults.colors(
                                selectedIconColor = MaterialTheme.colorScheme.primary,
                                selectedTextColor = MaterialTheme.colorScheme.primary,
                                indicatorColor = MaterialTheme.colorScheme.primaryContainer
                            ),
                            modifier = Modifier.testTag("nav_item_${screen.route}")
                        )
                    }
                }
            }
        }
    ) { innerPadding ->
        NavHost(
            navController = navController,
            startDestination = Screen.Splash.route,
            modifier = Modifier.padding(innerPadding)
        ) {
            composable(Screen.Splash.route) {
                SplashScreen(
                    onSplashFinished = {
                        navController.navigate(Screen.Home.route) {
                            popUpTo(Screen.Splash.route) {
                                inclusive = true
                            }
                        }
                    }
                )
            }

            composable(Screen.Home.route) {
                HomeScreen(
                    viewModel = viewModel,
                    onNavigateToHymn = { hymnNumber ->
                        navController.navigate(Screen.HymnDetail.createRoute(activeCollectionId, hymnNumber))
                    }
                )
            }

            composable(Screen.Favorites.route) {
                FavoritesScreen(
                    viewModel = viewModel,
                    onNavigateToHymn = { hymnNumber ->
                        navController.navigate(Screen.HymnDetail.createRoute(activeCollectionId, hymnNumber))
                    }
                )
            }

            composable(Screen.Settings.route) {
                MoreSettingsScreen(
                    viewModel = viewModel
                )
            }

            composable(
                route = Screen.HymnDetail.route,
                arguments = listOf(
                    navArgument("collectionId") {
                        type = NavType.StringType
                        defaultValue = "ndebele"
                    },
                    navArgument("hymnNumber") {
                        type = NavType.IntType
                        defaultValue = 1
                    }
                )
            ) { backStackEntry ->
                val collectionIdArg = backStackEntry.arguments?.getString("collectionId") ?: "ndebele"
                val hymnNumber = backStackEntry.arguments?.getInt("hymnNumber") ?: 1
                HymnDetailScreen(
                    hymnNumber = hymnNumber,
                    collectionId = collectionIdArg,
                    viewModel = viewModel,
                    onBack = { navController.popBackStack() },
                    onNavigateToHymn = { newHymnNumber ->
                        navController.navigate(Screen.HymnDetail.createRoute(collectionIdArg, newHymnNumber)) {
                            popUpTo(Screen.Home.route)
                        }
                    }
                )
            }
        }
    }
}
