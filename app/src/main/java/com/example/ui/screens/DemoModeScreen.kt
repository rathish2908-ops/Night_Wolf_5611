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
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.VolumeUp
import androidx.compose.material.icons.filled.DeleteSweep
import androidx.compose.material.icons.filled.Navigation
import androidx.compose.material.icons.filled.RecordVoiceOver
import androidx.compose.material.icons.filled.Science
import androidx.compose.material.icons.filled.Speed
import androidx.compose.material.icons.filled.Vibration
import androidx.compose.material.icons.filled.Warning
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Slider
import androidx.compose.material3.SliderDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.SwitchDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.model.AlertEvent
import com.example.model.AlertType
import com.example.ui.components.DemoModeBanner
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
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

@Composable
fun DemoModeScreen(
    uiState: SmartDriveUiState,
    onToggleDemoMode: (Boolean) -> Unit,
    onSimulateSpeed: (Float) -> Unit,
    onSimulateTurnDistance: (Int) -> Unit,
    onSimulateSuddenMovement: (Float) -> Unit,
    onTestAlert: (AlertType) -> Unit,
    onClearAlertLog: () -> Unit,
    modifier: Modifier = Modifier
) {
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
                    text = "College Project Demo Console",
                    fontSize = 20.sp,
                    fontWeight = FontWeight.Bold,
                    color = TextPrimary
                )
                Text(
                    text = "Interactive presentation mode for viva & project demonstrations",
                    fontSize = 12.sp,
                    color = TextSecondary
                )
            }
        }

        // Main Demo Mode Toggle Card
        item {
            Card(
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("demo_mode_toggle_card"),
                shape = RoundedCornerShape(16.dp),
                colors = CardDefaults.cardColors(
                    containerColor = if (uiState.isDemoMode) StatusCautionAmber.copy(alpha = 0.12f) else NavySurface
                ),
                border = androidx.compose.foundation.BorderStroke(
                    1.dp,
                    if (uiState.isDemoMode) StatusCautionAmber else NavyBorder
                )
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(16.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        Box(
                            modifier = Modifier
                                .size(42.dp)
                                .clip(RoundedCornerShape(10.dp))
                                .background(if (uiState.isDemoMode) StatusCautionAmber.copy(alpha = 0.2f) else NavySurfaceElevated),
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(
                                imageVector = Icons.Default.Science,
                                contentDescription = "Demo Mode",
                                tint = if (uiState.isDemoMode) StatusCautionAmber else ElectricCyan,
                                modifier = Modifier.size(24.dp)
                            )
                        }
                        Column {
                            Text(
                                text = "Presentation Demo Mode",
                                fontSize = 15.sp,
                                fontWeight = FontWeight.Bold,
                                color = TextPrimary
                            )
                            Text(
                                text = if (uiState.isDemoMode) "Simulated telemetry enabled" else "Switch on for lab presentation",
                                fontSize = 12.sp,
                                color = TextSecondary
                            )
                        }
                    }

                    Switch(
                        checked = uiState.isDemoMode,
                        onCheckedChange = onToggleDemoMode,
                        colors = SwitchDefaults.colors(
                            checkedThumbColor = StatusCautionAmber,
                            checkedTrackColor = StatusCautionAmber.copy(alpha = 0.3f),
                            uncheckedThumbColor = TextSecondary,
                            uncheckedTrackColor = NavySurfaceElevated
                        ),
                        modifier = Modifier.testTag("demo_mode_switch")
                    )
                }
            }
        }

        if (uiState.isDemoMode) {
            item {
                DemoModeBanner()
            }
        }

        // Scenario 1: Speed Simulator
        item {
            Card(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(16.dp),
                colors = CardDefaults.cardColors(containerColor = NavySurface),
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
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            Icon(imageVector = Icons.Default.Speed, contentDescription = "Speed", tint = ElectricCyan, modifier = Modifier.size(20.dp))
                            Text(text = "Scenario 1: Speed Simulator", fontSize = 14.sp, fontWeight = FontWeight.Bold, color = TextPrimary)
                        }
                        Text(
                            text = "${uiState.currentSpeedKmh.toInt()} km/h",
                            fontSize = 16.sp,
                            fontWeight = FontWeight.Black,
                            color = if (uiState.currentSpeedKmh > uiState.speedThresholdKmh) StatusAlertRed else ElectricCyan
                        )
                    }

                    Spacer(modifier = Modifier.height(8.dp))

                    Slider(
                        value = uiState.currentSpeedKmh,
                        onValueChange = onSimulateSpeed,
                        valueRange = 0f..140f,
                        colors = SliderDefaults.colors(
                            thumbColor = ElectricCyan,
                            activeTrackColor = ElectricCyan,
                            inactiveTrackColor = NavyBorder
                        ),
                        modifier = Modifier.testTag("demo_speed_slider")
                    )

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        DemoActionButton(
                            label = "45 km/h (Normal)",
                            color = StatusSafeGreen,
                            onClick = { onSimulateSpeed(45f) },
                            modifier = Modifier.weight(1f)
                        )
                        DemoActionButton(
                            label = "55 km/h (Near Limit)",
                            color = StatusCautionAmber,
                            onClick = { onSimulateSpeed(55f) },
                            modifier = Modifier.weight(1f)
                        )
                        DemoActionButton(
                            label = "85 km/h (Overspeed!)",
                            color = StatusAlertRed,
                            onClick = { onSimulateSpeed(85f) },
                            modifier = Modifier.weight(1f)
                        )
                    }
                }
            }
        }

        // Scenario 2: Upcoming Turn Simulator
        item {
            Card(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(16.dp),
                colors = CardDefaults.cardColors(containerColor = NavySurface),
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
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            Icon(imageVector = Icons.Default.Navigation, contentDescription = "Turn", tint = ElectricCyan, modifier = Modifier.size(20.dp))
                            Text(text = "Scenario 2: Turn Distance Simulator", fontSize = 14.sp, fontWeight = FontWeight.Bold, color = TextPrimary)
                        }
                        Text(
                            text = "${uiState.distanceToTurnMeters}m",
                            fontSize = 16.sp,
                            fontWeight = FontWeight.Black,
                            color = if (uiState.distanceToTurnMeters <= 160) StatusCautionAmber else ElectricCyan
                        )
                    }

                    Spacer(modifier = Modifier.height(8.dp))

                    Slider(
                        value = uiState.distanceToTurnMeters.toFloat(),
                        onValueChange = { onSimulateTurnDistance(it.toInt()) },
                        valueRange = 20f..600f,
                        colors = SliderDefaults.colors(
                            thumbColor = StatusCautionAmber,
                            activeTrackColor = StatusCautionAmber,
                            inactiveTrackColor = NavyBorder
                        ),
                        modifier = Modifier.testTag("demo_turn_slider")
                    )

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        DemoActionButton(
                            label = "450m (Distant)",
                            color = ElectricCyan,
                            onClick = { onSimulateTurnDistance(450) },
                            modifier = Modifier.weight(1f)
                        )
                        DemoActionButton(
                            label = "Trigger Turn Alert (120m)",
                            color = StatusCautionAmber,
                            onClick = { onSimulateTurnDistance(120) },
                            modifier = Modifier.weight(1.4f)
                        )
                    }
                }
            }
        }

        // Scenario 3: Sudden Movement Simulator
        item {
            Card(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(16.dp),
                colors = CardDefaults.cardColors(containerColor = NavySurface),
                border = androidx.compose.foundation.BorderStroke(1.dp, NavyBorder)
            ) {
                Column(modifier = Modifier.padding(16.dp)) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Icon(imageVector = Icons.Default.Vibration, contentDescription = "Movement", tint = ElectricCyan, modifier = Modifier.size(20.dp))
                        Text(text = "Scenario 3: Sudden Jerk / Movement", fontSize = 14.sp, fontWeight = FontWeight.Bold, color = TextPrimary)
                    }

                    Spacer(modifier = Modifier.height(8.dp))
                    Text(
                        text = "Simulates acceleration spikes matching abrupt vehicle braking or harsh swerve maneuvers.",
                        fontSize = 12.sp,
                        color = TextSecondary
                    )

                    Spacer(modifier = Modifier.height(10.dp))

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        DemoActionButton(
                            label = "Heavy Brake (12.5 m/s²)",
                            color = StatusCautionAmber,
                            onClick = { onSimulateSuddenMovement(12.5f) },
                            modifier = Modifier.weight(1f)
                        )
                        DemoActionButton(
                            label = "Severe Jerk (18.0 m/s²)",
                            color = StatusAlertRed,
                            onClick = { onSimulateSuddenMovement(18.0f) },
                            modifier = Modifier.weight(1f)
                        )
                    }
                }
            }
        }

        // Direct Voice Alert Triggers
        item {
            Card(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(16.dp),
                colors = CardDefaults.cardColors(containerColor = NavySurface),
                border = androidx.compose.foundation.BorderStroke(1.dp, NavyBorder)
            ) {
                Column(modifier = Modifier.padding(16.dp)) {
                    Text(text = "Instant Voice Alert Audio Checks", fontSize = 14.sp, fontWeight = FontWeight.Bold, color = TextPrimary)
                    Text(
                        text = "Current voice output language: ${uiState.voiceLanguage.displayName}",
                        fontSize = 12.sp,
                        color = TextSecondary
                    )

                    Spacer(modifier = Modifier.height(10.dp))

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Button(
                            onClick = { onTestAlert(AlertType.OVERSPEED) },
                            colors = ButtonDefaults.buttonColors(containerColor = StatusAlertRed),
                            modifier = Modifier.weight(1f),
                            shape = RoundedCornerShape(8.dp),
                            contentPadding = PaddingValues(vertical = 8.dp)
                        ) {
                            Text("Overspeed", fontSize = 11.sp, fontWeight = FontWeight.Bold)
                        }

                        Button(
                            onClick = { onTestAlert(AlertType.UPCOMING_TURN) },
                            colors = ButtonDefaults.buttonColors(containerColor = StatusCautionAmber),
                            modifier = Modifier.weight(1f),
                            shape = RoundedCornerShape(8.dp),
                            contentPadding = PaddingValues(vertical = 8.dp)
                        ) {
                            Text("Turn Ahead", fontSize = 11.sp, fontWeight = FontWeight.Bold, color = NavyBackground)
                        }

                        Button(
                            onClick = { onTestAlert(AlertType.SUDDEN_MOVEMENT) },
                            colors = ButtonDefaults.buttonColors(containerColor = ElectricCyan),
                            modifier = Modifier.weight(1f),
                            shape = RoundedCornerShape(8.dp),
                            contentPadding = PaddingValues(vertical = 8.dp)
                        ) {
                            Text("Sudden Jerk", fontSize = 11.sp, fontWeight = FontWeight.Bold, color = NavyBackground)
                        }
                    }
                }
            }
        }

        // Live Alert Log
        item {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = "Recent Safety Alert Log (${uiState.recentAlerts.size})",
                    fontSize = 14.sp,
                    fontWeight = FontWeight.Bold,
                    color = TextPrimary
                )
                if (uiState.recentAlerts.isNotEmpty()) {
                    IconButton(onClick = onClearAlertLog) {
                        Icon(imageVector = Icons.Default.DeleteSweep, contentDescription = "Clear Log", tint = TextSecondary)
                    }
                }
            }
        }

        if (uiState.recentAlerts.isEmpty()) {
            item {
                Surface(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(12.dp),
                    color = NavySurface,
                    border = androidx.compose.foundation.BorderStroke(1.dp, NavyBorder)
                ) {
                    Text(
                        text = "No alerts logged yet. Use the simulator buttons above or start a trip.",
                        fontSize = 12.sp,
                        color = TextSecondary,
                        modifier = Modifier.padding(16.dp)
                    )
                }
            }
        } else {
            items(uiState.recentAlerts) { event ->
                AlertLogItem(event = event)
            }
        }
    }
}

