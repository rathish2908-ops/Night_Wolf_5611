package com.example

import android.Manifest
import android.content.pm.PackageManager
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.BackHandler
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.navigationBars
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.BarChart
import androidx.compose.material.icons.filled.Dashboard
import androidx.compose.material.icons.filled.History
import androidx.compose.material.icons.filled.Navigation
import androidx.compose.material.icons.filled.Science
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material.icons.automirrored.filled.ShowChart
import androidx.compose.material.icons.outlined.Dashboard
import androidx.compose.material.icons.outlined.History
import androidx.compose.material.icons.outlined.Navigation
import androidx.compose.material.icons.outlined.Science
import androidx.compose.material.icons.outlined.Settings
import androidx.compose.material3.Icon
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.NavigationBarItemDefaults
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.core.content.ContextCompat
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.ui.screens.DashboardScreen
import com.example.ui.screens.DemoModeScreen
import com.example.ui.screens.NavigationScreen
import com.example.ui.screens.SettingsScreen
import com.example.ui.screens.StatisticsScreen
import com.example.ui.screens.TripHistoryScreen
import com.example.ui.screens.TripSummaryDialog
import com.example.ui.theme.ElectricCyan
import com.example.ui.theme.MyApplicationTheme
import com.example.ui.theme.NavyBackground
import com.example.ui.theme.NavyBorder
import com.example.ui.theme.NavySurface
import com.example.ui.theme.NavySurfaceElevated
import com.example.ui.theme.TextPrimary
import com.example.ui.theme.TextSecondary
import com.example.viewmodel.SmartDriveViewModel

enum class ScreenTab(
    val title: String,
    val selectedIcon: ImageVector,
    val unselectedIcon: ImageVector,
    val tag: String
) {
    DASHBOARD("Dashboard", Icons.Filled.Dashboard, Icons.Outlined.Dashboard, "tab_dashboard"),
    NAVIGATION("Map & Nav", Icons.Filled.Navigation, Icons.Outlined.Navigation, "tab_navigation"),
    STATS("Stats", Icons.Filled.BarChart, Icons.AutoMirrored.Filled.ShowChart, "tab_stats"),
    HISTORY("History", Icons.Filled.History, Icons.Outlined.History, "tab_history"),
    DEMO("Demo Mode", Icons.Filled.Science, Icons.Outlined.Science, "tab_demo"),
    SETTINGS("Settings", Icons.Filled.Settings, Icons.Outlined.Settings, "tab_settings")
}

class MainActivity : ComponentActivity() {

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()

        setContent {
            MyApplicationTheme {
                SmartDriveApp()
            }
        }
    }
}

