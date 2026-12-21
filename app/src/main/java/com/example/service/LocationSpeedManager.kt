package com.example.service

import android.Manifest
import android.annotation.SuppressLint
import android.content.Context
import android.content.pm.PackageManager
import android.location.Location
import android.os.Looper
import android.util.Log
import androidx.core.content.ContextCompat
import com.example.model.GPSStatus
import com.google.android.gms.location.FusedLocationProviderClient
import com.google.android.gms.location.LocationCallback
import com.google.android.gms.location.LocationRequest
import com.google.android.gms.location.LocationResult
import com.google.android.gms.location.LocationServices
import com.google.android.gms.location.Priority

class LocationSpeedManager(
    private val context: Context,
    private val onLocationUpdated: (speedKmh: Float, location: Location, distanceDeltaMeters: Float) -> Unit,
    private val onGpsStatusChanged: (GPSStatus) -> Unit
) {

    private val fusedLocationClient: FusedLocationProviderClient =
        LocationServices.getFusedLocationProviderClient(context)

    private var locationCallback: LocationCallback? = null
    private var lastLocation: Location? = null
    var isTracking = false
        private set

    private fun hasLocationPermission(): Boolean {
        return ContextCompat.checkSelfPermission(
            context,
            Manifest.permission.ACCESS_FINE_LOCATION
        ) == PackageManager.PERMISSION_GRANTED
    }

    @SuppressLint("MissingPermission")
    fun startTracking() {
        if (!hasLocationPermission()) {
            onGpsStatusChanged(GPSStatus.PermissionNeeded)
            return
        }

        if (isTracking) return

        onGpsStatusChanged(GPSStatus.Searching)

        val locationRequest = LocationRequest.Builder(Priority.PRIORITY_HIGH_ACCURACY, 1000L)
            .setMinUpdateIntervalMillis(500L)
            .setMinUpdateDistanceMeters(0.5f)
            .build()

        locationCallback = object : LocationCallback() {
            override fun onLocationResult(result: LocationResult) {
                val location = result.lastLocation ?: return

                onGpsStatusChanged(GPSStatus.Active(location.accuracy))

                // Determine speed in km/h
                val prev = lastLocation
                val speedKmh: Float = if (location.hasSpeed() && location.speed >= 0.1f) {
                    location.speed * 3.6f
                } else if (prev != null) {
                    val deltaDistance = location.distanceTo(prev)
                    val rawDeltaTime = (location.time - prev.time) / 1000f
                    val deltaTimeSec = if (rawDeltaTime in 0.2f..10.0f) rawDeltaTime else 1.0f
                    (deltaDistance / deltaTimeSec) * 3.6f
                } else {
                    0f
                }

                // Compute distance increment
                val distanceDelta = if (prev != null) {
                    location.distanceTo(prev)
                } else {
                    0f
                }

                lastLocation = location
                onLocationUpdated(speedKmh.coerceAtLeast(0f), location, distanceDelta)
            }
        }

        // Fetch last known location immediately for instant initial fix
        try {
            fusedLocationClient.lastLocation.addOnSuccessListener { initLoc ->
                if (initLoc != null && lastLocation == null) {
                    lastLocation = initLoc
                    onGpsStatusChanged(GPSStatus.Active(initLoc.accuracy))
                    onLocationUpdated(0f, initLoc, 0f)
                }
            }
        } catch (_: SecurityException) {}

        try {
            fusedLocationClient.requestLocationUpdates(
                locationRequest,
                locationCallback!!,
                Looper.getMainLooper()
            )
            isTracking = true
            Log.d("LocationSpeedManager", "Location tracking started successfully.")
        } catch (e: SecurityException) {
            Log.e("LocationSpeedManager", "SecurityException requesting location updates", e)
            onGpsStatusChanged(GPSStatus.PermissionNeeded)
        }
    }

    fun stopTracking() {
        if (!isTracking) return
        locationCallback?.let {
            fusedLocationClient.removeLocationUpdates(it)
        }
        locationCallback = null
        lastLocation = null
        isTracking = false
        Log.d("LocationSpeedManager", "Location tracking stopped.")
    }
}
