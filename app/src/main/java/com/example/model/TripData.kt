package com.example.model

enum class VoiceLanguage(val displayName: String, val tag: String) {
    ENGLISH("English", "en"),
    TAMIL("தமிழ் (Tamil)", "ta")
}

enum class SensitivityLevel(
    val title: String,
    val thresholdG: Float, // acceleration delta in m/s^2
    val description: String
) {
    LOW("Low", 15.0f, "Detects heavy braking or major impacts"),
    MEDIUM("Medium", 11.0f, "Standard detection for sudden vehicle jerks"),
    HIGH("High", 7.5f, "Sensitive detection for rapid swerves or vibrations")
}

sealed class GPSStatus {
    object Disabled : GPSStatus()
    object PermissionNeeded : GPSStatus()
    object Searching : GPSStatus()
    data class Active(val accuracyMeters: Float) : GPSStatus()
    object Simulated : GPSStatus()
}

enum class SafetyStatus(val label: String) {
    NORMAL("Normal / Safe"),
    CAUTION("Approaching Limit"),
    OVERSPEED("Overspeed Alert!"),
    SUDDEN_MOVEMENT("Sudden Movement!"),
    TURN_AHEAD("Turn Ahead!"),
    EMERGENCY_BROADCAST("Emergency Broadcast!")
}

enum class AlertType(val title: String) {
    OVERSPEED("Overspeed"),
    SUDDEN_MOVEMENT("Sudden Movement"),
    UPCOMING_TURN("Upcoming Turn"),
    EMERGENCY_BROADCAST("Emergency Broadcast")
}

enum class ExportFormat(val displayName: String, val extension: String, val description: String) {
    CSV("CSV Spreadsheet", ".csv", "Tabular comma-separated values for Excel, Google Sheets, or data tools"),
    TEXT_REPORT("Plain Text Report", ".txt", "Human-readable summary report with stats and trip logs")
}

data class RouteStep(
    val id: String,
    val instruction: String,
    val distanceMeters: Int,
    val maneuverType: String, // "left", "right", "sharp_right", "roundabout", "straight", "u_turn"
    val roadName: String,
    val latitude: Double = 0.0,
    val longitude: Double = 0.0
)

data class AlertEvent(
    val id: String = java.util.UUID.randomUUID().toString(),
    val timestamp: Long = System.currentTimeMillis(),
    val type: AlertType,
    val message: String,
    val speedKmh: Float,
    val isDemo: Boolean = false
)

data class TripSummary(
    val id: String = java.util.UUID.randomUUID().toString(),
    val startTime: Long,
    val endTime: Long,
    val durationSeconds: Long,
    val totalDistanceKm: Float,
    val maxSpeedKmh: Float,
    val avgSpeedKmh: Float,
    val overspeedCount: Int,
    val suddenMovementCount: Int,
    val turnAlertCount: Int,
    val isDemo: Boolean,
    val speedSamples: List<Float> = emptyList()
)

data class MovementTimelinePoint(
    val timestamp: Long = System.currentTimeMillis(),
    val gForce: Float,
    val isAlertEvent: Boolean = false,
    val tripElapsedSeconds: Long = 0L
)

data class DailyAlertStat(
    val dateLabel: String,
    val isoDate: String,
    val timestamp: Long,
    val overspeedCount: Int = 0,
    val suddenMovementCount: Int = 0,
    val turnAlertCount: Int = 0,
    val emergencyCount: Int = 0,
    val totalAlerts: Int = overspeedCount + suddenMovementCount + turnAlertCount + emergencyCount
)

