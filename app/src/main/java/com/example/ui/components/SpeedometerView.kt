package com.example.ui.components

import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.size
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.ui.theme.ElectricCyan
import com.example.ui.theme.NavyBorder
import com.example.ui.theme.StatusAlertRed
import com.example.ui.theme.StatusCautionAmber
import com.example.ui.theme.StatusSafeGreen
import com.example.ui.theme.TextPrimary
import com.example.ui.theme.TextSecondary
import kotlin.math.cos
import kotlin.math.sin

@Composable
fun SpeedometerView(
    currentSpeedKmh: Float,
    speedThresholdKmh: Int,
    modifier: Modifier = Modifier
) {
    val maxGaugeSpeed = 140f
    val speedRatio = (currentSpeedKmh / maxGaugeSpeed).coerceIn(0f, 1f)
    val thresholdRatio = (speedThresholdKmh / maxGaugeSpeed).coerceIn(0f, 1f)

    // Animated values for smooth HUD feedback
    val animatedProgress by animateFloatAsState(
        targetValue = speedRatio,
        animationSpec = tween(durationMillis = 350),
        label = "SpeedGaugeProgress"
    )

    val targetColor = when {
        currentSpeedKmh > speedThresholdKmh -> StatusAlertRed
        currentSpeedKmh > speedThresholdKmh * 0.85f -> StatusCautionAmber
        else -> StatusSafeGreen
    }

    val animatedColor by animateColorAsState(
        targetValue = targetColor,
        animationSpec = tween(durationMillis = 300),
        label = "SpeedStatusColor"
    )

    Box(
        modifier = modifier
            .size(240.dp)
            .testTag("speedometer_view"),
        contentAlignment = Alignment.Center
    ) {
        Canvas(modifier = Modifier.size(230.dp)) {
            val strokeWidth = 14.dp.toPx()
            val startAngle = 135f
            val totalSweep = 270f
            val arcSize = Size(size.width - strokeWidth, size.height - strokeWidth)
            val topLeft = Offset(strokeWidth / 2, strokeWidth / 2)

            // Background track
            drawArc(
                color = NavyBorder.copy(alpha = 0.5f),
                startAngle = startAngle,
                sweepAngle = totalSweep,
                useCenter = false,
                topLeft = topLeft,
                size = arcSize,
                style = Stroke(width = strokeWidth, cap = StrokeCap.Round)
            )

            // Active Speed Arc with Gradient
            val activeSweep = totalSweep * animatedProgress
            if (activeSweep > 0f) {
                drawArc(
                    brush = Brush.sweepGradient(
                        colors = listOf(
                            ElectricCyan.copy(alpha = 0.7f),
                            animatedColor
                        )
                    ),
                    startAngle = startAngle,
                    sweepAngle = activeSweep,
                    useCenter = false,
                    topLeft = topLeft,
                    size = arcSize,
                    style = Stroke(width = strokeWidth, cap = StrokeCap.Round)
                )
            }

            // Speed Limit Marker Tick
            val thresholdAngle = Math.toRadians((startAngle + totalSweep * thresholdRatio).toDouble())
            val radius = (size.width - strokeWidth) / 2
            val center = Offset(size.width / 2, size.height / 2)
            val tickStart = Offset(
                x = (center.x + (radius - 10.dp.toPx()) * cos(thresholdAngle)).toFloat(),
                y = (center.y + (radius - 10.dp.toPx()) * sin(thresholdAngle)).toFloat()
            )
            val tickEnd = Offset(
                x = (center.x + (radius + 10.dp.toPx()) * cos(thresholdAngle)).toFloat(),
                y = (center.y + (radius + 10.dp.toPx()) * sin(thresholdAngle)).toFloat()
            )
            drawLine(
                color = StatusAlertRed,
                start = tickStart,
                end = tickEnd,
                strokeWidth = 3.dp.toPx(),
                cap = StrokeCap.Round
            )
        }

        // Inner Digital HUD readout
        Column(
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center
        ) {
            Text(
                text = "${currentSpeedKmh.toInt()}",
                color = animatedColor,
                fontSize = 58.sp,
                fontWeight = FontWeight.Black,
                fontFamily = FontFamily.Monospace,
                letterSpacing = (-1).sp
            )
            Text(
                text = "KM / H",
                color = TextSecondary,
                fontSize = 13.sp,
                fontWeight = FontWeight.Bold,
                letterSpacing = 2.sp
            )
            Spacer(modifier = Modifier.height(4.dp))
            Text(
                text = "LIMIT: $speedThresholdKmh KM/H",
                color = if (currentSpeedKmh > speedThresholdKmh) StatusAlertRed else TextSecondary,
                fontSize = 11.sp,
                fontWeight = FontWeight.SemiBold
            )
        }
    }
}
