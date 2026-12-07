package com.example.data.network

import android.util.Log
import com.example.data.model.MarketTicker
import com.squareup.moshi.Moshi
import com.squareup.moshi.kotlin.reflect.KotlinJsonAdapterFactory
import kotlinx.coroutines.CancellationException
import okhttp3.OkHttpClient
import okhttp3.logging.HttpLoggingInterceptor
import retrofit2.Retrofit
import retrofit2.converter.moshi.MoshiConverterFactory
import java.util.concurrent.TimeUnit

private const val TAG = "MarketRepository"

class MarketRepository {
    private val okHttpClient: OkHttpClient by lazy {
        val logging = HttpLoggingInterceptor().apply {
            level = HttpLoggingInterceptor.Level.BASIC
        }
        OkHttpClient.Builder()
            .connectTimeout(12, TimeUnit.SECONDS)
            .readTimeout(15, TimeUnit.SECONDS)
            .addInterceptor { chain ->
                val req = chain.request().newBuilder()
                    .header("Accept", "application/json")
                    .header("User-Agent", "SupersonicBotAndroid/1.0")
                    .build()
                chain.proceed(req)
            }
            .addInterceptor(logging)
            .build()
    }

    private val moshi: Moshi by lazy {
        Moshi.Builder()
            .addLast(KotlinJsonAdapterFactory())
            .build()
    }

    private val coinGeckoApi: CoinGeckoApi by lazy {
        Retrofit.Builder()
            .baseUrl("https://api.coingecko.com/")
            .client(okHttpClient)
            .addConverterFactory(MoshiConverterFactory.create(moshi))
            .build()
            .create(CoinGeckoApi::class.java)
    }

    private val coinCapApi: CoinCapApi by lazy {
        Retrofit.Builder()
            .baseUrl("https://api.coincap.io/")
            .client(okHttpClient)
            .addConverterFactory(MoshiConverterFactory.create(moshi))
            .build()
            .create(CoinCapApi::class.java)
    }

    suspend fun fetchLiveTickers(): Result<List<MarketTicker>> {
        return try {
            val dtos = coinGeckoApi.getMarkets()
            val mapped = dtos.mapNotNull { dto ->
                val price = dto.currentPrice ?: return@mapNotNull null
                val rawSpark = dto.sparklineIn7d?.price.orEmpty().filter { it.isFinite() && it > 0.0 }
                val sampledSpark = if (rawSpark.size > 28) {
                    val step = (rawSpark.size / 28).coerceAtLeast(1)
                    rawSpark.filterIndexed { idx, _ -> idx % step == 0 }
                } else {
                    rawSpark
                }
                MarketTicker(
                    id = dto.id,
                    symbol = dto.symbol.uppercase(),
                    name = dto.name,
                    priceUsd = price,
                    change24hPct = dto.priceChangePercentage24h ?: 0.0,
                    high24h = dto.high24h ?: price,
                    low24h = dto.low24h ?: price,
                    volume24hUsd = dto.totalVolume ?: 0.0,
                    marketCapUsd = dto.marketCap ?: 0.0,
                    sparkline7d = sampledSpark.ifEmpty { listOf(price) },
                    sourceLabel = "CoinGecko Live"
                )
            }
            if (mapped.isNotEmpty()) {
                Result.success(mapped)
            } else {
                fetchFromCoinCapFallback()
            }
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            Log.w(TAG, "CoinGecko live fetch failed, trying CoinCap fallback", e)
            fetchFromCoinCapFallback(primaryError = e)
        }
    }

    private suspend fun fetchFromCoinCapFallback(primaryError: Exception? = null): Result<List<MarketTicker>> {
        return try {
            val resp = coinCapApi.getAssets()
            val mapped = resp.data.mapNotNull { dto ->
                val price = dto.priceUsd?.toDoubleOrNull() ?: return@mapNotNull null
                val change = dto.changePercent24Hr?.toDoubleOrNull() ?: 0.0
                val prevApprox = price / (1.0 + (change / 100.0)).coerceAtLeast(0.1)
                MarketTicker(
                    id = dto.id,
                    symbol = dto.symbol.uppercase(),
                    name = dto.name,
                    priceUsd = price,
                    change24hPct = change,
                    high24h = maxOf(price, prevApprox) * 1.015,
                    low24h = minOf(price, prevApprox) * 0.985,
                    volume24hUsd = dto.volumeUsd24Hr?.toDoubleOrNull() ?: 0.0,
                    marketCapUsd = dto.marketCapUsd?.toDoubleOrNull() ?: 0.0,
                    sparkline7d = listOf(prevApprox, (prevApprox + price) / 2.0, price),
                    sourceLabel = "CoinCap Live"
                )
            }
            if (mapped.isNotEmpty()) {
                Result.success(mapped)
            } else {
                Result.failure(primaryError ?: IllegalStateException("Empty market response from exchanges."))
            }
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            Log.e(TAG, "Both live market feeds failed", e)
            Result.failure(e)
        }
    }
}
