package com.uur.usecase.locationtracker.domain.usecase

import com.uur.usecase.locationtracker.domain.model.Location
import com.uur.usecase.locationtracker.domain.repository.LocationRepository
import kotlinx.coroutines.flow.Flow
import javax.inject.Inject

class GetLocationUseCase @Inject constructor(
    private val repository: LocationRepository
) {
    operator fun invoke(batteryLevel: Int = 100): Flow<Location> =
        repository.getLocationUpdates(batteryLevel)
}