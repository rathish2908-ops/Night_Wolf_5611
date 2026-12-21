package com.example.ui.screens

import android.content.Context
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
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ShowChart
import androidx.compose.material.icons.filled.BarChart
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.DateRange
import androidx.compose.material.icons.filled.FileDownload
import androidx.compose.material.icons.filled.Lightbulb
import androidx.compose.material.icons.filled.PieChart
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material.icons.filled.Science
import androidx.compose.material.icons.filled.Speed
import androidx.compose.material.icons.filled.TurnRight
import androidx.compose.material.icons.filled.Vibration
import androidx.compose.material.icons.filled.Warning
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.model.DailyAlertStat
import com.example.ui.components.RechartsAlertsChartView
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
import java.util.Locale

@Composable
fun StatisticsScreen(
    uiState: SmartDriveUiState,
    onFilterChanged: (String) -> Unit,
    onChartStyleChanged: (String) -> Unit,
    onSelectDay: (DailyAlertStat?) -> Unit,
    onExportStats: (Context) -> Unit,
    onGenerateSampleData: () -> Unit,
    onDismissExportNotice: () -> Unit,
    modifier: Modifier = Modifier
) {
    val context = LocalContext.current
    val stats = uiState.thirtyDayAlertStats

    val totalAlerts = stats.sumOf { it.totalAlerts }
    val totalOverspeed = stats.sumOf { it.overspeedCount }
    val totalSudden = stats.sumOf { it.suddenMovementCount }
    val totalTurn = stats.sumOf { it.turnAlertCount }
    val totalEmergency = stats.sumOf { it.emergencyCount }

    val safestDay = stats.minByOrNull { it.totalAlerts }
    val peakDay = stats.maxByOrNull { it.totalAlerts }
    val avgPerDay = if (stats.isNotEmpty()) totalAlerts.toFloat() / stats.size else 0f

    val selectedDay = uiState.selectedDayStat ?: peakDay

    LazyColumn(
        modifier = modifier
            .fillMaxSize()
            .background(NavyBackground)
            .padding(horizontal = 16.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp),
        contentPadding = PaddingValues(top = 16.dp, bottom = 96.dp)
    ) {
        // Screen Header
        item {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column {
                    Text(
                        text = "Safety Alert Statistics",
                        fontSize = 20.sp,
                        fontWeight = FontWeight.Bold,
                        color = TextPrimary
                    )
                    Text(
                        text = "Interactive Recharts 30-day telemetry & trends",
                        fontSize = 12.sp,
                        color = TextSecondary
                    )
                }

                Surface(
                    shape = RoundedCornerShape(8.dp),
                    color = ElectricCyan.copy(alpha = 0.15f),
                    border = androidx.compose.foundation.BorderStroke(1.dp, ElectricCyan)
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(4.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Default.DateRange,
                            contentDescription = "Time Window",
                            tint = ElectricCyan,
                            modifier = Modifier.size(12.dp)
                        )
                        Text(
                            text = "LAST 30 DAYS",
                            fontSize = 10.sp,
                            fontWeight = FontWeight.Bold,
                            color = ElectricCyan
                        )
                    }
                }
            }
        }

        // Export Notice Toast Pill
        if (uiState.statsExportNotice != null) {
            item {
                Surface(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(10.dp),
                    color = StatusSafeGreen.copy(alpha = 0.15f),
                    border = androidx.compose.foundation.BorderStroke(1.dp, StatusSafeGreen)
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            Icon(
                                imageVector = Icons.Default.CheckCircle,
                                contentDescription = "Success",
                                tint = StatusSafeGreen,
                                modifier = Modifier.size(16.dp)
                            )
                            Text(
                                text = uiState.statsExportNotice,
                                fontSize = 11.sp,
                                color = TextPrimary
                            )
                        }

                        IconButton(
                            onClick = onDismissExportNotice,
                            modifier = Modifier.size(24.dp)
                        ) {
                            Icon(
                                imageVector = Icons.Default.Close,
                                contentDescription = "Dismiss",
                                tint = TextSecondary,
                                modifier = Modifier.size(14.dp)
                            )
                        }
                    }
                }
            }
        }

        // Top 4 High-Level Metric Cards (2x2 grid)
        item {
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    MetricKpiCard(
                        title = "TOTAL ALERTS",
                        value = "$totalAlerts",
                        subtitle = "Avg ${String.format(Locale.US, "%.1f", avgPerDay)} / day",
                        accentColor = ElectricCyan,
                        icon = Icons.Default.Warning,
                        modifier = Modifier.weight(1f)
                    )
                    MetricKpiCard(
                        title = "OVERSPEED",
                        value = "$totalOverspeed",
                        subtitle = "${if (totalAlerts > 0) totalOverspeed * 100 / totalAlerts else 0}% of all alerts",
                        accentColor = StatusAlertRed,
                        icon = Icons.Default.Speed,
                        modifier = Modifier.weight(1f)
                    )
                }

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    MetricKpiCard(
                        title = "SUDDEN JERKS",
                        value = "$totalSudden",
                        subtitle = "${if (totalAlerts > 0) totalSudden * 100 / totalAlerts else 0}% of all alerts",
                        accentColor = StatusCautionAmber,
                        icon = Icons.Default.Vibration,
                        modifier = Modifier.weight(1f)
                    )
                    MetricKpiCard(
                        title = "TURN WARNINGS",
                        value = "$totalTurn",
                        subtitle = "${if (totalAlerts > 0) totalTurn * 100 / totalAlerts else 0}% of all alerts",
                        accentColor = ElectricCyan,
                        icon = Icons.Default.TurnRight,
                        modifier = Modifier.weight(1f)
                    )
                }
            }
        }

        // Recharts Interactive Visualization Card
        item {
            Card(
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("recharts_alerts_card"),
                shape = RoundedCornerShape(20.dp),
                colors = CardDefaults.cardColors(containerColor = NavySurface),
                border = androidx.compose.foundation.BorderStroke(1.dp, NavyBorder)
            ) {
                Column(modifier = Modifier.padding(14.dp)) {
                    // Card Title & Engine Badge
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            Box(
                                modifier = Modifier
                                    .size(32.dp)
                                    .clip(RoundedCornerShape(8.dp))
                                    .background(ElectricCyan.copy(alpha = 0.2f)),
                                contentAlignment = Alignment.Center
                            ) {
                                Icon(
                                    imageVector = Icons.Default.BarChart,
                                    contentDescription = "Recharts",
                                    tint = ElectricCyan,
                                    modifier = Modifier.size(18.dp)
                                )
                            }
                            Column {
                                Text(
                                    text = "Alert Frequency Trend",
                                    fontSize = 15.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = TextPrimary
                                )
                                Text(
                                    text = "30-Day Recharts interactive visualizer",
                                    fontSize = 11.sp,
                                    color = TextSecondary
                                )
                            }
                        }

                        Surface(
                            shape = RoundedCornerShape(6.dp),
                            color = NavySurfaceElevated,
                            border = androidx.compose.foundation.BorderStroke(1.dp, NavyBorder)
                        ) {
                            Text(
                                text = "Recharts.js",
                                fontSize = 10.sp,
                                fontWeight = FontWeight.Bold,
                                color = ElectricCyan,
                                modifier = Modifier.padding(horizontal = 6.dp, vertical = 3.dp)
                            )
                        }
                    }

                    Spacer(modifier = Modifier.height(12.dp))

                    // Chart Style Selector (Bar vs Area vs Pie)
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        ChartStylePill(
                            label = "Stacked Bar",
                            icon = Icons.Default.BarChart,
                            isSelected = uiState.selectedChartStyle == "BAR",
                            onClick = { onChartStyleChanged("BAR") },
                            modifier = Modifier.weight(1f)
                        )
                        ChartStylePill(
                            label = "Area Trend",
                            icon = Icons.AutoMirrored.Filled.ShowChart,
                            isSelected = uiState.selectedChartStyle == "AREA",
                            onClick = { onChartStyleChanged("AREA") },
                            modifier = Modifier.weight(1f)
                        )
                        ChartStylePill(
                            label = "Category Pie",
                            icon = Icons.Default.PieChart,
                            isSelected = uiState.selectedChartStyle == "PIE",
                            onClick = { onChartStyleChanged("PIE") },
                            modifier = Modifier.weight(1f)
                        )
                    }

                    Spacer(modifier = Modifier.height(10.dp))

                    // Alert Category Filter Chips
                    LazyRow(
                        horizontalArrangement = Arrangement.spacedBy(6.dp),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        val filters = listOf(
                            "ALL" to "All Alerts ($totalAlerts)",
                            "OVERSPEED" to "Overspeed ($totalOverspeed)",
                            "SUDDEN_MOVEMENT" to "Jerks ($totalSudden)",
                            "UPCOMING_TURN" to "Turns ($totalTurn)",
                            "EMERGENCY" to "SOS ($totalEmergency)"
                        )

                        items(filters) { (key, label) ->
                            val isSelected = uiState.selectedStatsFilter == key
                            FilterChip(
                                selected = isSelected,
                                onClick = { onFilterChanged(key) },
                                label = { Text(text = label, fontSize = 11.sp) },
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
                                )
                            )
                        }
                    }

                    Spacer(modifier = Modifier.height(12.dp))

                    // The Recharts WebView Component
                    RechartsAlertsChartView(
                        stats = stats,
                        chartStyle = uiState.selectedChartStyle,
                        filterType = uiState.selectedStatsFilter,
                        onDaySelected = { stat -> onSelectDay(stat) },
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(290.dp)
                    )

                    Spacer(modifier = Modifier.height(8.dp))

                    Text(
                        text = "Tip: Tap on any day bar or slice to inspect detailed alert breakdown below.",
                        fontSize = 11.sp,
                        color = TextSecondary,
                        modifier = Modifier.align(Alignment.CenterHorizontally)
                    )
                }
            }
        }

        // Selected Day Deep-Dive Inspection Card
        if (selectedDay != null) {
            item {
                Card(
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("selected_day_stat_card"),
                    shape = RoundedCornerShape(16.dp),
                    colors = CardDefaults.cardColors(containerColor = NavySurface),
                    border = androidx.compose.foundation.BorderStroke(1.dp, ElectricCyan.copy(alpha = 0.5f))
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
                                    imageVector = Icons.Default.DateRange,
                                    contentDescription = "Date",
                                    tint = ElectricCyan,
                                    modifier = Modifier.size(18.dp)
                                )
                                Column {
                                    Text(
                                        text = "${selectedDay.dateLabel} Details",
                                        fontSize = 14.sp,
                                        fontWeight = FontWeight.Bold,
                                        color = TextPrimary
                                    )
                                    Text(
                                        text = selectedDay.isoDate,
                                        fontSize = 11.sp,
                                        color = TextSecondary
                                    )
                                }
                            }

                            val safetyBadgeText = when {
                                selectedDay.totalAlerts == 0 -> "PERFECT DAY"
                                selectedDay.totalAlerts <= 2 -> "SAFE DRIVE"
                                selectedDay.totalAlerts <= 4 -> "MODERATE"
                                else -> "HIGH RISK"
                            }
                            val safetyBadgeColor = when {
                                selectedDay.totalAlerts == 0 -> StatusSafeGreen
                                selectedDay.totalAlerts <= 2 -> ElectricCyan
                                selectedDay.totalAlerts <= 4 -> StatusCautionAmber
                                else -> StatusAlertRed
                            }

                            Surface(
                                shape = RoundedCornerShape(8.dp),
                                color = safetyBadgeColor.copy(alpha = 0.2f),
                                border = androidx.compose.foundation.BorderStroke(1.dp, safetyBadgeColor)
                            ) {
                                Text(
                                    text = safetyBadgeText,
                                    fontSize = 10.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = safetyBadgeColor,
                                    modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
                                )
                            }
                        }

                        Spacer(modifier = Modifier.height(10.dp))

                        // Category metrics for the selected day
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clip(RoundedCornerShape(10.dp))
                                .background(NavySurfaceElevated)
                                .padding(10.dp),
                            horizontalArrangement = Arrangement.SpaceAround
                        ) {
                            DayMetricColumn(label = "OVERSPEED", count = selectedDay.overspeedCount, color = StatusAlertRed)
                            DayMetricColumn(label = "JERKS", count = selectedDay.suddenMovementCount, color = StatusCautionAmber)
                            DayMetricColumn(label = "TURNS", count = selectedDay.turnAlertCount, color = ElectricCyan)
                            DayMetricColumn(label = "SOS", count = selectedDay.emergencyCount, color = Color(0xFFE040FB))
                            DayMetricColumn(label = "TOTAL", count = selectedDay.totalAlerts, color = TextPrimary)
                        }
                    }
                }
            }
        }

        // 30-Day Driving Insights & Safety Recommendations
        item {
            Card(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(16.dp),
                colors = CardDefaults.cardColors(containerColor = NavySurface),
                border = androidx.compose.foundation.BorderStroke(1.dp, NavyBorder)
            ) {
                Column(modifier = Modifier.padding(14.dp)) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Default.Lightbulb,
                            contentDescription = "Insights",
                            tint = StatusCautionAmber,
                            modifier = Modifier.size(20.dp)
                        )
                        Text(
                            text = "30-Day Telemetry Insights",
                            fontSize = 14.sp,
                            fontWeight = FontWeight.Bold,
                            color = TextPrimary
                        )
                    }

                    Spacer(modifier = Modifier.height(10.dp))

                    if (safestDay != null && peakDay != null) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Column(modifier = Modifier.weight(1f)) {
                                Text(text = "SAFEST DAY", fontSize = 10.sp, color = TextSecondary, fontWeight = FontWeight.Bold)
                                Text(text = "${safestDay.dateLabel} (${safestDay.totalAlerts} alerts)", fontSize = 13.sp, color = StatusSafeGreen, fontWeight = FontWeight.Bold)
                            }
                            Column(modifier = Modifier.weight(1f)) {
                                Text(text = "PEAK ALERT DAY", fontSize = 10.sp, color = TextSecondary, fontWeight = FontWeight.Bold)
                                Text(text = "${peakDay.dateLabel} (${peakDay.totalAlerts} alerts)", fontSize = 13.sp, color = StatusAlertRed, fontWeight = FontWeight.Bold)
                            }
                        }
                    }

                    Spacer(modifier = Modifier.height(8.dp))

                    Text(
                        text = "Recommendation: Overspeed events represented ${if (totalAlerts > 0) totalOverspeed * 100 / totalAlerts else 0}% of all triggered alerts over the last month. Maintain navigation voice prompts to anticipate speed changes and upcoming turns smoothly.",
                        fontSize = 11.sp,
                        color = TextSecondary,
                        lineHeight = 16.sp
                    )
                }
            }
        }

        // Action Buttons Row
        item {
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                Button(
                    onClick = { onExportStats(context) },
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(48.dp)
                        .testTag("export_30d_stats_button"),
                    shape = RoundedCornerShape(12.dp),
                    colors = ButtonDefaults.buttonColors(containerColor = ElectricCyan)
                ) {
                    Icon(
                        imageVector = Icons.Default.FileDownload,
                        contentDescription = "Export Stats",
                        tint = NavyBackground,
                        modifier = Modifier.size(18.dp)
                    )
                    Spacer(modifier = Modifier.width(8.dp))
                    Text(
                        text = "EXPORT 30-DAY REPORT (CSV)",
                        fontSize = 13.sp,
                        fontWeight = FontWeight.Bold,
                        color = NavyBackground
                    )
                }

                OutlinedButton(
                    onClick = onGenerateSampleData,
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(44.dp)
                        .testTag("add_sample_stats_button"),
                    shape = RoundedCornerShape(12.dp),
                    border = androidx.compose.foundation.BorderStroke(1.dp, NavyBorder)
                ) {
                    Icon(
                        imageVector = Icons.Default.Science,
                        contentDescription = "Sample Data",
                        tint = TextSecondary,
                        modifier = Modifier.size(16.dp)
                    )
                    Spacer(modifier = Modifier.width(8.dp))
                    Text(
                        text = "Populate 30-Day Sample Trips in Room DB",
                        fontSize = 12.sp,
                        color = TextSecondary
                    )
                }
            }
        }
    }
}

