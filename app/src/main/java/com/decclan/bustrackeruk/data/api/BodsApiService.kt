package com.decclan.bustrackeruk.data.api

import okhttp3.ResponseBody
import retrofit2.http.GET
import retrofit2.http.Query

interface BodsApiService {
    // Returns GTFS-RT protobuf binary — we get it as raw bytes and parse manually
    @GET("api/v1/datafeed/")
    suspend fun getVehicleLocations(
        @Query("api_key") apiKey: String,
        @Query("boundingBox") boundingBox: String  // "minLat,maxLat,minLon,maxLon"
    ): ResponseBody
}