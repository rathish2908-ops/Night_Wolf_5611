package com.example.ui.screens

import androidx.compose.animation.animateColorAsState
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
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AccessTime
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.DeleteSweep
import androidx.compose.material.icons.filled.DirectionsCar
import androidx.compose.material.icons.filled.FileUpload
import androidx.compose.material.icons.filled.FilterList
import androidx.compose.material.icons.filled.History
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.filled.Route
import androidx.compose.material.icons.filled.Science
import androidx.compose.material.icons.filled.Search
import androidx.compose.material.icons.filled.Speed
import androidx.compose.material.icons.filled.Swipe
import androidx.compose.material.icons.filled.Warning
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.SwipeToDismissBox
import androidx.compose.material3.SwipeToDismissBoxValue
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.rememberSwipeToDismissBoxState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.model.ExportFormat
import com.example.model.TripSummary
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
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

enum class TripFilter {
    ALL,
    REAL_ONLY,
    DEMO_ONLY
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun TripHistoryScreen(
    trips: List<TripSummary>,
    defaultExportFormat: ExportFormat = ExportFormat.CSV,
    onSelectTrip: (TripSummary) -> Unit,
    onDeleteTrip: (Long) -> Unit,
    onClearAllTrips: () -> Unit,
    onNavigateToDashboard: () -> Unit,
    modifier: Modifier = Modifier
) {
    var searchQuery by remember { mutableStateOf("") }
    var selectedFilter by remember { mutableStateOf(TripFilter.ALL) }
    var showDeleteConfirmDialog by remember { mutableStateOf(false) }
    var showExportDialog by remember { mutableStateOf(false) }

    // Filter trips by category and search query (date or duration)
    val filteredTrips = remember(trips, selectedFilter, searchQuery) {
        trips.filter { trip ->
            val matchesCategory = when (selectedFilter) {
                TripFilter.ALL -> true
                TripFilter.REAL_ONLY -> !trip.isDemo
                TripFilter.DEMO_ONLY -> trip.isDemo
            }
            if (!matchesCategory) return@filter false

            if (searchQuery.isBlank()) return@filter true

            val q = searchQuery.trim().lowercase()

            // Date formatting checks
            val dateFull = SimpleDateFormat("MMM dd, yyyy • HH:mm", Locale.getDefault()).format(Date(trip.startTime)).lowercase()
            val dateMonthDay = SimpleDateFormat("MMMM dd, yyyy", Locale.getDefault()).format(Date(trip.startTime)).lowercase()
            val dayOfWeek = SimpleDateFormat("EEEE", Locale.getDefault()).format(Date(trip.startTime)).lowercase()
            val isoDate = SimpleDateFormat("yyyy-MM-dd", Locale.getDefault()).format(Date(trip.startTime))

            if (dateFull.contains(q) || dateMonthDay.contains(q) || dayOfWeek.contains(q) || isoDate.contains(q)) {
                return@filter true
            }

            // Duration checks (e.g., "5 min", "10m", "05:00", or numeric minutes)
            val minutes = trip.durationSeconds / 60
            val seconds = trip.durationSeconds % 60
            val durationText = "${minutes}m ${seconds}s".lowercase()
            val durationMinText = "${minutes} min".lowercase()
            val durationColon = String.format(Locale.US, "%02d:%02d", minutes, seconds)

            if (durationText.contains(q) || durationMinText.contains(q) || durationColon.contains(q)) {
                return@filter true
            }

            val numericQuery = q.replace("min", "").replace("m", "").replace("s", "").trim().toLongOrNull()
            if (numericQuery != null && minutes == numericQuery) {
                return@filter true
            }

            // Kilometer search e.g. "12.5"
            val distStr = String.format(Locale.US, "%.2f", trip.totalDistanceKm)
            if (distStr.contains(q) || "${trip.totalDistanceKm} km".lowercase().contains(q)) {
                return@filter true
            }

            false
        }
    }

    val totalDistance = trips.map { it.totalDistanceKm }.sum()
    val totalAlerts = trips.map { it.overspeedCount + it.suddenMovementCount }.sum()

    LazyColumn(
        modifier = modifier
            .fillMaxSize()
            .background(NavyBackground)
            .padding(horizontal = 16.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp),
        contentPadding = PaddingValues(top = 16.dp, bottom = 96.dp)
    ) {
        // Header
        item {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column {
                    Text(
                        text = "Driving History",
                        fontSize = 20.sp,
                        fontWeight = FontWeight.Bold,
                        color = TextPrimary
                    )
                    Text(
                        text = "Stored locally in SQLite Room Database",
                        fontSize = 12.sp,
                        color = TextSecondary
                    )
                }

                if (trips.isNotEmpty()) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(4.dp)
                    ) {
                        IconButton(
                            onClick = { showExportDialog = true },
                            modifier = Modifier.testTag("export_history_button")
                        ) {
                            Icon(
                                imageVector = Icons.Default.FileUpload,
                                contentDescription = "Export History",
                                tint = ElectricCyan
                            )
                        }

                        IconButton(
                            onClick = { showDeleteConfirmDialog = true },
                            modifier = Modifier.testTag("clear_history_button")
                        ) {
                            Icon(
                                imageVector = Icons.Default.DeleteSweep,
                                contentDescription = "Clear History",
                                tint = StatusAlertRed
                            )
                        }
                    }
                }
            }
        }

        // Search Bar (Date or Duration)
        item {
            OutlinedTextField(
                value = searchQuery,
                onValueChange = { searchQuery = it },
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("history_search_bar"),
                placeholder = {
                    Text(
                        text = "Search by date (e.g. Oct 13) or duration (e.g. 5 min)...",
                        fontSize = 12.sp,
                        color = TextSecondary
                    )
                },
                leadingIcon = {
                    Icon(
                        imageVector = Icons.Default.Search,
                        contentDescription = "Search",
                        tint = if (searchQuery.isNotEmpty()) ElectricCyan else TextSecondary,
                        modifier = Modifier.size(20.dp)
                    )
                },
                trailingIcon = {
                    if (searchQuery.isNotEmpty()) {
                        IconButton(
                            onClick = { searchQuery = "" },
                            modifier = Modifier.size(24.dp)
                        ) {
                            Icon(
                                imageVector = Icons.Default.Close,
                                contentDescription = "Clear Search",
                                tint = TextSecondary,
                                modifier = Modifier.size(16.dp)
                            )
                        }
                    }
                },
                singleLine = true,
                shape = RoundedCornerShape(12.dp),
                colors = OutlinedTextFieldDefaults.colors(
                    focusedContainerColor = NavySurface,
                    unfocusedContainerColor = NavySurface,
                    focusedBorderColor = ElectricCyan,
                    unfocusedBorderColor = NavyBorder,
                    focusedTextColor = TextPrimary,
                    unfocusedTextColor = TextPrimary,
                    cursorColor = ElectricCyan
                )
            )
        }

        // Lifetime Stats Bar
        item {
            Card(
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("history_stats_card"),
                shape = RoundedCornerShape(16.dp),
                colors = CardDefaults.cardColors(containerColor = NavySurface),
                border = androidx.compose.foundation.BorderStroke(1.dp, NavyBorder)
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(14.dp),
                    horizontalArrangement = Arrangement.SpaceAround,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    HistoryStatMetric(
                        label = "TRIPS LOGGED",
                        value = "${trips.size}",
                        color = ElectricCyan
                    )
                    Box(modifier = Modifier.width(1.dp).height(32.dp).background(NavyBorder))
                    HistoryStatMetric(
                        label = "TOTAL DISTANCE",
                        value = String.format(Locale.US, "%.2f km", totalDistance),
                        color = StatusSafeGreen
                    )
                    Box(modifier = Modifier.width(1.dp).height(32.dp).background(NavyBorder))
                    HistoryStatMetric(
                        label = "ALERTS RECORDED",
                        value = "$totalAlerts",
                        color = if (totalAlerts > 0) StatusCautionAmber else StatusSafeGreen
                    )
                }
            }
        }

        // Filter Chips and Search Count
        item {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    FilterChip(
                        selected = selectedFilter == TripFilter.ALL,
                        onClick = { selectedFilter = TripFilter.ALL },
                        label = { Text("All (${trips.size})", fontSize = 11.sp) },
                        colors = FilterChipDefaults.filterChipColors(
                            selectedContainerColor = ElectricCyan,
                            selectedLabelColor = NavyBackground,
                            containerColor = NavySurface,
                            labelColor = TextSecondary
                        ),
                        border = FilterChipDefaults.filterChipBorder(
                            enabled = true,
                            selected = selectedFilter == TripFilter.ALL,
                            borderColor = if (selectedFilter == TripFilter.ALL) ElectricCyan else NavyBorder
                        )
                    )

                    FilterChip(
                        selected = selectedFilter == TripFilter.REAL_ONLY,
                        onClick = { selectedFilter = TripFilter.REAL_ONLY },
                        label = { Text("Real GPS (${trips.count { !it.isDemo }})", fontSize = 11.sp) },
                        colors = FilterChipDefaults.filterChipColors(
                            selectedContainerColor = StatusSafeGreen,
                            selectedLabelColor = NavyBackground,
                            containerColor = NavySurface,
                            labelColor = TextSecondary
                        ),
                        border = FilterChipDefaults.filterChipBorder(
                            enabled = true,
                            selected = selectedFilter == TripFilter.REAL_ONLY,
                            borderColor = if (selectedFilter == TripFilter.REAL_ONLY) StatusSafeGreen else NavyBorder
                        )
                    )

                    FilterChip(
                        selected = selectedFilter == TripFilter.DEMO_ONLY,
                        onClick = { selectedFilter = TripFilter.DEMO_ONLY },
                        label = { Text("Demo (${trips.count { it.isDemo }})", fontSize = 11.sp) },
                        colors = FilterChipDefaults.filterChipColors(
                            selectedContainerColor = StatusCautionAmber,
                            selectedLabelColor = NavyBackground,
                            containerColor = NavySurface,
                            labelColor = TextSecondary
                        ),
                        border = FilterChipDefaults.filterChipBorder(
                            enabled = true,
                            selected = selectedFilter == TripFilter.DEMO_ONLY,
                            borderColor = if (selectedFilter == TripFilter.DEMO_ONLY) StatusCautionAmber else NavyBorder
                        )
                    )
                }

                if (searchQuery.isNotEmpty()) {
                    Text(
                        text = "${filteredTrips.size} match",
                        fontSize = 11.sp,
                        fontWeight = FontWeight.Bold,
                        color = ElectricCyan
                    )
                }
            }
        }

        // Swipe Instructions Tip if list is populated
        if (filteredTrips.isNotEmpty()) {
            item {
                Row(
                    modifier = Modifier.padding(horizontal = 4.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    Icon(
                        imageVector = Icons.Default.Swipe,
                        contentDescription = "Swipe",
                        tint = TextSecondary,
                        modifier = Modifier.size(14.dp)
                    )
                    Text(
                        text = "Swipe any trip card left/right to delete, or tap to inspect charts",
                        fontSize = 11.sp,
                        color = TextSecondary
                    )
                }
            }
        }

        // Trips List or Empty State
        if (filteredTrips.isEmpty()) {
            item {
                Card(
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("empty_history_card"),
                    shape = RoundedCornerShape(16.dp),
                    colors = CardDefaults.cardColors(containerColor = NavySurface),
                    border = androidx.compose.foundation.BorderStroke(1.dp, NavyBorder)
                ) {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(24.dp),
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        Box(
                            modifier = Modifier
                                .size(56.dp)
                                .clip(CircleShape)
                                .background(NavySurfaceElevated),
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(
                                imageVector = if (searchQuery.isNotEmpty()) Icons.Default.Search else Icons.Default.History,
                                contentDescription = "No trips",
                                tint = ElectricCyan,
                                modifier = Modifier.size(28.dp)
                            )
                        }

                        Text(
                            text = if (searchQuery.isNotEmpty()) "No Trips Match \"$searchQuery\"" else "No Driving Records Yet",
                            fontSize = 16.sp,
                            fontWeight = FontWeight.Bold,
                            color = TextPrimary
                        )
                        Text(
                            text = if (searchQuery.isNotEmpty())
                                "Try searching for a different date (e.g., \"Oct 13\", \"October\") or trip duration (e.g., \"5 min\")."
                            else
                                "Start a drive on the Dashboard or simulate a journey in Demo Mode. Completed trips are persisted automatically to Room.",
                            fontSize = 12.sp,
                            color = TextSecondary,
                            lineHeight = 16.sp
                        )

                        Spacer(modifier = Modifier.height(4.dp))

                        if (searchQuery.isNotEmpty()) {
                            OutlinedButton(
                                onClick = { searchQuery = "" },
                                shape = RoundedCornerShape(10.dp),
                                border = androidx.compose.foundation.BorderStroke(1.dp, ElectricCyan)
                            ) {
                                Text("Clear Search Filter", color = ElectricCyan, fontWeight = FontWeight.Bold)
                            }
                        } else {
                            Button(
                                onClick = onNavigateToDashboard,
                                colors = ButtonDefaults.buttonColors(containerColor = ElectricCyan),
                                shape = RoundedCornerShape(10.dp)
                            ) {
                                Icon(imageVector = Icons.Default.PlayArrow, contentDescription = "Start", tint = NavyBackground)
                                Spacer(modifier = Modifier.width(6.dp))
                                Text("Go to Dashboard", color = NavyBackground, fontWeight = FontWeight.Bold)
                            }
                        }
                    }
                }
            }
        } else {
            items(filteredTrips, key = { it.id }) { trip ->
                val tripIdLong = trip.id.toLongOrNull()

                // Swipe-to-delete implementation using Material 3 SwipeToDismissBox
                val dismissState = rememberSwipeToDismissBoxState(
                    confirmValueChange = { dismissValue ->
                        if (dismissValue == SwipeToDismissBoxValue.EndToStart || dismissValue == SwipeToDismissBoxValue.StartToEnd) {
                            tripIdLong?.let { onDeleteTrip(it) }
                            true
                        } else {
                            false
                        }
                    }
                )

                SwipeToDismissBox(
                    state = dismissState,
                    modifier = Modifier.fillMaxWidth(),
                    enableDismissFromStartToEnd = true,
                    enableDismissFromEndToStart = true,
                    backgroundContent = {
                        val alignment = if (dismissState.dismissDirection == SwipeToDismissBoxValue.StartToEnd) {
                            Alignment.CenterStart
                        } else {
                            Alignment.CenterEnd
                        }

                        Box(
                            modifier = Modifier
                                .fillMaxSize()
                                .clip(RoundedCornerShape(14.dp))
                                .background(StatusAlertRed)
                                .padding(horizontal = 20.dp),
                            contentAlignment = alignment
                        ) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                Icon(
                                    imageVector = Icons.Default.Delete,
                                    contentDescription = "Delete",
                                    tint = Color.White,
                                    modifier = Modifier.size(22.dp)
                                )
                                Text(
                                    text = "Delete Trip",
                                    color = Color.White,
                                    fontWeight = FontWeight.Bold,
                                    fontSize = 12.sp
                                )
                            }
                        }
                    }
                ) {
                    TripHistoryItemCard(
                        trip = trip,
                        onClick = { onSelectTrip(trip) },
                        onDelete = {
                            tripIdLong?.let { onDeleteTrip(it) }
                        }
                    )
                }
            }
        }
    }

    // Confirmation dialog for clearing all records
    if (showDeleteConfirmDialog) {
        AlertDialog(
            onDismissRequest = { showDeleteConfirmDialog = false },
            title = {
                Text(text = "Clear Driving History?", color = TextPrimary, fontWeight = FontWeight.Bold)
            },
            text = {
                Text(
                    text = "This will permanently remove all stored trip summaries from the local Room database.",
                    color = TextSecondary
                )
            },
            confirmButton = {
                Button(
                    onClick = {
                        onClearAllTrips()
                        showDeleteConfirmDialog = false
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = StatusAlertRed)
                ) {
                    Text("Delete All", color = Color.White)
                }
            },
            dismissButton = {
                TextButton(onClick = { showDeleteConfirmDialog = false }) {
                    Text("Cancel", color = TextSecondary)
                }
            },
            containerColor = NavySurface
        )
    }

    if (showExportDialog) {
        TripExportDialog(
            tripsToExport = filteredTrips,
            initialFormat = defaultExportFormat,
            onDismiss = { showExportDialog = false }
        )
    }
}