@Composable
private fun MetricKpiCard(
    title: String,
    value: String,
    subtitle: String,
    accentColor: Color,
    icon: ImageVector,
    modifier: Modifier = Modifier
) {
    Card(
        modifier = modifier,
        shape = RoundedCornerShape(14.dp),
        colors = CardDefaults.cardColors(containerColor = NavySurface),
        border = androidx.compose.foundation.BorderStroke(1.dp, NavyBorder)
    ) {
        Column(modifier = Modifier.padding(12.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = title,
                    fontSize = 10.sp,
                    fontWeight = FontWeight.Bold,
                    color = TextSecondary,
                    letterSpacing = 0.5.sp
                )
                Icon(
                    imageVector = icon,
                    contentDescription = title,
                    tint = accentColor,
                    modifier = Modifier.size(16.dp)
                )
            }

            Spacer(modifier = Modifier.height(4.dp))

            Text(
                text = value,
                fontSize = 22.sp,
                fontWeight = FontWeight.Black,
                color = TextPrimary
            )

            Text(
                text = subtitle,
                fontSize = 10.sp,
                color = TextSecondary
            )
        }
    }
}

@Composable
private fun ChartStylePill(
    label: String,
    icon: ImageVector,
    isSelected: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    Surface(
        modifier = modifier
            .clip(RoundedCornerShape(8.dp))
            .clickable { onClick() },
        shape = RoundedCornerShape(8.dp),
        color = if (isSelected) ElectricCyan else NavySurfaceElevated,
        border = androidx.compose.foundation.BorderStroke(
            1.dp,
            if (isSelected) ElectricCyan else NavyBorder
        )
    ) {
        Row(
            modifier = Modifier.padding(vertical = 8.dp, horizontal = 6.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.Center
        ) {
            Icon(
                imageVector = icon,
                contentDescription = label,
                tint = if (isSelected) NavyBackground else TextSecondary,
                modifier = Modifier.size(14.dp)
            )
            Spacer(modifier = Modifier.width(4.dp))
            Text(
                text = label,
                fontSize = 10.sp,
                fontWeight = FontWeight.Bold,
                color = if (isSelected) NavyBackground else TextSecondary
            )
        }
    }
}

@Composable
private fun DayMetricColumn(
    label: String,
    count: Int,
    color: Color
) {
    Column(horizontalAlignment = Alignment.CenterHorizontally) {
        Text(
            text = "$count",
            fontSize = 15.sp,
            fontWeight = FontWeight.Bold,
            color = color
        )
        Text(
            text = label,
            fontSize = 9.sp,
            fontWeight = FontWeight.Medium,
            color = TextSecondary
        )
    }
}
