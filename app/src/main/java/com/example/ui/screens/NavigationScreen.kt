package com.example.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.AltRoute
import androidx.compose.material.icons.automirrored.filled.ArrowForward
import androidx.compose.material.icons.filled.CloudDone
import androidx.compose.material.icons.filled.Info
import androidx.compose.material.icons.filled.Navigation
import androidx.compose.material.icons.filled.Place
import androidx.compose.material.icons.filled.Route
import androidx.compose.material.icons.filled.SkipNext
import androidx.compose.material.icons.filled.TurnLeft
import androidx.compose.material.icons.filled.TurnRight
import androidx.compose.material.icons.filled.TurnSlightLeft
import androidx.compose.material.icons.filled.TurnSlightRight
import androidx.compose.material.icons.filled.Warning
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.model.AlertType
import com.example.model.RouteStep
import com.example.ui.components.LiveRouteMapView
import com.example.ui.theme.DeepCyanContainer
import com.example.ui.theme.ElectricCyan
import com.example.ui.theme.NavyBackground
import com.example.ui.theme.NavyBorder
import com.example.ui.theme.NavySurface
import com.example.ui.theme.NavySurfaceElevated
import com.example.ui.theme.StatusAlertRed
import com.example.ui.theme.StatusCautionAmber
import com.example.ui.theme.StatusSafeGreen
import com.example.ui.theme.TextPrimary
import com.example.ui.theme.TextSecondary
import com.example.viewmodel.SmartDriveUiState

