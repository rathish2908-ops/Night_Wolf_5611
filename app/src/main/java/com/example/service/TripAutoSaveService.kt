package com.example.service

import android.app.Service
import android.content.Context
import android.content.Intent
import android.os.IBinder
import android.util.Log
import com.example.data.ActiveTripProgressEntity
import com.example.data.AppDatabase
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.Job
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.cancel
import kotlinx.coroutines.delay
import kotlinx.coroutines.isActive
import kotlinx.coroutines.launch

class TripAutoSaveService : Service() {

    private val serviceScope = CoroutineScope(Dispatchers.IO + SupervisorJob())
    private var autoSaveJob: Job? = null

    override fun onBind(intent: Intent?): IBinder? = null

    override fun onCreate() {
        super.onCreate()
        Log.d(TAG, "TripAutoSaveService created.")
    }

    override fun onStartCommand(intent: Intent?, flags: Int, startId: Int): Int {
        val action = intent?.action ?: ACTION_START_AUTO_SAVE
        when (action) {
            ACTION_START_AUTO_SAVE -> {
                startPeriodicAutoSave()
            }
            ACTION_STOP_AUTO_SAVE -> {
                stopPeriodicAutoSave()
                stopSelf()
            }
        }
        return START_STICKY
    }

    private fun startPeriodicAutoSave() {
        if (autoSaveJob != null && autoSaveJob?.isActive == true) return

        Log.d(TAG, "Starting 1-minute periodic auto-save background loop...")
        autoSaveJob = serviceScope.launch {
            while (isActive) {
                // Wait 60 seconds (1 minute interval)
                delay(AUTO_SAVE_INTERVAL_MS)

                // Query current active trip progress provider
                val provider = activeProgressProvider
                if (provider != null) {
                    val progress = provider()
                    if (progress != null) {
                        try {
                            val db = AppDatabase.getDatabase(applicationContext)
                            db.tripDao().saveActiveProgress(progress)
                            lastAutoSavedTime = System.currentTimeMillis()
                            onAutoSavedNotification?.invoke(lastAutoSavedTime)
                            Log.d(TAG, "Auto-saved trip progress to Room: ${progress.durationSeconds}s, ${progress.totalDistanceKm}km")
                        } catch (e: Exception) {
                            Log.e(TAG, "Failed to auto-save trip progress to Room", e)
                        }
                    }
                }
            }
        }
    }

    private fun stopPeriodicAutoSave() {
        autoSaveJob?.cancel()
        autoSaveJob = null
        Log.d(TAG, "Stopped periodic auto-save loop.")
    }

    override fun onDestroy() {
        super.onDestroy()
        stopPeriodicAutoSave()
        serviceScope.cancel()
        Log.d(TAG, "TripAutoSaveService destroyed.")
    }

    companion object {
        private const val TAG = "TripAutoSaveService"
        const val ACTION_START_AUTO_SAVE = "com.example.action.START_AUTO_SAVE"
        const val ACTION_STOP_AUTO_SAVE = "com.example.action.STOP_AUTO_SAVE"
        const val AUTO_SAVE_INTERVAL_MS = 60_000L // 1 minute

        var activeProgressProvider: (() -> ActiveTripProgressEntity?)? = null
        var lastAutoSavedTime: Long = 0L
        var onAutoSavedNotification: ((Long) -> Unit)? = null

        fun start(context: Context) {
            val intent = Intent(context, TripAutoSaveService::class.java).apply {
                action = ACTION_START_AUTO_SAVE
            }
            try {
                context.startService(intent)
            } catch (e: Exception) {
                Log.e(TAG, "Unable to start TripAutoSaveService: ${e.message}")
            }
        }

        fun stop(context: Context) {
            val intent = Intent(context, TripAutoSaveService::class.java).apply {
                action = ACTION_STOP_AUTO_SAVE
            }
            try {
                context.startService(intent)
            } catch (e: Exception) {
                Log.e(TAG, "Unable to stop TripAutoSaveService: ${e.message}")
            }
        }

        fun saveProgressNow(context: Context, entity: ActiveTripProgressEntity) {
            CoroutineScope(Dispatchers.IO).launch {
                try {
                    val db = AppDatabase.getDatabase(context.applicationContext)
                    db.tripDao().saveActiveProgress(entity)
                    lastAutoSavedTime = System.currentTimeMillis()
                    onAutoSavedNotification?.invoke(lastAutoSavedTime)
                    Log.d(TAG, "Manual progress checkpoint saved to Room: ${entity.durationSeconds}s")
                } catch (e: Exception) {
                    Log.e(TAG, "Error performing checkpoint save to Room", e)
                }
            }
        }
    }
}
