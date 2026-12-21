package com.example.service

import android.location.Location
import android.util.Log
import com.example.model.RouteStep
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import okhttp3.OkHttpClient
import okhttp3.Request
import org.json.JSONObject
import java.util.concurrent.TimeUnit

class RoutingService {

    private val httpClient = OkHttpClient.Builder()
        .connectTimeout(6, TimeUnit.SECONDS)
        .readTimeout(6, TimeUnit.SECONDS)
        .build()

    var activeRouteSteps: List<RouteStep> = emptyList()
        private set

    var activeRouteCoordinates: List<Pair<Double, Double>> = emptyList()
        private set

    var currentStepIndex: Int = 0
        private set

    var isOnlineServiceAvailable: Boolean = true
        private set

    var lastServiceMessage: String = "OSRM Public Routing Ready (No API Key Required)"
        private set

    init {
        // Load default demonstrative course for immediate readiness
        loadPresetRoute("Campus & City Junction Circuit")
    }

    /**
     * Fetches real turn maneuvers between two points via OpenStreetMap / OSRM API.
     */
    suspend fun fetchRoute(
        startLat: Double,
        startLon: Double,
        destLat: Double,
        destLon: Double
    ): Result<List<RouteStep>> = withContext(Dispatchers.IO) {
        try {
            val url = "https://router.project-osrm.org/route/v1/driving/$startLon,$startLat;$destLon,$destLat?overview=full&geometries=geojson&steps=true"
            val request = Request.Builder().url(url).build()

            val response = httpClient.newCall(request).execute()
            if (!response.isSuccessful) {
                isOnlineServiceAvailable = false
                lastServiceMessage = "Navigation service returned HTTP ${response.code}"
                return@withContext Result.failure(Exception("Failed to fetch route: HTTP ${response.code}"))
            }

            val bodyString = response.body?.string() ?: ""
            val json = JSONObject(bodyString)
            val routes = json.optJSONArray("routes")
            if (routes == null || routes.length() == 0) {
                return@withContext Result.failure(Exception("No route found between coordinates"))
            }

            val routeObj = routes.getJSONObject(0)
            
            // Parse full route geometry polyline
            val geometry = routeObj.optJSONObject("geometry")
            val coordinatesArray = geometry?.optJSONArray("coordinates")
            val parsedCoords = mutableListOf<Pair<Double, Double>>()
            if (coordinatesArray != null) {
                for (c in 0 until coordinatesArray.length()) {
                    val coord = coordinatesArray.getJSONArray(c)
                    val lon = coord.getDouble(0)
                    val lat = coord.getDouble(1)
                    parsedCoords.add(Pair(lat, lon))
                }
            }

            val legs = routeObj.getJSONArray("legs")
            val stepsJson = legs.getJSONObject(0).getJSONArray("steps")
            val parsedSteps = mutableListOf<RouteStep>()

            for (i in 0 until stepsJson.length()) {
                val stepObj = stepsJson.getJSONObject(i)
                val distance = stepObj.optDouble("distance", 0.0).toInt()
                val roadName = stepObj.optString("name", "Unnamed Road")
                val maneuver = stepObj.optJSONObject("maneuver")
                val maneuverType = maneuver?.optString("type", "straight") ?: "straight"
                val modifier = maneuver?.optString("modifier", "") ?: ""

                val locArray = maneuver?.optJSONArray("location")
                val stepLon = locArray?.optDouble(0) ?: 0.0
                val stepLat = locArray?.optDouble(1) ?: 0.0

                val readableModifier = when {
                    modifier.isNotEmpty() -> "$maneuverType $modifier"
                    else -> maneuverType
                }

                val instruction = when {
                    maneuverType == "depart" -> "Head towards $roadName"
                    maneuverType == "arrive" -> "Arriving at destination"
                    modifier.contains("left") -> "Turn left onto $roadName"
                    modifier.contains("right") -> "Turn right onto $roadName"
                    modifier.contains("sharp") -> "Sharp turn onto $roadName"
                    modifier.contains("roundabout") -> "Enter roundabout for $roadName"
                    else -> "Continue onto $roadName"
                }

                parsedSteps.add(
                    RouteStep(
                        id = "step_$i",
                        instruction = instruction,
                        distanceMeters = distance,
                        maneuverType = readableModifier,
                        roadName = roadName,
                        latitude = stepLat,
                        longitude = stepLon
                    )
                )
            }

            activeRouteSteps = parsedSteps
            activeRouteCoordinates = if (parsedCoords.isNotEmpty()) parsedCoords else parsedSteps.map { Pair(it.latitude, it.longitude) }
            currentStepIndex = 0
            isOnlineServiceAvailable = true
            lastServiceMessage = "Connected to OSRM Navigation (Live Route Active)"
            Result.success(parsedSteps)
        } catch (e: Exception) {
            Log.e("RoutingService", "Error requesting OSRM route: ${e.message}", e)
            isOnlineServiceAvailable = false
            lastServiceMessage = "Online service unreachable (${e.localizedMessage}). Using local route simulation."
            Result.failure(e)
        }
    }