@Composable
fun NavigationScreen(
    uiState: SmartDriveUiState,
    onSelectPresetRoute: (String) -> Unit,
    onAdvanceTurnStep: () -> Unit,
    onTestTurnAlert: () -> Unit,
    onFetchOnlineRoute: (Double, Double, Double, Double) -> Unit,
    onToggleMapFollowMode: () -> Unit = {},
    onToggleMapTheme: () -> Unit = {},
    onStepUpdated: (String, String, Int, String, Double, Double) -> Unit = { _, _, _, _, _, _ -> },
    onLocationUpdated: (Double, Double, Float, Float) -> Unit = { _, _, _, _ -> },
    onVoiceAlert: (String) -> Unit = {},
    onGpsStatusChanged: (Boolean, String) -> Unit = { _, _ -> },
    modifier: Modifier = Modifier
) {
    var isMapFullscreen by remember { mutableStateOf(false) }

    val presetRoutes = listOf(
        "Campus & City Junction Circuit",
        "City Ring Road",
        "Highway Expressway"
    )

    if (isMapFullscreen) {
        Box(
            modifier = modifier
                .fillMaxSize()
                .background(NavyBackground)
        ) {
            LiveRouteMapView(
                latitude = uiState.currentLatitude,
                longitude = uiState.currentLongitude,
                bearing = uiState.currentBearing,
                speedKmh = uiState.currentSpeedKmh,
                speedThresholdKmh = uiState.speedThresholdKmh,
                routeCoordinates = uiState.routeCoordinates,
                upcomingTurn = uiState.upcomingTurn,
                distanceToTurnMeters = uiState.distanceToTurnMeters,
                routeName = uiState.activeRouteName,
                isDarkTheme = uiState.isDarkMapTheme,
                isFollowMode = uiState.isMapFollowMode,
                onToggleFollowMode = onToggleMapFollowMode,
                onToggleTheme = onToggleMapTheme,
                showControls = true,
                showOverlayHud = true,
                isFullscreen = true,
                onFullscreenToggle = { isMapFullscreen = it },
                onStepUpdated = onStepUpdated,
                onLocationUpdated = onLocationUpdated,
                onVoiceAlert = onVoiceAlert,
                onGpsStatusChanged = onGpsStatusChanged,
                modifier = Modifier.fillMaxSize()
            )
        }
    } else {
        LazyColumn(
            modifier = modifier
                .fillMaxSize()
                .background(NavyBackground)
                .padding(horizontal = 16.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp),
            contentPadding = PaddingValues(top = 16.dp, bottom = 96.dp)
        ) {
            item {
                Column {
                    Text(
                        text = "Live Map & Turn Navigation",
                        fontSize = 20.sp,
                        fontWeight = FontWeight.Bold,
                        color = TextPrimary
                    )
                    Text(
                        text = "Interactive Leaflet & OpenStreetMap GPS navigation with voice turning alerts",
                        fontSize = 12.sp,
                        color = TextSecondary
                    )
                }
            }

            // Live Interactive Map View
            item {
                LiveRouteMapView(
                    latitude = uiState.currentLatitude,
                    longitude = uiState.currentLongitude,
                    bearing = uiState.currentBearing,
                    speedKmh = uiState.currentSpeedKmh,
                    speedThresholdKmh = uiState.speedThresholdKmh,
                    routeCoordinates = uiState.routeCoordinates,
                    upcomingTurn = uiState.upcomingTurn,
                    distanceToTurnMeters = uiState.distanceToTurnMeters,
                    routeName = uiState.activeRouteName,
                    isDarkTheme = uiState.isDarkMapTheme,
                    isFollowMode = uiState.isMapFollowMode,
                    onToggleFollowMode = onToggleMapFollowMode,
                    onToggleTheme = onToggleMapTheme,
                    showControls = true,
                    showOverlayHud = true,
                    isFullscreen = false,
                    onFullscreenToggle = { isMapFullscreen = it },
                    onStepUpdated = onStepUpdated,
                    onLocationUpdated = onLocationUpdated,
                    onVoiceAlert = onVoiceAlert,
                    onGpsStatusChanged = onGpsStatusChanged,
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(340.dp)
                )
            }

        // Service & Key Status Card
        item {
            Surface(
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("routing_service_status_banner"),
                color = NavySurface,
                shape = RoundedCornerShape(12.dp),
                border = androidx.compose.foundation.BorderStroke(1.dp, NavyBorder)
            ) {
                Row(
                    modifier = Modifier.padding(14.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Icon(
                        imageVector = Icons.Default.CloudDone,
                        contentDescription = "Routing Service",
                        tint = ElectricCyan,
                        modifier = Modifier.size(24.dp)
                    )
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = "Routing Service Status",
                            fontSize = 13.sp,
                            fontWeight = FontWeight.Bold,
                            color = TextPrimary
                        )
                        Text(
                            text = uiState.routingServiceStatus,
                            fontSize = 11.sp,
                            color = TextSecondary
                        )
                    }
                }
            }
        }

        // Hero Upcoming Turn Card
        item {
            val upcoming = uiState.upcomingTurn
            val isImminent = uiState.distanceToTurnMeters <= 160

            Card(
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("upcoming_turn_hero_card"),
                shape = RoundedCornerShape(20.dp),
                colors = CardDefaults.cardColors(
                    containerColor = if (isImminent) StatusCautionAmber.copy(alpha = 0.12f) else DeepCyanContainer
                ),
                border = androidx.compose.foundation.BorderStroke(
                    1.5.dp,
                    if (isImminent) StatusCautionAmber else ElectricCyan
                )
            ) {
                Column(
                    modifier = Modifier.padding(18.dp)
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Surface(
                            shape = RoundedCornerShape(8.dp),
                            color = if (isImminent) StatusCautionAmber.copy(alpha = 0.25f) else ElectricCyan.copy(alpha = 0.2f)
                        ) {
                            Text(
                                text = if (isImminent) "TURNING POINT AHEAD (<160m)" else "NEXT MANEUVER",
                                color = if (isImminent) StatusCautionAmber else ElectricCyan,
                                fontSize = 11.sp,
                                fontWeight = FontWeight.Bold,
                                modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
                            )
                        }

                        Text(
                            text = "Alert at: 160m",
                            fontSize = 11.sp,
                            color = TextSecondary
                        )
                    }

                    Spacer(modifier = Modifier.height(14.dp))

                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(16.dp)
                    ) {
                        Box(
                            modifier = Modifier
                                .size(56.dp)
                                .clip(RoundedCornerShape(14.dp))
                                .background(NavySurface)
                                .border(1.dp, if (isImminent) StatusCautionAmber else ElectricCyan, RoundedCornerShape(14.dp)),
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(
                                imageVector = getManeuverIcon(upcoming?.maneuverType ?: "straight"),
                                contentDescription = upcoming?.instruction ?: "Turn",
                                tint = if (isImminent) StatusCautionAmber else ElectricCyan,
                                modifier = Modifier.size(32.dp)
                            )
                        }

                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = upcoming?.instruction ?: "Follow route forward",
                                fontSize = 17.sp,
                                fontWeight = FontWeight.Bold,
                                color = TextPrimary
                            )
                            Spacer(modifier = Modifier.height(2.dp))
                            Text(
                                text = "Onto: ${upcoming?.roadName ?: "Current Way"}",
                                fontSize = 13.sp,
                                color = TextSecondary
                            )
                        }
                    }

                    Spacer(modifier = Modifier.height(16.dp))

                    // Distance Counter
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(10.dp))
                            .background(NavySurface)
                            .padding(horizontal = 14.dp, vertical = 10.dp),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column {
                            Text(text = "DISTANCE TO TURN", fontSize = 10.sp, color = TextSecondary, fontWeight = FontWeight.Bold)
                            Text(
                                text = "${uiState.distanceToTurnMeters} METERS",
                                fontSize = 20.sp,
                                fontWeight = FontWeight.Black,
                                color = if (isImminent) StatusCautionAmber else ElectricCyan
                            )
                        }

                        Button(
                            onClick = onAdvanceTurnStep,
                            shape = RoundedCornerShape(8.dp),
                            colors = ButtonDefaults.buttonColors(containerColor = ElectricCyan),
                            contentPadding = PaddingValues(horizontal = 12.dp, vertical = 8.dp),
                            modifier = Modifier.testTag("advance_step_button")
                        ) {
                            Icon(
                                imageVector = Icons.Default.SkipNext,
                                contentDescription = "Next Step",
                                tint = NavyBackground,
                                modifier = Modifier.size(16.dp)
                            )
                            Spacer(modifier = Modifier.width(4.dp))
                            Text(text = "Next Step", fontSize = 11.sp, color = NavyBackground, fontWeight = FontWeight.Bold)
                        }
                    }

                    Spacer(modifier = Modifier.height(10.dp))

                    Text(
                        text = "Voice Warning: \"Go slow, turning point ahead.\"",
                        fontSize = 12.sp,
                        color = if (isImminent) StatusCautionAmber else TextSecondary,
                        fontWeight = FontWeight.Medium
                    )
                }
            }
        }

        // Test Voice Alert Button
        item {
            OutlinedButton(
                onClick = onTestTurnAlert,
                modifier = Modifier
                    .fillMaxWidth()
                    .height(44.dp)
                    .testTag("test_turn_alert_button"),
                shape = RoundedCornerShape(10.dp),
                border = androidx.compose.foundation.BorderStroke(1.dp, ElectricCyan)
            ) {
                Icon(
                    imageVector = Icons.Default.Navigation,
                    contentDescription = "Test Turn Alert",
                    tint = ElectricCyan,
                    modifier = Modifier.size(16.dp)
                )
                Spacer(modifier = Modifier.width(8.dp))
                Text(
                    text = "Test Turn Alert Voice (\"Go slow, turning point ahead.\")",
                    fontSize = 12.sp,
                    fontWeight = FontWeight.Bold,
                    color = ElectricCyan
                )
            }
        }

        // Preset Route Selector
        item {
            Column {
                Text(
                    text = "Select Route for Demonstration",
                    fontSize = 14.sp,
                    fontWeight = FontWeight.Bold,
                    color = TextPrimary
                )
                Spacer(modifier = Modifier.height(6.dp))

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    presetRoutes.forEach { route ->
                        val isSelected = uiState.activeRouteName == route
                        FilterChip(
                            selected = isSelected,
                            onClick = { onSelectPresetRoute(route) },
                            label = { Text(route.substringBefore(" "), fontSize = 11.sp) },
                            colors = FilterChipDefaults.filterChipColors(
                                selectedContainerColor = ElectricCyan,
                                selectedLabelColor = NavyBackground,
                                containerColor = NavySurface,
                                labelColor = TextSecondary
                            ),
                            border = FilterChipDefaults.filterChipBorder(
                                enabled = true,
                                selected = isSelected,
                                borderColor = if (isSelected) ElectricCyan else NavyBorder
                            )
                        )
                    }
                }
            }
        }

        // Live OSRM Query Trigger Button
        item {
            Card(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(12.dp),
                colors = CardDefaults.cardColors(containerColor = NavySurface),
                border = androidx.compose.foundation.BorderStroke(1.dp, NavyBorder)
            ) {
                Column(modifier = Modifier.padding(14.dp)) {
                    Text(
                        text = "Fetch Real Road Route via OSRM",
                        fontSize = 13.sp,
                        fontWeight = FontWeight.Bold,
                        color = TextPrimary
                    )
                    Text(
                        text = "Queries live OpenStreetMap routing coordinates for turn maneuvers",
                        fontSize = 11.sp,
                        color = TextSecondary
                    )
                    Spacer(modifier = Modifier.height(8.dp))
                    Button(
                        onClick = {
                            // Chennai city coordinates: Guindy to Marina via Anna Salai
                            onFetchOnlineRoute(13.0067, 80.2023, 13.0500, 80.2824)
                        },
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(40.dp)
                            .testTag("fetch_osrm_route_button"),
                        colors = ButtonDefaults.buttonColors(containerColor = NavySurfaceElevated),
                        shape = RoundedCornerShape(8.dp)
                    ) {
                        Icon(imageVector = Icons.AutoMirrored.Filled.AltRoute, contentDescription = "Query OSRM", tint = ElectricCyan, modifier = Modifier.size(16.dp))
                        Spacer(modifier = Modifier.width(6.dp))
                        Text(text = "Fetch Live OSRM Route (Metro Corridor)", fontSize = 12.sp, color = ElectricCyan, fontWeight = FontWeight.Bold)
                    }
                }
            }
        }

        // Route Maneuver Steps List
        item {
            Text(
                text = "Turn-by-Turn Navigation Steps",
                fontSize = 14.sp,
                fontWeight = FontWeight.Bold,
                color = TextPrimary
            )
        }

        val steps = listOf(
            RouteStep("s1", "Continue forward on Main Avenue", 350, "straight", "Main Avenue"),
            RouteStep("s2", "Turn right at Engineering Block Gate", 160, "right", "Tech Corridor"),
            RouteStep("s3", "Sharp left curve near Science Lab", 140, "sharp_left", "Library Road"),
            RouteStep("s4", "Turn right into South Parking", 90, "right", "Campus Ring")
        )

        itemsIndexed(steps) { index, step ->
            RouteStepRow(step = step, stepNumber = index + 1)
        }
    }
}
}

