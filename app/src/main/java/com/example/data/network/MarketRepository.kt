package com.example.data.network

import android.util.Log
import com.example.data.model.BackendConnectorStatus
import com.example.data.model.ConnectorHealth
import com.example.data.model.HyperliquidPerpMetric
import com.example.data.model.MarketTicker
import com.example.data.model.PolymarketContract
import com.squareup.moshi.Moshi
import com.squareup.moshi.kotlin.reflect.KotlinJsonAdapterFactory
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import okhttp3.MediaType.Companion.toMediaType
import okhttp3.OkHttpClient
import okhttp3.RequestBody.Companion.toRequestBody
import okhttp3.logging.HttpLoggingInterceptor
import org.json.JSONArray
import retrofit2.Retrofit
import retrofit2.converter.moshi.MoshiConverterFactory
import java.util.Locale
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

    private val polymarketApi: PolymarketGammaApi by lazy {
        Retrofit.Builder()
            .baseUrl("https://gamma-api.polymarket.com/")
            .client(okHttpClient)
            .addConverterFactory(MoshiConverterFactory.create(moshi))
            .build()
            .create(PolymarketGammaApi::class.java)
    }

    private val hyperliquidApi: HyperliquidInfoApi by lazy {
        Retrofit.Builder()
            .baseUrl("https://api.hyperliquid.xyz/")
            .client(okHttpClient)
            .build()
            .create(HyperliquidInfoApi::class.java)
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
                    symbol = dto.symbol.uppercase(Locale.US),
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
                    symbol = dto.symbol.uppercase(Locale.US),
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

    suspend fun fetchPolymarketContracts(): Result<List<PolymarketContract>> {
        return try {
            val raw = polymarketApi.getActiveMarkets()
            val parsed = raw.mapNotNull { dto ->
                val id = dto.id ?: return@mapNotNull null
                val question = dto.question?.takeIf { it.isNotBlank() } ?: return@mapNotNull null
                val yesOddsPct = parseYesOddsPct(dto.outcomePrices) ?: return@mapNotNull null
                PolymarketContract(
                    id = id,
                    question = question,
                    slug = dto.slug.orEmpty(),
                    impliedYesOddsPct = yesOddsPct,
                    volume24hUsd = dto.volume24hr ?: 0.0
                )
            }
            Result.success(parsed)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            Log.w(TAG, "Polymarket Gamma API connector failed", e)
            Result.failure(e)
        }
    }

    suspend fun fetchHyperliquidPerps(): Result<Map<String, HyperliquidPerpMetric>> {
        return withContext(Dispatchers.IO) {
            try {
                val mediaType = "application/json; charset=utf-8".toMediaType()
                val reqBody = """{"type":"metaAndAssetCtxs"}""".toRequestBody(mediaType)
                val bodyStr = hyperliquidApi.getMetaAndAssetCtxs(reqBody).string()
                val root = JSONArray(bodyStr)
                if (root.length() < 2) {
                    return@withContext Result.failure(IllegalStateException("Unexpected Hyperliquid payload"))
                }
                val meta = root.getJSONObject(0).getJSONArray("universe")
                val ctxs = root.getJSONArray(1)
                val count = minOf(meta.length(), ctxs.length())
                val metrics = mutableMapOf<String, HyperliquidPerpMetric>()
                for (i in 0 until count) {
                    val coin = meta.getJSONObject(i).optString("name").uppercase(Locale.US)
                    if (coin.isBlank()) continue
                    val ctx = ctxs.getJSONObject(i)
                    val markPx = ctx.optString("markPx").toDoubleOrNull() ?: continue
                    val funding = ctx.optString("funding").toDoubleOrNull() ?: 0.0
                    val openInterest = ctx.optString("openInterest").toDoubleOrNull() ?: 0.0
                    metrics[coin] = HyperliquidPerpMetric(
                        symbol = coin,
                        markPrice = markPx,
                        fundingRateHourly = funding,
                        openInterest = openInterest
                    )
                }
                Result.success(metrics)
            } catch (e: CancellationException) {
                throw e
            } catch (e: Exception) {
                Log.w(TAG, "Hyperliquid connector failed", e)
                Result.failure(e)
            }
        }
    }

    fun buildConnectorTelemetry(
        spotSourceLabel: String?,
        spotOk: Boolean,
        polyCount: Int,
        polyOk: Boolean,
        hlCount: Int,
        hlOk: Boolean
    ): List<BackendConnectorStatus> = listOf(
        BackendConnectorStatus(
            id = "coingecko_spot",
            name = spotSourceLabel ?: "CoinGecko / CoinCap Spot",
            endpoint = "api.coingecko.com",
            health = if (spotOk) ConnectorHealth.CONNECTED else ConnectorHealth.DEGRADED,
            detail = if (spotOk) "Live OHLC & 7d sparkline active" else "Retry market refresh"
        ),
        BackendConnectorStatus(
            id = "polymarket_gamma",
            name = "Polymarket Gamma API",
            endpoint = "gamma-api.polymarket.com",
            health = if (polyOk && polyCount > 0) ConnectorHealth.CONNECTED else ConnectorHealth.DEGRADED,
            detail = if (polyOk) "$polyCount live contracts synced" else "Cached / offline"
        ),
        BackendConnectorStatus(
            id = "hyperliquid_perps",
            name = "Hyperliquid Perps Info",
            endpoint = "api.hyperliquid.xyz/info",
            health = if (hlOk && hlCount > 0) ConnectorHealth.CONNECTED else ConnectorHealth.DEGRADED,
            detail = if (hlOk) "$hlCount perp funding feeds" else "Waiting for venue"
        )
    )

    private fun parseYesOddsPct(rawPricesJson: String?): Double? {
        if (rawPricesJson.isNullOrBlank()) return null
        return try {
            val arr = JSONArray(rawPricesJson)
            if (arr.length() == 0) return null
            val firstProb = arr.optString(0).toDoubleOrNull() ?: return null
            (firstProb * 100.0).coerceIn(1.0, 99.0)
        } catch (_: Exception) {
            null
        }
    }
}
