package com.decclan.bustrackeruk.data.api

import retrofit2.http.GET
import retrofit2.http.Path
import retrofit2.http.Query

data class TransportApiResponse(
    val atcocode: String?,
    val name: String?,
    val stop_name: String?,
    val departures: Map<String, List<TransportApiDeparture>>?
)

data class TransportApiDeparture(
    val line_name: String?,
    val direction: String?,
    val aimed_departure_time: String?,
    val expected_departure_time: String?,
    val best_departure_estimate: String?,
    val source: String?,
    val operator_name: String?
)

interface TransportApiService {
    @GET("v3/uk/bus/stop/{atcoCode}/live.json")
    suspend fun getLiveDepartures(
        @Path("atcoCode") atcoCode: String,
        @Query("app_id") appId: String,
        @Query("app_key") appKey: String,
        @Query("group") group: String = "route",
        @Query("nextbuses") nextBuses: String = "no",
        @Query("limit") limit: Int = 10
    ): TransportApiResponse
}