package com.example

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.SystemBarStyle
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.viewModels
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.navigationBars
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Build
import androidx.compose.material.icons.filled.SportsEsports
import androidx.compose.material.icons.filled.TouchApp
import androidx.compose.material.icons.filled.Tune
import androidx.compose.material.icons.outlined.Build
import androidx.compose.material.icons.outlined.SportsEsports
import androidx.compose.material.icons.outlined.TouchApp
import androidx.compose.material.icons.outlined.Tune
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.NavigationBarItemDefaults
import androidx.compose.material3.NavigationRail
import androidx.compose.material3.NavigationRailItem
import androidx.compose.material3.NavigationRailItemDefaults
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Snackbar
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.navigation.NavDestination.Companion.hierarchy
import androidx.navigation.NavGraph.Companion.findStartDestination
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import com.example.ui.GameSpaceViewModel
import com.example.ui.screens.FreeFireTunerScreen
import com.example.ui.screens.SpaceHomeScreen
import com.example.ui.screens.SystemToolboxScreen
import com.example.ui.screens.TouchLabScreen
import com.example.ui.theme.CarbonBorder
import com.example.ui.theme.CarbonCard
import com.example.ui.theme.ElectricCyan
import com.example.ui.theme.GameSpaceTheme
import com.example.ui.theme.MidnightSurface
import com.example.ui.theme.ObsidianBg
import com.example.ui.theme.TextPrimary
import com.example.ui.theme.TextSecondary

private sealed class SpaceNavDestination(
    val route: String,
    val label: String,
    val selectedIcon: ImageVector,
    val unselectedIcon: ImageVector,
    val testTag: String
) {
    data object Space : SpaceNavDestination("space_home", "Space", Icons.Filled.SportsEsports, Icons.Outlined.SportsEsports, "nav_space")
    data object Tuner : SpaceNavDestination("ff_tuner", "Pro Tuner", Icons.Filled.Tune, Icons.Outlined.Tune, "nav_tuner")
    data object Lab : SpaceNavDestination("touch_lab", "Touch Lab", Icons.Filled.TouchApp, Icons.Outlined.TouchApp, "nav_lab")
    data object Toolbox : SpaceNavDestination("system_toolbox", "Toolbox", Icons.Filled.Build, Icons.Outlined.Build, "nav_toolbox")
}

class MainActivity : ComponentActivity() {

    private val viewModel: GameSpaceViewModel by viewModels()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge(
            statusBarStyle = SystemBarStyle.dark(android.graphics.Color.TRANSPARENT),
            navigationBarStyle = SystemBarStyle.dark(android.graphics.Color.TRANSPARENT)
        )
        setContent {
            GameSpaceTheme(darkTheme = true) {
                val state by viewModel.uiState.collectAsStateWithLifecycle()

                // Apply real window brightness lock & preferred refresh rate safely
                LaunchedEffect(
                    state.activeProfile.brightnessLock,
                    state.activeProfile.brightnessLevel,
                    state.activeProfile.targetRefreshRate
                ) {
                    val attrs = window.attributes
                    attrs.screenBrightness = if (state.activeProfile.brightnessLock) {
                        (state.activeProfile.brightnessLevel / 100f).coerceIn(0.15f, 1.0f)
                    } else {
                        -1f
                    }
                    if (state.activeProfile.targetRefreshRate > 0) {
                        attrs.preferredRefreshRate = state.activeProfile.targetRefreshRate.toFloat()
                    } else {
                        attrs.preferredRefreshRate = 0f
                    }
                    window.attributes = attrs
                }

                GameSpaceRoot(viewModel = viewModel)
            }
        }
    }

    override fun onResume() {
        super.onResume()
        viewModel.refreshTelemetryNow()
    }
}

