package com.example.ui.components

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.gestures.detectDragGestures
import androidx.compose.foundation.gestures.detectTapGestures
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
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ShowChart
import androidx.compose.material.icons.filled.Info
import androidx.compose.material.icons.filled.Speed
import androidx.compose.material.icons.filled.Vibration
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
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.PathEffect
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.model.MovementTimelinePoint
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
fun SuddenMovementSparklineCard(
    uiState: SmartDriveUiState,
    onTestSuddenMovement: () -> Unit,
    modifier: Modifier = Modifier
) {
    val thresholdG = uiState.sensitivity.thresholdG
    val currentG = uiState.currentGForce
    val peakG = maxOf(uiState.peakGForce, currentG)
    val totalEvents = uiState.suddenMovementCount
    val isJerkActive = currentG >= thresholdG

    // Get or synthesize baseline timeline points so sparkline is always responsive and visual
    val timelinePoints = remember(uiState.suddenMovementHistory, currentG, totalEvents) {
        if (uiState.suddenMovementHistory.isNotEmpty()) {
            uiState.suddenMovementHistory
        } else {
            // Baseline 12-sample history with mild vehicle road vibration
            List(12) { idx ->
                val baseForce = 1.0f + ((idx * 7) % 5) * 0.25f
                MovementTimelinePoint(
                    timestamp = System.currentTimeMillis() - (12 - idx) * 3000L,
                    gForce = baseForce,
                    isAlertEvent = false,
                    tripElapsedSeconds = (idx * 3).toLong()
                )
            }
        }
    }

    var scrubbedIndex by remember { mutableStateOf<Int?>(null) }
    val scrubbedPoint = scrubbedIndex?.let { timelinePoints.getOrNull(it) }

    Card(
        modifier = modifier
            .fillMaxWidth()
            .testTag("sudden_movement_sparkline_card"),
        shape = RoundedCornerShape(18.dp),
        colors = CardDefaults.cardColors(containerColor = NavySurface),
        border = androidx.compose.foundation.BorderStroke(
            1.dp,
            if (isJerkActive) StatusAlertRed else NavyBorder
        )
    ) {
        Column(
            modifier = Modifier.padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            // Header: Title, Description, and Active Status Badge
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
                            .size(38.dp)
                            .clip(RoundedCornerShape(10.dp))
                            .background(if (isJerkActive) StatusAlertRed.copy(alpha = 0.2f) else NavySurfaceElevated),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            imageVector = Icons.Default.Vibration,
                            contentDescription = "Sudden Movement",
                            tint = if (isJerkActive) StatusAlertRed else ElectricCyan,
                            modifier = Modifier.size(22.dp)
                        )
                    }
                    Column {
                        Text(
                            text = "Sudden Movement Frequency",
                            fontSize = 15.sp,
                            fontWeight = FontWeight.Bold,
                            color = TextPrimary
                        )
                        Text(
                            text = "G-Force jerk events over trip timeline",
                            fontSize = 11.sp,
                            color = TextSecondary
                        )
                    }
                }

                Surface(
                    shape = RoundedCornerShape(8.dp),
                    color = if (isJerkActive) StatusAlertRed.copy(alpha = 0.2f) else if (totalEvents > 0) StatusCautionAmber.copy(alpha = 0.15f) else StatusSafeGreen.copy(alpha = 0.15f),
                    border = androidx.compose.foundation.BorderStroke(
                        1.dp,
                        if (isJerkActive) StatusAlertRed else if (totalEvents > 0) StatusCautionAmber else StatusSafeGreen
                    )
                ) {
                    Text(
                        text = if (isJerkActive) "JERK DETECTED" else if (totalEvents > 0) "$totalEvents JERKS" else "SMOOTH",
                        color = if (isJerkActive) StatusAlertRed else if (totalEvents > 0) StatusCautionAmber else StatusSafeGreen,
                        fontSize = 10.sp,
                        fontWeight = FontWeight.Bold,
                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
                    )
                }
            }

            // Metric Summary Pill Strip
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(12.dp))
                    .background(NavySurfaceElevated)
                    .padding(vertical = 10.dp, horizontal = 12.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                MetricColumn(
                    label = "EVENTS",
                    value = "$totalEvents",
                    highlightColor = if (totalEvents > 0) StatusAlertRed else TextPrimary
                )
                MetricColumn(
                    label = "LIVE G-FORCE",
                    value = String.format(Locale.US, "%.1f m/s²", currentG),
                    highlightColor = if (isJerkActive) StatusAlertRed else ElectricCyan
                )
                MetricColumn(
                    label = "PEAK FORCE",
                    value = String.format(Locale.US, "%.1f m/s²", peakG),
                    highlightColor = if (peakG >= thresholdG) StatusCautionAmber else TextPrimary
                )
                MetricColumn(
                    label = "THRESHOLD",
                    value = String.format(Locale.US, "%.1f m/s²", thresholdG),
                    highlightColor = TextSecondary
                )
            }

            // Sparkline Interactive Canvas
            val maxForce = maxOf(thresholdG * 1.5f, peakG * 1.15f, 18.0f)

            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(130.dp)
                    .clip(RoundedCornerShape(12.dp))
                    .background(NavyBackground)
                    .border(1.dp, NavyBorder.copy(alpha = 0.7f), RoundedCornerShape(12.dp))
            ) {
                Canvas(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(horizontal = 12.dp, vertical = 10.dp)
                        .pointerInput(timelinePoints) {
                            detectTapGestures(
                                onPress = { offset ->
                                    val count = timelinePoints.size
                                    if (count > 1) {
                                        val idx = ((offset.x / size.width) * (count - 1))
                                            .toInt()
                                            .coerceIn(0, count - 1)
                                        scrubbedIndex = idx
                                    }
                                }
                            )
                        }
                        .pointerInput(timelinePoints) {
                            detectDragGestures(
                                onDrag = { change, _ ->
                                    val count = timelinePoints.size
                                    if (count > 1) {
                                        val idx = ((change.position.x / size.width) * (count - 1))
                                            .toInt()
                                            .coerceIn(0, count - 1)
                                        scrubbedIndex = idx
                                    }
                                    change.consume()
                                },
                                onDragEnd = { scrubbedIndex = null },
                                onDragCancel = { scrubbedIndex = null }
                            )
                        }
                ) {
                    val w = size.width
                    val h = size.height
                    val n = timelinePoints.size

                    // Draw Threshold Dashed Line
                    val thresholdY = h - (thresholdG / maxForce) * h
                    drawLine(
                        color = StatusAlertRed.copy(alpha = 0.5f),
                        start = Offset(0f, thresholdY),
                        end = Offset(w, thresholdY),
                        strokeWidth = 1.5.dp.toPx(),
                        pathEffect = PathEffect.dashPathEffect(floatArrayOf(10f, 10f), 0f)
                    )

                    if (n > 1) {
                        val dx = w / (n - 1)

                        // Build Sparkline Path and Area Path
                        val sparklinePath = Path()
                        val fillPath = Path()

                        val firstX = 0f
                        val firstY = h - (timelinePoints[0].gForce / maxForce).coerceIn(0f, 1f) * h
                        sparklinePath.moveTo(firstX, firstY)
                        fillPath.moveTo(firstX, h)
                        fillPath.lineTo(firstX, firstY)

                        for (i in 1 until n) {
                            val x = i * dx
                            val y = h - (timelinePoints[i].gForce / maxForce).coerceIn(0f, 1f) * h
                            sparklinePath.lineTo(x, y)
                            fillPath.lineTo(x, y)
                        }

                        fillPath.lineTo(w, h)
                        fillPath.close()

                        // Draw Gradient Area below the sparkline
                        val gradientBrush = Brush.verticalGradient(
                            colors = listOf(
                                StatusAlertRed.copy(alpha = 0.35f),
                                ElectricCyan.copy(alpha = 0.15f),
                                Color.Transparent
                            ),
                            startY = 0f,
                            endY = h
                        )
                        drawPath(path = fillPath, brush = gradientBrush)

                        // Draw Neon Sparkline Stroke
                        drawPath(
                            path = sparklinePath,
                            color = ElectricCyan,
                            style = Stroke(
                                width = 2.5.dp.toPx(),
                                cap = StrokeCap.Round
                            )
                        )

                        // Draw Event Peak Circles
                        for (i in 0 until n) {
                            val pt = timelinePoints[i]
                            val x = i * dx
                            val y = h - (pt.gForce / maxForce).coerceIn(0f, 1f) * h

                            if (pt.isAlertEvent || pt.gForce >= thresholdG) {
                                // Outer Glow
                                drawCircle(
                                    color = StatusAlertRed.copy(alpha = 0.35f),
                                    radius = 7.dp.toPx(),
                                    center = Offset(x, y)
                                )
                                // Core Dot
                                drawCircle(
                                    color = StatusAlertRed,
                                    radius = 3.5.dp.toPx(),
                                    center = Offset(x, y)
                                )
                            }
                        }

                        // Draw Scrubber Indicator
                        scrubbedIndex?.let { sIdx ->
                            val sx = sIdx * dx
                            val sy = h - (timelinePoints[sIdx].gForce / maxForce).coerceIn(0f, 1f) * h

                            drawLine(
                                color = TextPrimary.copy(alpha = 0.5f),
                                start = Offset(sx, 0f),
                                end = Offset(sx, h),
                                strokeWidth = 1.dp.toPx(),
                                pathEffect = PathEffect.dashPathEffect(floatArrayOf(6f, 6f), 0f)
                            )

                            drawCircle(
                                color = ElectricCyan,
                                radius = 5.dp.toPx(),
                                center = Offset(sx, sy)
                            )
                        }
                    }
                }

                // Threshold Label Overlay
                Text(
                    text = "Threshold: ${thresholdG} m/s²",
                    fontSize = 9.sp,
                    color = StatusAlertRed.copy(alpha = 0.8f),
                    fontWeight = FontWeight.Bold,
                    modifier = Modifier
                        .align(Alignment.TopEnd)
                        .padding(6.dp)
                )

                // Scrubbed Tooltip
                scrubbedPoint?.let { pt ->
                    Surface(
                        modifier = Modifier
                            .align(Alignment.TopStart)
                            .padding(6.dp),
                        shape = RoundedCornerShape(6.dp),
                        color = NavySurfaceElevated.copy(alpha = 0.95f),
                        border = androidx.compose.foundation.BorderStroke(1.dp, ElectricCyan)
                    ) {
                        Text(
                            text = String.format(Locale.US, "%.1f m/s² %s", pt.gForce, if (pt.gForce >= thresholdG) "(Jerk)" else ""),
                            fontSize = 10.sp,
                            color = if (pt.gForce >= thresholdG) StatusAlertRed else ElectricCyan,
                            fontWeight = FontWeight.Bold,
                            modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp)
                        )
                    }
                }
            }

            // Bottom Timeline Legend & Test Jerk Trigger Button
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    LegendItem(color = ElectricCyan, label = "Baseline G-Force")
                    LegendItem(color = StatusAlertRed, label = "Sudden Jerk")
                }

                OutlinedButton(
                    onClick = onTestSuddenMovement,
                    modifier = Modifier
                        .height(34.dp)
                        .testTag("test_jerk_sparkline_button"),
                    shape = RoundedCornerShape(8.dp),
                    border = androidx.compose.foundation.BorderStroke(1.dp, NavyBorder),
                    contentPadding = PaddingValues(horizontal = 10.dp)
                ) {
                    Icon(
                        imageVector = Icons.Default.Vibration,
                        contentDescription = "Simulate Jerk",
                        tint = ElectricCyan,
                        modifier = Modifier.size(14.dp)
                    )
                    Spacer(modifier = Modifier.width(4.dp))
                    Text(
                        text = "Simulate Jerk",
                        fontSize = 11.sp,
                        color = ElectricCyan,
                        fontWeight = FontWeight.Bold
                    )
                }
            }
        }
    }
}

@Composable
private fun MetricColumn(label: String, value: String, highlightColor: Color) {
    Column(horizontalAlignment = Alignment.CenterHorizontally) {
        Text(
            text = label,
            fontSize = 9.sp,
            color = TextSecondary,
            fontWeight = FontWeight.Bold,
            letterSpacing = 0.5.sp
        )
        Spacer(modifier = Modifier.height(2.dp))
        Text(
            text = value,
            fontSize = 13.sp,
            color = highlightColor,
            fontWeight = FontWeight.Black
        )
    }
}

@Composable
private fun LegendItem(color: Color, label: String) {
    Row(
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(4.dp)
    ) {
        Box(
            modifier = Modifier
                .size(8.dp)
                .clip(CircleShape)
                .background(color)
        )
        Text(
            text = label,
            fontSize = 10.sp,
            color = TextSecondary,
            fontWeight = FontWeight.Medium
        )
    }
}
