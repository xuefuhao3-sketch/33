package com.example

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.SystemBarStyle
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.GpsFixed
import androidx.compose.material.icons.filled.Map
import androidx.compose.material.icons.filled.Shield
import androidx.compose.material.icons.outlined.GpsFixed
import androidx.compose.material.icons.outlined.Map
import androidx.compose.material.icons.outlined.Shield
import androidx.compose.material3.Icon
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.NavigationBarItemDefaults
import androidx.compose.material3.NavigationRail
import androidx.compose.material3.NavigationRailItem
import androidx.compose.material3.NavigationRailItemDefaults
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavDestination.Companion.hierarchy
import androidx.navigation.NavGraph.Companion.findStartDestination
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import com.example.ui.LineupViewModel
import com.example.ui.screens.LineupGuideScreen
import com.example.ui.screens.MapSectorExplorerScreen
import com.example.ui.screens.OperatorMechanicsScreen
import com.example.ui.theme.DeltaTacTheme
import com.example.ui.theme.TacEmerald
import com.example.ui.theme.TacEmeraldContainer
import com.example.ui.theme.TacObsidian
import com.example.ui.theme.TacObsidianSurface
import com.example.ui.theme.TacTextMuted
import com.example.ui.theme.TacTextPrimary

private sealed class LineupRoute(
    val route: String,
    val labelRes: Int,
    val selectedIcon: ImageVector,
    val unselectedIcon: ImageVector
) {
    data object Lineups : LineupRoute(
        route = "lineups",
        labelRes = R.string.nav_lineups,
        selectedIcon = Icons.Filled.GpsFixed,
        unselectedIcon = Icons.Outlined.GpsFixed
    )
    data object MapExplorer : LineupRoute(
        route = "map_explorer",
        labelRes = R.string.nav_map_explorer,
        selectedIcon = Icons.Filled.Map,
        unselectedIcon = Icons.Outlined.Map
    )
    data object Operators : LineupRoute(
        route = "operators",
        labelRes = R.string.nav_operators,
        selectedIcon = Icons.Filled.Shield,
        unselectedIcon = Icons.Outlined.Shield
    )
}

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge(
            statusBarStyle = SystemBarStyle.dark(android.graphics.Color.TRANSPARENT),
            navigationBarStyle = SystemBarStyle.dark(android.graphics.Color.TRANSPARENT)
        )
        setContent {
            DeltaTacTheme {
                DeltaLineupApp()
            }
        }
    }
}

