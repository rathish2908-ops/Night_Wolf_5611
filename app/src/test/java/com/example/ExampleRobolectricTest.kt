package com.example

import android.app.Application
import android.content.Context
import androidx.room.Room
import androidx.test.core.app.ApplicationProvider
import com.example.data.AppDatabase
import com.example.data.TripDao
import com.example.data.TripSummaryEntity
import com.example.viewmodel.SmartDriveViewModel
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.runBlocking
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config

@RunWith(RobolectricTestRunner::class)
@Config(sdk = [36])
class ExampleRobolectricTest {

    private lateinit var database: AppDatabase
    private lateinit var tripDao: TripDao

    @Before
    fun setup() {
        val context = ApplicationProvider.getApplicationContext<Context>()
        database = Room.inMemoryDatabaseBuilder(context, AppDatabase::class.java)
            .allowMainThreadQueries()
            .build()
        tripDao = database.tripDao()
    }

    @After
    fun teardown() {
        database.close()
    }

    @Test
    fun `read string from context`() {
        val context = ApplicationProvider.getApplicationContext<Context>()
        val appName = context.getString(R.string.app_name)
        assertEquals("SmartDrive AI", appName)
    }

    @Test
    fun `insert and retrieve trip summaries from Room database`() = runBlocking {
        val now = System.currentTimeMillis()
        val trip1 = TripSummaryEntity(
            startTime = now - 600000,
            endTime = now,
            durationSeconds = 600,
            totalDistanceKm = 12.5f,
            maxSpeedKmh = 82f,
            avgSpeedKmh = 54f,
            overspeedCount = 2,
            suddenMovementCount = 1,
            turnAlertCount = 3,
            isDemo = false
        )

        val trip2 = TripSummaryEntity(
            startTime = now - 300000,
            endTime = now,
            durationSeconds = 300,
            totalDistanceKm = 4.2f,
            maxSpeedKmh = 95f,
            avgSpeedKmh = 60f,
            overspeedCount = 4,
            suddenMovementCount = 0,
            turnAlertCount = 1,
            isDemo = true
        )

        val id1 = tripDao.insertTrip(trip1)
        val id2 = tripDao.insertTrip(trip2)

        assertTrue(id1 > 0)
        assertTrue(id2 > 0)

        val allTrips = tripDao.getAllTrips().first()
        assertEquals(2, allTrips.size)
        // Descending order by startTime: trip2 was started later than trip1
        assertEquals(trip2.overspeedCount, allTrips[0].overspeedCount)
        assertEquals(trip1.overspeedCount, allTrips[1].overspeedCount)

        val realTrips = tripDao.getRealTrips().first()
        assertEquals(1, realTrips.size)
        assertEquals(false, realTrips[0].isDemo)
        assertEquals(12.5f, realTrips[0].totalDistanceKm, 0.01f)

        // Delete trip1
        tripDao.deleteTripById(id1)
        val remainingTrips = tripDao.getAllTrips().first()
        assertEquals(1, remainingTrips.size)
        assertEquals(id2, remainingTrips[0].id)
    }

    @Test
    fun `save and recover active trip progress from crash`() = runBlocking {
        val now = System.currentTimeMillis()
        val activeProgress = com.example.data.ActiveTripProgressEntity(
            id = 1L,
            startTime = now - 180000,
            lastSavedTime = now,
            durationSeconds = 180,
            totalDistanceKm = 3.8f,
            maxSpeedKmh = 72f,
            avgSpeedKmh = 51f,
            overspeedCount = 1,
            suddenMovementCount = 0,
            turnAlertCount = 2,
            isDemo = false,
            speedHistoryCsv = "30.0,45.0,60.0,72.0"
        )

        tripDao.saveActiveProgress(activeProgress)
        val retrieved = tripDao.getActiveProgress()
        assertNotNull(retrieved)
        assertEquals(180L, retrieved?.durationSeconds)
        assertEquals(3.8f, retrieved?.totalDistanceKm ?: 0f, 0.01f)

        // Test recovery via repository
        val repository = com.example.data.TripRepository(tripDao)
        val recovered = repository.recoverInterruptedTrip()
        assertNotNull(recovered)
        assertEquals(180L, recovered?.durationSeconds)
        assertEquals(1, recovered?.overspeedCount)

        // Confirm active progress was cleared upon recovery
        val cleared = tripDao.getActiveProgress()
        assertEquals(null, cleared)

        // Confirm recovered trip is in allTrips
        val allTrips = tripDao.getAllTrips().first()
        assertEquals(1, allTrips.size)
        assertEquals(3.8f, allTrips[0].totalDistanceKm, 0.01f)
    }

