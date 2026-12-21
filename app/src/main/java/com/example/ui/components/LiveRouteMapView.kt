package com.example.ui.components

import android.annotation.SuppressLint
import android.content.Context
import android.view.ViewGroup
import android.webkit.GeolocationPermissions
import android.webkit.JavascriptInterface
import android.webkit.WebChromeClient
import android.webkit.WebSettings
import android.webkit.WebView
import android.webkit.WebViewClient
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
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
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Brightness4
import androidx.compose.material.icons.filled.Brightness7
import androidx.compose.material.icons.filled.CropFree
import androidx.compose.material.icons.filled.Fullscreen
import androidx.compose.material.icons.filled.FullscreenExit
import androidx.compose.material.icons.filled.GpsFixed
import androidx.compose.material.icons.filled.Map
import androidx.compose.material.icons.filled.Navigation
import androidx.compose.material.icons.filled.Remove
import androidx.compose.material.icons.filled.Search
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.viewinterop.AndroidView
import com.example.model.RouteStep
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
import org.json.JSONArray
import org.json.JSONObject

class MapJavascriptBridge(
    private val onStepUpdated: (instruction: String, roadName: String, distanceMeters: Int, maneuver: String, lat: Double, lon: Double) -> Unit,
    private val onLocationUpdated: (lat: Double, lon: Double, speedKmh: Float, bearing: Float) -> Unit,
    private val onVoiceAlert: (message: String) -> Unit,
    private val onGpsStatusChanged: (isAvailable: Boolean, message: String) -> Unit,
    private val onFullscreenToggle: (isFullscreen: Boolean) -> Unit
) {
    @JavascriptInterface
    fun onStepUpdated(instruction: String, roadName: String, distanceMeters: Int, maneuver: String, lat: Double, lon: Double) {
        onStepUpdated.invoke(instruction, roadName, distanceMeters, maneuver, lat, lon)
    }

    @JavascriptInterface
    fun onLocationUpdated(lat: Double, lon: Double, speedKmh: Float, bearing: Float) {
        onLocationUpdated.invoke(lat, lon, speedKmh, bearing)
    }

    @JavascriptInterface
    fun speakVoiceAlert(message: String) {
        onVoiceAlert.invoke(message)
    }

    @JavascriptInterface
    fun onGpsStatusChanged(isAvailable: Boolean, message: String) {
        onGpsStatusChanged.invoke(isAvailable, message)
    }

    @JavascriptInterface
    fun toggleFullscreen(isFullscreen: Boolean) {
        onFullscreenToggle.invoke(isFullscreen)
    }
}

