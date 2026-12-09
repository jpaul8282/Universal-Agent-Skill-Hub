package com.example.data.network

import android.util.Log
import com.example.BuildConfig
import com.example.data.model.BlockworksAssetSummary
import com.example.data.model.BlockworksDataSource
import com.example.data.model.BlockworksResearchBrief
import com.squareup.moshi.Moshi
import com.squareup.moshi.kotlin.reflect.KotlinJsonAdapterFactory
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import okhttp3.OkHttpClient
import org.json.JSONArray
import org.json.JSONObject
import org.xmlpull.v1.XmlPullParser
import org.xmlpull.v1.XmlPullParserFactory
import retrofit2.Retrofit
import retrofit2.converter.moshi.MoshiConverterFactory
import java.io.StringReader
import java.util.Locale
import java.util.concurrent.TimeUnit

private const val TAG = "BlockworksRepository"

class BlockworksRepository {

    private val okHttpClient: OkHttpClient by lazy {
        OkHttpClient.Builder()
            .connectTimeout(10, TimeUnit.SECONDS)
            .readTimeout(15, TimeUnit.SECONDS)
            .addInterceptor { chain ->
                val req = chain.request().newBuilder()
                    .header("User-Agent", "SupersonicBotAndroid/1.0")
                    .build()
                chain.proceed(req)
            }
            .build()
    }

    private val moshi: Moshi by lazy {
        Moshi.Builder()
            .addLast(KotlinJsonAdapterFactory())
            .build()
    }

    private val unifiedApi: BlockworksUnifiedApi by lazy {
        Retrofit.Builder()
            .baseUrl("https://api.blockworks.com/")
            .client(okHttpClient)
            .build()
            .create(BlockworksUnifiedApi::class.java)
    }

    private val llamaApi: DefiLlamaProtocolsApi by lazy {
        Retrofit.Builder()
            .baseUrl("https://api.llama.fi/")
            .client(okHttpClient)
            .addConverterFactory(MoshiConverterFactory.create(moshi))
            .build()
            .create(DefiLlamaProtocolsApi::class.java)
    }

    private val rssApi: BlockworksRssApi by lazy {
        Retrofit.Builder()
            .baseUrl("https://blockworks.com/")
            .client(okHttpClient)
            .build()
            .create(BlockworksRssApi::class.java)
    }

    suspend fun fetchInstitutionalAssets(): Result<List<BlockworksAssetSummary>> =
        withContext(Dispatchers.IO) {
            val configuredKey = BuildConfig.BLOCKWORKS_API_KEY
                .trim()
                .takeIf { it.isNotEmpty() && it != "MY_BLOCKWORKS_API_KEY" }

            if (configuredKey != null) {
                try {
                    val resp = unifiedApi.getAssets(apiKey = configuredKey)
                    if (resp.isSuccessful) {
                        val rawJson = resp.body()?.string().orEmpty()
                        val parsed = parseUnifiedAssetsJson(rawJson)
                        if (parsed.isNotEmpty()) {
                            return@withContext Result.success(parsed)
                        }
                    } else {
                        Log.w(TAG, "Blockworks API returned HTTP ${resp.code()}, falling back to public fundamentals")
                    }
                } catch (e: CancellationException) {
                    throw e
                } catch (e: Exception) {
                    Log.w(TAG, "Blockworks API request failed, falling back to public fundamentals", e)
                }
            }

            try {
                val protocols = llamaApi.getProtocols()
                val mapped = protocols
                    .asSequence()
                    .filter { dto ->
                        val tvl = dto.tvl ?: 0.0
                        val cat = dto.category.orEmpty()
                        tvl >= 50_000_000.0 &&
                            !dto.name.isNullOrBlank() &&
                            !dto.symbol.isNullOrBlank() &&
                            dto.symbol != "-" &&
                            !cat.equals("CEX", ignoreCase = true)
                    }
                    .sortedByDescending { it.tvl ?: 0.0 }
                    .take(30)
                    .map { dto ->
                        val tvl = dto.tvl ?: 0.0
                        val mcap = dto.mcap?.takeIf { it > 0.0 }
                        BlockworksAssetSummary(
                            id = dto.id ?: dto.slug ?: dto.name.orEmpty(),
                            symbol = dto.symbol.orEmpty().uppercase(Locale.US),
                            name = dto.name.orEmpty(),
                            sector = dto.category?.ifBlank { "DeFi" } ?: "DeFi",
                            tvlUsd = tvl,
                            marketCapUsd = mcap,
                            change1dPct = dto.change1d ?: 0.0,
                            change7dPct = dto.change7d ?: 0.0,
                            chains = dto.chains.orEmpty().take(5),
                            mcapToTvlRatio = computeMcapToTvl(mcap, tvl),
                            source = BlockworksDataSource.DEFILLAMA_PUBLIC,
                            slug = dto.slug.orEmpty()
                        )
                    }
                    .toList()

                if (mapped.isNotEmpty()) {
                    Result.success(mapped)
                } else {
                    Result.failure(IllegalStateException("No institutional assets returned"))
                }
            } catch (e: CancellationException) {
                throw e
            } catch (e: Exception) {
                Log.w(TAG, "Institutional asset feed failed", e)
                Result.failure(e)
            }
        }

    suspend fun fetchResearchBriefs(): Result<List<BlockworksResearchBrief>> =
        withContext(Dispatchers.IO) {
            try {
                val resp = rssApi.fetchFeed()
                if (!resp.isSuccessful) {
                    return@withContext Result.failure(
                        IllegalStateException("Blockworks RSS HTTP ${resp.code()}")
                    )
                }
                val xml = resp.body()?.string().orEmpty()
                val briefs = parseRssXml(xml)
                if (briefs.isNotEmpty()) {
                    Result.success(briefs)
                } else {
                    Result.failure(IllegalStateException("Blockworks RSS feed empty"))
                }
            } catch (e: CancellationException) {
                throw e
            } catch (e: Exception) {
                Log.w(TAG, "Blockworks RSS feed failed", e)
                Result.failure(e)
            }
        }