@Composable
fun DeltaLineupApp(
    viewModel: LineupViewModel = viewModel()
) {
    val navController = rememberNavController()
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()

    val routes = listOf(
        LineupRoute.Lineups,
        LineupRoute.MapExplorer,
        LineupRoute.Operators
    )
    val navBackStackEntry by navController.currentBackStackEntryAsState()
    val currentDestination = navBackStackEntry?.destination

    val navigateToRoute: (String) -> Unit = { route ->
        navController.navigate(route) {
            popUpTo(navController.graph.findStartDestination().id) {
                saveState = true
            }
            launchSingleTop = true
            restoreState = true
        }
    }

    BoxWithConstraints(modifier = Modifier.fillMaxSize()) {
        val useNavRail = maxWidth >= 720.dp

        Scaffold(
            containerColor = TacObsidian,
            contentWindowInsets = WindowInsets.safeDrawing,
            bottomBar = {
                if (!useNavRail) {
                    NavigationBar(
                        containerColor = TacObsidianSurface,
                        contentColor = TacTextPrimary
                    ) {
                        routes.forEach { dest ->
                            val selected = currentDestination?.hierarchy?.any { it.route == dest.route } == true
                            NavigationBarItem(
                                selected = selected,
                                onClick = { navigateToRoute(dest.route) },
                                icon = {
                                    Icon(
                                        imageVector = if (selected) dest.selectedIcon else dest.unselectedIcon,
                                        contentDescription = stringResource(dest.labelRes)
                                    )
                                },
                                label = { Text(stringResource(dest.labelRes)) },
                                colors = NavigationBarItemDefaults.colors(
                                    selectedIconColor = TacEmerald,
                                    selectedTextColor = TacEmerald,
                                    indicatorColor = TacEmeraldContainer,
                                    unselectedIconColor = TacTextMuted,
                                    unselectedTextColor = TacTextMuted
                                ),
                                modifier = Modifier.testTag("nav_item_${dest.route}")
                            )
                        }
                    }
                }
            }
        ) { innerPadding ->
            Row(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(innerPadding)
            ) {
                if (useNavRail) {
                    NavigationRail(
                        containerColor = TacObsidianSurface,
                        contentColor = TacTextPrimary
                    ) {
                        routes.forEach { dest ->
                            val selected = currentDestination?.hierarchy?.any { it.route == dest.route } == true
                            NavigationRailItem(
                                selected = selected,
                                onClick = { navigateToRoute(dest.route) },
                                icon = {
                                    Icon(
                                        imageVector = if (selected) dest.selectedIcon else dest.unselectedIcon,
                                        contentDescription = stringResource(dest.labelRes)
                                    )
                                },
                                label = { Text(stringResource(dest.labelRes)) },
                                colors = NavigationRailItemDefaults.colors(
                                    selectedIconColor = TacEmerald,
                                    selectedTextColor = TacEmerald,
                                    indicatorColor = TacEmeraldContainer,
                                    unselectedIconColor = TacTextMuted,
                                    unselectedTextColor = TacTextMuted
                                ),
                                modifier = Modifier.testTag("rail_item_${dest.route}")
                            )
                        }
                    }
                }

                NavHost(
                    navController = navController,
                    startDestination = LineupRoute.Lineups.route,
                    modifier = Modifier.weight(1f)
                ) {
                    composable(LineupRoute.Lineups.route) {
                        LineupGuideScreen(
                            uiState = uiState,
                            onSelectMap = viewModel::selectMap,
                            onApplyPreset = viewModel::applyPreset,
                            onSelectSectorFilter = viewModel::selectSectorFilter,
                            onSelectOperatorFilter = viewModel::selectOperatorFilter,
                            onSelectPurposeFilter = viewModel::selectPurposeFilter,
                            onSelectDifficultyFilter = viewModel::selectDifficultyFilter,
                            onToggleFavoritesOnly = viewModel::toggleFavoritesOnly,
                            onUpdateSearchQuery = viewModel::updateSearchQuery,
                            onResetFilters = viewModel::resetFilters,
                            onToggleExpandLineup = viewModel::toggleExpandLineup,
                            onToggleFavorite = viewModel::toggleFavorite,
                            onSpeakLineup = viewModel::speakLineupSteps,
                            onStopSpeaking = viewModel::stopSpeaking,
                            onOpenMapSector = { lineup ->
                                viewModel.openMapSectorFromLineup(lineup)
                                navigateToRoute(LineupRoute.MapExplorer.route)
                            },
                            modifier = Modifier.fillMaxSize()
                        )
                    }

                    composable(LineupRoute.MapExplorer.route) {
                        MapSectorExplorerScreen(
                            uiState = uiState,
                            onSelectMap = viewModel::selectMap,
                            onFocusSector = viewModel::focusSectorOnMap,
                            onOpenLineupDetail = { lineup ->
                                viewModel.openLineupFromMap(lineup)
                                navigateToRoute(LineupRoute.Lineups.route)
                            },
                            modifier = Modifier.fillMaxSize()
                        )
                    }

                    composable(LineupRoute.Operators.route) {
                        OperatorMechanicsScreen(
                            onOpenOperatorLineups = { operator ->
                                viewModel.openOperatorLineups(operator)
                                navigateToRoute(LineupRoute.Lineups.route)
                            },
                            modifier = Modifier.fillMaxSize()
                        )
                    }
                }
            }
        }
    }
}
