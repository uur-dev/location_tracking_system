package com.uur.usecase.locationtracker.di

import android.content.Context
import androidx.room.Room
import com.google.android.gms.location.FusedLocationProviderClient
import com.google.android.gms.location.LocationServices
import com.uur.usecase.locationtracker.data.local.LocationDatabase
import com.uur.usecase.locationtracker.data.local.dao.LocationDAO
import com.uur.usecase.locationtracker.data.repository.LocationRepositoryImpl
import com.uur.usecase.locationtracker.domain.repository.LocationRepository
import dagger.Binds
import dagger.Module
import dagger.Provides
import dagger.hilt.InstallIn
import dagger.hilt.android.qualifiers.ApplicationContext
import dagger.hilt.components.SingletonComponent
import javax.inject.Singleton

@Module
// to keep for whole life cycle
@InstallIn(SingletonComponent::class)
object AppModule {

    @Provides
    @Singleton
    fun provideFusedLocationClient(
        @ApplicationContext context: Context
    ): FusedLocationProviderClient =
        LocationServices.getFusedLocationProviderClient(context)

    // for room Database
    @Provides
    @Singleton
    fun provideLocationDatabase(
        @ApplicationContext context: Context
    ): LocationDatabase =
        Room.databaseBuilder(
            context,
            LocationDatabase::class.java,
            "location_tracker_db"
        ).build()

    // DAO
    @Provides
    @Singleton
    fun provideLocationDao(database: LocationDatabase): LocationDAO =
        database.locationDao()
}

// repository binding
@Module
@InstallIn(SingletonComponent::class)
abstract class RepositoryModule {

    @Binds
    @Singleton
    abstract fun bindLocationRepository(
        impl: LocationRepositoryImpl
    ): LocationRepository
}