    companion object {
        fun computeMcapToTvl(mcapUsd: Double?, tvlUsd: Double): Double? {
            if (mcapUsd == null || mcapUsd <= 0.0 || tvlUsd <= 0.0) return null
            return mcapUsd / tvlUsd
        }

        fun parseUnifiedAssetsJson(rawJson: String): List<BlockworksAssetSummary> {
            if (rawJson.isBlank()) return emptyList()
            return try {
                val trimmed = rawJson.trim()
                val arr = if (trimmed.startsWith("{")) {
                    val obj = JSONObject(trimmed)
                    obj.optJSONArray("data")
                        ?: obj.optJSONArray("assets")
                        ?: JSONArray()
                } else {
                    JSONArray(trimmed)
                }

                val results = mutableListOf<BlockworksAssetSummary>()
                for (i in 0 until arr.length()) {
                    val item = arr.optJSONObject(i) ?: continue
                    val symbol = item.optString("symbol").uppercase(Locale.US)
                    val name = item.optString("name")
                    if (symbol.isBlank() || name.isBlank()) continue
                    val tvl = item.optDouble("tvl", 0.0).let { if (it.isNaN()) 0.0 else it }
                    val mcap = item.optDouble("marketCap", Double.NaN)
                        .let { if (it.isNaN()) item.optDouble("market_cap", Double.NaN) else it }
                        .takeIf { !it.isNaN() && it > 0.0 }
                    val sector = item.optString("sector")
                        .ifBlank { item.optString("category") }
                        .ifBlank { "Digital Asset" }
                    val chainsArr = item.optJSONArray("chains")
                    val chains = buildList {
                        if (chainsArr != null) {
                            for (c in 0 until minOf(chainsArr.length(), 5)) {
                                val ch = chainsArr.optString(c)
                                if (ch.isNotBlank()) add(ch)
                            }
                        }
                    }
                    results.add(
                        BlockworksAssetSummary(
                            id = item.optString("id").ifBlank { symbol.lowercase(Locale.US) },
                            symbol = symbol,
                            name = name,
                            sector = sector,
                            tvlUsd = tvl,
                            marketCapUsd = mcap,
                            change1dPct = item.optDouble("change24h", 0.0).let { if (it.isNaN()) 0.0 else it },
                            change7dPct = item.optDouble("change7d", 0.0).let { if (it.isNaN()) 0.0 else it },
                            chains = chains,
                            mcapToTvlRatio = computeMcapToTvl(mcap, tvl),
                            source = BlockworksDataSource.BLOCKWORKS_UNIFIED_API,
                            slug = item.optString("slug")
                        )
                    )
                }
                results
            } catch (_: Exception) {
                emptyList()
            }
        }

        fun parseRssXml(xml: String, maxItems: Int = 10): List<BlockworksResearchBrief> {
            if (xml.isBlank()) return emptyList()
            return try {
                val factory = XmlPullParserFactory.newInstance()
                factory.isNamespaceAware = false
                val parser = factory.newPullParser()
                parser.setInput(StringReader(xml))

                val items = mutableListOf<BlockworksResearchBrief>()
                var insideItem = false
                var currentTag = ""
                var title = ""
                var link = ""
                var pubDate = ""
                var category = ""
                var description = ""

                var eventType = parser.eventType
                while (eventType != XmlPullParser.END_DOCUMENT && items.size < maxItems) {
                    when (eventType) {
                        XmlPullParser.START_TAG -> {
                            currentTag = parser.name.orEmpty().lowercase(Locale.US)
                            if (currentTag == "item") {
                                insideItem = true
                                title = ""
                                link = ""
                                pubDate = ""
                                category = ""
                                description = ""
                            }
                        }

                        XmlPullParser.TEXT -> {
                            if (insideItem) {
                                val txt = parser.text.orEmpty()
                                when (currentTag) {
                                    "title" -> title += txt
                                    "link" -> link += txt
                                    "pubdate" -> pubDate += txt
                                    "category" -> if (category.isBlank()) category = txt.trim()
                                    "description" -> description += txt
                                }
                            }
                        }

                        XmlPullParser.END_TAG -> {
                            val endName = parser.name.orEmpty().lowercase(Locale.US)
                            if (endName == "item" && insideItem) {
                                val cleanTitle = stripHtml(title).trim()
                                val cleanDesc = stripHtml(description).trim().take(200)
                                val cleanLink = link.trim()
                                if (cleanTitle.isNotEmpty()) {
                                    items.add(
                                        BlockworksResearchBrief(
                                            id = cleanLink.ifBlank { "bw_${items.size}" },
                                            title = cleanTitle,
                                            link = cleanLink,
                                            publishedAt = pubDate.trim().take(16),
                                            category = category.ifBlank { "Markets" },
                                            summary = cleanDesc
                                        )
                                    )
                                }
                                insideItem = false
                            }
                            currentTag = ""
                        }
                    }
                    eventType = parser.next()
                }
                items
            } catch (_: Exception) {
                emptyList()
            }
        }

        private fun stripHtml(raw: String): String =
            raw.replace(Regex("<[^>]*>"), " ")
                .replace("&amp;", "&")
                .replace("&quot;", "\"")
                .replace("&#39;", "'")
                .replace("&lt;", "<")
                .replace("&gt;", ">")
                .replace(Regex("\\s+"), " ")
    }
}
