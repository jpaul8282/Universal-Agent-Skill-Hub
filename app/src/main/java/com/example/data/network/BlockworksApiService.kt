package com.example.data.network

import com.squareup.moshi.Json
import com.squareup.moshi.JsonClass
import okhttp3.ResponseBody
import retrofit2.Response
import retrofit2.http.GET
import retrofit2.http.Header
import retrofit2.http.Query
import retrofit2.http.Url

@JsonClass(generateAdapter = true)
data class DefiLlamaProtocolDto(
    @Json(name = "id") val id: String?,
    @Json(name = "name") val name: String?,
    @Json(name = "symbol") val symbol: String?,
    @Json(name = "category") val category: String?,
    @Json(name = "chains") val chains: List<String>?,
    @Json(name = "tvl") val tvl: Double?,
    @Json(name = "mcap") val mcap: Double?,
    @Json(name = "change_1d") val change1d: Double?,
    @Json(name = "change_7d") val change7d: Double?,
    @Json(name = "slug") val slug: String?
)

interface DefiLlamaProtocolsApi {
    @GET("protocols")
    suspend fun getProtocols(): List<DefiLlamaProtocolDto>
}

interface BlockworksUnifiedApi {
    @GET("v1/assets")
    suspend fun getAssets(
        @Header("x-api-key") apiKey: String,
        @Query("limit") limit: Int = 36
    ): Response<ResponseBody>
}

interface BlockworksRssApi {
    @GET
    suspend fun fetchFeed(
        @Url url: String = "https://blockworks.com/feed/"
    ): Response<ResponseBody>
}