@Composable
private fun HistoryStatMetric(label: String, value: String, color: Color) {
    Column(horizontalAlignment = Alignment.CenterHorizontally) {
        Text(text = label, fontSize = 9.sp, color = TextSecondary, fontWeight = FontWeight.Bold)
        Spacer(modifier = Modifier.height(2.dp))
        Text(text = value, fontSize = 15.sp, fontWeight = FontWeight.Black, color = color)
    }
}

@Composable
private fun TripHistoryItemCard(
    trip: TripSummary,
    onClick: () -> Unit,
    onDelete: () -> Unit
) {
    val formatter = SimpleDateFormat("MMM dd, yyyy • HH:mm", Locale.getDefault())
    val formattedDate = formatter.format(Date(trip.startTime))
    val minutes = trip.durationSeconds / 60
    val seconds = trip.durationSeconds % 60
    val durationText = String.format(Locale.US, "%02d:%02d min", minutes, seconds)
    val formattedDistance = if (trip.totalDistanceKm < 0.1f && trip.totalDistanceKm > 0f) {
        String.format(Locale.US, "%.0f m", trip.totalDistanceKm * 1000f)
    } else {
        String.format(Locale.US, "%.2f km", trip.totalDistanceKm)
    }

    Card(
        modifier = Modifier
            .fillMaxWidth()
            .clickable { onClick() }
            .testTag("trip_history_card_${trip.id}"),
        shape = RoundedCornerShape(14.dp),
        colors = CardDefaults.cardColors(containerColor = NavySurface),
        border = androidx.compose.foundation.BorderStroke(1.dp, NavyBorder)
    ) {
        Column(modifier = Modifier.padding(14.dp)) {
            // Top Date & Badge Row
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
                        imageVector = Icons.Default.DirectionsCar,
                        contentDescription = "Drive",
                        tint = ElectricCyan,
                        modifier = Modifier.size(16.dp)
                    )
                    Text(
                        text = formattedDate,
                        fontSize = 12.sp,
                        fontWeight = FontWeight.Bold,
                        color = TextPrimary
                    )
                }

                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    Surface(
                        shape = RoundedCornerShape(6.dp),
                        color = if (trip.isDemo) StatusCautionAmber.copy(alpha = 0.2f) else StatusSafeGreen.copy(alpha = 0.2f)
                    ) {
                        Text(
                            text = if (trip.isDemo) "DEMO" else "REAL GPS",
                            color = if (trip.isDemo) StatusCautionAmber else StatusSafeGreen,
                            fontSize = 10.sp,
                            fontWeight = FontWeight.Bold,
                            modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp)
                        )
                    }

                    IconButton(
                        onClick = onDelete,
                        modifier = Modifier.size(24.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Default.Delete,
                            contentDescription = "Delete",
                            tint = TextSecondary,
                            modifier = Modifier.size(16.dp)
                        )
                    }
                }
            }

            Spacer(modifier = Modifier.height(10.dp))

            // Metrics row
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(8.dp))
                    .background(NavySurfaceElevated)
                    .padding(vertical = 8.dp, horizontal = 10.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column {
                    Text(text = "DURATION", fontSize = 9.sp, color = TextSecondary, fontWeight = FontWeight.Bold)
                    Text(text = durationText, fontSize = 13.sp, fontWeight = FontWeight.Bold, color = TextPrimary)
                }
                Column {
                    Text(text = "DISTANCE", fontSize = 9.sp, color = TextSecondary, fontWeight = FontWeight.Bold)
                    Text(text = formattedDistance, fontSize = 13.sp, fontWeight = FontWeight.Bold, color = TextPrimary)
                }
                Column {
                    Text(text = "MAX SPEED", fontSize = 9.sp, color = TextSecondary, fontWeight = FontWeight.Bold)
                    Text(text = "${trip.maxSpeedKmh.toInt()} km/h", fontSize = 13.sp, fontWeight = FontWeight.Bold, color = TextPrimary)
                }
            }

            Spacer(modifier = Modifier.height(8.dp))

            // Warning Badges
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                WarningBadge(
                    label = "Overspeed",
                    count = trip.overspeedCount,
                    color = if (trip.overspeedCount > 0) StatusAlertRed else StatusSafeGreen,
                    modifier = Modifier.weight(1f)
                )
                WarningBadge(
                    label = "Sudden Jerk",
                    count = trip.suddenMovementCount,
                    color = if (trip.suddenMovementCount > 0) StatusCautionAmber else StatusSafeGreen,
                    modifier = Modifier.weight(1f)
                )
                WarningBadge(
                    label = "Turn Alerts",
                    count = trip.turnAlertCount,
                    color = ElectricCyan,
                    modifier = Modifier.weight(1f)
                )
            }
        }
    }
}

@Composable
private fun WarningBadge(label: String, count: Int, color: Color, modifier: Modifier = Modifier) {
    Surface(
        modifier = modifier,
        shape = RoundedCornerShape(6.dp),
        color = color.copy(alpha = 0.12f),
        border = androidx.compose.foundation.BorderStroke(1.dp, color.copy(alpha = 0.3f))
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 6.dp, vertical = 4.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(text = label, fontSize = 10.sp, color = TextSecondary)
            Text(text = "$count", fontSize = 11.sp, fontWeight = FontWeight.Bold, color = color)
        }
    }
}
