package com.example.data.ai

import android.util.Log
import com.example.data.model.AgentSkill
import com.example.data.model.BotSignalSynthesis
import com.example.data.model.MarketTicker
import com.example.data.model.RiskProfile
import com.example.data.model.SignalAction
import com.google.firebase.Firebase
import com.google.firebase.ai.GenerativeModel
import com.google.firebase.ai.ai
import com.google.firebase.ai.type.QuotaExceededException
import com.google.firebase.ai.type.RequestTimeoutException
import com.google.firebase.ai.type.Schema
import com.google.firebase.ai.type.ServerException
import com.google.firebase.ai.type.ThinkingLevel
import com.google.firebase.ai.type.content
import com.google.firebase.ai.type.generationConfig
import com.google.firebase.ai.type.thinkingConfig
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.TimeoutCancellationException
import kotlinx.coroutines.currentCoroutineContext
import kotlinx.coroutines.ensureActive
import kotlinx.coroutines.withTimeout
import org.json.JSONObject
import java.util.Locale

private const val TAG = "AiOrchestratorRepo"
private const val PRIMARY_TIMEOUT_MS = 25_000L
private const val FALLBACK_TIMEOUT_MS = 35_000L

private val TRANSIENT_HTTP_STATUS_REGEX = Regex("\\b(?:429|503|504)\\b")
private val NON_TRANSIENT_HTTP_STATUS_REGEX = Regex("\\b(?:400|401|403)\\b")
private val TRANSIENT_SERVER_ERROR_PHRASES = listOf(
    "unavailable",
    "overloaded",
    "high demand",
    "resource exhausted",
    "resource_exhausted",
    "quota",
    "rate limit",
    "too many requests",
    "deadline exceeded",
)

class AiOrchestratorRepository {
    private val signalSchema = Schema.obj(
        properties = mapOf(
            "strategyName" to Schema.string(description = "Short punchy name for this mixed-skill trading bot strategy (max 50 chars)"),
            "signalAction" to Schema.enumeration(
                values = listOf("BUY", "SELL", "HOLD"),
                description = "Recommended trading signal action"
            ),
            "confidence" to Schema.integer(description = "Consensus confidence score from 0 to 100"),
            "entryPrice" to Schema.double(description = "Recommended entry price in USD based on current price"),
            "targetPrice" to Schema.double(description = "Take-profit target price in USD"),
            "stopLoss" to Schema.double(description = "Stop-loss invalidation price in USD"),
            "positionSizePct" to Schema.double(description = "Recommended portfolio allocation percent between 2.0 and 30.0"),
            "rationale" to Schema.string(description = "Concise multi-agent synthesis explaining how each selected SKILL.md contributed to this signal"),
            "agentsMd" to Schema.string(description = "Compact executable AGENTS.md manifest uniting the mixed skills for this trade")
        )
    )

    private fun buildConfig(level: ThinkingLevel) = generationConfig {
        responseMimeType = "application/json"
        responseSchema = signalSchema
        maxOutputTokens = 4096
        thinkingConfig = thinkingConfig {
            thinkingLevel = level
        }
    }

    private val systemPrompt = content {
        text(
            "You are the Supersonic Boss Agent Orchestrator. You combine open-source SKILL.md and AGENTS.md modules " +
                "(such as Anthropic Finance, Hugging Face ML models, NVIDIA CUDA Quant, Cloudflare Workers Edge, AWS CLI Agent Orchestrator, " +
                "OpenAI Codex Plugins, Vercel UI/Telemetry, Microsoft Azure Guardrails) to synthesize institutional-grade paper trading signals " +
                "from live market telemetry. Output strictly valid JSON matching the schema. " +
                "Ensure entryPrice is near current price, targetPrice and stopLoss respect BUY (target > entry > stop) or SELL (target < entry < stop) direction, " +
                "and rationale stays under 900 chars while agentsMd stays under 1800 chars."
        )
    }

    private val primaryModel: GenerativeModel by lazy {
        Firebase.ai.generativeModel(
            modelName = "gemini-4-hydrogen",
            generationConfig = buildConfig(ThinkingLevel.LOW),
            systemInstruction = systemPrompt
        )
    }

    private val fallbackModel: GenerativeModel by lazy {
        Firebase.ai.generativeModel(
            modelName = "gemini-3.5-flash-lite",
            generationConfig = buildConfig(ThinkingLevel.MINIMAL),
            systemInstruction = systemPrompt
        )
    }

    private fun isTransientAiFailure(e: Exception): Boolean {
        if (e is RequestTimeoutException || e is QuotaExceededException) {
            return true
        }
        if (e is ServerException) {
            val message = e.message.orEmpty().lowercase()
            if ("app check" in message || NON_TRANSIENT_HTTP_STATUS_REGEX.containsMatchIn(message)) {
                return false
            }
            return TRANSIENT_HTTP_STATUS_REGEX.containsMatchIn(message) ||
                TRANSIENT_SERVER_ERROR_PHRASES.any { phrase -> phrase in message }
        }
        return false
    }

