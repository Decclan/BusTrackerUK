package com.decclan.bustrackeruk.data.repository

import com.decclan.bustrackeruk.BuildConfig
import com.decclan.bustrackeruk.data.api.TransportApiService
import com.decclan.bustrackeruk.data.model.Departure
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class DepartureRepository @Inject constructor(
    private val transportApi: TransportApiService
) {
    suspend fun getDepartures(atcoCode: String): Result<List<Departure>> {
        return try {
            val response = transportApi.getLiveDepartures(
                atcoCode = atcoCode,
                appId = BuildConfig.TRANSPORT_API_APP_ID,
                appKey = BuildConfig.TRANSPORT_API_APP_KEY
            )

            // Departures come back grouped by route name as a Map<String, List<...>>
            // We flatten all groups into a single sorted list
            val departures = response.departures
                ?.values
                ?.flatten()
                ?.mapNotNull { dep ->
                    val displayTime = dep.best_departure_estimate
                        ?: dep.expected_departure_time
                        ?: dep.aimed_departure_time
                        ?: return@mapNotNull null

                    val isLive = dep.expected_departure_time != null
                            && dep.source?.contains("live", ignoreCase = true) == true

                    Departure(
                        serviceNumber = dep.line_name ?: "?",
                        destination = dep.direction ?: "Unknown",
                        scheduledTime = dep.aimed_departure_time ?: displayTime,
                        expectedTime = displayTime,
                        minutesAway = null,
                        isLive = isLive,
                        isCancelled = false
                    )
                }
                ?.sortedBy { it.expectedTime }
                ?: emptyList()

            Result.Success(departures)
        } catch (e: Exception) {
            Result.Error(e.message ?: "Could not load departures")
        }
    }
}