@Composable
private fun DemoActionButton(
    label: String,
    color: Color,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    OutlinedButton(
        onClick = onClick,
        modifier = modifier.height(38.dp),
        shape = RoundedCornerShape(8.dp),
        border = androidx.compose.foundation.BorderStroke(1.dp, color),
        contentPadding = PaddingValues(horizontal = 6.dp)
    ) {
        Text(text = label, fontSize = 11.sp, fontWeight = FontWeight.Bold, color = color)
    }
}

@Composable
private fun AlertLogItem(event: AlertEvent) {
    val formatter = SimpleDateFormat("HH:mm:ss", Locale.getDefault())
    val timeFormatted = formatter.format(Date(event.timestamp))

    val (color, icon) = when (event.type) {
        AlertType.OVERSPEED -> Pair(StatusAlertRed, Icons.Default.Speed)
        AlertType.UPCOMING_TURN -> Pair(StatusCautionAmber, Icons.Default.Navigation)
        AlertType.SUDDEN_MOVEMENT -> Pair(ElectricCyan, Icons.Default.Vibration)
        AlertType.EMERGENCY_BROADCAST -> Pair(StatusAlertRed, Icons.Default.Warning)
    }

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
                    .size(32.dp)
                    .clip(CircleShape)
                    .background(color.copy(alpha = 0.2f)),
                contentAlignment = Alignment.Center
            ) {
                Icon(imageVector = icon, contentDescription = event.type.title, tint = color, modifier = Modifier.size(18.dp))
            }

            Column(modifier = Modifier.weight(1f)) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    Text(text = event.type.title, fontSize = 13.sp, fontWeight = FontWeight.Bold, color = TextPrimary)
                    if (event.isDemo) {
                        Surface(
                            shape = RoundedCornerShape(4.dp),
                            color = StatusCautionAmber.copy(alpha = 0.2f)
                        ) {
                            Text(
                                text = "DEMO",
                                fontSize = 9.sp,
                                fontWeight = FontWeight.Bold,
                                color = StatusCautionAmber,
                                modifier = Modifier.padding(horizontal = 4.dp, vertical = 2.dp)
                            )
                        }
                    }
                }
                Text(text = event.message, fontSize = 11.sp, color = TextSecondary)
            }

            Text(text = timeFormatted, fontSize = 11.sp, color = TextSecondary, fontWeight = FontWeight.Medium)
        }
    }
}
