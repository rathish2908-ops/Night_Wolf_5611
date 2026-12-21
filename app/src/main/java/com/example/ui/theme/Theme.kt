package com.example.ui.theme

import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color

private val SmartDriveColorScheme = darkColorScheme(
    primary = ElectricCyan,
    onPrimary = Color(0xFF00363D),
    primaryContainer = DeepCyanContainer,
    onPrimaryContainer = ElectricCyan,
    secondary = SkyBlueAccent,
    onSecondary = Color(0xFF003548),
    tertiary = StatusCautionAmber,
    onTertiary = Color(0xFF422B00),
    background = NavyBackground,
    onBackground = TextPrimary,
    surface = NavySurface,
    onSurface = TextPrimary,
    surfaceVariant = NavySurfaceElevated,
    onSurfaceVariant = TextSecondary,
    outline = NavyBorder,
    error = StatusAlertRed,
    onError = Color.White
)

@Composable
fun MyApplicationTheme(
    darkTheme: Boolean = true, // Default to dark automotive safety HUD
    dynamicColor: Boolean = false, // Keep focused high-contrast navy cockpit styling
    content: @Composable () -> Unit,
) {
    MaterialTheme(
        colorScheme = SmartDriveColorScheme,
        typography = Typography,
        content = content
    )
}
