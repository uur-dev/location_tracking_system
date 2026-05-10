package com.uur.usecase.locationtracker.data.repository

import android.annotation.SuppressLint
import com.google.android.gms.location.FusedLocationProviderClient
import com.google.android.gms.location.LocationCallback
import com.google.android.gms.location.LocationRequest
import com.google.android.gms.location.LocationResult
import com.google.android.gms.location.Priority
import com.uur.usecase.locationtracker.data.local.dao.LocationDAO
import com.uur.usecase.locationtracker.data.local.toDomain
import com.uur.usecase.locationtracker.data.local.toEntity
import com.uur.usecase.locationtracker.domain.model.Location
import com.uur.usecase.locationtracker.domain.repository.LocationRepository
import kotlinx.coroutines.channels.awaitClose
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.callbackFlow
import kotlinx.coroutines.flow.map
import timber.log.Timber
import java.util.concurrent.TimeUnit
import javax.inject.Inject

class LocationRepositoryImpl @Inject constructor(
    private val fusedClient: FusedLocationProviderClient,
    private val locationDao: LocationDAO
) : LocationRepository {

    private fun buildLocationRequest(batteryLevel: Int): LocationRequest {
        return when {
            batteryLevel > 50 -> LocationRequest.Builder(
                Priority.PRIORITY_HIGH_ACCURACY, 5_000L
            ).setMinUpdateDistanceMeters(10f).build()

            batteryLevel > 20 -> LocationRequest.Builder(
                Priority.PRIORITY_BALANCED_POWER_ACCURACY, 15_000L
            ).setMinUpdateDistanceMeters(30f).build()

            else -> LocationRequest.Builder(
                Priority.PRIORITY_LOW_POWER, 30_000L
            ).setMinUpdateDistanceMeters(50f).build()
        }
    }

    @SuppressLint("MissingPermission")
    override fun getLocationUpdates(batteryLevel: Int): Flow<Location> =
        callbackFlow {
            val callback = object : LocationCallback() {
                override fun onLocationResult(result: LocationResult) {
                    result.lastLocation?.let { androidLocation ->

                        val location = Location(
                            latitude = androidLocation.latitude,
                            longitude = androidLocation.longitude,
                            accuracy = androidLocation.accuracy,
                            provider = androidLocation.provider ?: "unknown"
                        )

                        if (location.isAccurate()) {
                            Timber.d("Location update: ${location.formattedCoordinates()}")
                            trySend(location)
                        } else {
                            Timber.w("Noisy location ignored: accuracy=${location.accuracy}m")
                        }
                    }
                }
            }

            fusedClient.requestLocationUpdates(
                buildLocationRequest(batteryLevel),
                callback,
                android.os.Looper.getMainLooper()
            )
            // for cleaning - dispose to prevent memory leaks
            awaitClose {
                fusedClient.removeLocationUpdates(callback)
                Timber.d("Location updates stopped")
            }
        }

    override suspend fun saveLocation(location: Location) {
        locationDao.insertLocation(location.toEntity())
    }

    override suspend fun getLastLocation(): Location? {
        return locationDao.getLastLocation()?.toDomain()
    }

    override fun getLocationHistory(): Flow<List<Location>> {
        return locationDao.getLocationHistory().map { entities ->
            entities.map { it.toDomain() }
        }
    }

    override suspend fun cleanOldData() {
        // clean old data - older than 24 hours
        val cutoff = System.currentTimeMillis() - TimeUnit.HOURS.toMillis(24)
        locationDao.deleteOlderThan(cutoff)
        Timber.d("Old location data cleaned")
    }
}