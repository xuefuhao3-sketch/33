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
import androidx.compose.material.icons.filled.History
import androidx.compose.material.icons.filled.Map
import androidx.compose.material.icons.filled.Mic
import androidx.compose.material.icons.outlined.GpsFixed
import androidx.compose.material.icons.outlined.History
import androidx.compose.material.icons.outlined.Map
import androidx.compose.material.icons.outlined.Mic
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
import androidx.compose.ui.graphics.Color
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
import com.example.firebase.configureAppCheck
import com.example.ui.TacticalViewModel
import com.example.ui.screens.CombatLogScreen
import com.example.ui.screens.CommandCenterScreen
import com.example.ui.screens.LineupGuideScreen
import com.example.ui.screens.TacticalMapScreen
import com.example.ui.theme.DeltaTacTheme
import com.example.ui.theme.TacArmorPanel
import com.example.ui.theme.TacEmerald
import com.example.ui.theme.TacEmeraldContainer
import com.example.ui.theme.TacObsidian
import com.example.ui.theme.TacObsidianSurface
import com.example.ui.theme.TacTextMuted
import com.example.ui.theme.TacTextPrimary

private sealed class TacticalRoute(
    val route: String,
    val labelRes: Int,
    val selectedIcon: ImageVector,
    val unselectedIcon: ImageVector
) {
    data object Command : TacticalRoute(
        route = "command",
        labelRes = R.string.nav_command,
        selectedIcon = Icons.Filled.Mic,
        unselectedIcon = Icons.Outlined.Mic
    )
    data object Lineups : TacticalRoute(
        route = "lineups",
        labelRes = R.string.nav_lineups,
        selectedIcon = Icons.Filled.GpsFixed,
        unselectedIcon = Icons.Outlined.GpsFixed
    )
    data object Map : TacticalRoute(
        route = "map",
        labelRes = R.string.nav_map,
        selectedIcon = Icons.Filled.Map,
        unselectedIcon = Icons.Outlined.Map
    )
    data object Logs : TacticalRoute(
        route = "logs",
        labelRes = R.string.nav_logs,
        selectedIcon = Icons.Filled.History,
        unselectedIcon = Icons.Outlined.History
    )
}

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        configureAppCheck(this, intent)
        enableEdgeToEdge(
            statusBarStyle = SystemBarStyle.dark(android.graphics.Color.TRANSPARENT),
            navigationBarStyle = SystemBarStyle.dark(android.graphics.Color.TRANSPARENT)
        )
        setContent {
            DeltaTacTheme {
                DeltaTacticalApp()
            }
        }
    }
}

@Composable
fun DeltaTacticalApp(
    viewModel: TacticalViewModel = viewModel()
) {
    val navController = rememberNavController()
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()
    val logs by viewModel.recentLogs.collectAsStateWithLifecycle()

    val routes = listOf(
        TacticalRoute.Command,
        TacticalRoute.Lineups,
        TacticalRoute.Map,
        TacticalRoute.Logs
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
                    startDestination = TacticalRoute.Command.route,
                    modifier = Modifier.weight(1f)
                ) {
                    composable(TacticalRoute.Command.route) {
                        CommandCenterScreen(
                            uiState = uiState,
                            onSelectMode = viewModel::selectMode,
                            onSelectMap = viewModel::selectMap,
                            onSelectOperator = viewModel::selectOperator,
                            onCycleSquadAlive = viewModel::cycleSquadAlive,
                            onCycleSupplyStatus = viewModel::cycleSupplyStatus,
                            onCycleLootTier = viewModel::cycleLootTier,
                            onUpdateIntelInput = viewModel::updateIntelInput,
                            onSubmitIntel = { viewModel.submitIntelReport() },
                            onQuickIntelPreset = { preset -> viewModel.submitIntelReport(preset) },
                            onStartVoice = viewModel::startVoiceRecognition,
                            onStopVoice = viewModel::stopVoiceRecognition,
                            onClearVoiceError = viewModel::clearVoiceError,
                            onToggleAutoVoice = viewModel::toggleAutoVoiceBroadcast,
                            onToggleOfflineMode = viewModel::toggleOfflineMode,
                            onSwitchToOfflineAndRetry = viewModel::switchToOfflineAndRetry,
                            onSpeakBriefing = viewModel::speakBriefing,
                            onStopSpeaking = viewModel::stopSpeaking,
                            onNavigateToMap = { navigateToRoute(TacticalRoute.Map.route) },
                            onOpenLineups = {
                                viewModel.highlightLineup(null)
                                navigateToRoute(TacticalRoute.Lineups.route)
                            },
                            onOpenRecommendedLineup = { lineupId ->
                                viewModel.highlightLineup(lineupId)
                                navigateToRoute(TacticalRoute.Lineups.route)
                            },
                            modifier = Modifier.fillMaxSize()
                        )
                    }

                    composable(TacticalRoute.Lineups.route) {
                        LineupGuideScreen(
                            activeMapId = uiState.context.mapId,
                            activeOperator = uiState.context.operator,
                            highlightedLineupId = uiState.highlightedLineupId,
                            onSpeakCue = viewModel::speakCue,
                            onApplyLineupToCommand = { lineup ->
                                viewModel.applyLineupToCommand(lineup)
                                navigateToRoute(TacticalRoute.Command.route)
                            },
                            modifier = Modifier.fillMaxSize()
                        )
                    }

                    composable(TacticalRoute.Map.route) {
                        TacticalMapScreen(
                            uiState = uiState,
                            onSetTeamSector = viewModel::setTeamSector,
                            onSetEnemySector = viewModel::setEnemySector,
                            onAnalyzeSector = { sector, asEnemy ->
                                viewModel.requestSectorIntelAnalysis(sector, asEnemy)
                                navigateToRoute(TacticalRoute.Command.route)
                            },
                            modifier = Modifier.fillMaxSize()
                        )
                    }

                    composable(TacticalRoute.Logs.route) {
                        CombatLogScreen(
                            logs = logs,
                            isSpeaking = uiState.isSpeaking,
                            onSpeakBriefing = viewModel::speakBriefing,
                            onStopSpeaking = viewModel::stopSpeaking,
                            onClearLogs = viewModel::clearLogs,
                            modifier = Modifier.fillMaxSize()
                        )
                    }
                }
            }
        }
    }
}
