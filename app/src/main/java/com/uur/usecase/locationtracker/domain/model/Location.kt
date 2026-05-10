package com.uur.usecase.locationtracker.domain.model

data class Location(
    val latitude: Double,
    val longitude: Double,
    val accuracy: Float,
    val provider: String,
    val timestamp: Long = System.currentTimeMillis()
) {
    // to check if value is under threshold
    fun isAccurate(): Boolean = accuracy <= 50f

    // Readable format
    fun formattedCoordinates(): String =
        "Lat: %.6f, Lng: %.6f".format(latitude, longitude)
}