@Composable
private fun RouteStepRow(step: RouteStep, stepNumber: Int) {
    Surface(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(10.dp),
        color = NavySurface,
        border = androidx.compose.foundation.BorderStroke(1.dp, NavyBorder)
    ) {
        Row(
            modifier = Modifier.padding(12.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            Box(
                modifier = Modifier
                    .size(28.dp)
                    .clip(CircleShape)
                    .background(NavySurfaceElevated),
                contentAlignment = Alignment.Center
            ) {
                Text(text = "$stepNumber", fontSize = 12.sp, fontWeight = FontWeight.Bold, color = ElectricCyan)
            }

            Icon(
                imageVector = getManeuverIcon(step.maneuverType),
                contentDescription = step.maneuverType,
                tint = if (step.distanceMeters <= 160) StatusCautionAmber else TextSecondary,
                modifier = Modifier.size(20.dp)
            )

            Column(modifier = Modifier.weight(1f)) {
                Text(text = step.instruction, fontSize = 13.sp, fontWeight = FontWeight.Medium, color = TextPrimary)
                Text(text = step.roadName, fontSize = 11.sp, color = TextSecondary)
            }

            Text(
                text = "${step.distanceMeters}m",
                fontSize = 12.sp,
                fontWeight = FontWeight.Bold,
                color = if (step.distanceMeters <= 160) StatusCautionAmber else TextSecondary
            )
        }
    }
}

fun getManeuverIcon(maneuver: String): ImageVector {
    val m = maneuver.lowercase()
    return when {
        m.contains("sharp_left") || m.contains("sharp left") -> Icons.Default.TurnSlightLeft
        m.contains("sharp_right") || m.contains("sharp right") -> Icons.Default.TurnSlightRight
        m.contains("left") -> Icons.Default.TurnLeft
        m.contains("right") -> Icons.Default.TurnRight
        m.contains("roundabout") -> Icons.AutoMirrored.Filled.AltRoute
        else -> Icons.Default.Navigation
    }
}
