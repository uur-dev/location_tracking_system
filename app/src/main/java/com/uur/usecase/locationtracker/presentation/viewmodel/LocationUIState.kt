package com.uur.usecase.locationtracker.presentation.viewmodel

import com.uur.usecase.locationtracker.domain.model.Location

data class LocationUIState(
    val currentLocation: Location? = null,

    val isTracking: Boolean = false,

    val isLoadingCache: Boolean = true,

    val accuracy: Float = 0f,

    val locationCount: Int = 0,

    val errorMessage: String? = null,

    val isGpsEnabled: Boolean = true
)