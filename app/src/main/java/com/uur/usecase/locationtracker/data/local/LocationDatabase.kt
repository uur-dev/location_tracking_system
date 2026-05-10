package com.uur.usecase.locationtracker.data.local

import androidx.room.Database
import androidx.room.RoomDatabase
import com.uur.usecase.locationtracker.data.local.dao.LocationDAO
import com.uur.usecase.locationtracker.data.local.entity.LocationEntity

@Database(
    entities = [LocationEntity::class],
    version = 1,
    exportSchema = false
)
abstract class LocationDatabase : RoomDatabase() {
    abstract fun locationDao(): LocationDAO
}