    @Test
    fun `verify preset routes contain coordinates for map rendering`() {
        val routingService = com.example.service.RoutingService()
        routingService.loadPresetRoute("Campus & City Junction Circuit")
        val coords = routingService.activeRouteCoordinates
        assertTrue("Preset route should have route coordinates", coords.isNotEmpty())
        assertEquals(13.0827, coords[0].first, 0.001)

        val steps = routingService.activeRouteSteps
        assertTrue("Preset route steps should have coordinates", steps.isNotEmpty())
        assertTrue("First step latitude should be non-zero", steps[0].latitude != 0.0)
    }

    @Test
    fun `verify trip distance formatting and export`() {
        val trip = com.example.model.TripSummary(
            id = "1",
            startTime = 1700000000000L,
            endTime = 1700000600000L,
            durationSeconds = 600,
            totalDistanceKm = 14.85f,
            maxSpeedKmh = 78.5f,
            avgSpeedKmh = 45.2f,
            overspeedCount = 1,
            suddenMovementCount = 0,
            turnAlertCount = 2,
            isDemo = false
        )
        val csv = com.example.util.TripExportUtil.generateCsv(listOf(trip))
        assertTrue(csv.contains("14.85"))
        assertTrue(csv.contains("600"))

        val report = com.example.util.TripExportUtil.generateTextReport(listOf(trip))
        assertTrue(report.contains("14.85 km"))
        assertTrue(report.contains("Total Recorded Trips: 1"))
    }

    @Test
    fun `verify speed threshold customization and detection toggles`() {
        val app = ApplicationProvider.getApplicationContext<android.app.Application>()
        val viewModel = com.example.viewmodel.SmartDriveViewModel(app)

        // Default initial states
        assertTrue(viewModel.uiState.value.isOverspeedDetectionEnabled)
        assertTrue(viewModel.uiState.value.isSuddenMovementDetectionEnabled)
        assertTrue(viewModel.uiState.value.isUpcomingTurnAlertsEnabled)
        assertEquals(60, viewModel.uiState.value.speedThresholdKmh)
        assertEquals(160, viewModel.uiState.value.turnAlertDistanceThresholdMeters)

        // Customize speed threshold limit
        viewModel.setSpeedThreshold(85)
        assertEquals(85, viewModel.uiState.value.speedThresholdKmh)

        // Bounds clamping
        viewModel.setSpeedThreshold(200)
        assertEquals(160, viewModel.uiState.value.speedThresholdKmh)

        viewModel.setSpeedThreshold(10)
        assertEquals(20, viewModel.uiState.value.speedThresholdKmh)

        // Toggle overspeed detection off
        viewModel.toggleOverspeedDetection(false)
        org.junit.Assert.assertFalse(viewModel.uiState.value.isOverspeedDetectionEnabled)

        // Simulate speed above threshold when disabled - safety status remains NORMAL
        viewModel.simulateSpeed(120f)
        assertEquals(com.example.model.SafetyStatus.NORMAL, viewModel.uiState.value.safetyStatus)
        assertEquals(0, viewModel.uiState.value.overspeedCount)

        // Re-enable overspeed detection - status updates to OVERSPEED immediately
        viewModel.toggleOverspeedDetection(true)
        assertTrue(viewModel.uiState.value.isOverspeedDetectionEnabled)
        assertEquals(com.example.model.SafetyStatus.OVERSPEED, viewModel.uiState.value.safetyStatus)
        assertEquals(1, viewModel.uiState.value.overspeedCount)

        // Toggle sudden movement detection
        viewModel.toggleSuddenMovementDetection(false)
        org.junit.Assert.assertFalse(viewModel.uiState.value.isSuddenMovementDetectionEnabled)
        viewModel.triggerSimulatedSuddenMovement(25f)
        assertEquals(0, viewModel.uiState.value.suddenMovementCount)

        // Turn notification threshold and toggle
        viewModel.setTurnAlertDistanceThreshold(250)
        assertEquals(250, viewModel.uiState.value.turnAlertDistanceThresholdMeters)

        viewModel.toggleUpcomingTurnAlerts(false)
        org.junit.Assert.assertFalse(viewModel.uiState.value.isUpcomingTurnAlertsEnabled)

        // Reset settings to default
        viewModel.resetSettingsToDefault()
        assertTrue(viewModel.uiState.value.isOverspeedDetectionEnabled)
        assertTrue(viewModel.uiState.value.isSuddenMovementDetectionEnabled)
        assertTrue(viewModel.uiState.value.isUpcomingTurnAlertsEnabled)
        assertEquals(60, viewModel.uiState.value.speedThresholdKmh)
        assertEquals(160, viewModel.uiState.value.turnAlertDistanceThresholdMeters)
    }

