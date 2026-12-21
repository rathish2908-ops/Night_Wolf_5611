package com.example.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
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
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowForward
import androidx.compose.material.icons.automirrored.filled.VolumeUp
import androidx.compose.material.icons.filled.BarChart
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.CloudDone
import androidx.compose.material.icons.filled.ElectricCar
import androidx.compose.material.icons.filled.History
import androidx.compose.material.icons.filled.Map
import androidx.compose.material.icons.filled.Navigation
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.filled.RecordVoiceOver
import androidx.compose.material.icons.filled.Save
import androidx.compose.material.icons.filled.Speed
import androidx.compose.material.icons.filled.Stop
import androidx.compose.material.icons.filled.TurnLeft
import androidx.compose.material.icons.filled.TurnRight
import androidx.compose.material.icons.filled.Vibration
import android.content.Context
import androidx.compose.material.icons.filled.Warning
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.FloatingActionButton
import androidx.compose.material3.FloatingActionButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.model.AlertType
import com.example.ui.components.AudioControlBadge
import com.example.ui.components.DemoModeBanner
import com.example.ui.components.EmergencyBroadcastDialog
import com.example.ui.components.GPSStatusBadge
import com.example.ui.components.LiveRouteMapView
import com.example.ui.components.SafetyStatusBadge
import com.example.ui.components.SpeedometerView
import com.example.ui.components.SuddenMovementSparklineCard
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
fun DashboardScreen(
    uiState: SmartDriveUiState,
    onStartTrip: () -> Unit,
    onStopTrip: () -> Unit,
    onToggleMute: () -> Unit,
    onTestAlert: (AlertType) -> Unit,
    onNavigateToTurnScreen: () -> Unit,
    onNavigateToStatsScreen: () -> Unit = {},
    onDismissRecoveredNotice: () -> Unit = {},
    onToggleMapFollowMode: () -> Unit = {},
    onToggleMapTheme: () -> Unit = {},
    onTriggerEmergencyVoice: () -> Unit = {},
    onTriggerLocationBroadcast: (Context) -> Unit = {},
    onTriggerFullSos: (Context) -> Unit = {},
    onDismissEmergencyNotice: () -> Unit = {},
    onMapStepUpdated: ((String, String, Int, String, Double, Double) -> Unit)? = null,
    onMapLocationUpdated: ((Double, Double, Float, Float) -> Unit)? = null,
    onMapVoiceAlert: ((String) -> Unit)? = null,
    onMapGpsStatusChanged: ((Boolean, String) -> Unit)? = null,
    modifier: Modifier = Modifier
) {
    var showEmergencyDialog by remember { mutableStateOf(false) }

    Box(
        modifier = modifier
            .fillMaxSize()
            .background(NavyBackground)
    ) {
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .padding(horizontal = 16.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp),
            contentPadding = PaddingValues(top = 16.dp, bottom = 96.dp)
        ) {
        // Top Header
        item {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Box(
                        modifier = Modifier
                            .size(40.dp)
                            .clip(RoundedCornerShape(10.dp))
                            .background(ElectricCyan.copy(alpha = 0.2f))
                            .border(1.dp, ElectricCyan, RoundedCornerShape(10.dp)),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            imageVector = Icons.Default.ElectricCar,
                            contentDescription = "SmartDrive AI Logo",
                            tint = ElectricCyan,
                            modifier = Modifier.size(24.dp)
                        )
                    }
                    Column {
                        Text(
                            text = "SmartDrive AI",
                            fontSize = 19.sp,
                            fontWeight = FontWeight.Black,
                            color = TextPrimary,
                            letterSpacing = 0.5.sp
                        )
                        Text(
                            text = "Vehicle Safety Assistant",
                            fontSize = 11.sp,
                            fontWeight = FontWeight.Medium,
                            color = TextSecondary
                        )
                    }
                }

                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    AudioControlBadge(
                        isMuted = uiState.isMuted,
                        isSpeaking = uiState.isSpeaking,
                        onToggleMute = onToggleMute
                    )
                }
            }
        }

        // Recovered Trip Crash Notice Banner
        if (uiState.recoveredTripNotice != null) {
            item {
                Surface(
                    modifier = Modifier.fillMaxWidth().testTag("crash_recovery_banner"),
                    shape = RoundedCornerShape(12.dp),
                    color = ElectricCyan.copy(alpha = 0.15f),
                    border = androidx.compose.foundation.BorderStroke(1.dp, ElectricCyan)
                ) {
                    Row(
                        modifier = Modifier.padding(12.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(10.dp),
                            modifier = Modifier.weight(1f)
                        ) {
                            Icon(
                                imageVector = Icons.Default.History,
                                contentDescription = "Crash Recovery",
                                tint = ElectricCyan,
                                modifier = Modifier.size(22.dp)
                            )
                            Text(
                                text = uiState.recoveredTripNotice,
                                fontSize = 12.sp,
                                fontWeight = FontWeight.SemiBold,
                                color = TextPrimary
                            )
                        }
                        IconButton(
                            onClick = onDismissRecoveredNotice,
                            modifier = Modifier.size(24.dp)
                        ) {
                            Icon(
                                imageVector = Icons.Default.Close,
                                contentDescription = "Dismiss",
                                tint = TextSecondary,
                                modifier = Modifier.size(16.dp)
                            )
                        }
                    }
                }
            }
        }

        // Emergency Broadcast Active Banner
        if (uiState.emergencyBroadcastStatusNotice != null || uiState.isEmergencyActive) {
            item {
                Surface(
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("emergency_broadcast_active_banner"),
                    shape = RoundedCornerShape(12.dp),
                    color = StatusAlertRed.copy(alpha = 0.18f),
                    border = androidx.compose.foundation.BorderStroke(1.5.dp, StatusAlertRed)
                ) {
                    Row(
                        modifier = Modifier.padding(12.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(10.dp),
                            modifier = Modifier.weight(1f)
                        ) {
                            Icon(
                                imageVector = Icons.Default.Warning,
                                contentDescription = "Emergency Alert",
                                tint = StatusAlertRed,
                                modifier = Modifier.size(24.dp)
                            )
                            Column {
                                Text(
                                    text = "EMERGENCY BROADCAST ACTIVE",
                                    color = StatusAlertRed,
                                    fontSize = 13.sp,
                                    fontWeight = FontWeight.Black
                                )
                                Text(
                                    text = uiState.emergencyBroadcastStatusNotice ?: "SOS alert triggered. Location broadcast active.",
                                    color = TextPrimary,
                                    fontSize = 11.sp
                                )
                            }
                        }
                        IconButton(
                            onClick = onDismissEmergencyNotice,
                            modifier = Modifier
                                .size(28.dp)
                                .testTag("dismiss_emergency_notice")
                        ) {
                            Icon(
                                imageVector = Icons.Default.Close,
                                contentDescription = "Dismiss Notice",
                                tint = TextSecondary,
                                modifier = Modifier.size(16.dp)
                            )
                        }
                    }
                }
            }
        }

        // Demo Mode Banner if active
        if (uiState.isDemoMode) {
            item {
                DemoModeBanner()
            }
        }

        // Status Badges Bar
        item {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                GPSStatusBadge(status = uiState.gpsStatus)
                SafetyStatusBadge(status = uiState.safetyStatus)
            }
        }

        // Active Auto-Save Status Pill when trip is running
        if (uiState.isTripActive) {
            item {
                Surface(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(10.dp),
                    color = NavySurfaceElevated,
                    border = androidx.compose.foundation.BorderStroke(1.dp, NavyBorder)
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(6.dp)
                        ) {
                            Icon(
                                imageVector = Icons.Default.CloudDone,
                                contentDescription = "Auto Save",
                                tint = StatusSafeGreen,
                                modifier = Modifier.size(14.dp)
                            )
                            Text(
                                text = "Room Database Auto-Save: Active (every 1 min)",
                                fontSize = 11.sp,
                                color = TextSecondary,
                                fontWeight = FontWeight.Medium
                            )
                        }
                        Text(
                            text = "Crash Protected",
                            fontSize = 10.sp,
                            fontWeight = FontWeight.Bold,
                            color = StatusSafeGreen
                        )
                    }
                }
            }
        }

        // Speedometer HUD Card
        item {
            Card(
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("speedometer_hud_card"),
                shape = RoundedCornerShape(20.dp),
                colors = CardDefaults.cardColors(containerColor = NavySurface),
                border = androidx.compose.foundation.BorderStroke(1.dp, NavyBorder)
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(vertical = 18.dp, horizontal = 16.dp),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    SpeedometerView(
                        currentSpeedKmh = uiState.currentSpeedKmh,
                        speedThresholdKmh = uiState.speedThresholdKmh
                    )

                    Spacer(modifier = Modifier.height(10.dp))

                    // Trip Live Metrics
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(12.dp))
                            .background(NavySurfaceElevated)
                            .padding(vertical = 10.dp, horizontal = 14.dp),
                        horizontalArrangement = Arrangement.SpaceAround
                    ) {
                        val minutes = uiState.tripDurationSeconds / 60
                        val seconds = uiState.tripDurationSeconds % 60
                        val formattedTime = String.format("%02d:%02d", minutes, seconds)

                        val distFormatted = if (uiState.totalDistanceKm < 0.1f && uiState.totalDistanceKm > 0f) {
                            String.format(java.util.Locale.US, "%.0f m", uiState.totalDistanceKm * 1000f)
                        } else {
                            String.format(java.util.Locale.US, "%.2f km", uiState.totalDistanceKm)
                        }

                        LiveMetricItem(label = "TIME", value = formattedTime)
                        LiveMetricItem(label = "DIST", value = distFormatted)
                        LiveMetricItem(label = "MAX", value = "${uiState.maxSpeedKmh.toInt()} km/h")
                        LiveMetricItem(label = "ALERTS", value = "${uiState.overspeedCount + uiState.suddenMovementCount}")
                    }

                    Spacer(modifier = Modifier.height(14.dp))

                    // Start/Stop Trip Primary Button
                    if (!uiState.isTripActive) {
                        Button(
                            onClick = onStartTrip,
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(52.dp)
                                .testTag("start_trip_button"),
                            shape = RoundedCornerShape(14.dp),
                            colors = ButtonDefaults.buttonColors(containerColor = StatusSafeGreen)
                        ) {
                            Icon(
                                imageVector = Icons.Default.PlayArrow,
                                contentDescription = "Start Trip",
                                tint = NavyBackground,
                                modifier = Modifier.size(24.dp)
                            )
                            Spacer(modifier = Modifier.width(8.dp))
                            Text(
                                text = "START SAFETY TRIP",
                                fontSize = 15.sp,
                                fontWeight = FontWeight.Bold,
                                color = NavyBackground,
                                letterSpacing = 1.sp
                            )
                        }
                    } else {
                        Button(
                            onClick = onStopTrip,
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(52.dp)
                                .testTag("stop_trip_button"),
                            shape = RoundedCornerShape(14.dp),
                            colors = ButtonDefaults.buttonColors(containerColor = StatusAlertRed)
                        ) {
                            Icon(
                                imageVector = Icons.Default.Stop,
                                contentDescription = "Stop Trip",
                                tint = Color.White,
                                modifier = Modifier.size(24.dp)
                            )
                            Spacer(modifier = Modifier.width(8.dp))
                            Text(
                                text = "END TRIP & VIEW REPORT",
                                fontSize = 15.sp,
                                fontWeight = FontWeight.Bold,
                                color = Color.White,
                                letterSpacing = 1.sp
                            )
                        }
                    }
                }
            }
        }

        // Live Navigation & Road Map Card
        item {
            Card(
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("dashboard_live_map_card"),
                shape = RoundedCornerShape(20.dp),
                colors = CardDefaults.cardColors(containerColor = NavySurface),
                border = androidx.compose.foundation.BorderStroke(1.dp, NavyBorder)
            ) {
                Column(modifier = Modifier.padding(14.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            Icon(
                                imageVector = Icons.Default.Map,
                                contentDescription = "Live Map",
                                tint = ElectricCyan,
                                modifier = Modifier.size(20.dp)
                            )
                            Column {
                                Text(
                                    text = "Live Route & Road Map",
                                    fontSize = 15.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = TextPrimary
                                )
                                Text(
                                    text = "Interactive vehicle navigation & street tracking",
                                    fontSize = 11.sp,
                                    color = TextSecondary
                                )
                            }
                        }

                        TextButton(
                            onClick = onNavigateToTurnScreen,
                            colors = ButtonDefaults.textButtonColors(contentColor = ElectricCyan),
                            modifier = Modifier.testTag("btn_dashboard_full_map")
                        ) {
                            Text("Full Map", fontSize = 12.sp, fontWeight = FontWeight.Bold)
                            Spacer(modifier = Modifier.width(4.dp))
                            Icon(
                                imageVector = Icons.AutoMirrored.Filled.ArrowForward,
                                contentDescription = "Open Full Map",
                                modifier = Modifier.size(14.dp)
                            )
                        }
                    }

                    Spacer(modifier = Modifier.height(10.dp))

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
                        onStepUpdated = onMapStepUpdated,
                        onLocationUpdated = onMapLocationUpdated,
                        onVoiceAlert = onMapVoiceAlert,
                        onGpsStatusChanged = onMapGpsStatusChanged,
                        showControls = true,
                        showOverlayHud = true,
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(260.dp)
                    )
                }
            }
        }

        // Active Voice Telemetry Pill
        if (uiState.isSpeaking) {
            item {
                Surface(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(12.dp),
                    color = ElectricCyan.copy(alpha = 0.15f),
                    border = androidx.compose.foundation.BorderStroke(1.dp, ElectricCyan)
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 14.dp, vertical = 10.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Default.RecordVoiceOver,
                            contentDescription = "Voice Active",
                            tint = ElectricCyan,
                            modifier = Modifier.size(22.dp)
                        )
                        Text(
                            text = "VOICE ALERT PLAYING: Speaking prompt in ${uiState.voiceLanguage.displayName}",
                            color = ElectricCyan,
                            fontSize = 12.sp,
                            fontWeight = FontWeight.Bold
                        )
                    }
                }
            }
        }

        // Feature A: Speed Alert Card
        item {
            SafetyFeatureCard(
                icon = Icons.Default.Speed,
                title = "Overspeed Monitor",
                description = "Warns when GPS speed > ${uiState.speedThresholdKmh} km/h",
                statusText = if (uiState.currentSpeedKmh > uiState.speedThresholdKmh) "OVERSPEED" else "SAFE",
                statusColor = if (uiState.currentSpeedKmh > uiState.speedThresholdKmh) StatusAlertRed else StatusSafeGreen,
                metricLabel = "Warnings Logged",
                metricValue = "${uiState.overspeedCount}",
                voiceQuote = "Voice: \"Reduce your speed. Drive safely.\"",
                onTestClick = { onTestAlert(AlertType.OVERSPEED) },
                testTag = "speed_feature_card"
            )
        }

        // Feature B: Upcoming Turn Alert Card
        item {
            SafetyFeatureCard(
                icon = if (uiState.upcomingTurn?.maneuverType?.contains("left") == true) Icons.Default.TurnLeft else Icons.Default.TurnRight,
                title = "Upcoming Turn Alert",
                description = uiState.upcomingTurn?.instruction ?: "Proceed along route",
                statusText = if (uiState.distanceToTurnMeters <= 160) "TURN IMMINENT" else "NEXT IN ${uiState.distanceToTurnMeters}m",
                statusColor = if (uiState.distanceToTurnMeters <= 160) StatusCautionAmber else ElectricCyan,
                metricLabel = "Turn Alerts",
                metricValue = "${uiState.turnAlertCount}",
                voiceQuote = "Voice: \"Go slow, turning point ahead.\"",
                onTestClick = { onTestAlert(AlertType.UPCOMING_TURN) },
                onCardClick = onNavigateToTurnScreen,
                testTag = "turn_feature_card"
            )
        }

        // Feature C: Sudden Movement Alert Card
        item {
            SafetyFeatureCard(
                icon = Icons.Default.Vibration,
                title = "Sudden Movement Alert",
                description = "Accelerometer sensitivity: ${uiState.sensitivity.title} (${uiState.sensitivity.thresholdG} m/s²)",
                statusText = if (uiState.currentGForce >= uiState.sensitivity.thresholdG) "JERK DETECTED" else "${String.format("%.1f", uiState.currentGForce)} m/s²",
                statusColor = if (uiState.currentGForce >= uiState.sensitivity.thresholdG) StatusAlertRed else StatusSafeGreen,
                metricLabel = "Jerk Events",
                metricValue = "${uiState.suddenMovementCount}",
                voiceQuote = "Voice: \"Warning! Drive carefully.\"",
                onTestClick = { onTestAlert(AlertType.SUDDEN_MOVEMENT) },
                testTag = "movement_feature_card"
            )
        }

        // Sudden Movement Sparkline & Timeline Telemetry Card
        item {
            SuddenMovementSparklineCard(
                uiState = uiState,
                onTestSuddenMovement = { onTestAlert(AlertType.SUDDEN_MOVEMENT) },
                modifier = Modifier.fillMaxWidth()
            )
        }

        // 30-Day Alert Trends & Recharts Analytics Banner
        item {
            Card(
                modifier = Modifier
                    .fillMaxWidth()
                    .clickable { onNavigateToStatsScreen() }
                    .testTag("dashboard_recharts_stats_banner"),
                shape = RoundedCornerShape(16.dp),
                colors = CardDefaults.cardColors(containerColor = NavySurface),
                border = androidx.compose.foundation.BorderStroke(1.dp, ElectricCyan.copy(alpha = 0.5f))
            ) {
                Row(
                    modifier = Modifier.padding(14.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        Box(
                            modifier = Modifier
                                .size(38.dp)
                                .clip(RoundedCornerShape(10.dp))
                                .background(ElectricCyan.copy(alpha = 0.2f)),
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(
                                imageVector = Icons.Default.BarChart,
                                contentDescription = "30-Day Stats",
                                tint = ElectricCyan,
                                modifier = Modifier.size(22.dp)
                            )
                        }
                        Column {
                            Text(
                                text = "30-Day Safety Alert Analytics",
                                fontSize = 14.sp,
                                fontWeight = FontWeight.Bold,
                                color = TextPrimary
                            )
                            Text(
                                text = "Interactive Recharts trends & telemetry",
                                fontSize = 11.sp,
                                color = TextSecondary
                            )
                        }
                    }

                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(4.dp)
                    ) {
                        Text(
                            text = "View",
                            fontSize = 12.sp,
                            fontWeight = FontWeight.Bold,
                            color = ElectricCyan
                        )
                        Icon(
                            imageVector = Icons.AutoMirrored.Filled.ArrowForward,
                            contentDescription = "Open Stats",
                            tint = ElectricCyan,
                            modifier = Modifier.size(14.dp)
                        )
                    }
                }
            }
        }

        // Disclaimer Note
        item {
            Text(
                text = "Note: Prototype assistance system for demonstrations. Mount phone firmly in dashboard mount prior to driving. Accelerometer detects phone displacement & deceleration, not verified collisions.",
                color = TextSecondary,
                fontSize = 11.sp,
                lineHeight = 15.sp,
                modifier = Modifier.padding(horizontal = 4.dp, vertical = 6.dp)
            )
        }
    }

    // Emergency SOS Floating Action Button
    FloatingActionButton(
        onClick = { showEmergencyDialog = true },
        modifier = Modifier
            .align(Alignment.BottomEnd)
            .padding(end = 16.dp, bottom = 20.dp)
            .testTag("emergency_fab"),
        containerColor = StatusAlertRed,
        contentColor = Color.White,
        shape = RoundedCornerShape(16.dp),
        elevation = FloatingActionButtonDefaults.elevation(defaultElevation = 6.dp)
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 14.dp, vertical = 10.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Icon(
                imageVector = Icons.Default.Warning,
                contentDescription = "Emergency SOS",
                tint = Color.White,
                modifier = Modifier.size(22.dp)
            )
            Text(
                text = "SOS",
                fontWeight = FontWeight.Black,
                fontSize = 14.sp,
                color = Color.White
            )
        }
    }

    // Emergency Action Modal Dialog
    if (showEmergencyDialog) {
        EmergencyBroadcastDialog(
            uiState = uiState,
            onTriggerEmergencyVoice = onTriggerEmergencyVoice,
            onTriggerLocationBroadcast = onTriggerLocationBroadcast,
            onTriggerFullSos = onTriggerFullSos,
            onDismiss = { showEmergencyDialog = false }
        )
    }
}
}