    /**
     * Loads structured preset routes with real turn maneuvers for offline usage, testing, and college demo.
     */
    fun loadPresetRoute(routeName: String) {
        val (steps, coords) = when (routeName) {
            "Highway Expressway" -> {
                val s = listOf(
                    RouteStep("h1", "Merge onto Grand Southern Trunk Road", 800, "straight", "GST Road", 12.9249, 80.1000),
                    RouteStep("h2", "Keep right at the junction", 650, "right", "Outer Bypass", 12.9350, 80.1100),
                    RouteStep("h3", "Sharp right turn towards Service Lane", 150, "sharp_right", "Service Road", 12.9480, 80.1220),
                    RouteStep("h4", "Turn left towards Toll Plaza", 120, "left", "Tollway Ramp", 12.9600, 80.1350),
                    RouteStep("h5", "Arrive at destination", 0, "arrive", "Highway Gate", 12.9750, 80.1500)
                )
                val c = listOf(
                    Pair(12.9249, 80.1000),
                    Pair(12.9300, 80.1050),
                    Pair(12.9350, 80.1100),
                    Pair(12.9410, 80.1160),
                    Pair(12.9480, 80.1220),
                    Pair(12.9540, 80.1290),
                    Pair(12.9600, 80.1350),
                    Pair(12.9675, 80.1425),
                    Pair(12.9750, 80.1500)
                )
                Pair(s, c)
            }
            "City Ring Road" -> {
                val s = listOf(
                    RouteStep("c1", "Proceed along Anna Salai Road", 400, "straight", "Anna Salai", 13.0604, 80.2496),
                    RouteStep("c2", "Sharp left turn at Spencer Signal", 180, "sharp_left", "Cathedral Road", 13.0630, 80.2520),
                    RouteStep("c3", "Enter roundabout, take 2nd exit", 320, "roundabout", "Gemini Flyover", 13.0670, 80.2550),
                    RouteStep("c4", "Turn right onto Sterling Road", 140, "right", "Sterling Road", 13.0710, 80.2530),
                    RouteStep("c5", "Arrive at destination", 0, "arrive", "City Central", 13.0750, 80.2580)
                )
                val c = listOf(
                    Pair(13.0604, 80.2496),
                    Pair(13.0618, 80.2508),
                    Pair(13.0630, 80.2520),
                    Pair(13.0650, 80.2538),
                    Pair(13.0670, 80.2550),
                    Pair(13.0690, 80.2542),
                    Pair(13.0710, 80.2530),
                    Pair(13.0732, 80.2555),
                    Pair(13.0750, 80.2580)
                )
                Pair(s, c)
            }
            else -> {
                val s = listOf(
                    RouteStep("p1", "Start on College Main Boulevard", 350, "straight", "Main Avenue", 13.0827, 80.2707),
                    RouteStep("p2", "Turn right at Engineering Block Gate", 160, "right", "Tech Corridor", 13.0845, 80.2720),
                    RouteStep("p3", "Sharp left curve near Science Lab", 140, "sharp_left", "Library Road", 13.0862, 80.2715),
                    RouteStep("p4", "Turn right into South Parking", 90, "right", "Campus Ring", 13.0880, 80.2735),
                    RouteStep("p5", "Arrive at Campus Innovation Hub", 0, "arrive", "Innovation Center", 13.0895, 80.2750)
                )
                val c = listOf(
                    Pair(13.0827, 80.2707),
                    Pair(13.0838, 80.2714),
                    Pair(13.0845, 80.2720),
                    Pair(13.0855, 80.2718),
                    Pair(13.0862, 80.2715),
                    Pair(13.0872, 80.2725),
                    Pair(13.0880, 80.2735),
                    Pair(13.0888, 80.2742),
                    Pair(13.0895, 80.2750)
                )
                Pair(s, c)
            }
        }
        activeRouteSteps = steps
        activeRouteCoordinates = coords
        currentStepIndex = 0
        lastServiceMessage = "Active: $routeName (${steps.size} navigation maneuvers)"
    }

    /**
     * Returns the upcoming turn step and its remaining distance.
     */
    fun getUpcomingTurn(): RouteStep? {
        if (activeRouteSteps.isEmpty()) return null
        for (i in currentStepIndex until activeRouteSteps.size) {
            val step = activeRouteSteps[i]
            if (isTurningManeuver(step.maneuverType)) {
                return step
            }
        }
        return activeRouteSteps.getOrNull(currentStepIndex)
    }

    fun isTurningManeuver(maneuver: String): Boolean {
        val lower = maneuver.lowercase()
        return lower.contains("left") ||
                lower.contains("right") ||
                lower.contains("sharp") ||
                lower.contains("roundabout") ||
                lower.contains("turn") ||
                lower.contains("u_turn")
    }

    fun advanceToNextStep() {
        if (currentStepIndex < activeRouteSteps.size - 1) {
            currentStepIndex++
        }
    }

    fun resetRoute() {
        currentStepIndex = 0
    }
}
