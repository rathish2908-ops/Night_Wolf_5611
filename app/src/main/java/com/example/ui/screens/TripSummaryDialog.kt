package com.example.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AccessTime
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Navigation
import androidx.compose.material.icons.filled.Route
import androidx.compose.material.icons.filled.Science
import androidx.compose.material.icons.filled.Share
import androidx.compose.material.icons.filled.Speed
import androidx.compose.material.icons.filled.Warning
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import com.example.model.TripSummary
import com.example.ui.components.TripDataCharts
import com.example.util.TripExportUtil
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

@Composable
fun TripSummaryDialog(
    summary: TripSummary?,
    onDismiss: () -> Unit
) {
    if (summary == null) return

    val minutes = summary.durationSeconds / 60
    val seconds = summary.durationSeconds % 60
    val durationFormatted = String.format("%02d:%02d min", minutes, seconds)

    Dialog(onDismissRequest = onDismiss) {
        Surface(
            modifier = Modifier
                .fillMaxWidth()
                .clip(RoundedCornerShape(20.dp))
                .border(1.dp, NavyBorder, RoundedCornerShape(20.dp))
                .testTag("trip_summary_dialog"),
            color = NavySurface
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .verticalScroll(rememberScrollState())
                    .padding(20.dp),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                // Header badge
                Box(
                    modifier = Modifier
                        .size(54.dp)
                        .clip(RoundedCornerShape(16.dp))
                        .background(if (summary.isDemo) StatusCautionAmber.copy(alpha = 0.2f) else ElectricCyan.copy(alpha = 0.2f))
                        .border(1.dp, if (summary.isDemo) StatusCautionAmber else ElectricCyan, RoundedCornerShape(16.dp)),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = if (summary.isDemo) Icons.Default.Science else Icons.Default.CheckCircle,
                        contentDescription = "Summary",
                        tint = if (summary.isDemo) StatusCautionAmber else ElectricCyan,
                        modifier = Modifier.size(28.dp)
                    )
                }

                Spacer(modifier = Modifier.height(12.dp))

                Text(
                    text = "Trip Safety Summary",
                    fontSize = 20.sp,
                    fontWeight = FontWeight.Bold,
                    color = TextPrimary
                )

                // Distinct Data Origin Badge
                Surface(
                    modifier = Modifier.padding(top = 4.dp),
                    shape = RoundedCornerShape(8.dp),
                    color = if (summary.isDemo) StatusCautionAmber.copy(alpha = 0.15f) else StatusSafeGreen.copy(alpha = 0.15f)
                ) {
                    Text(
                        text = if (summary.isDemo) "DEMO SIMULATION DATA" else "LIVE MEASURED SENSOR DATA",
                        color = if (summary.isDemo) StatusCautionAmber else StatusSafeGreen,
                        fontSize = 11.sp,
                        fontWeight = FontWeight.Bold,
                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
                    )
                }

                Spacer(modifier = Modifier.height(16.dp))

                // Stats Grid
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    SummaryMetricCard(
                        icon = Icons.Default.AccessTime,
                        label = "Duration",
                        value = durationFormatted,
                        modifier = Modifier.weight(1f)
                    )
                    val distDisplay = if (summary.totalDistanceKm < 0.1f && summary.totalDistanceKm > 0f) {
                        String.format(java.util.Locale.US, "%.0f m", summary.totalDistanceKm * 1000f)
                    } else {
                        String.format(java.util.Locale.US, "%.2f km", summary.totalDistanceKm)
                    }
                    SummaryMetricCard(
                        icon = Icons.Default.Route,
                        label = "Distance",
                        value = distDisplay,
                        modifier = Modifier.weight(1f)
                    )
                }

                Spacer(modifier = Modifier.height(10.dp))

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    SummaryMetricCard(
                        icon = Icons.Default.Speed,
                        label = "Max Speed",
                        value = "${summary.maxSpeedKmh.toInt()} km/h",
                        modifier = Modifier.weight(1f)
                    )
                    SummaryMetricCard(
                        icon = Icons.Default.Speed,
                        label = "Avg Speed",
                        value = "${summary.avgSpeedKmh.toInt()} km/h",
                        modifier = Modifier.weight(1f)
                    )
                }

                Spacer(modifier = Modifier.height(16.dp))

                // Visual Telemetry & Analytics Charts
                TripDataCharts(
                    summary = summary,
                    speedThresholdKmh = 60
                )

                Spacer(modifier = Modifier.height(16.dp))

                // Safety Alert Breakdown
                Text(
                    text = "Safety Warnings Logged",
                    fontSize = 13.sp,
                    fontWeight = FontWeight.SemiBold,
                    color = TextSecondary,
                    modifier = Modifier.align(Alignment.Start)
                )

                Spacer(modifier = Modifier.height(8.dp))

                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(12.dp))
                        .background(NavySurfaceElevated)
                        .padding(12.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    AlertSummaryRow(
                        title = "Overspeed Warnings",
                        count = summary.overspeedCount,
                        color = if (summary.overspeedCount > 0) StatusAlertRed else StatusSafeGreen
                    )
                    AlertSummaryRow(
                        title = "Sudden Movement Alerts",
                        count = summary.suddenMovementCount,
                        color = if (summary.suddenMovementCount > 0) StatusAlertRed else StatusSafeGreen
                    )
                    AlertSummaryRow(
                        title = "Upcoming Turn Alerts",
                        count = summary.turnAlertCount,
                        color = ElectricCyan
                    )
                }

                Spacer(modifier = Modifier.height(20.dp))

                val context = LocalContext.current

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    OutlinedButton(
                        onClick = {
                            val report = TripExportUtil.generateSingleTripText(summary)
                            TripExportUtil.shareContent(context, report, "SmartDrive AI Trip Summary")
                        },
                        modifier = Modifier
                            .weight(1f)
                            .height(48.dp)
                            .testTag("share_trip_summary_button"),
                        shape = RoundedCornerShape(12.dp),
                        border = androidx.compose.foundation.BorderStroke(1.dp, ElectricCyan)
                    ) {
                        Icon(
                            imageVector = Icons.Default.Share,
                            contentDescription = "Share",
                            tint = ElectricCyan,
                            modifier = Modifier.size(16.dp)
                        )
                        Spacer(modifier = Modifier.width(6.dp))
                        Text(
                            text = "Share",
                            fontWeight = FontWeight.Bold,
                            color = ElectricCyan
                        )
                    }

                    Button(
                        onClick = onDismiss,
                        modifier = Modifier
                            .weight(1.3f)
                            .height(48.dp)
                            .testTag("dismiss_summary_button"),
                        colors = ButtonDefaults.buttonColors(containerColor = ElectricCyan),
                        shape = RoundedCornerShape(12.dp)
                    ) {
                        Text(
                            text = "Done",
                            fontWeight = FontWeight.Bold,
                            color = NavyBackground
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun SummaryMetricCard(
    icon: ImageVector,
    label: String,
    value: String,
    modifier: Modifier = Modifier
) {
    Card(
        modifier = modifier,
        colors = CardDefaults.cardColors(containerColor = NavySurfaceElevated),
        shape = RoundedCornerShape(12.dp)
    ) {
        Column(
            modifier = Modifier.padding(12.dp)
        ) {
            Icon(
                imageVector = icon,
                contentDescription = label,
                tint = ElectricCyan,
                modifier = Modifier.size(16.dp)
            )
            Spacer(modifier = Modifier.height(6.dp))
            Text(text = label, fontSize = 11.sp, color = TextSecondary)
            Text(text = value, fontSize = 16.sp, fontWeight = FontWeight.Bold, color = TextPrimary)
        }
    }
}

@Composable
private fun AlertSummaryRow(
    title: String,
    count: Int,
    color: androidx.compose.ui.graphics.Color
) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Text(text = title, fontSize = 13.sp, color = TextPrimary)
        Text(
            text = "$count",
            fontSize = 14.sp,
            fontWeight = FontWeight.Bold,
            color = color
        )
    }
}
