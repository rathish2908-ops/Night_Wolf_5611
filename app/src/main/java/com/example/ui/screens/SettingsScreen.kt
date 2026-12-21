package com.example.ui.screens

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.expandVertically
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.shrinkVertically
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
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.TurnRight
import androidx.compose.material.icons.filled.Description
import androidx.compose.material.icons.filled.FileUpload
import androidx.compose.material.icons.filled.GpsFixed
import androidx.compose.material.icons.filled.LocationOn
import androidx.compose.material.icons.filled.NotificationsActive
import androidx.compose.material.icons.filled.NotificationsOff
import androidx.compose.material.icons.filled.RecordVoiceOver
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material.icons.filled.Remove
import androidx.compose.material.icons.filled.RestartAlt
import androidx.compose.material.icons.filled.Shield
import androidx.compose.material.icons.filled.Speed
import androidx.compose.material.icons.filled.TableChart
import androidx.compose.material.icons.filled.Tune
import androidx.compose.material.icons.filled.Vibration
import androidx.compose.material.icons.filled.VolumeMute
import androidx.compose.material.icons.filled.VolumeUp
import androidx.compose.material.icons.filled.Warning
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Slider
import androidx.compose.material3.SliderDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.SwitchDefaults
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
import com.example.model.ExportFormat
import com.example.model.GPSStatus
import com.example.model.SensitivityLevel
import com.example.model.VoiceLanguage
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
fun SettingsScreen(
    uiState: SmartDriveUiState,
    onSetSpeedThreshold: (Int) -> Unit,
    onToggleOverspeedDetection: (Boolean) -> Unit = {},
    onToggleSuddenMovement: (Boolean) -> Unit = {},
    onSetSensitivity: (SensitivityLevel) -> Unit,
    onToggleUpcomingTurnAlerts: (Boolean) -> Unit = {},
    onSetTurnAlertDistanceThreshold: (Int) -> Unit = {},
    onSetVoiceLanguage: (VoiceLanguage) -> Unit,
    onToggleMute: () -> Unit,
    onTestAlert: (AlertType) -> Unit = {},
    onSetExportFormat: (ExportFormat) -> Unit,
    onResetSettings: () -> Unit = {},
    onRequestLocationPermission: () -> Unit,
    modifier: Modifier = Modifier
) {
    val speedPresets = listOf(
        Pair(30, "School Zone"),
        Pair(50, "City Limit"),
        Pair(60, "Arterial"),
        Pair(80, "Highway"),
        Pair(100, "Expressway"),
        Pair(120, "Freeway")
    )

    val turnDistancePresets = listOf(
        Pair(100, "100m • City"),
        Pair(160, "160m • Standard"),
        Pair(250, "250m • Highway"),
        Pair(400, "400m • Advance")
    )

    var showResetDialog by remember { mutableStateOf(false) }

    LazyColumn(
        modifier = modifier
            .fillMaxSize()
            .background(NavyBackground)
            .padding(horizontal = 16.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp),
        contentPadding = PaddingValues(top = 16.dp, bottom = 100.dp)
    ) {
        // Top Header
        item {
            Column {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Box(
                        modifier = Modifier
                            .size(36.dp)
                            .clip(RoundedCornerShape(10.dp))
                            .background(ElectricCyan.copy(alpha = 0.15f)),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            imageVector = Icons.Default.Tune,
                            contentDescription = "Settings",
                            tint = ElectricCyan,
                            modifier = Modifier.size(22.dp)
                        )
                    }
                    Column {
                        Text(
                            text = "Safety & Detection Settings",
                            fontSize = 20.sp,
                            fontWeight = FontWeight.Bold,
                            color = TextPrimary
                        )
                        Text(
                            text = "Customize thresholds, speed limits & detection engine toggles",
                            fontSize = 12.sp,
                            color = TextSecondary
                        )
                    }
                }
            }
        }

        // SECTION 1: OVERSPEED ALERT THRESHOLD & DETECTION FEATURE
        item {
            Card(
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("card_overspeed_settings"),
                shape = RoundedCornerShape(16.dp),
                colors = CardDefaults.cardColors(containerColor = NavySurface),
                border = androidx.compose.foundation.BorderStroke(1.dp, NavyBorder)
            ) {
                Column(modifier = Modifier.padding(16.dp)) {
                    // Feature Master Switch Row
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(10.dp),
                            modifier = Modifier.weight(1f)
                        ) {
                            Box(
                                modifier = Modifier
                                    .size(38.dp)
                                    .clip(RoundedCornerShape(8.dp))
                                    .background(
                                        if (uiState.isOverspeedDetectionEnabled) ElectricCyan.copy(alpha = 0.15f)
                                        else NavySurfaceElevated
                                    ),
                                contentAlignment = Alignment.Center
                            ) {
                                Icon(
                                    imageVector = Icons.Default.Speed,
                                    contentDescription = "Overspeed",
                                    tint = if (uiState.isOverspeedDetectionEnabled) ElectricCyan else TextSecondary,
                                    modifier = Modifier.size(22.dp)
                                )
                            }
                            Column {
                                Text(
                                    text = "Overspeed Alert Detection",
                                    fontSize = 15.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = TextPrimary
                                )
                                Text(
                                    text = if (uiState.isOverspeedDetectionEnabled)
                                        "Voice & visual warning active at >${uiState.speedThresholdKmh} km/h"
                                    else "Overspeed warning engine disabled",
                                    fontSize = 11.sp,
                                    color = if (uiState.isOverspeedDetectionEnabled) ElectricCyan else TextSecondary
                                )
                            }
                        }

                        Switch(
                            checked = uiState.isOverspeedDetectionEnabled,
                            onCheckedChange = { onToggleOverspeedDetection(it) },
                            colors = SwitchDefaults.colors(
                                checkedThumbColor = ElectricCyan,
                                checkedTrackColor = ElectricCyan.copy(alpha = 0.35f),
                                uncheckedThumbColor = TextSecondary,
                                uncheckedTrackColor = NavySurfaceElevated
                            ),
                            modifier = Modifier.testTag("toggle_overspeed_detection")
                        )
                    }

                    // Expandable Customization Section when feature is enabled
                    AnimatedVisibility(
                        visible = uiState.isOverspeedDetectionEnabled,
                        enter = fadeIn() + expandVertically(),
                        exit = fadeOut() + shrinkVertically()
                    ) {
                        Column(modifier = Modifier.padding(top = 16.dp)) {
                            // Threshold Value Display Banner with Stepper Buttons
                            Surface(
                                shape = RoundedCornerShape(12.dp),
                                color = NavySurfaceElevated,
                                border = androidx.compose.foundation.BorderStroke(1.dp, NavyBorder),
                                modifier = Modifier.fillMaxWidth()
                            ) {
                                Row(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .padding(horizontal = 14.dp, vertical = 10.dp),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Column {
                                        Text(
                                            text = "Maximum Speed Limit Threshold",
                                            fontSize = 11.sp,
                                            color = TextSecondary,
                                            fontWeight = FontWeight.Medium
                                        )
                                        Row(
                                            verticalAlignment = Alignment.Bottom,
                                            horizontalArrangement = Arrangement.spacedBy(6.dp)
                                        ) {
                                            Text(
                                                text = "${uiState.speedThresholdKmh}",
                                                fontSize = 28.sp,
                                                fontWeight = FontWeight.Black,
                                                color = when {
                                                    uiState.speedThresholdKmh <= 50 -> StatusSafeGreen
                                                    uiState.speedThresholdKmh <= 80 -> ElectricCyan
                                                    uiState.speedThresholdKmh <= 100 -> StatusCautionAmber
                                                    else -> StatusAlertRed
                                                }
                                            )
                                            Text(
                                                text = "km/h",
                                                fontSize = 14.sp,
                                                fontWeight = FontWeight.Bold,
                                                color = TextSecondary,
                                                modifier = Modifier.padding(bottom = 4.dp)
                                            )
                                        }
                                    }

                                    // Steppers for +/- 5 km/h
                                    Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                                        IconButton(
                                            onClick = { onSetSpeedThreshold((uiState.speedThresholdKmh - 5).coerceAtLeast(20)) },
                                            modifier = Modifier
                                                .size(38.dp)
                                                .clip(RoundedCornerShape(8.dp))
                                                .background(NavyBackground)
                                                .border(1.dp, NavyBorder, RoundedCornerShape(8.dp))
                                                .testTag("stepper_speed_minus")
                                        ) {
                                            Icon(
                                                imageVector = Icons.Default.Remove,
                                                contentDescription = "Decrease limit by 5 km/h",
                                                tint = TextPrimary,
                                                modifier = Modifier.size(18.dp)
                                            )
                                        }

                                        IconButton(
                                            onClick = { onSetSpeedThreshold((uiState.speedThresholdKmh + 5).coerceAtMost(160)) },
                                            modifier = Modifier
                                                .size(38.dp)
                                                .clip(RoundedCornerShape(8.dp))
                                                .background(NavyBackground)
                                                .border(1.dp, NavyBorder, RoundedCornerShape(8.dp))
                                                .testTag("stepper_speed_plus")
                                        ) {
                                            Icon(
                                                imageVector = Icons.Default.Add,
                                                contentDescription = "Increase limit by 5 km/h",
                                                tint = ElectricCyan,
                                                modifier = Modifier.size(18.dp)
                                            )
                                        }
                                    }
                                }
                            }

                            Spacer(modifier = Modifier.height(10.dp))

                            // Interactive Slider (20 to 140 km/h)
                            Slider(
                                value = uiState.speedThresholdKmh.toFloat(),
                                onValueChange = { onSetSpeedThreshold(it.toInt()) },
                                valueRange = 20f..140f,
                                steps = 23, // 5 km/h increments
                                colors = SliderDefaults.colors(
                                    thumbColor = ElectricCyan,
                                    activeTrackColor = ElectricCyan,
                                    inactiveTrackColor = NavyBorder
                                ),
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .testTag("speed_threshold_slider")
                            )

                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween
                            ) {
                                Text("20 km/h (Min)", fontSize = 10.sp, color = TextSecondary)
                                Text("Caution at ${(uiState.speedThresholdKmh * 0.85).toInt()} km/h", fontSize = 10.sp, color = StatusCautionAmber)
                                Text("140 km/h (Max)", fontSize = 10.sp, color = TextSecondary)
                            }

                            Spacer(modifier = Modifier.height(12.dp))

                            // Speed Presets Grid
                            Text(
                                text = "Quick Speed Presets",
                                fontSize = 11.sp,
                                fontWeight = FontWeight.SemiBold,
                                color = TextSecondary
                            )

                            Spacer(modifier = Modifier.height(6.dp))

                            Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                                val chunked = speedPresets.chunked(3)
                                chunked.forEach { rowPresets ->
                                    Row(
                                        modifier = Modifier.fillMaxWidth(),
                                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                                    ) {
                                        rowPresets.forEach { (presetKmh, label) ->
                                            val isSelected = uiState.speedThresholdKmh == presetKmh
                                            FilterChip(
                                                selected = isSelected,
                                                onClick = { onSetSpeedThreshold(presetKmh) },
                                                label = {
                                                    Column(
                                                        horizontalAlignment = Alignment.CenterHorizontally,
                                                        modifier = Modifier.fillMaxWidth()
                                                    ) {
                                                        Text(
                                                            text = "$presetKmh km/h",
                                                            fontSize = 11.sp,
                                                            fontWeight = FontWeight.Bold
                                                        )
                                                        Text(
                                                            text = label,
                                                            fontSize = 9.sp,
                                                            maxLines = 1
                                                        )
                                                    }
                                                },
                                                colors = FilterChipDefaults.filterChipColors(
                                                    selectedContainerColor = ElectricCyan,
                                                    selectedLabelColor = NavyBackground,
                                                    containerColor = NavySurfaceElevated,
                                                    labelColor = TextSecondary
                                                ),
                                                border = FilterChipDefaults.filterChipBorder(
                                                    enabled = true,
                                                    selected = isSelected,
                                                    borderColor = if (isSelected) ElectricCyan else NavyBorder
                                                ),
                                                modifier = Modifier
                                                    .weight(1f)
                                                    .testTag("speed_preset_$presetKmh")
                                            )
                                        }
                                    }
                                }
                            }
                        }
                    }
                }
            }
        }

        // SECTION 2: SUDDEN MOVEMENT DETECTION FEATURE TOGGLE & SENSITIVITY
        item {
            Card(
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("card_sudden_movement_settings"),
                shape = RoundedCornerShape(16.dp),
                colors = CardDefaults.cardColors(containerColor = NavySurface),
                border = androidx.compose.foundation.BorderStroke(1.dp, NavyBorder)
            ) {
                Column(modifier = Modifier.padding(16.dp)) {
                    // Feature Master Switch Row
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(10.dp),
                            modifier = Modifier.weight(1f)
                        ) {
                            Box(
                                modifier = Modifier
                                    .size(38.dp)
                                    .clip(RoundedCornerShape(8.dp))
                                    .background(
                                        if (uiState.isSuddenMovementDetectionEnabled) StatusCautionAmber.copy(alpha = 0.15f)
                                        else NavySurfaceElevated
                                    ),
                                contentAlignment = Alignment.Center
                            ) {
                                Icon(
                                    imageVector = Icons.Default.Vibration,
                                    contentDescription = "Sudden Movement",
                                    tint = if (uiState.isSuddenMovementDetectionEnabled) StatusCautionAmber else TextSecondary,
                                    modifier = Modifier.size(22.dp)
                                )
                            }
                            Column {
                                Text(
                                    text = "Sudden Movement Detection",
                                    fontSize = 15.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = TextPrimary
                                )
                                Text(
                                    text = if (uiState.isSuddenMovementDetectionEnabled)
                                        "Accelerometer jerk monitoring (${uiState.sensitivity.title})"
                                    else "Harsh braking & swerve alerts disabled",
                                    fontSize = 11.sp,
                                    color = if (uiState.isSuddenMovementDetectionEnabled) StatusCautionAmber else TextSecondary
                                )
                            }
                        }

                        Switch(
                            checked = uiState.isSuddenMovementDetectionEnabled,
                            onCheckedChange = { onToggleSuddenMovement(it) },
                            colors = SwitchDefaults.colors(
                                checkedThumbColor = StatusCautionAmber,
                                checkedTrackColor = StatusCautionAmber.copy(alpha = 0.35f),
                                uncheckedThumbColor = TextSecondary,
                                uncheckedTrackColor = NavySurfaceElevated
                            ),
                            modifier = Modifier.testTag("toggle_sudden_movement")
                        )
                    }

                    // Expandable Sensitivity Selection
                    AnimatedVisibility(
                        visible = uiState.isSuddenMovementDetectionEnabled,
                        enter = fadeIn() + expandVertically(),
                        exit = fadeOut() + shrinkVertically()
                    ) {
                        Column(modifier = Modifier.padding(top = 16.dp)) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Text(
                                    text = "Movement Trigger Sensitivity",
                                    fontSize = 12.sp,
                                    fontWeight = FontWeight.SemiBold,
                                    color = TextSecondary
                                )
                                Surface(
                                    shape = RoundedCornerShape(6.dp),
                                    color = NavySurfaceElevated,
                                    border = androidx.compose.foundation.BorderStroke(1.dp, NavyBorder)
                                ) {
                                    Text(
                                        text = "Live: ${String.format("%.1f", uiState.currentGForce)} m/s²",
                                        fontSize = 10.sp,
                                        fontWeight = FontWeight.Bold,
                                        color = ElectricCyan,
                                        modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp)
                                    )
                                }
                            }

                            Spacer(modifier = Modifier.height(8.dp))

                            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                                SensitivityLevel.values().forEach { level ->
                                    val isSelected = uiState.sensitivity == level
                                    Surface(
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .clip(RoundedCornerShape(10.dp))
                                            .border(
                                                1.dp,
                                                if (isSelected) StatusCautionAmber else NavyBorder,
                                                RoundedCornerShape(10.dp)
                                            )
                                            .testTag("sensitivity_option_${level.name.lowercase()}"),
                                        color = if (isSelected) StatusCautionAmber.copy(alpha = 0.12f) else NavySurfaceElevated,
                                        onClick = { onSetSensitivity(level) }
                                    ) {
                                        Row(
                                            modifier = Modifier.padding(12.dp),
                                            horizontalArrangement = Arrangement.SpaceBetween,
                                            verticalAlignment = Alignment.CenterVertically
                                        ) {
                                            Column(modifier = Modifier.weight(1f)) {
                                                Row(
                                                    verticalAlignment = Alignment.CenterVertically,
                                                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                                                ) {
                                                    Text(
                                                        text = level.title,
                                                        fontSize = 13.sp,
                                                        fontWeight = FontWeight.Bold,
                                                        color = if (isSelected) StatusCautionAmber else TextPrimary
                                                    )
                                                    Surface(
                                                        shape = RoundedCornerShape(4.dp),
                                                        color = NavyBackground
                                                    ) {
                                                        Text(
                                                            text = "${level.thresholdG} m/s²",
                                                            fontSize = 10.sp,
                                                            color = if (isSelected) StatusCautionAmber else TextSecondary,
                                                            modifier = Modifier.padding(horizontal = 5.dp, vertical = 1.dp)
                                                        )
                                                    }
                                                }
                                                Text(
                                                    text = level.description,
                                                    fontSize = 11.sp,
                                                    color = TextSecondary
                                                )
                                            }
                                            if (isSelected) {
                                                Icon(
                                                    imageVector = Icons.Default.CheckCircle,
                                                    contentDescription = "Selected",
                                                    tint = StatusCautionAmber,
                                                    modifier = Modifier.size(18.dp)
                                                )
                                            }
                                        }
                                    }
                                }
                            }
                        }
                    }
                }
            }
        }

        // SECTION 3: UPCOMING TURN NOTIFICATIONS FEATURE TOGGLE & DISTANCE
        item {
            Card(
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("card_upcoming_turn_settings"),
                shape = RoundedCornerShape(16.dp),
                colors = CardDefaults.cardColors(containerColor = NavySurface),
                border = androidx.compose.foundation.BorderStroke(1.dp, NavyBorder)
            ) {
                Column(modifier = Modifier.padding(16.dp)) {
                    // Feature Master Switch Row
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(10.dp),
                            modifier = Modifier.weight(1f)
                        ) {
                            Box(
                                modifier = Modifier
                                    .size(38.dp)
                                    .clip(RoundedCornerShape(8.dp))
                                    .background(
                                        if (uiState.isUpcomingTurnAlertsEnabled) ElectricCyan.copy(alpha = 0.15f)
                                        else NavySurfaceElevated
                                    ),
                                contentAlignment = Alignment.Center
                            ) {
                                Icon(
                                    imageVector = Icons.Default.TurnRight,
                                    contentDescription = "Upcoming Turn",
                                    tint = if (uiState.isUpcomingTurnAlertsEnabled) ElectricCyan else TextSecondary,
                                    modifier = Modifier.size(22.dp)
                                )
                            }
                            Column {
                                Text(
                                    text = "Upcoming Turn Notifications",
                                    fontSize = 15.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = TextPrimary
                                )
                                Text(
                                    text = if (uiState.isUpcomingTurnAlertsEnabled)
                                        "Advance voice notice at ${uiState.turnAlertDistanceThresholdMeters}m ahead"
                                    else "Turn-by-turn prompts silenced",
                                    fontSize = 11.sp,
                                    color = if (uiState.isUpcomingTurnAlertsEnabled) ElectricCyan else TextSecondary
                                )
                            }
                        }

                        Switch(
                            checked = uiState.isUpcomingTurnAlertsEnabled,
                            onCheckedChange = { onToggleUpcomingTurnAlerts(it) },
                            colors = SwitchDefaults.colors(
                                checkedThumbColor = ElectricCyan,
                                checkedTrackColor = ElectricCyan.copy(alpha = 0.35f),
                                uncheckedThumbColor = TextSecondary,
                                uncheckedTrackColor = NavySurfaceElevated
                            ),
                            modifier = Modifier.testTag("toggle_upcoming_turn")
                        )
                    }

                    // Expandable Advance Distance Customization
                    AnimatedVisibility(
                        visible = uiState.isUpcomingTurnAlertsEnabled,
                        enter = fadeIn() + expandVertically(),
                        exit = fadeOut() + shrinkVertically()
                    ) {
                        Column(modifier = Modifier.padding(top = 16.dp)) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Text(
                                    text = "Alert Distance Ahead",
                                    fontSize = 12.sp,
                                    fontWeight = FontWeight.SemiBold,
                                    color = TextSecondary
                                )
                                Text(
                                    text = "${uiState.turnAlertDistanceThresholdMeters} meters",
                                    fontSize = 13.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = ElectricCyan
                                )
                            }

                            Spacer(modifier = Modifier.height(8.dp))

                            // Quick Distance Presets
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.spacedBy(6.dp)
                            ) {
                                turnDistancePresets.forEach { (distMeters, label) ->
                                    val isSelected = uiState.turnAlertDistanceThresholdMeters == distMeters
                                    FilterChip(
                                        selected = isSelected,
                                        onClick = { onSetTurnAlertDistanceThreshold(distMeters) },
                                        label = {
                                            Text(
                                                text = label,
                                                fontSize = 10.sp,
                                                fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Normal
                                            )
                                        },
                                        colors = FilterChipDefaults.filterChipColors(
                                            selectedContainerColor = ElectricCyan,
                                            selectedLabelColor = NavyBackground,
                                            containerColor = NavySurfaceElevated,
                                            labelColor = TextSecondary
                                        ),
                                        border = FilterChipDefaults.filterChipBorder(
                                            enabled = true,
                                            selected = isSelected,
                                            borderColor = if (isSelected) ElectricCyan else NavyBorder
                                        ),
                                        modifier = Modifier
                                            .weight(1f)
                                            .testTag("turn_distance_$distMeters")
                                    )
                                }
                            }
                        }
                    }
                }
            }
        }

        // SECTION 4: VOICE AUDIO & LANGUAGE PREFERENCES
        item {
            Card(
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("card_voice_audio_settings"),
                shape = RoundedCornerShape(16.dp),
                colors = CardDefaults.cardColors(containerColor = NavySurface),
                border = androidx.compose.foundation.BorderStroke(1.dp, NavyBorder)
            ) {
                Column(
                    modifier = Modifier.padding(16.dp),
                    verticalArrangement = Arrangement.spacedBy(14.dp)
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        Box(
                            modifier = Modifier
                                .size(38.dp)
                                .clip(RoundedCornerShape(8.dp))
                                .background(NavySurfaceElevated),
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(
                                imageVector = Icons.Default.RecordVoiceOver,
                                contentDescription = "Voice Alerts",
                                tint = ElectricCyan,
                                modifier = Modifier.size(22.dp)
                            )
                        }
                        Column {
                            Text(
                                text = "Voice Alert Audio & Language",
                                fontSize = 15.sp,
                                fontWeight = FontWeight.Bold,
                                color = TextPrimary
                            )
                            Text(
                                text = "Text-to-Speech spoken warnings in vehicle cabin",
                                fontSize = 11.sp,
                                color = TextSecondary
                            )
                        }
                    }

                    // Language Selector
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = "Output Language",
                            fontSize = 13.sp,
                            color = TextSecondary,
                            fontWeight = FontWeight.Medium
                        )
                        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            VoiceLanguage.values().forEach { lang ->
                                val isSelected = uiState.voiceLanguage == lang
                                FilterChip(
                                    selected = isSelected,
                                    onClick = { onSetVoiceLanguage(lang) },
                                    label = {
                                        Text(
                                            text = lang.displayName,
                                            fontSize = 12.sp,
                                            fontWeight = FontWeight.Bold
                                        )
                                    },
                                    colors = FilterChipDefaults.filterChipColors(
                                        selectedContainerColor = ElectricCyan,
                                        selectedLabelColor = NavyBackground,
                                        containerColor = NavySurfaceElevated,
                                        labelColor = TextSecondary
                                    ),
                                    border = FilterChipDefaults.filterChipBorder(
                                        enabled = true,
                                        selected = isSelected,
                                        borderColor = if (isSelected) ElectricCyan else NavyBorder
                                    ),
                                    modifier = Modifier.testTag("lang_chip_${lang.name.lowercase()}")
                                )
                            }
                        }
                    }

                    if (uiState.voiceLanguage == VoiceLanguage.TAMIL && !uiState.isTamilSupportedByTts) {
                        Surface(
                            modifier = Modifier.fillMaxWidth(),
                            shape = RoundedCornerShape(8.dp),
                            color = StatusCautionAmber.copy(alpha = 0.15f)
                        ) {
                            Text(
                                text = "Notice: Device Text-to-Speech engine may require Google TTS Tamil voice pack. Clear fallback voice will play if missing.",
                                color = StatusCautionAmber,
                                fontSize = 11.sp,
                                modifier = Modifier.padding(8.dp)
                            )
                        }
                    }

                    // Mute Audio Toggle
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column {
                            Text(
                                text = "Mute Voice Prompts",
                                fontSize = 13.sp,
                                fontWeight = FontWeight.Medium,
                                color = TextPrimary
                            )
                            Text(
                                text = if (uiState.isMuted) "Warnings will be visual-only on HUD" else "Spoken alerts active through speaker/Bluetooth",
                                fontSize = 11.sp,
                                color = TextSecondary
                            )
                        }
                        Switch(
                            checked = uiState.isMuted,
                            onCheckedChange = { onToggleMute() },
                            colors = SwitchDefaults.colors(
                                checkedThumbColor = StatusAlertRed,
                                checkedTrackColor = StatusAlertRed.copy(alpha = 0.35f),
                                uncheckedThumbColor = ElectricCyan,
                                uncheckedTrackColor = NavySurfaceElevated
                            ),
                            modifier = Modifier.testTag("toggle_voice_mute")
                        )
                    }

                    // Test Voice Alert Button
                    OutlinedButton(
                        onClick = { onTestAlert(AlertType.OVERSPEED) },
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("btn_test_voice_prompt"),
                        shape = RoundedCornerShape(10.dp),
                        border = androidx.compose.foundation.BorderStroke(1.dp, ElectricCyan.copy(alpha = 0.6f))
                    ) {
                        Icon(
                            imageVector = Icons.Default.VolumeUp,
                            contentDescription = "Test Voice",
                            tint = ElectricCyan,
                            modifier = Modifier.size(16.dp)
                        )
                        Spacer(modifier = Modifier.width(8.dp))
                        Text(
                            text = "Play Test Voice Alert",
                            color = ElectricCyan,
                            fontSize = 12.sp,
                            fontWeight = FontWeight.Bold
                        )
                    }
                }
            }
        }

        // SECTION 5: TRIP EXPORT FORMAT & DATA PREFERENCES
        item {
            Card(
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("card_export_format_settings"),
                shape = RoundedCornerShape(16.dp),
                colors = CardDefaults.cardColors(containerColor = NavySurface),
                border = androidx.compose.foundation.BorderStroke(1.dp, NavyBorder)
            ) {
                Column(
                    modifier = Modifier.padding(16.dp),
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        Box(
                            modifier = Modifier
                                .size(38.dp)
                                .clip(RoundedCornerShape(8.dp))
                                .background(NavySurfaceElevated),
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(
                                imageVector = Icons.Default.FileUpload,
                                contentDescription = "Export Format",
                                tint = ElectricCyan,
                                modifier = Modifier.size(22.dp)
                            )
                        }
                        Column {
                            Text(
                                text = "Trip History Export Format",
                                fontSize = 15.sp,
                                fontWeight = FontWeight.Bold,
                                color = TextPrimary
                            )
                            Text(
                                text = "Choose default file format for saving and sharing driving logs",
                                fontSize = 11.sp,
                                color = TextSecondary
                            )
                        }
                    }

                    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        ExportFormat.values().forEach { format ->
                            val isSelected = uiState.exportFormatPreference == format
                            val icon = if (format == ExportFormat.CSV) Icons.Default.TableChart else Icons.Default.Description

                            Surface(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .clip(RoundedCornerShape(10.dp))
                                    .border(
                                        1.dp,
                                        if (isSelected) ElectricCyan else NavyBorder,
                                        RoundedCornerShape(10.dp)
                                    )
                                    .testTag("export_format_option_${format.name.lowercase()}"),
                                color = if (isSelected) ElectricCyan.copy(alpha = 0.1f) else NavySurfaceElevated,
                                onClick = { onSetExportFormat(format) }
                            ) {
                                Row(
                                    modifier = Modifier.padding(12.dp),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Row(
                                        verticalAlignment = Alignment.CenterVertically,
                                        horizontalArrangement = Arrangement.spacedBy(10.dp),
                                        modifier = Modifier.weight(1f)
                                    ) {
                                        Icon(
                                            imageVector = icon,
                                            contentDescription = format.displayName,
                                            tint = if (isSelected) ElectricCyan else TextSecondary,
                                            modifier = Modifier.size(20.dp)
                                        )
                                        Column {
                                            Text(
                                                text = "${format.displayName} (${format.extension})",
                                                fontSize = 13.sp,
                                                fontWeight = FontWeight.Bold,
                                                color = if (isSelected) ElectricCyan else TextPrimary
                                            )
                                            Text(text = format.description, fontSize = 11.sp, color = TextSecondary)
                                        }
                                    }

                                    if (isSelected) {
                                        Icon(
                                            imageVector = Icons.Default.CheckCircle,
                                            contentDescription = "Selected",
                                            tint = ElectricCyan,
                                            modifier = Modifier.size(18.dp)
                                        )
                                    }
                                }
                            }
                        }
                    }
                }
            }
        }

        // SECTION 6: SENSORS & HARDWARE STATUS
        item {
            Card(
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("card_hardware_status"),
                shape = RoundedCornerShape(16.dp),
                colors = CardDefaults.cardColors(containerColor = NavySurface),
                border = androidx.compose.foundation.BorderStroke(1.dp, NavyBorder)
            ) {
                Column(
                    modifier = Modifier.padding(16.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        Box(
                            modifier = Modifier
                                .size(38.dp)
                                .clip(RoundedCornerShape(8.dp))
                                .background(NavySurfaceElevated),
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(
                                imageVector = Icons.Default.LocationOn,
                                contentDescription = "Sensors",
                                tint = ElectricCyan,
                                modifier = Modifier.size(22.dp)
                            )
                        }
                        Column {
                            Text(
                                text = "Sensors & Diagnostics",
                                fontSize = 15.sp,
                                fontWeight = FontWeight.Bold,
                                color = TextPrimary
                            )
                            Text(
                                text = "Device hardware and telemetry connection state",
                                fontSize = 11.sp,
                                color = TextSecondary
                            )
                        }
                    }

                    // GPS Provider Status
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column {
                            Text(
                                text = "GPS Satellite Location",
                                fontSize = 13.sp,
                                color = TextPrimary,
                                fontWeight = FontWeight.Medium
                            )
                            Text(
                                text = when (uiState.gpsStatus) {
                                    is GPSStatus.Active -> "Location Active (High Precision)"
                                    is GPSStatus.Searching -> "Searching for Satellites..."
                                    is GPSStatus.PermissionNeeded -> "Location Permission Denied"
                                    is GPSStatus.Disabled -> "GPS is turned off"
                                    is GPSStatus.Simulated -> "Simulated GPS Enabled (Demo Mode)"
                                },
                                fontSize = 11.sp,
                                color = TextSecondary
                            )
                        }

                        if (uiState.gpsStatus is GPSStatus.PermissionNeeded) {
                            Button(
                                onClick = onRequestLocationPermission,
                                colors = ButtonDefaults.buttonColors(containerColor = ElectricCyan),
                                shape = RoundedCornerShape(8.dp),
                                contentPadding = PaddingValues(horizontal = 10.dp, vertical = 6.dp),
                                modifier = Modifier.testTag("btn_grant_location_permission")
                            ) {
                                Text("Grant", fontSize = 11.sp, color = NavyBackground, fontWeight = FontWeight.Bold)
                            }
                        } else {
                            Surface(
                                shape = RoundedCornerShape(6.dp),
                                color = StatusSafeGreen.copy(alpha = 0.15f)
                            ) {
                                Text(
                                    text = "Ready",
                                    fontSize = 11.sp,
                                    color = StatusSafeGreen,
                                    fontWeight = FontWeight.Bold,
                                    modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
                                )
                            }
                        }
                    }

                    // Active Route Engine
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column {
                            Text(
                                text = "Routing & Navigation Engine",
                                fontSize = 13.sp,
                                color = TextPrimary,
                                fontWeight = FontWeight.Medium
                            )
                            Text(
                                text = "OpenStreetMap / OSRM Public Network",
                                fontSize = 11.sp,
                                color = TextSecondary
                            )
                        }
                        Surface(
                            shape = RoundedCornerShape(6.dp),
                            color = StatusSafeGreen.copy(alpha = 0.15f)
                        ) {
                            Text(
                                text = "Connected",
                                fontSize = 11.sp,
                                color = StatusSafeGreen,
                                fontWeight = FontWeight.Bold,
                                modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
                            )
                        }
                    }
                }
            }
        }

        // SECTION 7: RESET TO FACTORY DEFAULTS
        item {
            OutlinedButton(
                onClick = { showResetDialog = true },
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("btn_reset_settings_dialog"),
                shape = RoundedCornerShape(12.dp),
                border = androidx.compose.foundation.BorderStroke(1.dp, NavyBorder),
                colors = ButtonDefaults.outlinedButtonColors(contentColor = TextSecondary)
            ) {
                Icon(
                    imageVector = Icons.Default.RestartAlt,
                    contentDescription = "Reset Settings",
                    tint = TextSecondary,
                    modifier = Modifier.size(18.dp)
                )
                Spacer(modifier = Modifier.width(8.dp))
                Text(
                    text = "Reset All Settings to Defaults",
                    fontSize = 13.sp,
                    fontWeight = FontWeight.Medium
                )
            }
        }
    }

    // Confirmation Dialog for Resetting Settings
    if (showResetDialog) {
        AlertDialog(
            onDismissRequest = { showResetDialog = false },
            title = {
                Text(
                    text = "Reset Settings?",
                    fontWeight = FontWeight.Bold,
                    color = TextPrimary
                )
            },
            text = {
                Text(
                    text = "This will restore the overspeed threshold to 60 km/h, reset movement sensitivity to Medium, turn alerts to 160m, and enable all detection features.",
                    color = TextSecondary,
                    fontSize = 13.sp
                )
            },
            containerColor = NavySurface,
            confirmButton = {
                Button(
                    onClick = {
                        onResetSettings()
                        showResetDialog = false
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = ElectricCyan),
                    modifier = Modifier.testTag("btn_confirm_reset_settings")
                ) {
                    Text("Reset", color = NavyBackground, fontWeight = FontWeight.Bold)
                }
            },
            dismissButton = {
                TextButton(
                    onClick = { showResetDialog = false }
                ) {
                    Text("Cancel", color = TextSecondary)
                }
            }
        )
    }
}
