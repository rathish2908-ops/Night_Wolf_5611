package com.example.util

import android.content.ClipData
import android.content.ClipboardManager
import android.content.Context
import android.content.Intent
import android.widget.Toast
import com.example.model.TripSummary
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

object TripExportUtil {

    private val dateFormatter = SimpleDateFormat("yyyy-MM-dd HH:mm:ss", Locale.getDefault())
    private val readableDateFormatter = SimpleDateFormat("MMM dd, yyyy • hh:mm a", Locale.getDefault())

    fun generateCsv(trips: List<TripSummary>): String {
        val sb = StringBuilder()
        // CSV Header
        sb.append("Trip_ID,Start_Time,End_Time,Duration_Sec,Duration_Formatted,Distance_KM,Max_Speed_KMH,Avg_Speed_KMH,Overspeed_Warnings,Sudden_Jerk_Alerts,Turn_Alerts,Mode\n")

        for (trip in trips) {
            val startTimeStr = dateFormatter.format(Date(trip.startTime))
            val endTimeStr = dateFormatter.format(Date(trip.endTime))
            val minutes = trip.durationSeconds / 60
            val seconds = trip.durationSeconds % 60
            val durationFormatted = String.format("%02d:%02d", minutes, seconds)
            val modeStr = if (trip.isDemo) "DEMO" else "REAL_GPS"

            sb.append("\"${trip.id}\",")
            sb.append("\"$startTimeStr\",")
            sb.append("\"$endTimeStr\",")
            sb.append("${trip.durationSeconds},")
            sb.append("\"$durationFormatted\",")
            sb.append("${String.format(Locale.US, "%.2f", trip.totalDistanceKm)},")
            sb.append("${trip.maxSpeedKmh},")
            sb.append("${trip.avgSpeedKmh},")
            sb.append("${trip.overspeedCount},")
            sb.append("${trip.suddenMovementCount},")
            sb.append("${trip.turnAlertCount},")
            sb.append("\"$modeStr\"\n")
        }

        return sb.toString()
    }

    fun generateTextReport(trips: List<TripSummary>): String {
        val sb = StringBuilder()
        val nowFormatted = readableDateFormatter.format(Date())
        val totalDistance = trips.map { it.totalDistanceKm }.sum()
        val totalOverspeed = trips.map { it.overspeedCount }.sum()
        val totalJerks = trips.map { it.suddenMovementCount }.sum()
        val totalTurns = trips.map { it.turnAlertCount }.sum()

        sb.append("════════════════════════════════════════════════\n")
        sb.append(" SMARTDRIVE AI – VEHICLE SAFETY TRIP REPORT\n")
        sb.append(" Generated: $nowFormatted\n")
        sb.append("════════════════════════════════════════════════\n\n")

        sb.append("SUMMARY STATISTICS\n")
        sb.append("• Total Recorded Trips: ${trips.size}\n")
        sb.append("• Total Distance Covered: ${String.format(Locale.US, "%.2f", totalDistance)} km\n")
        sb.append("• Total Overspeed Warnings: $totalOverspeed\n")
        sb.append("• Total Sudden Jerk Events: $totalJerks\n")
        sb.append("• Total Upcoming Turn Alerts: $totalTurns\n\n")

        sb.append("TRIP LOG DETAILS (${trips.size} Trips)\n")
        sb.append("────────────────────────────────────────────────\n")

        if (trips.isEmpty()) {
            sb.append("No recorded trips available.\n")
        } else {
            trips.forEachIndexed { index, trip ->
                val dateStr = readableDateFormatter.format(Date(trip.startTime))
                val minutes = trip.durationSeconds / 60
                val seconds = trip.durationSeconds % 60
                val durationFormatted = String.format("%02d:%02d min", minutes, seconds)
                val mode = if (trip.isDemo) "[DEMO SIMULATION]" else "[REAL GPS MEASURED]"

                sb.append("Trip #${index + 1} $mode\n")
                sb.append("  Date: $dateStr\n")
                sb.append("  Duration: $durationFormatted | Distance: ${String.format(Locale.US, "%.2f", trip.totalDistanceKm)} km\n")
                sb.append("  Max Speed: ${trip.maxSpeedKmh.toInt()} km/h | Avg Speed: ${trip.avgSpeedKmh.toInt()} km/h\n")
                sb.append("  Alerts: ${trip.overspeedCount} Overspeed, ${trip.suddenMovementCount} Sudden Jerks, ${trip.turnAlertCount} Turns\n\n")
            }
        }

        sb.append("════════════════════════════════════════════════\n")
        sb.append("SmartDrive AI – Driver Safety Assistant\n")
        return sb.toString()
    }

    fun generateSingleTripText(trip: TripSummary): String {
        val dateStr = readableDateFormatter.format(Date(trip.startTime))
        val minutes = trip.durationSeconds / 60
        val seconds = trip.durationSeconds % 60
        val durationFormatted = String.format("%02d:%02d min", minutes, seconds)
        val mode = if (trip.isDemo) "Demo Simulation" else "Real GPS Sensor Measurement"

        return """
            SmartDrive AI – Trip Safety Summary
            ------------------------------------
            Date: $dateStr
            Mode: $mode
            Duration: $durationFormatted
            Distance: ${String.format(Locale.US, "%.2f", trip.totalDistanceKm)} km
            Max Speed: ${trip.maxSpeedKmh.toInt()} km/h
            Average Speed: ${trip.avgSpeedKmh.toInt()} km/h
            
            Safety Warnings Logged:
            • Overspeed Warnings: ${trip.overspeedCount}
            • Sudden Jerk Alerts: ${trip.suddenMovementCount}
            • Turn Alerts: ${trip.turnAlertCount}
            
            Generated by SmartDrive AI
        """.trimIndent()
    }

    fun shareContent(context: Context, content: String, title: String, mimeType: String = "text/plain") {
        val sendIntent = Intent().apply {
            action = Intent.ACTION_SEND
            putExtra(Intent.EXTRA_TEXT, content)
            putExtra(Intent.EXTRA_SUBJECT, title)
            type = mimeType
        }
        val chooserIntent = Intent.createChooser(sendIntent, title)
        chooserIntent.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
        context.startActivity(chooserIntent)
    }

    fun copyToClipboard(context: Context, content: String, label: String = "SmartDrive Report") {
        val clipboard = context.getSystemService(Context.CLIPBOARD_SERVICE) as? ClipboardManager
        val clip = ClipData.newPlainText(label, content)
        clipboard?.setPrimaryClip(clip)
        Toast.makeText(context, "Copied $label to clipboard", Toast.LENGTH_SHORT).show()
    }
}
