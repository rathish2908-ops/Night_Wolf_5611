package com.example.data

import androidx.room.Entity
import androidx.room.PrimaryKey
import com.example.model.TripSummary

@Entity(tableName = "active_trip_progress")
data class ActiveTripProgressEntity(
    @PrimaryKey
    val id: Long = 1L, // Singleton record representing current in-flight trip progress
    val startTime: Long,
    val lastSavedTime: Long = System.currentTimeMillis(),
    val durationSeconds: Long,
    val totalDistanceKm: Float,
    val maxSpeedKmh: Float,
    val avgSpeedKmh: Float,
    val overspeedCount: Int,
    val suddenMovementCount: Int,
    val turnAlertCount: Int,
    val isDemo: Boolean,
    val speedHistoryCsv: String = ""
) {
    fun toTripSummary(): TripSummary {
        val parsedSamples = if (speedHistoryCsv.isNotEmpty()) {
            speedHistoryCsv.split(",").mapNotNull { it.toFloatOrNull() }
        } else {
            emptyList()
        }

        return TripSummary(
            id = "recovered_${startTime}",
            startTime = startTime,
            endTime = lastSavedTime,
            durationSeconds = durationSeconds,
            totalDistanceKm = totalDistanceKm,
            maxSpeedKmh = maxSpeedKmh,
            avgSpeedKmh = avgSpeedKmh,
            overspeedCount = overspeedCount,
            suddenMovementCount = suddenMovementCount,
            turnAlertCount = turnAlertCount,
            isDemo = isDemo,
            speedSamples = parsedSamples
        )
    }

    companion object {
        fun fromTripData(
            startTime: Long,
            durationSeconds: Long,
            totalDistanceKm: Float,
            maxSpeedKmh: Float,
            avgSpeedKmh: Float,
            overspeedCount: Int,
            suddenMovementCount: Int,
            turnAlertCount: Int,
            isDemo: Boolean,
            speedSamples: List<Float>
        ): ActiveTripProgressEntity {
            return ActiveTripProgressEntity(
                id = 1L,
                startTime = startTime,
                lastSavedTime = System.currentTimeMillis(),
                durationSeconds = durationSeconds,
                totalDistanceKm = totalDistanceKm,
                maxSpeedKmh = maxSpeedKmh,
                avgSpeedKmh = avgSpeedKmh,
                overspeedCount = overspeedCount,
                suddenMovementCount = suddenMovementCount,
                turnAlertCount = turnAlertCount,
                isDemo = isDemo,
                speedHistoryCsv = speedSamples.joinToString(",")
            )
        }
    }
}