    private suspend fun <T> runWithFallback(
        block: suspend (GenerativeModel) -> T
    ): T {
        try {
            return withTimeout(PRIMARY_TIMEOUT_MS) { block(primaryModel) }
        } catch (e: TimeoutCancellationException) {
            currentCoroutineContext().ensureActive()
            Log.w(TAG, "Primary model timed out after ${PRIMARY_TIMEOUT_MS}ms; falling back", e)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            if (!isTransientAiFailure(e)) {
                throw e
            }
            Log.w(TAG, "Primary model hit transient error; falling back", e)
        }
        return withTimeout(FALLBACK_TIMEOUT_MS) { block(fallbackModel) }
    }

    suspend fun synthesizeTradingSignal(
        ticker: MarketTicker,
        skills: List<AgentSkill>,
        riskProfile: RiskProfile,
        userDirective: String,
        onStreamProgress: (Int) -> Unit = {}
    ): BotSignalSynthesis {
        val sparkSummary = if (ticker.sparkline7d.size >= 2) {
            val first = ticker.sparkline7d.first()
            val last = ticker.sparkline7d.last()
            val min = ticker.sparkline7d.minOrNull() ?: last
            val max = ticker.sparkline7d.maxOrNull() ?: last
            "7d start=${String.format(Locale.US, "%.2f", first)}, 7d low=${String.format(Locale.US, "%.2f", min)}, 7d high=${String.format(Locale.US, "%.2f", max)}, latest=${String.format(Locale.US, "%.2f", last)}"
        } else {
            "latest=${String.format(Locale.US, "%.2f", ticker.priceUsd)}"
        }

        val upperTail = com.example.data.quant.EvtGpdEngine.fitTailPot(
            prices = ticker.sparkline7d,
            tailSide = com.example.data.quant.TailSide.UPPER
        )
        val lowerTail = com.example.data.quant.EvtGpdEngine.fitTailPot(
            prices = ticker.sparkline7d,
            tailSide = com.example.data.quant.TailSide.LOWER
        )
        val pUp3 = com.example.data.quant.EvtGpdEngine.exceedanceProbability(kotlin.math.ln(1.03), upperTail) * 100.0
        val pDown3 = com.example.data.quant.EvtGpdEngine.exceedanceProbability(kotlin.math.ln(1.03), lowerTail) * 100.0

        val skillsPrompt = skills.joinToString("\n") { skill ->
            "- [${skill.workflowStage.shortLabel} | ${skill.provider} :: ${skill.name} (${skill.slug})]: ${skill.skillDirective}"
        }

        val prompt = """
            LIVE MARKET TELEMETRY (${ticker.sourceLabel}):
            Asset: ${ticker.name} (${ticker.symbol})
            Current Price USD: ${ticker.priceUsd}
            24h Change: ${String.format(Locale.US, "%.2f", ticker.change24hPct)}%
            24h High / Low: ${ticker.high24h} / ${ticker.low24h}
            24h Volume USD: ${String.format(Locale.US, "%.0f", ticker.volume24hUsd)}
            Trend Summary: $sparkSummary

            EVT / GENERALIZED PARETO DISTRIBUTION (GPD) TAIL METRICS:
            - Upper Tail: xi=${String.format(Locale.US, "%.3f", upperTail.shapeXi)}, beta=${String.format(Locale.US, "%.4f", upperTail.scaleBeta)}, p_u=${String.format(Locale.US, "%.2f", upperTail.exceedanceRatePu)}, P(+3% tail)=${String.format(Locale.US, "%.1f", pUp3)}%
            - Lower Tail: xi=${String.format(Locale.US, "%.3f", lowerTail.shapeXi)}, beta=${String.format(Locale.US, "%.4f", lowerTail.scaleBeta)}, p_u=${String.format(Locale.US, "%.2f", lowerTail.exceedanceRatePu)}, P(-3% crash)=${String.format(Locale.US, "%.1f", pDown3)}%

            RISK PROFILE: ${riskProfile.label} (max position ${(riskProfile.maxPositionPct * 100).toInt()}%, default stop ${(riskProfile.stopLossPct * 100).toInt()}%)

            SYNCED AGENT WORKFLOW SKILLS (${skills.size} active):
            $skillsPrompt

            TRADER DIRECTIVE:
            ${userDirective.ifBlank { "Synthesize the highest-conviction setup using our synced workflow skills and EVT/GPD tail asymmetry." }}
        """.trimIndent()

        val jsonString = runWithFallback { model ->
            val buffer = StringBuilder()
            model.generateContentStream(prompt).collect { chunk ->
                val delta = chunk.text
                if (!delta.isNullOrEmpty()) {
                    buffer.append(delta)
                    onStreamProgress(buffer.length)
                }
            }
            buffer.toString()
        }

        if (jsonString.isBlank()) {
            throw IllegalStateException("AI Boss Orchestrator returned an empty response.")
        }

        val obj = JSONObject(jsonString)
        val signal = SignalAction.fromRaw(obj.optString("signalAction", "HOLD"))
        val rawEntry = obj.optDouble("entryPrice", ticker.priceUsd)
        val safeEntry = if (rawEntry.isFinite() && rawEntry > 0.0) rawEntry else ticker.priceUsd

        val defaultTarget = when (signal) {
            SignalAction.SELL -> safeEntry * (1.0 - riskProfile.stopLossPct * 2.0)
            else -> safeEntry * (1.0 + riskProfile.stopLossPct * 2.0)
        }
        val defaultStop = when (signal) {
            SignalAction.SELL -> safeEntry * (1.0 + riskProfile.stopLossPct)
            else -> safeEntry * (1.0 - riskProfile.stopLossPct)
        }

        val rawTarget = obj.optDouble("targetPrice", defaultTarget)
        val rawStop = obj.optDouble("stopLoss", defaultStop)

        return BotSignalSynthesis(
            strategyName = obj.optString("strategyName", "${ticker.symbol} Supersonic Mix").take(60),
            symbol = ticker.symbol,
            signalAction = signal,
            confidence = obj.optInt("confidence", 76).coerceIn(0, 100),
            entryPrice = safeEntry,
            targetPrice = if (rawTarget.isFinite() && rawTarget > 0.0) rawTarget else defaultTarget,
            stopLoss = if (rawStop.isFinite() && rawStop > 0.0) rawStop else defaultStop,
            positionSizePct = obj.optDouble("positionSizePct", riskProfile.maxPositionPct * 100.0)
                .coerceIn(2.0, 35.0),
            rationale = obj.optString("rationale", "Synthesized from active SKILL.md modules.").take(1200),
            agentsMd = obj.optString("agentsMd", "# AGENTS.md\nOrchestrated by Supersonic Bot").take(2500),
            skillIds = skills.map { it.id }
        )
    }