    @Test
    fun `verify emergency voice alert triggers SOS state and logs event`() {
        val app = ApplicationProvider.getApplicationContext<Application>()
        val viewModel = SmartDriveViewModel(app)

        assertEquals(0, viewModel.uiState.value.emergencyBroadcastCount)
        org.junit.Assert.assertFalse(viewModel.uiState.value.isEmergencyActive)

        viewModel.triggerEmergencyVoiceAlert()

        assertEquals(1, viewModel.uiState.value.emergencyBroadcastCount)
        assertTrue(viewModel.uiState.value.isEmergencyActive)
        assertEquals(com.example.model.SafetyStatus.EMERGENCY_BROADCAST, viewModel.uiState.value.safetyStatus)
        assertTrue(viewModel.uiState.value.recentAlerts.any { alert -> alert.type == com.example.model.AlertType.EMERGENCY_BROADCAST })
    }

    @Test
    fun `verify location broadcast formats coordinates and maps link`() {
        val app = ApplicationProvider.getApplicationContext<Application>()
        val viewModel = SmartDriveViewModel(app)

        viewModel.updateMapCoordinates(13.0827, 80.2707, 45f)
        val broadcastText = viewModel.triggerLocationBroadcast()

        assertTrue(broadcastText.contains("EMERGENCY SOS LOCATION BROADCAST"))
        assertTrue(broadcastText.contains("https://maps.google.com/?q=13.0827,80.2707"))
        assertTrue(broadcastText.contains("13.0827, 80.2707"))
        assertTrue(viewModel.uiState.value.isEmergencyActive)
        assertEquals(1, viewModel.uiState.value.emergencyBroadcastCount)
        assertNotNull(viewModel.uiState.value.lastEmergencyBroadcastMessage)
    }

    @Test
    fun `verify full emergency SOS triggers both and can be dismissed`() {
        val app = ApplicationProvider.getApplicationContext<Application>()
        val viewModel = SmartDriveViewModel(app)

        viewModel.triggerFullEmergencySos()

        assertTrue(viewModel.uiState.value.isEmergencyActive)
        assertEquals(2, viewModel.uiState.value.emergencyBroadcastCount) // 1 voice + 1 location
        assertNotNull(viewModel.uiState.value.emergencyBroadcastStatusNotice)

        viewModel.dismissEmergency()
        org.junit.Assert.assertFalse(viewModel.uiState.value.isEmergencyActive)
        assertNull(viewModel.uiState.value.emergencyBroadcastStatusNotice)
    }

    @Test
    fun `verify sudden movement timeline records points and updates peak force for sparkline`() {
        val app = ApplicationProvider.getApplicationContext<Application>()
        val viewModel = SmartDriveViewModel(app)

        assertEquals(0, viewModel.uiState.value.suddenMovementCount)
        assertEquals(0f, viewModel.uiState.value.peakGForce, 0.01f)
        assertTrue(viewModel.uiState.value.suddenMovementHistory.isEmpty())

        // Trigger jerk event with 16.8 m/s²
        viewModel.triggerSimulatedSuddenMovement(16.8f)

        assertEquals(1, viewModel.uiState.value.suddenMovementCount)
        assertEquals(16.8f, viewModel.uiState.value.peakGForce, 0.01f)
        assertEquals(1, viewModel.uiState.value.suddenMovementHistory.size)
        assertEquals(16.8f, viewModel.uiState.value.suddenMovementHistory[0].gForce, 0.01f)
        assertTrue(viewModel.uiState.value.suddenMovementHistory[0].isAlertEvent)

        // Trigger higher jerk event
        viewModel.triggerSimulatedSuddenMovement(22.4f)
        assertEquals(2, viewModel.uiState.value.suddenMovementCount)
        assertEquals(22.4f, viewModel.uiState.value.peakGForce, 0.01f)
        assertEquals(2, viewModel.uiState.value.suddenMovementHistory.size)
        assertEquals(22.4f, viewModel.uiState.value.suddenMovementHistory[1].gForce, 0.01f)
    }

