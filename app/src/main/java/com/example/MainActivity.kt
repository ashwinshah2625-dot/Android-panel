package com.example

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.navigationBars
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.Dashboard
import androidx.compose.material.icons.filled.FolderSpecial
import androidx.compose.material.icons.filled.Gamepad
import androidx.compose.material.icons.filled.GpsFixed
import androidx.compose.material.icons.filled.Memory
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material.icons.filled.Tune
import androidx.compose.material.icons.outlined.Dashboard
import androidx.compose.material.icons.outlined.Gamepad
import androidx.compose.material.icons.outlined.GpsFixed
import androidx.compose.material.icons.outlined.Memory
import androidx.compose.material.icons.outlined.Tune
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.NavigationBarItemDefaults
import androidx.compose.material3.NavigationRail
import androidx.compose.material3.NavigationRailItem
import androidx.compose.material3.NavigationRailItemDefaults
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavGraph.Companion.findStartDestination
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import com.example.ui.PanelViewModel
import com.example.ui.components.AnimatedLoadingSplash
import com.example.ui.screens.AimTrainingScreen
import com.example.ui.screens.AdvancedSettingsScreen
import com.example.ui.screens.DashboardScreen
import com.example.ui.screens.DeviceOptimizerScreen
import com.example.ui.screens.HeadshotOptimizerScreen
import com.example.ui.screens.HudOptimizerScreen
import com.example.ui.screens.ProfilesScreen
import com.example.ui.theme.CarbonElevated
import com.example.ui.theme.CarbonSurface
import com.example.ui.theme.DarkCrimsonSurface
import com.example.ui.theme.HeadshotPanelTheme
import com.example.ui.theme.NeonRed
import com.example.ui.theme.NeonRedGlow
import com.example.ui.theme.ObsidianBlack
import com.example.ui.theme.TacticalSilver
import com.example.ui.theme.TacticalWhite
import kotlinx.coroutines.delay

object PanelRoutes {
    const val ROUTE_DASHBOARD = "dashboard"
    const val ROUTE_OPTIMIZER = "optimizer"
    const val ROUTE_AIM_LAB = "aim_lab"
    const val ROUTE_HUD = "hud"
    const val ROUTE_DEVICE = "device"
    const val ROUTE_PROFILES = "profiles"
    const val ROUTE_SETTINGS = "settings"
}

