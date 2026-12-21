package com.example.service

import android.content.Context
import android.hardware.Sensor
import android.hardware.SensorEvent
import android.hardware.SensorEventListener
import android.hardware.SensorManager
import com.example.model.SensitivityLevel
import kotlin.math.sqrt

class SensorSafetyMonitor(
    context: Context,
    private val onSuddenMovementDetected: (magnitude: Float) -> Unit
) : SensorEventListener {

    private val sensorManager = context.getSystemService(Context.SENSOR_SERVICE) as? SensorManager
    private val accelerometer: Sensor? = sensorManager?.getDefaultSensor(Sensor.TYPE_ACCELEROMETER)

    var sensitivity: SensitivityLevel = SensitivityLevel.MEDIUM
    var isMonitoring = false
        private set

    // Low-pass filter variables to isolate dynamic vehicle motion from constant gravity
    private val gravity = FloatArray(3) { 0f }
    private val alpha = 0.8f // Filter smoothing factor

    // Peak magnitude currently detected for live UI telemetry
    var currentGForce: Float = 0f
        private set

    private var lastTriggerTimestamp = 0L
    private val minimumDebounceMs = 2000L

    fun start() {
        if (isMonitoring || accelerometer == null) return
        gravity[0] = 0f
        gravity[1] = 0f
        gravity[2] = 0f
        sensorManager?.registerListener(
            this,
            accelerometer,
            SensorManager.SENSOR_DELAY_GAME
        )
        isMonitoring = true
    }

    fun stop() {
        if (!isMonitoring) return
        sensorManager?.unregisterListener(this)
        isMonitoring = false
        currentGForce = 0f
    }

    override fun onSensorChanged(event: SensorEvent?) {
        if (event == null || event.sensor.type != Sensor.TYPE_ACCELEROMETER) return

        // 1. Isolate the force of gravity with the low-pass filter
        gravity[0] = alpha * gravity[0] + (1 - alpha) * event.values[0]
        gravity[1] = alpha * gravity[1] + (1 - alpha) * event.values[1]
        gravity[2] = alpha * gravity[2] + (1 - alpha) * event.values[2]

        // 2. Remove the gravity contribution to get pure linear acceleration
        val linearX = event.values[0] - gravity[0]
        val linearY = event.values[1] - gravity[1]
        val linearZ = event.values[2] - gravity[2]

        // 3. Compute scalar acceleration magnitude (m/s^2)
        val magnitude = sqrt(linearX * linearX + linearY * linearY + linearZ * linearZ)
        currentGForce = magnitude

        // 4. Check if magnitude exceeds configured sensitivity threshold
        val now = System.currentTimeMillis()
        if (magnitude >= sensitivity.thresholdG && (now - lastTriggerTimestamp > minimumDebounceMs)) {
            lastTriggerTimestamp = now
            onSuddenMovementDetected(magnitude)
        }
    }

    override fun onAccuracyChanged(sensor: Sensor?, accuracy: Int) {
        // No-op for safety monitor
    }
}
