package com.example

import com.example.model.SensitivityLevel
import com.example.model.TripSummary
import com.example.service.RoutingService
import com.example.util.TripExportUtil
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class ExampleUnitTest {

    @Test
    fun testSensitivityThresholds() {
        assertTrue(SensitivityLevel.LOW.thresholdG > SensitivityLevel.MEDIUM.thresholdG)
        assertTrue(SensitivityLevel.MEDIUM.thresholdG > SensitivityLevel.HIGH.thresholdG)
        assertEquals(15.0f, SensitivityLevel.LOW.thresholdG, 0.01f)
    }

    @Test
    fun testRoutingManeuverDetection() {
        val routingService = RoutingService()
        assertTrue(routingService.isTurningManeuver("turn left"))
        assertTrue(routingService.isTurningManeuver("sharp_right"))
        assertTrue(routingService.isTurningManeuver("roundabout"))
        assertTrue(!routingService.isTurningManeuver("straight"))
    }

    @Test
    fun testPresetRouteLoading() {
        val routingService = RoutingService()
        routingService.loadPresetRoute("Highway Expressway")
        val upcoming = routingService.getUpcomingTurn()
        assertTrue(upcoming != null)
    }

    @Test
    fun testTripExportCsvFormat() {
        val trip = TripSummary(
            id = "test-101",
            startTime = 1700000000000L,
            endTime = 1700000600000L,
            durationSeconds = 600L,
            totalDistanceKm = 10.5f,
            maxSpeedKmh = 75f,
            avgSpeedKmh = 50f,
            overspeedCount = 2,
            suddenMovementCount = 1,
            turnAlertCount = 3,
            isDemo = false
        )

        val csv = TripExportUtil.generateCsv(listOf(trip))
        assertTrue(csv.contains("Trip_ID,Start_Time,End_Time"))
        assertTrue(csv.contains("test-101"))
        assertTrue(csv.contains("REAL_GPS"))
        assertTrue(csv.contains("10.5"))
    }

    @Test
    fun testTripExportTextReportFormat() {
        val trip = TripSummary(
            id = "test-102",
            startTime = 1700000000000L,
            endTime = 1700000300000L,
            durationSeconds = 300L,
            totalDistanceKm = 4.2f,
            maxSpeedKmh = 90f,
            avgSpeedKmh = 55f,
            overspeedCount = 1,
            suddenMovementCount = 0,
            turnAlertCount = 2,
            isDemo = true
        )

        val report = TripExportUtil.generateTextReport(listOf(trip))
        assertTrue(report.contains("SMARTDRIVE AI – VEHICLE SAFETY TRIP REPORT"))
        assertTrue(report.contains("[DEMO SIMULATION]"))
        assertTrue(report.contains("4.20 km"))
    }

    @Test
    fun testExportFormatEnumValues() {
        assertEquals(".csv", com.example.model.ExportFormat.CSV.extension)
        assertEquals(".txt", com.example.model.ExportFormat.TEXT_REPORT.extension)
        assertTrue(com.example.model.ExportFormat.CSV.displayName.contains("CSV"))
        assertTrue(com.example.model.ExportFormat.TEXT_REPORT.displayName.contains("Text"))
    }
}
