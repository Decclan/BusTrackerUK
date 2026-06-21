package com.decclan.bustrackeruk.data.repository

import com.decclan.bustrackeruk.BuildConfig
import com.decclan.bustrackeruk.data.api.BodsApiService
import com.decclan.bustrackeruk.data.model.BusStop
import com.decclan.bustrackeruk.data.model.VehicleLocation
import com.google.transit.realtime.GtfsRealtime
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class MapRepository @Inject constructor(
    private val bodsApi: BodsApiService
) {
    suspend fun getVehiclesNearStops(savedStops: List<BusStop>): Result<List<VehicleLocation>> {
        if (savedStops.isEmpty()) return Result.Success(emptyList())

        return try {
            // Build a bounding box that covers all saved stops with a small padding
            val padding = 0.05  // roughly 3-4 miles
            val minLat = savedStops.minOf { it.latitude } - padding
            val maxLat = savedStops.maxOf { it.latitude } + padding
            val minLon = savedStops.minOf { it.longitude } - padding
            val maxLon = savedStops.maxOf { it.longitude } + padding

            val boundingBox = "$minLat,$maxLat,$minLon,$maxLon"

            val responseBody = bodsApi.getVehicleLocations(
                apiKey = BuildConfig.BODS_API_KEY,
                boundingBox = boundingBox
            )

            // Parse GTFS-RT protobuf
            val feed = GtfsRealtime.FeedMessage.parseFrom(responseBody.byteStream())

            val vehicles = feed.entityList.mapNotNull { entity ->
                val vehicle = entity.vehicle ?: return@mapNotNull null
                val position = vehicle.position ?: return@mapNotNull null
                val routeId = vehicle.trip?.routeId ?: "?"

                VehicleLocation(
                    vehicleId = vehicle.vehicle?.id ?: entity.id,
                    latitude = position.latitude.toDouble(),
                    longitude = position.longitude.toDouble(),
                    bearing = if (position.hasBearing()) position.bearing else null,
                    routeId = routeId,
                    speed = if (position.hasSpeed()) position.speed else null
                )
            }

            Result.Success(vehicles)
        } catch (e: Exception) {
            Result.Error(e.message ?: "Could not load vehicle locations")
        }
    }
}