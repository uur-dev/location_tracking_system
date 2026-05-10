package com.uur.usecase.locationtracker.data.local

import com.uur.usecase.locationtracker.data.local.entity.LocationEntity
import com.uur.usecase.locationtracker.domain.model.Location

// from entity to domain
fun LocationEntity.toDomain() = Location(
    latitude = latitude,
    longitude = longitude,
    accuracy = accuracy,
    provider = provider,
    timestamp = timestamp
)

// from domain to entity
fun Location.toEntity() = LocationEntity(
    latitude = latitude,
    longitude = longitude,
    accuracy = accuracy,
    provider = provider,
    timestamp = timestamp
)