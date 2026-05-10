package com.uur.usecase.locationtracker.service


import android.app.NotificationManager
import android.content.Intent
import android.os.IBinder
import androidx.lifecycle.LifecycleService
import androidx.lifecycle.lifecycleScope
import com.uur.usecase.locationtracker.domain.repository.LocationRepository
import com.uur.usecase.locationtracker.utils.BatteryHelper
import com.uur.usecase.locationtracker.utils.NotificationHelper
import dagger.hilt.android.AndroidEntryPoint
import kotlinx.coroutines.Job
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.launch
import timber.log.Timber
import javax.inject.Inject

@AndroidEntryPoint
class LocationService : LifecycleService() {
    @Inject
    lateinit var repository: LocationRepository

    private var trackingJob: Job? = null

    companion object {
        const val ACTION_START = "ACTION_START"
        const val ACTION_STOP = "ACTION_STOP"
    }

    override fun onCreate() {
        super.onCreate()
        NotificationHelper.createNotificationChannel(this)
        Timber.d("LocationService created")
    }

    override fun onStartCommand(intent: Intent?, flags: Int, startId: Int): Int {
        super.onStartCommand(intent, flags, startId)

        when (intent?.action) {
            ACTION_START -> startTracking()
            ACTION_STOP -> stopTracking()
        }

        return START_STICKY
    }

    private fun startTracking() {
        Timber.d("Tracking started")

        startForeground(
            NotificationHelper.NOTIFICATION_ID,
            NotificationHelper.buildNotification(this)
        )

        trackingJob?.cancel()

        trackingJob = lifecycleScope.launch {
            val batteryLevel = BatteryHelper.getBatteryLevel(this@LocationService)

            repository.getLocationUpdates(batteryLevel)
                .catch { e ->
                    Timber.e(e, "Location update error")
                }
                .collect { location ->
                    repository.saveLocation(location)

                    updateNotification(location.latitude, location.longitude)

                    Timber.d("Saved: ${location.formattedCoordinates()}")
                }
        }
    }

    private fun stopTracking() {
        Timber.d("Tracking stopped")
        trackingJob?.cancel()
        trackingJob = null
        stopForeground(STOP_FOREGROUND_REMOVE)
        stopSelf()
    }

    private fun updateNotification(lat: Double, lng: Double) {
        val notification = NotificationHelper.buildNotification(this, lat, lng)
        val manager = getSystemService(NotificationManager::class.java)
        manager.notify(NotificationHelper.NOTIFICATION_ID, notification)
    }

    override fun onBind(intent: Intent): IBinder? = super.onBind(intent)

    override fun onDestroy() {
        trackingJob?.cancel()
        super.onDestroy()
        Timber.d("Service destroyed")
    }
}