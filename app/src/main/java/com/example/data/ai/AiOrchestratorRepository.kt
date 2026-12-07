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
            "7d start=${String.format("%.2f", first)}, 7d low=${String.format("%.2f", min)}, 7d high=${String.format("%.2f", max)}, latest=${String.format("%.2f", last)}"
        } else {
            "latest=${String.format("%.2f", ticker.priceUsd)}"
        }

        val skillsPrompt = skills.joinToString("\n") { skill ->
            "- [${skill.workflowStage.shortLabel} | ${skill.provider} :: ${skill.name} (${skill.slug})]: ${skill.skillDirective}"
        }

        val prompt = """
            LIVE MARKET TELEMETRY (${ticker.sourceLabel}):
            Asset: ${ticker.name} (${ticker.symbol})
            Current Price USD: ${ticker.priceUsd}
            24h Change: ${String.format("%.2f", ticker.change24hPct)}%
            24h High / Low: ${ticker.high24h} / ${ticker.low24h}
            24h Volume USD: ${String.format("%.0f", ticker.volume24hUsd)}
            Trend Summary: $sparkSummary

            RISK PROFILE: ${riskProfile.label} (max position ${(riskProfile.maxPositionPct * 100).toInt()}%, default stop ${(riskProfile.stopLossPct * 100).toInt()}%)

            SYNCED AGENT WORKFLOW SKILLS (${skills.size} active):
            $skillsPrompt

            TRADER DIRECTIVE:
            ${userDirective.ifBlank { "Synthesize the highest-conviction setup using our synced workflow skills and manage downside risk tightly." }}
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
}