    suspend fun ingestRawNoteToWiki(
        rawFilename: String,
        rawContent: String,
        existingSlugs: List<String>
    ): Triple<String, String, List<String>> {
        val wikiSchema = Schema.obj(
            properties = mapOf(
                "slug" to Schema.string(description = "Lowercase hyphenated page slug, e.g. macro-liquidity-regime"),
                "title" to Schema.string(description = "Concise human title for wiki page"),
                "oneLineSummary" to Schema.string(description = "Exactly one crisp sentence for wiki/index.md"),
                "takeawaysAndMarkdown" to Schema.string(description = "3 key takeaways + clean Markdown using [[wikilink]] syntax and citing rawFilename")
            )
        )
        val config = generationConfig {
            responseMimeType = "application/json"
            responseSchema = wikiSchema
            maxOutputTokens = 2048
            thinkingConfig = thinkingConfig { thinkingLevel = ThinkingLevel.LOW }
        }
        val primaryWikiModel = Firebase.ai.generativeModel(
            modelName = "gemini-4-hydrogen",
            generationConfig = config
        )
        val fallbackWikiModel = Firebase.ai.generativeModel(
            modelName = "gemini-3.5-flash-lite",
            generationConfig = generationConfig {
                responseMimeType = "application/json"
                responseSchema = wikiSchema
                maxOutputTokens = 2048
                thinkingConfig = thinkingConfig { thinkingLevel = ThinkingLevel.MINIMAL }
            }
        )
        val prompt = """
            Follow Karpathy's LLM Wiki rules strictly:
            - Cite source file: $rawFilename
            - Existing [[wikilink]] slugs available: ${existingSlugs.joinToString(", ")}
            - Return 3 key takeaways + clean Markdown referencing existing slugs where relevant. Never invent unstated facts.
            
            RAW CONTENT:
            $rawContent
        """.trimIndent()
        val resp = try {
            withTimeout(PRIMARY_TIMEOUT_MS) { primaryWikiModel.generateContent(prompt) }
        } catch (e: TimeoutCancellationException) {
            currentCoroutineContext().ensureActive()
            Log.w(TAG, "Primary wiki ingest timed out; falling back", e)
            withTimeout(FALLBACK_TIMEOUT_MS) { fallbackWikiModel.generateContent(prompt) }
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            if (!isTransientAiFailure(e)) throw e
            Log.w(TAG, "Primary wiki ingest hit transient error; falling back", e)
            withTimeout(FALLBACK_TIMEOUT_MS) { fallbackWikiModel.generateContent(prompt) }
        }
        val text = resp.text.orEmpty()
        val obj = JSONObject(text)
        val slug = obj.optString("slug", "ingested-note")
            .lowercase()
            .replace(Regex("[^a-z0-9\\-]+"), "-")
            .trim('-')
            .ifBlank { "ingested-note" }
        val title = obj.optString("title", "Ingested Knowledge Note")
        val summary = obj.optString("oneLineSummary", "Ingested note from $rawFilename")
        val markdown = obj.optString("takeawaysAndMarkdown", rawContent)
        return Triple(slug, "$title||$summary", listOf(markdown))
    }
}