@Composable
private fun GameSpaceRoot(viewModel: GameSpaceViewModel) {
    val state by viewModel.uiState.collectAsStateWithLifecycle()
    val navController = rememberNavController()
    val snackbarHostState = remember { SnackbarHostState() }
    val haptics = LocalHapticFeedback.current
    val navBackStackEntry by navController.currentBackStackEntryAsState()
    val currentDestination = navBackStackEntry?.destination

    val destinations = remember {
        listOf(
            SpaceNavDestination.Space,
            SpaceNavDestination.Tuner,
            SpaceNavDestination.Lab,
            SpaceNavDestination.Toolbox
        )
    }

    LaunchedEffect(state.statusBannerMessage) {
        val msg = state.statusBannerMessage
        if (!msg.isNullOrBlank()) {
            snackbarHostState.showSnackbar(msg)
            viewModel.dismissStatus()
        }
    }

    fun navigateTo(route: String) {
        if (state.settings.hapticsEnabled) {
            haptics.performHapticFeedback(HapticFeedbackType.TextHandleMove)
        }
        navController.navigate(route) {
            popUpTo(navController.graph.findStartDestination().id) {
                saveState = true
            }
            launchSingleTop = true
            restoreState = true
        }
    }

    BoxWithConstraints(
        modifier = Modifier
            .fillMaxSize()
            .background(ObsidianBg)
    ) {
        val isWideScreen = maxWidth >= 600.dp

        Scaffold(
            modifier = Modifier.fillMaxSize(),
            containerColor = ObsidianBg,
            contentWindowInsets = WindowInsets.safeDrawing,
            snackbarHost = {
                SnackbarHost(hostState = snackbarHostState) { data ->
                    Snackbar(
                        snackbarData = data,
                        containerColor = CarbonCard,
                        contentColor = TextPrimary,
                        actionColor = ElectricCyan
                    )
                }
            },
            bottomBar = {
                if (!isWideScreen) {
                    NavigationBar(
                        containerColor = MidnightSurface,
                        contentColor = TextPrimary,
                        tonalElevation = 0.dp,
                        windowInsets = WindowInsets.navigationBars
                    ) {
                        destinations.forEach { dest ->
                            val selected = currentDestination?.hierarchy?.any { it.route == dest.route } == true
                            NavigationBarItem(
                                selected = selected,
                                onClick = { navigateTo(dest.route) },
                                modifier = Modifier.testTag(dest.testTag),
                                icon = {
                                    Icon(
                                        imageVector = if (selected) dest.selectedIcon else dest.unselectedIcon,
                                        contentDescription = dest.label
                                    )
                                },
                                label = {
                                    Text(
                                        text = dest.label,
                                        style = MaterialTheme.typography.labelSmall
                                    )
                                },
                                colors = NavigationBarItemDefaults.colors(
                                    selectedIconColor = ElectricCyan,
                                    selectedTextColor = ElectricCyan,
                                    indicatorColor = ElectricCyan.copy(alpha = 0.16f),
                                    unselectedIconColor = TextSecondary,
                                    unselectedTextColor = TextSecondary
                                )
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
                if (isWideScreen) {
                    NavigationRail(
                        containerColor = MidnightSurface,
                        contentColor = TextPrimary
                    ) {
                        destinations.forEach { dest ->
                            val selected = currentDestination?.hierarchy?.any { it.route == dest.route } == true
                            NavigationRailItem(
                                selected = selected,
                                onClick = { navigateTo(dest.route) },
                                modifier = Modifier.testTag(dest.testTag),
                                icon = {
                                    Icon(
                                        imageVector = if (selected) dest.selectedIcon else dest.unselectedIcon,
                                        contentDescription = dest.label
                                    )
                                },
                                label = { Text(dest.label, style = MaterialTheme.typography.labelSmall) },
                                colors = NavigationRailItemDefaults.colors(
                                    selectedIconColor = ElectricCyan,
                                    selectedTextColor = ElectricCyan,
                                    indicatorColor = ElectricCyan.copy(alpha = 0.16f),
                                    unselectedIconColor = TextSecondary,
                                    unselectedTextColor = TextSecondary
                                )
                            )
                        }
                    }
                }

                Box(modifier = Modifier.weight(1f).fillMaxSize()) {
                    NavHost(
                        navController = navController,
                        startDestination = SpaceNavDestination.Space.route
                    ) {
                        composable(SpaceNavDestination.Space.route) {
                            SpaceHomeScreen(
                                state = state,
                                onSelectGame = { viewModel.selectGame(it) },
                                onAddApp = { viewModel.addAppToSpace(it) },
                                onRemoveGame = { viewModel.removeGameFromSpace(it) },
                                onRefreshApps = { viewModel.refreshInstalledApps() },
                                onSetPerformanceMode = { mode ->
                                    if (state.settings.hapticsEnabled) {
                                        haptics.performHapticFeedback(HapticFeedbackType.LongPress)
                                    }
                                    viewModel.setPerformanceMode(mode)
                                },
                                onTriggerBoost = {
                                    if (state.settings.hapticsEnabled) {
                                        haptics.performHapticFeedback(HapticFeedbackType.LongPress)
                                    }
                                    viewModel.triggerBoost()
                                },
                                onLaunchGame = { viewModel.launchActiveGame() },
                                onOpenTuner = { navigateTo(SpaceNavDestination.Tuner.route) },
                                onToggleDnd = { viewModel.toggleDndShield(it) },
                                onToggleFloatingSidebar = { viewModel.toggleFloatingOverlay(it) },
                                onToggleBrightnessLock = { locked ->
                                    viewModel.updateActiveProfile { it.copy(brightnessLock = locked) }
                                },
                                onToggleCrosshair = { enabled ->
                                    viewModel.updateActiveProfile { it.copy(showCrosshair = enabled) }
                                    if (enabled && !state.isOverlayActive) {
                                        viewModel.toggleFloatingOverlay(true)
                                    }
                                },
                                loadAppDrawable = { pkg -> viewModel.loadAppDrawable(pkg) }
                            )
                        }

                        composable(SpaceNavDestination.Tuner.route) {
                            FreeFireTunerScreen(
                                state = state,
                                onUpdateProfile = { viewModel.updateActiveProfile(it) },
                                onApplyPreset = { viewModel.applyFreeFirePreset(it) },
                                onCopyConfig = { viewModel.copyFreeFireConfigToClipboard() },
                                onOpenDpiSettings = { viewModel.openDeveloperDpiSettings() },
                                onToggleOverlay = { viewModel.toggleFloatingOverlay(it) }
                            )
                        }

                        composable(SpaceNavDestination.Lab.route) {
                            TouchLabScreen(
                                state = state,
                                onUpdateProfile = { viewModel.updateActiveProfile(it) },
                                onMeasurePing = { viewModel.refreshTelemetryNow() }
                            )
                        }

                        composable(SpaceNavDestination.Toolbox.route) {
                            SystemToolboxScreen(
                                state = state,
                                onToggleOverlay = { viewModel.toggleFloatingOverlay(it) },
                                onOpenOverlaySettings = { viewModel.openOverlayPermissionSettings() },
                                onOpenDndSettings = { viewModel.openDndPolicySettings() },
                                onOpenDpiSettings = { viewModel.openDeveloperDpiSettings() },
                                onSetPerformanceMode = { viewModel.setPerformanceMode(it) },
                                onUpdateGlobalBool = { k, v -> viewModel.updateGlobalBoolean(k, v) },
                                onUpdateSidebarOpacity = { viewModel.updateSidebarOpacity(it) },
                                onTriggerBoost = { viewModel.triggerBoost() }
                            )
                        }
                    }
                }
            }
        }
    }
}
