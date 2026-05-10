package com.uur.usecase.locationtracker.domain.repository

import com.uur.usecase.locationtracker.domain.model.Location
import kotlinx.coroutines.flow.Flow

interface LocationRepository {
    // for live location update
    fun getLocationUpdates(batteryLevel: Int): Flow<Location>

    // to save location
    suspend fun saveLocation(location: Location)

    // get last cache location
    suspend fun getLastLocation(): Location?

    // get history
    fun getLocationHistory(): Flow<List<Location>>

    // delete old data
    suspend fun cleanOldData()
}