package com.example.data.network

import com.squareup.moshi.Json
import com.squareup.moshi.JsonClass
import retrofit2.http.GET
import retrofit2.http.Query

@JsonClass(generateAdapter = true)
data class CoinGeckoMarketDto(
    @Json(name = "id") val id: String,
    @Json(name = "symbol") val symbol: String,
    @Json(name = "name") val name: String,
    @Json(name = "current_price") val currentPrice: Double?,
    @Json(name = "market_cap") val marketCap: Double?,
    @Json(name = "total_volume") val totalVolume: Double?,
    @Json(name = "high_24h") val high24h: Double?,
    @Json(name = "low_24h") val low24h: Double?,
    @Json(name = "price_change_percentage_24h") val priceChangePercentage24h: Double?,
    @Json(name = "sparkline_in_7d") val sparklineIn7d: SparklineDto?
)

@JsonClass(generateAdapter = true)
data class SparklineDto(
    @Json(name = "price") val price: List<Double>?
)

interface CoinGeckoApi {
    @GET("api/v3/coins/markets")
    suspend fun getMarkets(
        @Query("vs_currency") vsCurrency: String = "usd",
        @Query("ids") ids: String = "bitcoin,ethereum,solana,avalanche-2,chainlink,ripple,sui,near",
        @Query("order") order: String = "market_cap_desc",
        @Query("per_page") perPage: Int = 10,
        @Query("page") page: Int = 1,
        @Query("sparkline") sparkline: Boolean = true,
        @Query("price_change_percentage") priceChangePercentage: String = "24h"
    ): List<CoinGeckoMarketDto>
}

@JsonClass(generateAdapter = true)
data class CoinCapAssetDto(
    @Json(name = "id") val id: String,
    @Json(name = "symbol") val symbol: String,
    @Json(name = "name") val name: String,
    @Json(name = "priceUsd") val priceUsd: String?,
    @Json(name = "changePercent24Hr") val changePercent24Hr: String?,
    @Json(name = "volumeUsd24Hr") val volumeUsd24Hr: String?,
    @Json(name = "marketCapUsd") val marketCapUsd: String?
)

@JsonClass(generateAdapter = true)
data class CoinCapResponseDto(
    @Json(name = "data") val data: List<CoinCapAssetDto>
)

interface CoinCapApi {
    @GET("v2/assets")
    suspend fun getAssets(
        @Query("ids") ids: String = "bitcoin,ethereum,solana,avalanche,chainlink,xrp,near-protocol,sui"
    ): CoinCapResponseDto
}
