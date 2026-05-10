package com.uur.usecase.locationtracker.utils

import android.content.Context
import android.location.LocationManager

object GpsHelper {

    fun isGpsEnabled(context: Context): Boolean {
        val locationManager = context.getSystemService(
            Context.LOCATION_SERVICE
        ) as LocationManager

        return locationManager.isProviderEnabled(
            LocationManager.GPS_PROVIDER
        )
    }
}