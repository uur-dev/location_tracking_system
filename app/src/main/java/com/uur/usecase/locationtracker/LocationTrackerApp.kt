package com.uur.usecase.locationtracker

import android.app.Application
import dagger.hilt.android.HiltAndroidApp

@HiltAndroidApp
class LocationTrackerApp: Application() {

    override fun onCreate() {
        super.onCreate()
    }
}