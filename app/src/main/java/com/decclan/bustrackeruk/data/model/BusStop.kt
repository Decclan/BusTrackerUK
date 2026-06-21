package com.decclan.bustrackeruk.data.model

import androidx.room.Entity
import androidx.room.PrimaryKey

// Represents a bus stop — used both as an API model and a Room database entity
@Entity(tableName = "saved_stops")
data class BusStop(
    @PrimaryKey
    val atcoCode: String,       // Unique stop ID used across all UK transport APIs
    val commonName: String,     // e.g. "High Street"
    val indicator: String,      // e.g. "Stop A", "opp", "adj"
    val localityName: String,   // e.g. "Manchester City Centre"
    val latitude: Double,
    val longitude: Double,
    val bearing: String = "",   // Direction the stop faces e.g. "N", "SW"
    val isSaved: Boolean = false
)