package com.uur.usecase.locationtracker.presentation.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.uur.usecase.locationtracker.domain.model.Location
import com.uur.usecase.locationtracker.domain.repository.LocationRepository
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import timber.log.Timber
import javax.inject.Inject

@HiltViewModel
class LocationViewModel @Inject constructor(
    private val repository: LocationRepository
) : ViewModel() {

    private val _uiState = MutableStateFlow(LocationUIState())
    val uiState: StateFlow<LocationUIState> = _uiState.asStateFlow()

    init {
        loadCachedLocation()
        observeLocationHistory()
    }

    private fun loadCachedLocation() {
        viewModelScope.launch {
            try {
                val cached = repository.getLastLocation()
                _uiState.update {
                    it.copy(
                        currentLocation = cached,
                        isLoadingCache = false
                    )
                }
                if (cached != null) {
                    Timber.d("Cache loaded: ${cached.formattedCoordinates()}")
                } else {
                    Timber.d("Cache empty - app opened first time")
                }
            } catch (e: Exception) {
                Timber.e(e, "Cache load failed")
                _uiState.update { it.copy(isLoadingCache = false) }
            }
        }
    }

    private fun observeLocationHistory() {
        viewModelScope.launch {
            repository.getLocationHistory()
                .catch { e -> Timber.e(e, "History error") }
                .collect { historyList ->
                    val latest = historyList.firstOrNull()
                    _uiState.update {
                        it.copy(
                            locationCount = historyList.size,
                            currentLocation = latest ?: it.currentLocation,
                            accuracy = latest?.accuracy ?: it.accuracy,
                            isLoadingCache = false,
                            errorMessage = null // Clear any error once we get data
                        )
                    }
                    Timber.d("DB updated - latest: ${latest?.formattedCoordinates()}")
                }
        }
    }

    fun onNewLocation(location: Location) {
        _uiState.update {
            it.copy(
                currentLocation = location,
                accuracy = location.accuracy,
                errorMessage = null
            )
        }
        Timber.d("UI updated: ${location.formattedCoordinates()}")
    }

    fun startTracking() {
        _uiState.update { it.copy(isTracking = true, errorMessage = null) }
        Timber.d("Tracking started")
    }

    fun stopTracking() {
        _uiState.update { it.copy(isTracking = false) }
        Timber.d("Tracking stopped")
    }

    fun onGpsStateChanged(isEnabled: Boolean) {
        _uiState.update { it.copy(isGpsEnabled = isEnabled) }
        if (!isEnabled) {
            _uiState.update {
                it.copy(errorMessage = "GPS is Turned Off - Please TurnOn")
            }
        }
    }

    fun onError(message: String) {
        _uiState.update { it.copy(errorMessage = message) }
        Timber.e("Error: $message")
    }

    fun clearError() {
        _uiState.update { it.copy(errorMessage = null) }
    }

    override fun onCleared() {
        super.onCleared()
        Timber.d("ViewModel cleared")
    }
}