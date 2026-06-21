package com.decclan.bustrackeruk.data.api

import retrofit2.http.GET
import retrofit2.http.Path

// Response wrapper — Postcodes.io always wraps results in { status, result }
data class PostcodeResponse(
    val status: Int,
    val result: PostcodeResult?
)

data class PostcodeResult(
    val postcode: String,
    val latitude: Double,
    val longitude: Double
)

interface PostcodesApiService {
    @GET("postcodes/{postcode}")
    suspend fun lookupPostcode(
        @Path("postcode") postcode: String
    ): PostcodeResponse
}