@Composable
private fun LiveMetricItem(label: String, value: String) {
    Column(horizontalAlignment = Alignment.CenterHorizontally) {
        Text(text = label, fontSize = 10.sp, color = TextSecondary, fontWeight = FontWeight.Bold)
        Spacer(modifier = Modifier.height(2.dp))
        Text(text = value, fontSize = 14.sp, color = TextPrimary, fontWeight = FontWeight.Bold)
    }
}

@Composable
fun SafetyFeatureCard(
    icon: ImageVector,
    title: String,
    description: String,
    statusText: String,
    statusColor: Color,
    metricLabel: String,
    metricValue: String,
    voiceQuote: String,
    onTestClick: () -> Unit,
    onCardClick: (() -> Unit)? = null,
    testTag: String
) {
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .then(if (onCardClick != null) Modifier.clickable { onCardClick() } else Modifier)
            .testTag(testTag),
        colors = CardDefaults.cardColors(containerColor = NavySurface),
        shape = RoundedCornerShape(16.dp),
        border = androidx.compose.foundation.BorderStroke(1.dp, NavyBorder)
    ) {
        Column(modifier = Modifier.padding(16.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Box(
                        modifier = Modifier
                            .size(36.dp)
                            .clip(RoundedCornerShape(8.dp))
                            .background(NavySurfaceElevated),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(imageVector = icon, contentDescription = title, tint = ElectricCyan, modifier = Modifier.size(20.dp))
                    }
                    Column {
                        Text(text = title, fontSize = 15.sp, fontWeight = FontWeight.Bold, color = TextPrimary)
                        Text(text = description, fontSize = 12.sp, color = TextSecondary)
                    }
                }

                Surface(
                    shape = RoundedCornerShape(8.dp),
                    color = statusColor.copy(alpha = 0.15f),
                    border = androidx.compose.foundation.BorderStroke(1.dp, statusColor.copy(alpha = 0.5f))
                ) {
                    Text(
                        text = statusText,
                        color = statusColor,
                        fontSize = 11.sp,
                        fontWeight = FontWeight.Bold,
                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
                    )
                }
            }

            Spacer(modifier = Modifier.height(10.dp))

            Text(
                text = voiceQuote,
                fontSize = 12.sp,
                color = ElectricCyan.copy(alpha = 0.9f),
                fontWeight = FontWeight.Medium
            )

            Spacer(modifier = Modifier.height(10.dp))

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(text = "$metricLabel: $metricValue", fontSize = 12.sp, color = TextSecondary, fontWeight = FontWeight.Medium)

                OutlinedButton(
                    onClick = onTestClick,
                    modifier = Modifier.height(34.dp),
                    shape = RoundedCornerShape(8.dp),
                    border = androidx.compose.foundation.BorderStroke(1.dp, NavyBorder),
                    contentPadding = PaddingValues(horizontal = 10.dp)
                ) {
                    Icon(
                        imageVector = Icons.AutoMirrored.Filled.VolumeUp,
                        contentDescription = "Test Voice Alert",
                        tint = ElectricCyan,
                        modifier = Modifier.size(14.dp)
                    )
                    Spacer(modifier = Modifier.width(4.dp))
                    Text(text = "Test Voice", fontSize = 11.sp, color = ElectricCyan, fontWeight = FontWeight.Bold)
                }
            }
        }
    }
}
