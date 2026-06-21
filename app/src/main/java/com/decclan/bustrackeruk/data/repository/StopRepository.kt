package com.decclan.bustrackeruk.data.repository

import com.decclan.bustrackeruk.data.api.PostcodesApiService
import com.decclan.bustrackeruk.data.model.BusStop
import com.google.gson.Gson
import okhttp3.FormBody
import okhttp3.OkHttpClient
import okhttp3.Request
import javax.inject.Inject
import javax.inject.Singleton
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import kotlin.math.pow
import com.decclan.bustrackeruk.data.local.SavedStopDao
import kotlinx.coroutines.flow.Flow

sealed class Result<out T> {
    data class Success<T>(val data: T) : Result<T>()
    data class Error(val message: String) : Result<Nothing>()
}

// Gson model for Overpass response
private data class OverpassResponse(val elements: List<OverpassElement>)
private data class OverpassElement(
    val id: Long,
    val lat: Double?,
    val lon: Double?,
    val tags: Map<String, String>?
)

@Singleton
class StopRepository @Inject constructor(
    private val postcodesApi: PostcodesApiService,
    private val okHttpClient: OkHttpClient,   // inject the shared OkHttp client
    private val savedStopDao: SavedStopDao
) {
    private val gson = Gson()

    fun getSavedStops(): Flow<List<BusStop>> = savedStopDao.getAllSavedStops()

    suspend fun isSaved(atcoCode: String): Boolean = savedStopDao.isSaved(atcoCode)

    suspend fun saveStop(stop: BusStop) = savedStopDao.saveStop(stop.copy(isSaved = true))

    suspend fun deleteStop(stop: BusStop) = savedStopDao.deleteStop(stop)



    suspend fun searchStopsByPostcode(postcode: String): Result<List<BusStop>> {
        val maxRetries = 3
        var lastException: Exception? = null

        for (attempt in 1..maxRetries) {
            try {
                val postcodeResponse = postcodesApi.lookupPostcode(postcode.replace(" ", ""))
                val location = postcodeResponse.result ?: return Result.Error("Postcode not found")

                val lat = location.latitude
                val lon = location.longitude
                val radius = 500

                // Increase timeout slightly to give the server breathing room
                val overpassQuery = """
                [out:json][timeout:25];
                node["highway"="bus_stop"](around:$radius,$lat,$lon);
                out body;
            """.trimIndent()

                val encodedQuery = java.net.URLEncoder.encode(overpassQuery, "UTF-8")
                val url = "https://overpass-api.de/api/interpreter?data=$encodedQuery"

                val request = Request.Builder()
                    .url(url)
                    .get()
                    .header("Accept", "application/json")
                    .header("User-Agent", "BusTrackerUK/1.0 (dec.evan11@gamil.com)")
                    .build()

                val responseJson = withContext(Dispatchers.IO) {
                    okHttpClient.newCall(request).execute().use { response ->
                        if (!response.isSuccessful) {
                            // Check specifically for 504 or 429 (Too Many Requests)
                            if (response.code == 504 || response.code == 429) {
                                throw Exception("Server busy (Code ${response.code})")
                            }
                            throw Exception("Overpass error: ${response.code}")
                        }
                        response.body?.string() ?: throw Exception("Empty response")
                    }
                }

                // Parse and return success
                val overpassResponse = gson.fromJson(responseJson, OverpassResponse::class.java)
                val busStops = overpassResponse.elements.mapNotNull { element ->
                    val tags = element.tags ?: return@mapNotNull null
                    val lat2 = element.lat ?: return@mapNotNull null
                    val lon2 = element.lon ?: return@mapNotNull null

                    BusStop(
                        atcoCode = tags["naptan:AtcoCode"] ?: "OSM-${element.id}",
                        commonName = tags["name"] ?: tags["naptan:CommonName"] ?: "Bus Stop",
                        indicator = tags["naptan:Indicator"] ?: tags["naptan:Street"] ?: "",
                        localityName = tags["naptan:LocalityName"] ?: tags["addr:city"] ?: "",
                        latitude = lat2,
                        longitude = lon2,
                        bearing = tags["naptan:Bearing"] ?: ""
                    )
                }
                return Result.Success(busStops)

            } catch (e: Exception) {
                lastException = e
                if (attempt < maxRetries) {
                    // Wait before retrying: 1s, 2s, 4s
                    val delay = (1000L * (2.0.pow(attempt - 1))).toLong()
                    kotlinx.coroutines.delay(delay)
                }
            }
        }

        return Result.Error(lastException?.message ?: "Failed after retries")
    }
}