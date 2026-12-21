package com.example.data

import androidx.room.Entity
import androidx.room.PrimaryKey
import com.example.model.TripSummary

@Entity(tableName = "trip_summaries")
data class TripSummaryEntity(
    @PrimaryKey(autoGenerate = true)
    val id: Long = 0L,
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
    val speedHistoryCsv: String = ""
) {
    fun toDomainModel(): TripSummary {
        val parsedSamples = if (speedHistoryCsv.isNotEmpty()) {
            speedHistoryCsv.split(",").mapNotNull { it.toFloatOrNull() }
        } else {
            emptyList()
        }

        return TripSummary(
            id = id.toString(),
            startTime = startTime,
            endTime = endTime,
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
        fun fromDomainModel(summary: TripSummary): TripSummaryEntity {
            val csv = summary.speedSamples.joinToString(",")
            return TripSummaryEntity(
                id = summary.id.toLongOrNull() ?: 0L,
                startTime = summary.startTime,
                endTime = summary.endTime,
                durationSeconds = summary.durationSeconds,
                totalDistanceKm = summary.totalDistanceKm,
                maxSpeedKmh = summary.maxSpeedKmh,
                avgSpeedKmh = summary.avgSpeedKmh,
                overspeedCount = summary.overspeedCount,
                suddenMovementCount = summary.suddenMovementCount,
                turnAlertCount = summary.turnAlertCount,
                isDemo = summary.isDemo,
                speedHistoryCsv = csv
            )
        }
    }
}
