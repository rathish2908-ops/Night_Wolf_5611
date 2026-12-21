package com.example.ui.components

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.VolumeOff
import androidx.compose.material.icons.automirrored.filled.VolumeUp
import androidx.compose.material.icons.filled.GpsFixed
import androidx.compose.material.icons.filled.GpsNotFixed
import androidx.compose.material.icons.filled.GpsOff
import androidx.compose.material.icons.filled.Science
import androidx.compose.material.icons.filled.Warning
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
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
import com.example.model.GPSStatus
import com.example.model.SafetyStatus
import com.example.ui.theme.ElectricCyan
import com.example.ui.theme.NavyBorder
import com.example.ui.theme.NavySurfaceElevated
import com.example.ui.theme.StatusAlertRed
import com.example.ui.theme.StatusCautionAmber
import com.example.ui.theme.StatusSafeGreen
import com.example.ui.theme.TextPrimary
import com.example.ui.theme.TextSecondary

@Composable
fun DemoModeBanner(
    modifier: Modifier = Modifier
) {
    Surface(
        modifier = modifier
            .fillMaxWidth()
            .testTag("demo_mode_banner"),
        color = StatusCautionAmber.copy(alpha = 0.15f),
        shape = RoundedCornerShape(10.dp),
        border = androidx.compose.foundation.BorderStroke(1.dp, StatusCautionAmber.copy(alpha = 0.5f))
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Icon(
                imageVector = Icons.Default.Science,
                contentDescription = "Demo Mode",
                tint = StatusCautionAmber,
                modifier = Modifier.size(20.dp)
            )
            Text(
                text = "DEMO MODE ACTIVE: Using simulated telemetry for presentation",
                color = StatusCautionAmber,
                fontSize = 12.sp,
                fontWeight = FontWeight.Bold
            )
        }
    }
}

@Composable
fun GPSStatusBadge(
    status: GPSStatus,
    modifier: Modifier = Modifier
) {
    val (icon, label, color) = when (status) {
        is GPSStatus.Active -> Triple(
            Icons.Default.GpsFixed,
            "GPS ±${status.accuracyMeters.toInt()}m",
            StatusSafeGreen
        )
        is GPSStatus.Searching -> Triple(
            Icons.Default.GpsNotFixed,
            "Acquiring GPS...",
            StatusCautionAmber
        )
        is GPSStatus.PermissionNeeded -> Triple(
            Icons.Default.GpsOff,
            "GPS Permission Required",
            StatusAlertRed
        )
        is GPSStatus.Disabled -> Triple(
            Icons.Default.GpsOff,
            "GPS Off",
            StatusAlertRed
        )
        is GPSStatus.Simulated -> Triple(
            Icons.Default.Science,
            "Simulated GPS",
            ElectricCyan
        )
    }

    Row(
        modifier = modifier
            .clip(RoundedCornerShape(20.dp))
            .background(NavySurfaceElevated)
            .border(1.dp, NavyBorder, RoundedCornerShape(20.dp))
            .padding(horizontal = 10.dp, vertical = 6.dp)
            .testTag("gps_status_badge"),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(6.dp)
    ) {
        Box(
            modifier = Modifier
                .size(8.dp)
                .clip(CircleShape)
                .background(color)
        )
        Icon(
            imageVector = icon,
            contentDescription = label,
            tint = color,
            modifier = Modifier.size(14.dp)
        )
        Text(
            text = label,
            fontSize = 12.sp,
            fontWeight = FontWeight.Medium,
            color = TextPrimary
        )
    }
}

@Composable
fun SafetyStatusBadge(
    status: SafetyStatus,
    modifier: Modifier = Modifier
) {
    val (bgColor, textColor, icon) = when (status) {
        SafetyStatus.NORMAL -> Triple(StatusSafeGreen.copy(alpha = 0.15f), StatusSafeGreen, Icons.Default.GpsFixed)
        SafetyStatus.CAUTION -> Triple(StatusCautionAmber.copy(alpha = 0.2f), StatusCautionAmber, Icons.Default.Warning)
        SafetyStatus.OVERSPEED -> Triple(StatusAlertRed.copy(alpha = 0.25f), StatusAlertRed, Icons.Default.Warning)
        SafetyStatus.SUDDEN_MOVEMENT -> Triple(StatusAlertRed.copy(alpha = 0.25f), StatusAlertRed, Icons.Default.Warning)
        SafetyStatus.TURN_AHEAD -> Triple(StatusCautionAmber.copy(alpha = 0.25f), StatusCautionAmber, Icons.Default.Warning)
        SafetyStatus.EMERGENCY_BROADCAST -> Triple(StatusAlertRed.copy(alpha = 0.3f), StatusAlertRed, Icons.Default.Warning)
    }

    Surface(
        modifier = modifier.testTag("safety_status_badge"),
        color = bgColor,
        shape = RoundedCornerShape(12.dp),
        border = androidx.compose.foundation.BorderStroke(1.dp, textColor.copy(alpha = 0.6f))
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 14.dp, vertical = 8.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Box(
                modifier = Modifier
                    .size(10.dp)
                    .clip(CircleShape)
                    .background(textColor)
            )
            Text(
                text = status.label.uppercase(),
                color = textColor,
                fontWeight = FontWeight.Bold,
                fontSize = 13.sp,
                letterSpacing = 1.sp
            )
        }
    }
}

@Composable
fun AudioControlBadge(
    isMuted: Boolean,
    isSpeaking: Boolean,
    onToggleMute: () -> Unit,
    modifier: Modifier = Modifier
) {
    IconButton(
        onClick = onToggleMute,
        modifier = modifier
            .clip(CircleShape)
            .background(if (isSpeaking) ElectricCyan.copy(alpha = 0.2f) else NavySurfaceElevated)
            .border(1.dp, if (isSpeaking) ElectricCyan else NavyBorder, CircleShape)
            .testTag("audio_mute_toggle")
    ) {
        Icon(
            imageVector = if (isMuted) Icons.AutoMirrored.Filled.VolumeOff else Icons.AutoMirrored.Filled.VolumeUp,
            contentDescription = if (isMuted) "Unmute Voice Alerts" else "Mute Voice Alerts",
            tint = if (isMuted) StatusAlertRed else if (isSpeaking) ElectricCyan else TextPrimary,
            modifier = Modifier.size(20.dp)
        )
    }
}