private data class NavDestinationItem(
    val route: String,
    val label: String,
    val selectedIcon: ImageVector,
    val unselectedIcon: ImageVector,
    val testTag: String
)

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            HeadshotPanelTheme {
                HeadshotPanelApp()
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun HeadshotPanelApp(
    viewModel: PanelViewModel = viewModel()
) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()
    val calcResult by viewModel.calculatorResult.collectAsStateWithLifecycle()
    val snackbarHostState = remember { SnackbarHostState() }
    val navController = rememberNavController()
    val backStackEntry by navController.currentBackStackEntryAsState()
    val currentRoute = backStackEntry?.destination?.route ?: PanelRoutes.ROUTE_DASHBOARD

    var showSplash by remember { mutableStateOf(true) }
    var splashStatus by remember { mutableStateOf("INITIALIZING REDMI NOTE 10 TELEMETRY...") }

    LaunchedEffect(Unit) {
        delay(450L)
        splashStatus = "LOADING 0–200 SENSITIVITY PROFILES..."
        delay(450L)
        splashStatus = "CALIBRATING HUD & AIM LAB..."
        delay(420L)
        showSplash = false
    }

    LaunchedEffect(Unit) {
        viewModel.events.collect { msg ->
            snackbarHostState.showSnackbar(msg)
        }
    }

    val topDestinations = remember {
        listOf(
            NavDestinationItem(
                route = PanelRoutes.ROUTE_DASHBOARD,
                label = "Panel",
                selectedIcon = Icons.Filled.Dashboard,
                unselectedIcon = Icons.Outlined.Dashboard,
                testTag = "nav_dashboard"
            ),
            NavDestinationItem(
                route = PanelRoutes.ROUTE_OPTIMIZER,
                label = "Headshot",
                selectedIcon = Icons.Filled.Tune,
                unselectedIcon = Icons.Outlined.Tune,
                testTag = "nav_optimizer"
            ),
            NavDestinationItem(
                route = PanelRoutes.ROUTE_AIM_LAB,
                label = "Aim Lab",
                selectedIcon = Icons.Filled.GpsFixed,
                unselectedIcon = Icons.Outlined.GpsFixed,
                testTag = "nav_aim_lab"
            ),
            NavDestinationItem(
                route = PanelRoutes.ROUTE_HUD,
                label = "HUD",
                selectedIcon = Icons.Filled.Gamepad,
                unselectedIcon = Icons.Outlined.Gamepad,
                testTag = "nav_hud"
            ),
            NavDestinationItem(
                route = PanelRoutes.ROUTE_DEVICE,
                label = "Device",
                selectedIcon = Icons.Filled.Memory,
                unselectedIcon = Icons.Outlined.Memory,
                testTag = "nav_device"
            )
        )
    }

    fun navigateTopLevel(route: String) {
        navController.navigate(route) {
            popUpTo(navController.graph.findStartDestination().id) {
                saveState = true
            }
            launchSingleTop = true
            restoreState = true
        }
    }

    val isSecondaryScreen = currentRoute == PanelRoutes.ROUTE_PROFILES ||
        currentRoute == PanelRoutes.ROUTE_SETTINGS

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(ObsidianBlack)
    ) {
        BoxWithConstraints(modifier = Modifier.fillMaxSize()) {
            val useNavRail = maxWidth >= 600.dp

            Scaffold(
                containerColor = ObsidianBlack,
                snackbarHost = { SnackbarHost(hostState = snackbarHostState) },
                contentWindowInsets = WindowInsets.navigationBars,
                topBar = {
                    TopAppBar(
                        colors = TopAppBarDefaults.topAppBarColors(
                            containerColor = CarbonSurface,
                            titleContentColor = TacticalWhite
                        ),
                        navigationIcon = {
                            if (isSecondaryScreen) {
                                IconButton(
                                    onClick = { navController.popBackStack() },
                                    modifier = Modifier
                                        .minimumInteractiveComponentSize()
                                        .testTag("topbar_back_btn")
                                ) {
                                    Icon(
                                        imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                                        contentDescription = "Back",
                                        tint = TacticalWhite
                                    )
                                }
                            } else {
                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    modifier = Modifier.padding(start = 12.dp)
                                ) {
                                    Image(
                                        painter = painterResource(id = R.drawable.headshot_panel_icon_1797132220305),
                                        contentDescription = "Panel Logo",
                                        modifier = Modifier
                                            .size(30.dp)
                                            .clip(CircleShape)
                                    )
                                }
                            }
                        },
                        title = {
                            val titleText = when (currentRoute) {
                                PanelRoutes.ROUTE_DASHBOARD -> "HEADSHOT PANEL"
                                PanelRoutes.ROUTE_OPTIMIZER -> "HEADSHOT OPTIMIZER"
                                PanelRoutes.ROUTE_AIM_LAB -> "AIM TRAINING LAB"
                                PanelRoutes.ROUTE_HUD -> "HUD OPTIMIZER"
                                PanelRoutes.ROUTE_DEVICE -> "DEVICE & FPS"
                                PanelRoutes.ROUTE_PROFILES -> "PROFILE VAULT"
                                PanelRoutes.ROUTE_SETTINGS -> "ADVANCED SETTINGS"
                                else -> "HEADSHOT PANEL"
                            }
                            Text(
                                text = titleText,
                                style = MaterialTheme.typography.titleLarge,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                        },
                        actions = {
                            IconButton(
                                onClick = { navigateTopLevel(PanelRoutes.ROUTE_PROFILES) },
                                modifier = Modifier
                                    .minimumInteractiveComponentSize()
                                    .testTag("topbar_profiles_btn")
                            ) {
                                Icon(
                                    imageVector = Icons.Filled.FolderSpecial,
                                    contentDescription = "Profiles & Backups",
                                    tint = if (currentRoute == PanelRoutes.ROUTE_PROFILES) NeonRedGlow else TacticalSilver
                                )
                            }
                            IconButton(
                                onClick = { navigateTopLevel(PanelRoutes.ROUTE_SETTINGS) },
                                modifier = Modifier
                                    .minimumInteractiveComponentSize()
                                    .testTag("topbar_settings_btn")
                            ) {
                                Icon(
                                    imageVector = Icons.Filled.Settings,
                                    contentDescription = "Advanced Settings",
                                    tint = if (currentRoute == PanelRoutes.ROUTE_SETTINGS) NeonRedGlow else TacticalSilver
                                )
                            }
                        }
                    )
                },
                bottomBar = {
                    if (!useNavRail) {
                        NavigationBar(
                            containerColor = CarbonSurface,
                            windowInsets = WindowInsets.navigationBars
                        ) {
                            topDestinations.forEach { dest ->
                                val selected = currentRoute == dest.route
                                NavigationBarItem(
                                    selected = selected,
                                    onClick = { navigateTopLevel(dest.route) },
                                    icon = {
                                        Icon(
                                            imageVector = if (selected) dest.selectedIcon else dest.unselectedIcon,
                                            contentDescription = dest.label
                                        )
                                    },
                                    label = {
                                        Text(
                                            text = dest.label,
                                            style = MaterialTheme.typography.labelSmall,
                                            maxLines = 1
                                        )
                                    },
                                    colors = NavigationBarItemDefaults.colors(
                                        selectedIconColor = NeonRedGlow,
                                        selectedTextColor = TacticalWhite,
                                        indicatorColor = DarkCrimsonSurface,
                                        unselectedIconColor = TacticalSilver,
                                        unselectedTextColor = TacticalSilver
                                    ),
                                    modifier = Modifier.testTag(dest.testTag)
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
                            containerColor = CarbonSurface,
                            modifier = Modifier.fillMaxHeight()
                        ) {
                            Spacer(modifier = Modifier.size(12.dp))
                            topDestinations.forEach { dest ->
                                val selected = currentRoute == dest.route
                                NavigationRailItem(
                                    selected = selected,
                                    onClick = { navigateTopLevel(dest.route) },
                                    icon = {
                                        Icon(
                                            imageVector = if (selected) dest.selectedIcon else dest.unselectedIcon,
                                            contentDescription = dest.label
                                        )
                                    },
                                    label = { Text(dest.label, style = MaterialTheme.typography.labelSmall) },
                                    colors = NavigationRailItemDefaults.colors(
                                        selectedIconColor = NeonRedGlow,
                                        selectedTextColor = TacticalWhite,
                                        indicatorColor = DarkCrimsonSurface,
                                        unselectedIconColor = TacticalSilver,
                                        unselectedTextColor = TacticalSilver
                                    ),
                                    modifier = Modifier.testTag(dest.testTag)
                                )
                            }
                        }
                    }

                    NavHost(
                        navController = navController,
                        startDestination = PanelRoutes.ROUTE_DASHBOARD,
                        modifier = Modifier.weight(1f)
                    ) {
                        composable(PanelRoutes.ROUTE_DASHBOARD) {
                            DashboardScreen(
                                uiState = uiState,
                                onNavigateOptimizer = { navigateTopLevel(PanelRoutes.ROUTE_OPTIMIZER) },
                                onNavigateAimLab = { navigateTopLevel(PanelRoutes.ROUTE_AIM_LAB) },
                                onNavigateHud = { navigateTopLevel(PanelRoutes.ROUTE_HUD) },
                                onNavigateDevice = { navigateTopLevel(PanelRoutes.ROUTE_DEVICE) },
                                onNavigateProfiles = { navigateTopLevel(PanelRoutes.ROUTE_PROFILES) },
                                onNavigateSettings = { navigateTopLevel(PanelRoutes.ROUTE_SETTINGS) },
                                onRefreshTelemetry = { viewModel.refreshDeviceTelemetry() }
                            )
                        }
                        composable(PanelRoutes.ROUTE_OPTIMIZER) {
                            HeadshotOptimizerScreen(
                                uiState = uiState,
                                onSaveChanges = { updated ->
                                    viewModel.createOrUpdateProfile(updated, activate = true)
                                },
                                onSaveAsNewProfile = { newProfile ->
                                    viewModel.createOrUpdateProfile(newProfile, activate = true)
                                },
                                onApplyStyleRecommendation = { style ->
                                    viewModel.applyStyleRecommendation(style)
                                }
                            )
                        }
                        composable(PanelRoutes.ROUTE_AIM_LAB) {
                            AimTrainingScreen(
                                uiState = uiState,
                                onSaveSession = { drill, hits, attempts, hs, avgMs, bestMs, score ->
                                    viewModel.recordAimSession(
                                        drillType = drill,
                                        hits = hits,
                                        attempts = attempts,
                                        headshots = hs,
                                        avgReactionMs = avgMs,
                                        bestReactionMs = bestMs,
                                        score = score
                                    )
                                },
                                onClearHistory = { viewModel.clearAimHistory() }
                            )
                        }
                        composable(PanelRoutes.ROUTE_HUD) {
                            HudOptimizerScreen(
                                uiState = uiState,
                                onSelectHudMode = { viewModel.selectHudMode(it) },
                                onMoveHudNode = { id, x, y -> viewModel.updateHudNodePosition(id, x, y) },
                                onFireSizeChange = { viewModel.updateHudFireSize(it) },
                                onSaveCustomHud = { viewModel.saveCustomHudLayout() },
                                onResetHud = { viewModel.resetCustomHudLayout() }
                            )
                        }
                        composable(PanelRoutes.ROUTE_DEVICE) {
                            DeviceOptimizerScreen(
                                uiState = uiState,
                                onRefreshTelemetry = { viewModel.refreshDeviceTelemetry() },
                                onSelectGraphicsPreset = { preset ->
                                    viewModel.updateSettings { it.copy(graphicsPreset = preset) }
                                }
                            )
                        }
                        composable(PanelRoutes.ROUTE_PROFILES) {
                            ProfilesScreen(
                                uiState = uiState,
                                onActivateProfile = { viewModel.activateProfile(it) },
                                onCreateOrUpdateProfile = { profile, activate ->
                                    viewModel.createOrUpdateProfile(profile, activate)
                                },
                                onDeleteProfile = { viewModel.deleteProfile(it) },
                                onResetAll = { viewModel.resetAllToDefaults() },
                                onGenerateBackupJson = { viewModel.generateBackupJson() },
                                onImportBackupJson = { raw, replace ->
                                    viewModel.importBackupJson(raw, replace)
                                },
                                onEditSensitivityClick = { navigateTopLevel(PanelRoutes.ROUTE_OPTIMIZER) }
                            )
                        }
                        composable(PanelRoutes.ROUTE_SETTINGS) {
                            AdvancedSettingsScreen(
                                uiState = uiState,
                                calculatorResult = calcResult,
                                onUpdateSettings = { viewModel.updateSettings(it) },
                                onRunCalculator = { viewModel.runSensitivityCalculator(it) },
                                onApplyCalculatorResult = { res, style ->
                                    viewModel.applyCalculatorResultToActive(res, style)
                                }
                            )
                        }
                    }
                }
            }
        }

        AnimatedVisibility(
            visible = showSplash && uiState.settings.showAnimatedSplash,
            enter = fadeIn(),
            exit = fadeOut()
        ) {
            AnimatedLoadingSplash(progressText = splashStatus)
        }
    }
}
