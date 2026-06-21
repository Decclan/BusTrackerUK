package com.decclan.bustrackeruk.data.model

data class VehicleLocation(
    val vehicleId: String,
    val latitude: Double,
    val longitude: Double,
    val bearing: Float?,
    val routeId: String,    // line name e.g. "75"
    val speed: Float?
)