@SuppressLint("SetJavaScriptEnabled")
@Composable
fun LiveRouteMapView(
    latitude: Double,
    longitude: Double,
    bearing: Float,
    speedKmh: Float,
    speedThresholdKmh: Int,
    routeCoordinates: List<Pair<Double, Double>>,
    upcomingTurn: RouteStep?,
    distanceToTurnMeters: Int,
    routeName: String,
    modifier: Modifier = Modifier,
    isDarkTheme: Boolean = true,
    isFollowMode: Boolean = true,
    onToggleFollowMode: () -> Unit = {},
    onToggleTheme: () -> Unit = {},
    showControls: Boolean = true,
    showOverlayHud: Boolean = true,
    isFullscreen: Boolean = false,
    onFullscreenToggle: ((Boolean) -> Unit)? = null,
    onStepUpdated: ((instruction: String, roadName: String, distanceMeters: Int, maneuver: String, lat: Double, lon: Double) -> Unit)? = null,
    onLocationUpdated: ((lat: Double, lon: Double, speedKmh: Float, bearing: Float) -> Unit)? = null,
    onVoiceAlert: ((String) -> Unit)? = null,
    onGpsStatusChanged: ((Boolean, String) -> Unit)? = null
) {
    val context = LocalContext.current
    var isMapLoaded by remember { mutableStateOf(false) }
    var webViewRef by remember { mutableStateOf<WebView?>(null) }
    var internalFullscreen by remember { mutableStateOf(isFullscreen) }

    val routeJsonString = remember(routeCoordinates) {
        val jsonArray = JSONArray()
        for (coord in routeCoordinates) {
            val pt = JSONArray()
            pt.put(coord.first)
            pt.put(coord.second)
            jsonArray.put(pt)
        }
        jsonArray.toString()
    }

    val upcomingTurnJson = remember(upcomingTurn, distanceToTurnMeters) {
        if (upcomingTurn != null && upcomingTurn.latitude != 0.0 && upcomingTurn.longitude != 0.0) {
            val obj = JSONObject()
            obj.put("lat", upcomingTurn.latitude)
            obj.put("lon", upcomingTurn.longitude)
            obj.put("instruction", upcomingTurn.instruction)
            obj.put("distance", distanceToTurnMeters)
            obj.put("maneuver", upcomingTurn.maneuverType)
            obj.put("roadName", upcomingTurn.roadName)
            obj.toString()
        } else {
            "null"
        }
    }

    // Sync native location with webview
    LaunchedEffect(latitude, longitude, bearing, speedKmh, isFollowMode, isMapLoaded) {
        if (isMapLoaded && webViewRef != null) {
            val js = "if (window.onNativeLocationUpdate) { window.onNativeLocationUpdate($latitude, $longitude, $speedKmh, $bearing, $isFollowMode); }"
            webViewRef?.evaluateJavascript(js, null)
        }
    }

    // Sync route with webview
    LaunchedEffect(routeJsonString, upcomingTurnJson, isMapLoaded) {
        if (isMapLoaded && webViewRef != null) {
            val js = "if (window.onNativeRouteUpdate) { window.onNativeRouteUpdate($routeJsonString, $upcomingTurnJson); }"
            webViewRef?.evaluateJavascript(js, null)
        }
    }

    // Sync theme
    LaunchedEffect(isDarkTheme, isMapLoaded) {
        if (isMapLoaded && webViewRef != null) {
            val js = "if (window.setTheme) { window.setTheme($isDarkTheme); }"
            webViewRef?.evaluateJavascript(js, null)
        }
    }

    Card(
        modifier = modifier
            .fillMaxWidth()
            .testTag("live_route_map_view"),
        shape = if (internalFullscreen) RoundedCornerShape(0.dp) else RoundedCornerShape(18.dp),
        colors = CardDefaults.cardColors(containerColor = NavySurface),
        border = if (internalFullscreen) null else androidx.compose.foundation.BorderStroke(1.dp, NavyBorder)
    ) {
        Box(modifier = Modifier.fillMaxSize()) {
            AndroidView(
                factory = { ctx ->
                    WebView(ctx).apply {
                        layoutParams = ViewGroup.LayoutParams(
                            ViewGroup.LayoutParams.MATCH_PARENT,
                            ViewGroup.LayoutParams.MATCH_PARENT
                        )
                        setBackgroundColor(android.graphics.Color.parseColor("#0A1128"))
                        setLayerType(android.view.View.LAYER_TYPE_SOFTWARE, null)

                        settings.apply {
                            javaScriptEnabled = true
                            domStorageEnabled = true
                            setGeolocationEnabled(true)
                            cacheMode = WebSettings.LOAD_DEFAULT
                            useWideViewPort = true
                            loadWithOverviewMode = true
                            databaseEnabled = true
                            allowFileAccess = true
                            allowContentAccess = true
                        }

                        webChromeClient = object : WebChromeClient() {
                            override fun onGeolocationPermissionsShowPrompt(
                                origin: String?,
                                callback: GeolocationPermissions.Callback?
                            ) {
                                callback?.invoke(origin, true, false)
                            }
                        }

                        webViewClient = object : WebViewClient() {
                            override fun onPageFinished(view: WebView?, url: String?) {
                                super.onPageFinished(view, url)
                                isMapLoaded = true
                                view?.evaluateJavascript(
                                    "if (window.initMapData) { window.initMapData($latitude, $longitude, $bearing, $speedKmh, $routeJsonString, $upcomingTurnJson, $isDarkTheme); }",
                                    null
                                )
                            }

                            override fun onReceivedError(
                                view: WebView?,
                                request: android.webkit.WebResourceRequest?,
                                error: android.webkit.WebResourceError?
                            ) {
                                super.onReceivedError(view, request, error)
                                isMapLoaded = true
                            }
                        }

                        val bridge = MapJavascriptBridge(
                            onStepUpdated = { instruction, roadName, dist, maneuver, sLat, sLon ->
                                onStepUpdated?.invoke(instruction, roadName, dist, maneuver, sLat, sLon)
                            },
                            onLocationUpdated = { lat, lon, spd, brg ->
                                onLocationUpdated?.invoke(lat, lon, spd, brg)
                            },
                            onVoiceAlert = { msg ->
                                onVoiceAlert?.invoke(msg)
                            },
                            onGpsStatusChanged = { available, msg ->
                                onGpsStatusChanged?.invoke(available, msg)
                            },
                            onFullscreenToggle = { fs ->
                                internalFullscreen = fs
                                onFullscreenToggle?.invoke(fs)
                            }
                        )
                        addJavascriptInterface(bridge, "AndroidBridge")

                        val htmlContent = generateLeafletHtml(
                            initialLat = latitude,
                            initialLon = longitude,
                            initialBearing = bearing,
                            initialSpeed = speedKmh,
                            isDark = isDarkTheme
                        )
                        loadDataWithBaseURL("https://openstreetmap.org", htmlContent, "text/html", "UTF-8", null)
                        webViewRef = this
                    }
                },
                modifier = Modifier.fillMaxSize()
            )

            // Loading Indicator until Leaflet is initialized
            if (!isMapLoaded) {
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .background(NavyBackground.copy(alpha = 0.85f)),
                    contentAlignment = Alignment.Center
                ) {
                    Column(
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        CircularProgressIndicator(
                            color = ElectricCyan,
                            modifier = Modifier.size(32.dp),
                            strokeWidth = 3.dp
                        )
                        Text(
                            text = "Loading Live Street Map...",
                            fontSize = 12.sp,
                            fontWeight = FontWeight.Medium,
                            color = TextSecondary
                        )
                    }
                }
            }

            // Top-Right Floating Controls (Recenter, Zoom, Fullscreen, Theme)
            if (showControls) {
                Column(
                    modifier = Modifier
                        .align(Alignment.TopEnd)
                        .padding(12.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    // Recenter on Vehicle / Follow toggle
                    Surface(
                        shape = CircleShape,
                        color = if (isFollowMode) ElectricCyan else NavySurfaceElevated.copy(alpha = 0.9f),
                        border = androidx.compose.foundation.BorderStroke(1.dp, if (isFollowMode) ElectricCyan else NavyBorder),
                        modifier = Modifier
                            .size(38.dp)
                            .testTag("btn_recenter_map")
                    ) {
                        IconButton(
                            onClick = {
                                onToggleFollowMode()
                                webViewRef?.evaluateJavascript(
                                    "if (window.recenterVehicle) { window.recenterVehicle(); }",
                                    null
                                )
                            },
                            modifier = Modifier.fillMaxSize()
                        ) {
                            Icon(
                                imageVector = Icons.Default.GpsFixed,
                                contentDescription = "Recenter on Vehicle",
                                tint = if (isFollowMode) NavyBackground else ElectricCyan,
                                modifier = Modifier.size(20.dp)
                            )
                        }
                    }

                    // Zoom In
                    Surface(
                        shape = CircleShape,
                        color = NavySurfaceElevated.copy(alpha = 0.9f),
                        border = androidx.compose.foundation.BorderStroke(1.dp, NavyBorder),
                        modifier = Modifier
                            .size(38.dp)
                            .testTag("btn_zoom_in")
                    ) {
                        IconButton(
                            onClick = {
                                webViewRef?.evaluateJavascript("if (window.zoomIn) { window.zoomIn(); }", null)
                            },
                            modifier = Modifier.fillMaxSize()
                        ) {
                            Icon(
                                imageVector = Icons.Default.Add,
                                contentDescription = "Zoom In",
                                tint = TextPrimary,
                                modifier = Modifier.size(20.dp)
                            )
                        }
                    }

                    // Zoom Out
                    Surface(
                        shape = CircleShape,
                        color = NavySurfaceElevated.copy(alpha = 0.9f),
                        border = androidx.compose.foundation.BorderStroke(1.dp, NavyBorder),
                        modifier = Modifier
                            .size(38.dp)
                            .testTag("btn_zoom_out")
                    ) {
                        IconButton(
                            onClick = {
                                webViewRef?.evaluateJavascript("if (window.zoomOut) { window.zoomOut(); }", null)
                            },
                            modifier = Modifier.fillMaxSize()
                        ) {
                            Icon(
                                imageVector = Icons.Default.Remove,
                                contentDescription = "Zoom Out",
                                tint = TextPrimary,
                                modifier = Modifier.size(20.dp)
                            )
                        }
                    }

                    // Fullscreen Toggle Button
                    Surface(
                        shape = CircleShape,
                        color = if (internalFullscreen) ElectricCyan else NavySurfaceElevated.copy(alpha = 0.9f),
                        border = androidx.compose.foundation.BorderStroke(1.dp, if (internalFullscreen) ElectricCyan else NavyBorder),
                        modifier = Modifier
                            .size(38.dp)
                            .testTag("btn_fullscreen_map")
                    ) {
                        IconButton(
                            onClick = {
                                val next = !internalFullscreen
                                internalFullscreen = next
                                onFullscreenToggle?.invoke(next)
                                webViewRef?.evaluateJavascript("if (window.setFullscreen) { window.setFullscreen($next); }", null)
                            },
                            modifier = Modifier.fillMaxSize()
                        ) {
                            Icon(
                                imageVector = if (internalFullscreen) Icons.Default.FullscreenExit else Icons.Default.Fullscreen,
                                contentDescription = "Toggle Fullscreen",
                                tint = if (internalFullscreen) NavyBackground else ElectricCyan,
                                modifier = Modifier.size(20.dp)
                            )
                        }
                    }

                    // Fit Entire Route Bounds
                    Surface(
                        shape = CircleShape,
                        color = NavySurfaceElevated.copy(alpha = 0.9f),
                        border = androidx.compose.foundation.BorderStroke(1.dp, NavyBorder),
                        modifier = Modifier
                            .size(38.dp)
                            .testTag("btn_fit_route")
                    ) {
                        IconButton(
                            onClick = {
                                webViewRef?.evaluateJavascript("if (window.fitRouteBounds) { window.fitRouteBounds(); }", null)
                            },
                            modifier = Modifier.fillMaxSize()
                        ) {
                            Icon(
                                imageVector = Icons.Default.CropFree,
                                contentDescription = "Fit Route",
                                tint = ElectricCyan,
                                modifier = Modifier.size(18.dp)
                            )
                        }
                    }

                    // Map Theme Toggle
                    Surface(
                        shape = CircleShape,
                        color = NavySurfaceElevated.copy(alpha = 0.9f),
                        border = androidx.compose.foundation.BorderStroke(1.dp, NavyBorder),
                        modifier = Modifier
                            .size(38.dp)
                            .testTag("btn_toggle_map_theme")
                    ) {
                        IconButton(
                            onClick = onToggleTheme,
                            modifier = Modifier.fillMaxSize()
                        ) {
                            Icon(
                                imageVector = if (isDarkTheme) Icons.Default.Brightness7 else Icons.Default.Brightness4,
                                contentDescription = "Toggle Map Theme",
                                tint = TextPrimary,
                                modifier = Modifier.size(18.dp)
                            )
                        }
                    }
                }
            }

            // Top-Left Route Title Badge
            Surface(
                modifier = Modifier
                    .align(Alignment.TopStart)
                    .padding(12.dp),
                shape = RoundedCornerShape(10.dp),
                color = NavySurface.copy(alpha = 0.92f),
                border = androidx.compose.foundation.BorderStroke(1.dp, NavyBorder)
            ) {
                Row(
                    modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    Icon(
                        imageVector = Icons.Default.Map,
                        contentDescription = "Map Mode",
                        tint = ElectricCyan,
                        modifier = Modifier.size(14.dp)
                    )
                    Text(
                        text = routeName,
                        fontSize = 11.sp,
                        fontWeight = FontWeight.Bold,
                        color = TextPrimary
                    )
                }
            }

            // Bottom Floating HUD (Speed, GPS status, and next maneuver pill)
            if (showOverlayHud) {
                Box(
                    modifier = Modifier
                        .align(Alignment.BottomCenter)
                        .fillMaxWidth()
                        .padding(12.dp)
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.Bottom
                    ) {
                        // Left Speed & Coordinates Pill
                        Surface(
                            shape = RoundedCornerShape(12.dp),
                            color = NavySurface.copy(alpha = 0.92f),
                            border = androidx.compose.foundation.BorderStroke(1.dp, NavyBorder)
                        ) {
                            Row(
                                modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(10.dp)
                            ) {
                                val isOver = speedKmh > speedThresholdKmh
                                val speedColor = if (isOver) StatusAlertRed else if (speedKmh > speedThresholdKmh * 0.85f) StatusCautionAmber else StatusSafeGreen

                                Column {
                                    Row(verticalAlignment = Alignment.Bottom) {
                                        Text(
                                            text = "${speedKmh.toInt()}",
                                            fontSize = 20.sp,
                                            fontWeight = FontWeight.Black,
                                            color = speedColor
                                        )
                                        Text(
                                            text = " km/h",
                                            fontSize = 10.sp,
                                            fontWeight = FontWeight.Bold,
                                            color = TextSecondary,
                                            modifier = Modifier.padding(bottom = 2.dp)
                                        )
                                    }
                                    Text(
                                        text = String.format(java.util.Locale.US, "%.4f, %.4f", latitude, longitude),
                                        fontSize = 9.sp,
                                        color = TextSecondary
                                    )
                                }
                            }
                        }

                        // Right Upcoming Maneuver Pill
                        if (upcomingTurn != null) {
                            val isImminent = distanceToTurnMeters <= 160
                            Surface(
                                shape = RoundedCornerShape(12.dp),
                                color = if (isImminent) StatusCautionAmber.copy(alpha = 0.2f) else NavySurfaceElevated.copy(alpha = 0.92f),
                                border = androidx.compose.foundation.BorderStroke(1.dp, if (isImminent) StatusCautionAmber else ElectricCyan)
                            ) {
                                Row(
                                    modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp),
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                                ) {
                                    Icon(
                                        imageVector = Icons.Default.Navigation,
                                        contentDescription = "Turn Ahead",
                                        tint = if (isImminent) StatusCautionAmber else ElectricCyan,
                                        modifier = Modifier.size(18.dp)
                                    )
                                    Column {
                                        Text(
                                            text = "${distanceToTurnMeters}m Ahead",
                                            fontSize = 12.sp,
                                            fontWeight = FontWeight.Black,
                                            color = if (isImminent) StatusCautionAmber else ElectricCyan
                                        )
                                        Text(
                                            text = upcomingTurn.roadName.take(18),
                                            fontSize = 10.sp,
                                            color = TextPrimary,
                                            maxLines = 1
                                        )
                                    }
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}

/**
 * Generates an embedded self-contained HTML page loading Leaflet with OpenStreetMap tiles,
 * live GPS geolocation watchPosition, Nominatim search, OSRM routing, blue pulsing dot,
 * voice alert with Web Speech API, and demo fallback simulation.
 */
private fun generateLeafletHtml(
    initialLat: Double,
    initialLon: Double,
    initialBearing: Float,
    initialSpeed: Float,
    isDark: Boolean
): String {
    return """
<!DOCTYPE html>
<html>
<head>
    <meta charset="utf-8" />
    <meta name="viewport" content="width=device-width, initial-scale=1.0, maximum-scale=1.0, user-scalable=no" />
    <link rel="stylesheet" href="https://unpkg.com/leaflet@1.9.4/dist/leaflet.css" />
    <script src="https://unpkg.com/leaflet@1.9.4/dist/leaflet.js"></script>
    <style>
        * {
            box-sizing: border-box;
            user-select: none;
            -webkit-user-select: none;
        }
        html, body, #map {
            width: 100%;
            height: 100%;
            margin: 0;
            padding: 0;
            background-color: #0A1128;
            overflow: hidden;
            font-family: -apple-system, BlinkMacSystemFont, "Segoe UI", Roboto, sans-serif;
        }
        .leaflet-control-attribution, .leaflet-control-zoom {
            display: none !important;
        }

        /* Blue Pulsing Dot for User GPS Location */
        .user-pulse-marker {
            position: relative;
            width: 38px;
            height: 38px;
            display: flex;
            align-items: center;
            justify-content: center;
        }
        .pulse-ring {
            position: absolute;
            width: 36px;
            height: 36px;
            border-radius: 50%;
            background: rgba(0, 229, 255, 0.45);
            animation: pulse-ring-anim 1.8s infinite cubic-bezier(0.215, 0.61, 0.355, 1);
        }
        .pulse-dot {
            position: relative;
            width: 18px;
            height: 18px;
            border-radius: 50%;
            background: #00E5FF;
            border: 3px solid #FFFFFF;
            box-shadow: 0 0 16px #00E5FF, 0 0 28px rgba(0, 229, 255, 0.9);
            z-index: 2;
        }
        .heading-cone {
            position: absolute;
            top: -10px;
            width: 0;
            height: 0;
            border-left: 5px solid transparent;
            border-right: 5px solid transparent;
            border-bottom: 9px solid #00E5FF;
            transform-origin: center 20px;
            transition: transform 0.2s linear;
            z-index: 3;
        }
        @keyframes pulse-ring-anim {
            0% { transform: scale(0.5); opacity: 1; }
            80% { transform: scale(1.8); opacity: 0; }
            100% { transform: scale(2.0); opacity: 0; }
        }

        /* Waypoint & Destination Pins */
        .dest-pin {
            background: #00E676;
            border: 2px solid #FFFFFF;
            border-radius: 50%;
            width: 24px;
            height: 24px;
            box-shadow: 0 0 14px rgba(0, 230, 118, 0.9);
            display: flex;
            align-items: center;
            justify-content: center;
            color: #000;
            font-size: 12px;
            font-weight: 900;
        }
        .turn-pin {
            background: #FFB300;
            border: 2px solid #FFFFFF;
            border-radius: 50%;
            width: 22px;
            height: 22px;
            box-shadow: 0 0 12px rgba(255, 179, 0, 0.9);
            display: flex;
            align-items: center;
            justify-content: center;
            color: #000;
            font-size: 11px;
            font-weight: bold;
        }

        /* Search Box Overlay */
        .search-panel {
            position: absolute;
            top: 10px;
            left: 10px;
            right: 64px;
            z-index: 1000;
        }
        .search-bar {
            display: flex;
            align-items: center;
            background: rgba(16, 28, 61, 0.95);
            border: 1px solid #1E3A8A;
            border-radius: 12px;
            padding: 4px 8px;
            box-shadow: 0 4px 14px rgba(0, 0, 0, 0.5);
            backdrop-filter: blur(6px);
        }
        .search-input {
            flex: 1;
            background: transparent;
            border: none;
            outline: none;
            color: #FFFFFF;
            font-size: 12px;
            padding: 6px 4px;
        }
        .search-input::placeholder {
            color: #8E9DB8;
        }
        .search-btn {
            background: #00E5FF;
            color: #0A1128;
            border: none;
            border-radius: 8px;
            padding: 6px 10px;
            font-size: 11px;
            font-weight: bold;
            cursor: pointer;
        }
        .search-dropdown {
            background: rgba(16, 28, 61, 0.98);
            border: 1px solid #1E3A8A;
            border-radius: 10px;
            margin-top: 6px;
            max-height: 160px;
            overflow-y: auto;
            display: none;
            box-shadow: 0 8px 24px rgba(0,0,0,0.6);
        }
        .search-item {
            padding: 8px 12px;
            font-size: 11px;
            color: #E2E8F0;
            border-bottom: 1px solid #1A284D;
            cursor: pointer;
        }
        .search-item:hover, .search-item:active {
            background: rgba(0, 229, 255, 0.15);
            color: #00E5FF;
        }

        /* Live Status Notification Toast */
        .status-toast {
            position: absolute;
            top: 60px;
            left: 10px;
            right: 10px;
            background: rgba(255, 179, 0, 0.2);
            border: 1px solid #FFB300;
            color: #FFB300;
            padding: 6px 10px;
            border-radius: 8px;
            font-size: 11px;
            font-weight: 600;
            text-align: center;
            z-index: 999;
            display: none;
        }

        /* Glowing Route Line */
        .glowing-route {
            filter: drop-shadow(0 0 6px #00E5FF);
        }
    </style>
</head>
<body>
    <div id="map"></div>

    <!-- Search Place Input (Nominatim) -->
    <div class="search-panel">
        <div class="search-bar">
            <input id="search-input" class="search-input" type="text" placeholder="Search destination (Nominatim)..." />
            <button id="search-btn" class="search-btn" onclick="executeSearch()">Find</button>
        </div>
        <div id="search-dropdown" class="search-dropdown"></div>
    </div>

    <!-- GPS / Demo Status Toast -->
    <div id="status-toast" class="status-toast"></div>

    <script>
        var map;
        var userMarker;
        var routePolylineGlow;
        var routePolylineCore;
        var destMarker;
        var turnMarker;
        var currentTileLayer;

        var userLat = $initialLat;
        var userLon = $initialLon;
        var userHeading = $initialBearing;
        var userSpeedKmh = $initialSpeed;
        var isFollowMode = true;
        var isDemoMode = false;
        var demoInterval = null;

        var routeCoords = [];
        var routeSteps = [];
        var currentStepIndex = 0;

        // Turn Alert cooldowns per step (160m and 50m)
        var alert160Fired = false;
        var alert50Fired = false;

        var darkTileUrl = 'https://{s}.basemaps.cartocdn.com/dark_all/{z}/{x}/{y}{r}.png';
        var lightTileUrl = 'https://{s}.tile.openstreetmap.org/{z}/{x}/{y}.png';

        function initMap() {
            if (typeof L === 'undefined') {
                setTimeout(initMap, 200);
                return;
            }
            if (map) return;

            map = L.map('map', {
                center: [userLat, userLon],
                zoom: 16,
                zoomControl: false,
                attributionControl: false
            });

            var tileUrl = $isDark ? darkTileUrl : lightTileUrl;
            currentTileLayer = L.tileLayer(tileUrl, {
                maxZoom: 19,
                subdomains: 'abcd'
            }).addTo(map);

            // Create Blue Pulsing Dot Marker
            var pulseHtml = '<div class="user-pulse-marker">' +
                '<div class="pulse-ring"></div>' +
                '<div class="pulse-dot"></div>' +
                '<div id="user-heading" class="heading-cone" style="transform: rotate(' + userHeading + 'deg);"></div>' +
                '</div>';

            var pulseIcon = L.divIcon({
                className: '',
                html: pulseHtml,
                iconSize: [38, 38],
                iconAnchor: [19, 19]
            });

            userMarker = L.marker([userLat, userLon], { icon: pulseIcon }).addTo(map);

            // User interaction disengages follow mode
            map.on('dragstart', function() {
                isFollowMode = false;
            });

            // Tap on map to set Destination
            map.on('click', function(e) {
                setDestination(e.latlng.lat, e.latlng.lng, 'Pinned Destination');
            });

            // Start Live GPS geolocation via watchPosition
            startGeolocationWatch();
        }

        // Live Geolocation with navigator.geolocation.watchPosition
        function startGeolocationWatch() {
            if (navigator.geolocation) {
                navigator.geolocation.watchPosition(
                    function(pos) {
                        isDemoMode = false;
                        hideStatusToast();
                        var lat = pos.coords.latitude;
                        var lon = pos.coords.longitude;
                        var heading = pos.coords.heading || userHeading;
                        var speedMps = pos.coords.speed;
                        var speed = (speedMps !== null && !isNaN(speedMps) && speedMps >= 0) ? (speedMps * 3.6) : userSpeedKmh;

                        updateUserPosition(lat, lon, speed, heading);

                        if (window.AndroidBridge && window.AndroidBridge.onGpsStatusChanged) {
                            window.AndroidBridge.onGpsStatusChanged(true, "GPS Active");
                        }
                    },
                    function(err) {
                        console.warn("GPS watchPosition error: " + err.message);
                        handleGpsFailure("GPS unavailable (" + err.message + ") - Running Demo Mode");
                    },
                    {
                        enableHighAccuracy: true,
                        maximumAge: 2000,
                        timeout: 10000
                    }
                );
            } else {
                handleGpsFailure("Geolocation unsupported - Running Demo Mode");
            }
        }

        function handleGpsFailure(msg) {
            isDemoMode = true;
            showStatusToast("⚠️ " + msg);
            if (window.AndroidBridge && window.AndroidBridge.onGpsStatusChanged) {
                window.AndroidBridge.onGpsStatusChanged(false, msg);
            }
            startDemoSimulation();
        }

        function showStatusToast(text) {
            var toast = document.getElementById('status-toast');
            if (toast) {
                toast.innerText = text;
                toast.style.display = 'block';
            }
        }

        function hideStatusToast() {
            var toast = document.getElementById('status-toast');
            if (toast) {
                toast.style.display = 'none';
            }
        }

        // Update user location & recalculate route step distance
        function updateUserPosition(lat, lon, speed, heading) {
            userLat = lat;
            userLon = lon;
            userSpeedKmh = speed || 0;
            userHeading = heading || userHeading;

            if (userMarker) {
                var latLng = L.latLng(lat, lon);
                userMarker.setLatLng(latLng);

                var cone = document.getElementById('user-heading');
                if (cone) {
                    cone.style.transform = 'rotate(' + userHeading + 'deg)';
                }
            }

            if (isFollowMode && map) {
                map.panTo([lat, lon], { animate: true, duration: 0.5 });
            }

            // Evaluate navigation progress
            evaluateTurnProgression();

            // Notify Android
            if (window.AndroidBridge && window.AndroidBridge.onLocationUpdated) {
                window.AndroidBridge.onLocationUpdated(userLat, userLon, userSpeedKmh, userHeading);
            }
        }

        // Distance in meters using Haversine formula
        function haversineMeters(lat1, lon1, lat2, lon2) {
            var R = 6371000;
            var dLat = (lat2 - lat1) * Math.PI / 180;
            var dLon = (lon2 - lon1) * Math.PI / 180;
            var a = Math.sin(dLat/2) * Math.sin(dLat/2) +
                    Math.cos(lat1 * Math.PI / 180) * Math.cos(lat2 * Math.PI / 180) *
                    Math.sin(dLon/2) * Math.sin(dLon/2);
            var c = 2 * Math.atan2(Math.sqrt(a), Math.sqrt(1-a));
            return Math.round(R * c);
        }

        // Evaluate distance to upcoming turn & voice alerts
        function evaluateTurnProgression() {
            if (!routeSteps || routeSteps.length === 0 || currentStepIndex >= routeSteps.size) return;

            var currentStep = routeSteps[currentStepIndex];
            if (!currentStep) return;

            var distance = haversineMeters(userLat, userLon, currentStep.lat, currentStep.lon);

            // Advance step when within 25 meters or passing
            if (distance <= 25 && currentStepIndex < routeSteps.length - 1) {
                currentStepIndex++;
                alert160Fired = false;
                alert50Fired = false;
                currentStep = routeSteps[currentStepIndex];
                distance = haversineMeters(userLat, userLon, currentStep.lat, currentStep.lon);
            }

            // Voice Alert Requirements: 160m and 50m
            if (distance <= 160 && !alert160Fired) {
                alert160Fired = true;
                speakAlert("Go slow, turning point ahead");
            }

            if (distance <= 50 && !alert50Fired) {
                alert50Fired = true;
                speakAlert("Go slow, turning point ahead");
            }

            // Update Turn Marker on map
            updateTurnPin(currentStep.lat, currentStep.lon);

            // Notify Android Bridge to fill the bottom card
            if (window.AndroidBridge && window.AndroidBridge.onStepUpdated) {
                window.AndroidBridge.onStepUpdated(
                    currentStep.instruction,
                    currentStep.roadName || "Road",
                    distance,
                    currentStep.maneuver || "straight",
                    currentStep.lat,
                    currentStep.lon
                );
            }
        }

        function updateTurnPin(lat, lon) {
            if (!map) return;
            if (turnMarker) map.removeLayer(turnMarker);
            if (lat && lon) {
                var turnIcon = L.divIcon({
                    className: '',
                    html: '<div class="turn-pin">!</div>',
                    iconSize: [22, 22],
                    iconAnchor: [11, 11]
                });
                turnMarker = L.marker([lat, lon], { icon: turnIcon }).addTo(map);
            }
        }

        // Web Speech API Voice Alert
        function speakAlert(text) {
            if ('speechSynthesis' in window) {
                try {
                    window.speechSynthesis.cancel();
                    var utter = new SpeechSynthesisUtterance(text);
                    utter.rate = 1.0;
                    utter.pitch = 1.0;
                    window.speechSynthesis.speak(utter);
                } catch (e) {
                    console.log('Web Speech API exception: ' + e);
                }
            }
            if (window.AndroidBridge && window.AndroidBridge.speakVoiceAlert) {
                window.AndroidBridge.speakVoiceAlert(text);
            }
        }

        // Set destination & query OSRM public API
        function setDestination(lat, lon, placeName) {
            if (!map) return;
            if (destMarker) map.removeLayer(destMarker);

            var destIcon = L.divIcon({
                className: '',
                html: '<div class="dest-pin">★</div>',
                iconSize: [24, 24],
                iconAnchor: [12, 12]
            });
            destMarker = L.marker([lat, lon], { icon: destIcon }).addTo(map);
            destMarker.bindPopup('<b style="color:#0A1128;">' + placeName + '</b>').openPopup();

            fetchOsrmRoute(userLat, userLon, lat, lon);
        }

        // OSRM Public API Driving Route
        function fetchOsrmRoute(startLat, startLon, destLat, destLon) {
            var url = 'https://router.project-osrm.org/route/v1/driving/' +
                startLon + ',' + startLat + ';' + destLon + ',' + destLat +
                '?steps=true&overview=full&geometries=geojson';

            showStatusToast("Fetching live route from OSRM...");

            fetch(url)
                .then(function(res) { return res.json(); })
                .then(function(data) {
                    hideStatusToast();
                    if (!data.routes || data.routes.length === 0) {
                        showStatusToast("No route found between points");
                        return;
                    }
                    var route = data.routes[0];
                    var coords = route.geometry.coordinates.map(function(c) {
                        return [c[1], c[0]]; // [lat, lon]
                    });

                    // Parse steps
                    var parsedSteps = [];
                    if (route.legs && route.legs[0] && route.legs[0].steps) {
                        route.legs[0].steps.forEach(function(s, idx) {
                            var maneuver = s.maneuver.type + (s.maneuver.modifier ? ' ' + s.maneuver.modifier : '');
                            var instruction = "Continue along " + (s.name || "route");
                            if (s.maneuver.modifier && s.maneuver.modifier.indexOf('left') >= 0) {
                                instruction = "Turn left onto " + (s.name || "turning point");
                            } else if (s.maneuver.modifier && s.maneuver.modifier.indexOf('right') >= 0) {
                                instruction = "Turn right onto " + (s.name || "turning point");
                            } else if (s.maneuver.type === 'arrive') {
                                instruction = "Arriving at destination";
                            }
                            parsedSteps.push({
                                id: "step_" + idx,
                                instruction: instruction,
                                roadName: s.name || "Street",
                                distance: Math.round(s.distance),
                                maneuver: maneuver,
                                lat: s.maneuver.location[1],
                                lon: s.maneuver.location[0]
                            });
                        });
                    }

                    drawGlowingRoute(coords, parsedSteps);
                })
                .catch(function(err) {
                    console.error("OSRM error:", err);
                    showStatusToast("OSRM service unreachable. Using local path.");
                });
        }

        // Draw glowing neon cyan route on map
        function drawGlowingRoute(coords, steps) {
            routeCoords = coords;
            routeSteps = steps || [];
            currentStepIndex = 0;
            alert160Fired = false;
            alert50Fired = false;

            if (routePolylineGlow) map.removeLayer(routePolylineGlow);
            if (routePolylineCore) map.removeLayer(routePolylineCore);

            if (coords && coords.length > 0) {
                // Wide outer glow
                routePolylineGlow = L.polyline(coords, {
                    color: '#00E5FF',
                    weight: 10,
                    opacity: 0.35,
                    lineJoin: 'round'
                }).addTo(map);

                // Sharp inner core
                routePolylineCore = L.polyline(coords, {
                    color: '#00E5FF',
                    weight: 5,
                    opacity: 0.95,
                    lineJoin: 'round',
                    className: 'glowing-route'
                }).addTo(map);

                map.fitBounds(routePolylineCore.getBounds(), { padding: [40, 40] });
            }

            evaluateTurnProgression();
        }

        // Nominatim Search for places
        function executeSearch() {
            var query = document.getElementById('search-input').value.trim();
            if (!query) return;

            showStatusToast("Searching places via Nominatim...");
            var url = 'https://nominatim.openstreetmap.org/search?format=json&limit=5&q=' + encodeURIComponent(query);

            fetch(url, { headers: { 'Accept': 'application/json' } })
                .then(function(res) { return res.json(); })
                .then(function(results) {
                    hideStatusToast();
                    var dropdown = document.getElementById('search-dropdown');
                    dropdown.innerHTML = '';
                    if (!results || results.length === 0) {
                        dropdown.innerHTML = '<div class="search-item">No places found</div>';
                        dropdown.style.display = 'block';
                        return;
                    }
                    results.forEach(function(item) {
                        var el = document.createElement('div');
                        el.className = 'search-item';
                        el.innerText = item.display_name.split(',').slice(0, 3).join(',');
                        el.onclick = function() {
                            dropdown.style.display = 'none';
                            document.getElementById('search-input').value = item.display_name.split(',')[0];
                            setDestination(parseFloat(item.lat), parseFloat(item.lon), item.display_name.split(',')[0]);
                        };
                        dropdown.appendChild(el);
                    });
                    dropdown.style.display = 'block';
                })
                .catch(function(err) {
                    showStatusToast("Search request error: " + err);
                });
        }

        // Demo Simulation Mode (Smooth route traversal)
        function startDemoSimulation() {
            if (demoInterval) clearInterval(demoInterval);
            var simIndex = 0;
            demoInterval = setInterval(function() {
                if (!routeCoords || routeCoords.length === 0) return;
                var pt = routeCoords[simIndex % routeCoords.length];
                var nextPt = routeCoords[(simIndex + 1) % routeCoords.length];
                var dLat = nextPt[0] - pt[0];
                var dLon = nextPt[1] - pt[1];
                var bearing = Math.round((Math.atan2(dLon, dLat) * 180 / Math.PI + 360) % 360);

                updateUserPosition(pt[0], pt[1], 48, bearing);
                simIndex++;
            }, 1200);
        }

        // Public window API for Android calls
        window.initMapData = function(lat, lon, bearing, speed, routeJson, upcomingJson, isDark) {
            initMap();
            updateUserPosition(lat, lon, speed, bearing);
            window.setTheme(isDark);
            if (routeJson && routeJson.length > 0) {
                var steps = upcomingJson ? [upcomingJson] : [];
                drawGlowingRoute(routeJson, steps);
            }
        };

        window.onNativeLocationUpdate = function(lat, lon, speed, bearing, follow) {
            isFollowMode = follow;
            updateUserPosition(lat, lon, speed, bearing);
        };

        window.onNativeRouteUpdate = function(routeJson, upcomingJson) {
            if (!routeJson) return;
            var steps = upcomingJson ? [upcomingJson] : [];
            drawGlowingRoute(routeJson, steps);
        };

        window.setTheme = function(isDark) {
            if (!map) return;
            var newUrl = isDark ? darkTileUrl : lightTileUrl;
            if (currentTileLayer) map.removeLayer(currentTileLayer);
            currentTileLayer = L.tileLayer(newUrl, { maxZoom: 19, subdomains: 'abcd' }).addTo(map);
        };

        window.recenterVehicle = function() {
            isFollowMode = true;
            if (map) {
                map.setView([userLat, userLon], 16, { animate: true });
            }
        };

        window.zoomIn = function() {
            if (map) map.zoomIn();
        };

        window.zoomOut = function() {
            if (map) map.zoomOut();
        };

        window.setFullscreen = function(fs) {
            setTimeout(function() {
                if (map) map.invalidateSize();
            }, 300);
        };

        window.fitRouteBounds = function() {
            if (map && routePolylineCore) {
                isFollowMode = false;
                map.fitBounds(routePolylineCore.getBounds(), { padding: [40, 40] });
            }
        };

        window.onload = initMap;
    </script>
</body>
</html>
    """.trimIndent()
}