    @Test
    fun `verify map step and location callbacks synchronize state`() {
        val app = ApplicationProvider.getApplicationContext<Application>()
        val viewModel = SmartDriveViewModel(app)

        // Map location update
        viewModel.onMapLocationUpdated(13.0827, 80.2707, 48.5f, 92f)
        assertEquals(13.0827, viewModel.uiState.value.currentLatitude, 0.0001)
        assertEquals(80.2707, viewModel.uiState.value.currentLongitude, 0.0001)
        assertEquals(48.5f, viewModel.uiState.value.currentSpeedKmh, 0.1f)
        assertEquals(92f, viewModel.uiState.value.currentBearing, 0.1f)

        // Map step update with imminent turn (< 160m)
        viewModel.onMapStepUpdated(
            instruction = "Turn right at Engineering Block Gate",
            roadName = "Campus Road",
            distanceMeters = 120,
            maneuver = "turn-right",
            lat = 13.0850,
            lon = 80.2720
        )

        assertEquals(120, viewModel.uiState.value.distanceToTurnMeters)
        assertEquals("Turn right at Engineering Block Gate", viewModel.uiState.value.upcomingTurn?.instruction)
        assertEquals("Campus Road", viewModel.uiState.value.upcomingTurn?.roadName)
        assertEquals(com.example.model.SafetyStatus.TURN_AHEAD, viewModel.uiState.value.safetyStatus)

        // GPS status callback
        viewModel.onMapGpsStatusChanged(true, "GPS lock acquired: 8 satellites")
        assertTrue(viewModel.uiState.value.gpsStatus is com.example.model.GPSStatus.Active)
        org.junit.Assert.assertFalse(viewModel.uiState.value.isDemoMode)

        viewModel.onMapGpsStatusChanged(false, "GPS signal lost: Searching for satellites...")
        assertEquals(com.example.model.GPSStatus.Simulated, viewModel.uiState.value.gpsStatus)
        assertTrue(viewModel.uiState.value.isDemoMode)
    }

    @Test
    fun `verify 30-day alert statistics computes exactly 30 days and aggregates counts`() {
        val app = ApplicationProvider.getApplicationContext<Application>()
        val viewModel = SmartDriveViewModel(app)

        val stats = viewModel.uiState.value.thirtyDayAlertStats
        assertEquals("Should compute exactly 30 daily buckets", 30, stats.size)
        assertTrue("Daily stats should have valid non-empty labels", stats[0].dateLabel.isNotEmpty())
        assertTrue("Daily stats should have valid ISO dates", stats[0].isoDate.matches(Regex("\\d{4}-\\d{2}-\\d{2}")))

        // Test filtering
        viewModel.setStatsFilter("OVERSPEED")
        assertEquals("OVERSPEED", viewModel.uiState.value.selectedStatsFilter)

        viewModel.setStatsFilter("SUDDEN_MOVEMENT")
        assertEquals("SUDDEN_MOVEMENT", viewModel.uiState.value.selectedStatsFilter)

        // Test chart style switcher
        viewModel.setChartStyle("AREA")
        assertEquals("AREA", viewModel.uiState.value.selectedChartStyle)

        viewModel.setChartStyle("PIE")
        assertEquals("PIE", viewModel.uiState.value.selectedChartStyle)

        // Test day selection
        viewModel.selectDayStat(stats[15])
        assertEquals(stats[15].isoDate, viewModel.uiState.value.selectedDayStat?.isoDate)

        // Test 30-day report export formatting
        val report = viewModel.exportThirtyDayStats()
        assertTrue(report.contains("SmartDrive AI - 30-Day Safety Alert Analytics Report"))
        assertTrue(report.contains("Total Alerts Triggered:"))
        assertTrue(report.contains("DAILY BREAKDOWN (CSV):"))
        assertTrue(report.contains("Date,ISO,Overspeed,SuddenMovement,UpcomingTurn,Emergency,Total"))
        assertNotNull(viewModel.uiState.value.statsExportNotice)

        viewModel.dismissStatsExportNotice()
        assertNull(viewModel.uiState.value.statsExportNotice)
    }

    @Test
    fun `verify 30-day sample data generation populates Room database`() = runBlocking {
        val app = ApplicationProvider.getApplicationContext<Application>()
        val viewModel = SmartDriveViewModel(app)

        val job = viewModel.generateSampleThirtyDayData()
        job.join()

        val trips = viewModel.uiState.value.tripHistory
        assertTrue("Sample generation should add multiple historical trips", trips.isNotEmpty())

        val stats = viewModel.uiState.value.thirtyDayAlertStats
        val totalAlerts = stats.sumOf { it.totalAlerts }
        assertTrue("Total 30-day alerts should be recorded across sample trips", totalAlerts > 0)
    }
}