@Composable
fun SmartDriveApp(viewModel: SmartDriveViewModel = viewModel()) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()
    var currentTab by remember { mutableStateOf(ScreenTab.DASHBOARD) }

    // Location Permission launcher
    val permissionLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.RequestMultiplePermissions()
    ) { permissions ->
        val fineLocationGranted = permissions[Manifest.permission.ACCESS_FINE_LOCATION] == true
        val coarseLocationGranted = permissions[Manifest.permission.ACCESS_COARSE_LOCATION] == true
        if (fineLocationGranted || coarseLocationGranted) {
            if (uiState.isTripActive && !uiState.isDemoMode) {
                viewModel.startTrip()
            }
        }
    }

    LaunchedEffect(Unit) {
        permissionLauncher.launch(
            arrayOf(
                Manifest.permission.ACCESS_FINE_LOCATION,
                Manifest.permission.ACCESS_COARSE_LOCATION
            )
        )
    }

    // Handle back button to return to Dashboard tab
    BackHandler(enabled = currentTab != ScreenTab.DASHBOARD) {
        currentTab = ScreenTab.DASHBOARD
    }

    Scaffold(
        modifier = Modifier.fillMaxSize(),
        containerColor = NavyBackground,
        bottomBar = {
            NavigationBar(
                modifier = Modifier
                    .windowInsetsPadding(WindowInsets.navigationBars)
                    .testTag("bottom_nav_bar"),
                containerColor = NavySurface,
                tonalElevation = 6.dp
            ) {
                ScreenTab.values().forEach { tab ->
                    val isSelected = currentTab == tab
                    NavigationBarItem(
                        selected = isSelected,
                        onClick = { currentTab = tab },
                        icon = {
                            Icon(
                                imageVector = if (isSelected) tab.selectedIcon else tab.unselectedIcon,
                                contentDescription = tab.title,
                                tint = if (isSelected) ElectricCyan else TextSecondary
                            )
                        },
                        label = {
                            Text(
                                text = tab.title,
                                fontSize = 11.sp,
                                color = if (isSelected) ElectricCyan else TextSecondary
                            )
                        },
                        colors = NavigationBarItemDefaults.colors(
                            selectedIconColor = ElectricCyan,
                            selectedTextColor = ElectricCyan,
                            unselectedIconColor = TextSecondary,
                            unselectedTextColor = TextSecondary,
                            indicatorColor = NavySurfaceElevated
                        ),
                        modifier = Modifier.testTag(tab.tag)
                    )
                }
            }
        }
    ) { innerPadding ->
        Box(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
        ) {
            when (currentTab) {
                ScreenTab.DASHBOARD -> DashboardScreen(
                    uiState = uiState,
                    onStartTrip = { viewModel.startTrip() },
                    onStopTrip = { viewModel.stopTrip() },
                    onToggleMute = { viewModel.toggleMute() },
                    onTestAlert = { alertType -> viewModel.testAlert(alertType) },
                    onNavigateToTurnScreen = { currentTab = ScreenTab.NAVIGATION },
                    onNavigateToStatsScreen = { currentTab = ScreenTab.STATS },
                    onDismissRecoveredNotice = { viewModel.dismissCrashRecoveryNotice() },
                    onToggleMapFollowMode = { viewModel.toggleMapFollowMode() },
                    onToggleMapTheme = { viewModel.toggleMapTheme() },
                    onTriggerEmergencyVoice = { viewModel.triggerEmergencyVoiceAlert() },
                    onTriggerLocationBroadcast = { context -> viewModel.triggerLocationBroadcast(context) },
                    onTriggerFullSos = { context -> viewModel.triggerFullEmergencySos(context) },
                    onDismissEmergencyNotice = { viewModel.dismissEmergency() },
                    onMapStepUpdated = { inst, road, dist, man, lat, lon ->
                        viewModel.onMapStepUpdated(inst, road, dist, man, lat, lon)
                    },
                    onMapLocationUpdated = { lat, lon, spd, brg ->
                        viewModel.onMapLocationUpdated(lat, lon, spd, brg)
                    },
                    onMapVoiceAlert = { msg ->
                        viewModel.onMapVoiceAlert(msg)
                    },
                    onMapGpsStatusChanged = { avail, msg ->
                        viewModel.onMapGpsStatusChanged(avail, msg)
                    }
                )
                ScreenTab.NAVIGATION -> NavigationScreen(
                    uiState = uiState,
                    onSelectPresetRoute = { routeName -> viewModel.selectPresetRoute(routeName) },
                    onAdvanceTurnStep = { viewModel.advanceTurnStep() },
                    onTestTurnAlert = { viewModel.testAlert(com.example.model.AlertType.UPCOMING_TURN) },
                    onFetchOnlineRoute = { startLat, startLon, destLat, destLon ->
                        viewModel.fetchOnlineRoute(startLat, startLon, destLat, destLon)
                    },
                    onToggleMapFollowMode = { viewModel.toggleMapFollowMode() },
                    onToggleMapTheme = { viewModel.toggleMapTheme() },
                    onStepUpdated = { inst, road, dist, man, lat, lon ->
                        viewModel.onMapStepUpdated(inst, road, dist, man, lat, lon)
                    },
                    onLocationUpdated = { lat, lon, spd, brg ->
                        viewModel.onMapLocationUpdated(lat, lon, spd, brg)
                    },
                    onVoiceAlert = { msg ->
                        viewModel.onMapVoiceAlert(msg)
                    },
                    onGpsStatusChanged = { avail, msg ->
                        viewModel.onMapGpsStatusChanged(avail, msg)
                    }
                )
                ScreenTab.HISTORY -> TripHistoryScreen(
                    trips = uiState.tripHistory,
                    defaultExportFormat = uiState.exportFormatPreference,
                    onSelectTrip = { trip -> viewModel.showTripDetail(trip) },
                    onDeleteTrip = { id -> viewModel.deleteTrip(id) },
                    onClearAllTrips = { viewModel.clearAllTrips() },
                    onNavigateToDashboard = { currentTab = ScreenTab.DASHBOARD }
                )
                ScreenTab.DEMO -> DemoModeScreen(
                    uiState = uiState,
                    onToggleDemoMode = { enabled -> viewModel.toggleDemoMode(enabled) },
                    onSimulateSpeed = { speed -> viewModel.simulateSpeed(speed) },
                    onSimulateTurnDistance = { dist -> viewModel.simulateUpcomingTurnDistance(dist) },
                    onSimulateSuddenMovement = { force -> viewModel.triggerSimulatedSuddenMovement(force) },
                    onTestAlert = { alertType -> viewModel.testAlert(alertType) },
                    onClearAlertLog = { viewModel.clearAlertHistory() }
                )
                ScreenTab.SETTINGS -> SettingsScreen(
                    uiState = uiState,
                    onSetSpeedThreshold = { threshold -> viewModel.setSpeedThreshold(threshold) },
                    onToggleOverspeedDetection = { enabled -> viewModel.toggleOverspeedDetection(enabled) },
                    onToggleSuddenMovement = { enabled -> viewModel.toggleSuddenMovementDetection(enabled) },
                    onSetSensitivity = { level -> viewModel.setSensitivity(level) },
                    onToggleUpcomingTurnAlerts = { enabled -> viewModel.toggleUpcomingTurnAlerts(enabled) },
                    onSetTurnAlertDistanceThreshold = { meters -> viewModel.setTurnAlertDistanceThreshold(meters) },
                    onSetVoiceLanguage = { lang -> viewModel.setVoiceLanguage(lang) },
                    onToggleMute = { viewModel.toggleMute() },
                    onTestAlert = { alertType -> viewModel.testAlert(alertType) },
                    onSetExportFormat = { format -> viewModel.setExportFormatPreference(format) },
                    onResetSettings = { viewModel.resetSettingsToDefault() },
                    onRequestLocationPermission = {
                        permissionLauncher.launch(
                            arrayOf(
                                Manifest.permission.ACCESS_FINE_LOCATION,
                                Manifest.permission.ACCESS_COARSE_LOCATION
                            )
                        )
                    }
                )
                ScreenTab.STATS -> StatisticsScreen(
                    uiState = uiState,
                    onFilterChanged = { filter -> viewModel.setStatsFilter(filter) },
                    onChartStyleChanged = { style -> viewModel.setChartStyle(style) },
                    onSelectDay = { dayStat -> viewModel.selectDayStat(dayStat) },
                    onExportStats = { context -> viewModel.exportThirtyDayStats(context) },
                    onGenerateSampleData = { viewModel.generateSampleThirtyDayData() },
                    onDismissExportNotice = { viewModel.dismissStatsExportNotice() }
                )
            }

            // Trip Summary Modal
            if (uiState.showTripSummary) {
                TripSummaryDialog(
                    summary = uiState.latestSummary,
                    onDismiss = { viewModel.dismissTripSummary() }
                )
            }
        }
    }
}
