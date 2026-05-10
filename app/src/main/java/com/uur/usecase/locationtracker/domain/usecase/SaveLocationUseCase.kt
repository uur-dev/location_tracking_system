package com.uur.usecase.locationtracker.domain.usecase

import com.uur.usecase.locationtracker.domain.model.Location
import com.uur.usecase.locationtracker.domain.repository.LocationRepository
import javax.inject.Inject

class SaveLocationUseCase @Inject constructor(
    private val repository: LocationRepository
) {
    suspend operator fun invoke(location: Location) =
        repository.saveLocation(location)
}