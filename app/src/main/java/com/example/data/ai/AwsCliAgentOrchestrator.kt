package com.example.data.ai

import android.util.Log
import com.example.data.model.AgentRiskSeverity
import com.example.data.model.AgentSkill
import com.example.data.model.AgentWorkerVerdict
import com.example.data.model.BotSignalSynthesis
import com.example.data.model.MarketTicker
import com.example.data.model.MultiAgentConsensusResult
import com.example.data.model.RiskProfile
import com.example.data.model.SignalAction
import com.example.data.quant.EvtGpdEngine
import com.example.data.quant.TailSide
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
import kotlinx.coroutines.async
import kotlinx.coroutines.awaitAll
import kotlinx.coroutines.coroutineScope
import kotlinx.coroutines.currentCoroutineContext
import kotlinx.coroutines.ensureActive
import kotlinx.coroutines.withTimeout
import org.json.JSONObject
import java.util.Locale
import kotlin.math.abs
import kotlin.math.ln
import kotlin.math.roundToInt

private const val TAG = "AwsCliOrchestrator"
private const val WORKER_TIMEOUT_MS = 22_000L
private const val WORKER_FALLBACK_TIMEOUT_MS = 28_000L

data class WorkerDeskSpec(
    val agentId: String,
    val agentName: String,
    val providerRole: String,
    val accentHex: Long,
    val focusPrompt: String,
    val assignedSkills: List<AgentSkill>
)

/**
 * Implements the AWS CLI Agent Orchestrator (`awslabs/cli-agent-orchestrator`) pattern:
 * a Supervisor node dispatches specialized worker sessions (Claude, Codex, Open-Source Quant/Edge Skills)
 * concurrently via coroutine fan-out, then aggregates weighted votes and enforces risk vetoes.
 */
class AwsCliAgentOrchestrator {

    private val workerSchema = Schema.obj(
        properties = mapOf(
            "proposedAction" to Schema.enumeration(
                values = listOf("BUY", "SELL", "HOLD"),
                description = "Directional trade vote"
            ),
            "confidence" to Schema.integer(description = "Worker conviction from 0 to 100"),
            "riskSeverity" to Schema.enumeration(
                values = listOf("LOW", "MODERATE", "ELEVATED", "CRITICAL"),
                description = "Risk assessment level; CRITICAL triggers Supervisor veto"
            ),
            "suggestedTargetPct" to Schema.double(description = "Suggested profit target move percentage (e.g. 6.5)"),
            "suggestedStopPct" to Schema.double(description = "Suggested stop-loss distance percentage (e.g. 3.0)"),
            "rationale" to Schema.string(description = "Concise desk thesis citing active SKILL.md modules (max 280 chars)")
        )
    )

    private fun workerConfig(level: ThinkingLevel) = generationConfig {
        responseMimeType = "application/json"
        responseSchema = workerSchema
        maxOutputTokens = 1024
        thinkingConfig = thinkingConfig { thinkingLevel = level }
    }

    private fun buildWorkerModel(spec: WorkerDeskSpec, useFallback: Boolean = false): GenerativeModel {
        val modelName = if (useFallback) "gemini-3.5-flash-lite" else "gemini-4-hydrogen"
        val level = if (useFallback) ThinkingLevel.MINIMAL else ThinkingLevel.LOW
        val sys = content {
            text(
                "You are '${spec.agentName}' (${spec.providerRole}) operating inside an AWS CLI Agent Orchestrator swarm. " +
                    "${spec.focusPrompt} Output strictly valid JSON matching the schema. Keep rationale sharp and under 280 chars."
            )
        }
        return Firebase.ai.generativeModel(
            modelName = modelName,
            generationConfig = workerConfig(level),
            systemInstruction = sys
        )
    }

    suspend fun orchestrateParallelConsensus(
        ticker: MarketTicker,
        activeSkills: List<AgentSkill>,
        riskProfile: RiskProfile,
        userDirective: String,
        onProgress: (completedWorkers: Int, totalWorkers: Int, stageLabel: String) -> Unit = { _, _, _ -> }
    ): MultiAgentConsensusResult {
        val startMs = System.currentTimeMillis()
        val desks = buildWorkerDesks(activeSkills)
        val marketSnapshot = buildSharedTelemetryContext(ticker, riskProfile, userDirective)

        onProgress(0, desks.size, "AWS Supervisor: Fanning out Claude, Codex & Open Skills in parallel...")

        var completedCount = 0
        val verdicts = coroutineScope {
            desks.map { desk ->
                async {
                    val workerStart = System.currentTimeMillis()
                    val verdict = runSingleWorkerDesk(
                        desk = desk,
                        marketSnapshot = marketSnapshot,
                        riskProfile = riskProfile,
                        workerStartMs = workerStart
                    )
                    completedCount += 1
                    onProgress(
                        completedCount,
                        desks.size,
                        "${desk.agentName} voted ${verdict.proposedAction.name} (${verdict.confidence}%)"
                    )
                    verdict
                }
            }.awaitAll()
        }

        val totalMs = (System.currentTimeMillis() - startMs).coerceAtLeast(1L)
        return aggregateSupervisorConsensus(
            ticker = ticker,
            riskProfile = riskProfile,
            activeSkills = activeSkills,
            verdicts = verdicts,
            orchestrationLatencyMs = totalMs,
            userDirective = userDirective
        )
    }

    private suspend fun runSingleWorkerDesk(
        desk: WorkerDeskSpec,
        marketSnapshot: String,
        riskProfile: RiskProfile,
        workerStartMs: Long
    ): AgentWorkerVerdict {
        val skillDirectives = if (desk.assignedSkills.isEmpty()) {
            "- Default desk protocol active."
        } else {
            desk.assignedSkills.joinToString("\n") { s ->
                "- [${s.provider} :: ${s.slug}]: ${s.skillDirective}"
            }
        }
        val prompt = """
            $marketSnapshot

            ASSIGNED DESK SKILLS:
            $skillDirectives
        """.trimIndent()

        return try {
            val rawJson = executeWithWorkerFallback(desk, prompt)
            val obj = JSONObject(rawJson)
            val action = SignalAction.fromRaw(obj.optString("proposedAction", "HOLD"))
            val confidence = obj.optInt("confidence", 72).coerceIn(10, 99)
            val risk = AgentRiskSeverity.fromRaw(obj.optString("riskSeverity", "MODERATE"))
            val targetPct = obj.optDouble("suggestedTargetPct", riskProfile.stopLossPct * 200.0)
                .let { if (it.isFinite()) it.coerceIn(1.5, 25.0) else riskProfile.stopLossPct * 200.0 }
            val stopPct = obj.optDouble("suggestedStopPct", riskProfile.stopLossPct * 100.0)
                .let { if (it.isFinite()) it.coerceIn(0.8, 12.0) else riskProfile.stopLossPct * 100.0 }
            val rationale = obj.optString("rationale", "Desk consensus submitted.")
                .trim()
                .ifBlank { "Evaluated live telemetry against assigned SKILL.md bounds." }
                .take(320)

            AgentWorkerVerdict(
                agentId = desk.agentId,
                agentName = desk.agentName,
                providerRole = desk.providerRole,
                accentHex = desk.accentHex,
                proposedAction = action,
                confidence = confidence,
                riskSeverity = risk,
                suggestedTargetPct = targetPct,
                suggestedStopPct = stopPct,
                rationale = rationale,
                citedSkillSlugs = desk.assignedSkills.map { it.slug }.ifEmpty { listOf(desk.agentId) },
                latencyMs = (System.currentTimeMillis() - workerStartMs).coerceAtLeast(1L),
                succeeded = true
            )
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            Log.w(TAG, "Worker ${desk.agentId} degraded; returning conservative fallback verdict", e)
            AgentWorkerVerdict(
                agentId = desk.agentId,
                agentName = desk.agentName,
                providerRole = desk.providerRole,
                accentHex = desk.accentHex,
                proposedAction = SignalAction.HOLD,
                confidence = 50,
                riskSeverity = AgentRiskSeverity.ELEVATED,
                suggestedTargetPct = riskProfile.stopLossPct * 200.0,
                suggestedStopPct = riskProfile.stopLossPct * 100.0,
                rationale = "Session timeout/fallback; holding neutral per AWS Supervisor safety invariant.",
                citedSkillSlugs = desk.assignedSkills.map { it.slug }.ifEmpty { listOf(desk.agentId) },
                latencyMs = (System.currentTimeMillis() - workerStartMs).coerceAtLeast(1L),
                succeeded = false
            )
        }
    }

    private suspend fun executeWithWorkerFallback(desk: WorkerDeskSpec, prompt: String): String {
        try {
            val primary = buildWorkerModel(desk, useFallback = false)
            val resp = withTimeout(WORKER_TIMEOUT_MS) { primary.generateContent(prompt) }
            val txt = resp.text.orEmpty()
            if (txt.isNotBlank()) return txt
        } catch (e: TimeoutCancellationException) {
            currentCoroutineContext().ensureActive()
            Log.w(TAG, "${desk.agentId} primary timed out; switching to fallback model", e)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            val isTransient = e is RequestTimeoutException || e is QuotaExceededException || e is ServerException
            if (!isTransient) throw e
            Log.w(TAG, "${desk.agentId} hit transient error; switching to fallback model", e)
        }

        val fallback = buildWorkerModel(desk, useFallback = true)
        val resp = withTimeout(WORKER_FALLBACK_TIMEOUT_MS) { fallback.generateContent(prompt) }
        return resp.text.orEmpty().ifBlank {
            throw IllegalStateException("Empty response from worker ${desk.agentId}")
        }
    }

    private fun buildSharedTelemetryContext(
        ticker: MarketTicker,
        riskProfile: RiskProfile,
        userDirective: String
    ): String {
        val upperTail = EvtGpdEngine.fitTailPot(ticker.sparkline7d, TailSide.UPPER)
        val lowerTail = EvtGpdEngine.fitTailPot(ticker.sparkline7d, TailSide.LOWER)
        val pUp3 = EvtGpdEngine.exceedanceProbability(ln(1.03), upperTail) * 100.0
        val pDown3 = EvtGpdEngine.exceedanceProbability(ln(1.03), lowerTail) * 100.0
        val rangePct = if (ticker.priceUsd > 0.0) {
            ((ticker.high24h - ticker.low24h) / ticker.priceUsd) * 100.0
        } else {
            0.0
        }

        return """
            ASSET TELEMETRY (${ticker.sourceLabel}):
            - Symbol: ${ticker.name} (${ticker.symbol})
            - Spot Price USD: ${ticker.priceUsd}
            - 24h Change: ${String.format(Locale.US, "%.2f", ticker.change24hPct)}%
            - 24h Range (Low..High): ${ticker.low24h} .. ${ticker.high24h} (${String.format(Locale.US, "%.2f", rangePct)}% spread)
            - 24h Volume USD: ${String.format(Locale.US, "%.0f", ticker.volume24hUsd)}
            - EVT Upper Tail P(+3%): ${String.format(Locale.US, "%.1f", pUp3)}% (xi=${String.format(Locale.US, "%.3f", upperTail.shapeXi)})
            - EVT Lower Tail P(-3%): ${String.format(Locale.US, "%.1f", pDown3)}% (xi=${String.format(Locale.US, "%.3f", lowerTail.shapeXi)})
            - Account Risk Profile: ${riskProfile.label} (max ${(riskProfile.maxPositionPct * 100).toInt()}%, stop ${(riskProfile.stopLossPct * 100).toInt()}%)
            - Directive: ${userDirective.ifBlank { "Assess asymmetric entry, risk bounds, and consensus conviction." }}
        """.trimIndent()
    }

    companion object {
        fun buildWorkerDesks(activeSkills: List<AgentSkill>): List<WorkerDeskSpec> {
            val claudeSkills = activeSkills.filter {
                it.provider in setOf("Anthropic", "Blockworks", "TauricResearch")
            }
            val codexSkills = activeSkills.filter {
                it.provider in setOf("OpenAI", "Hugging Face", "Ping.gg", "Vercel")
            }
            val openQuantSkills = activeSkills.filter {
                it !in claudeSkills && it !in codexSkills
            }

            return listOf(
                WorkerDeskSpec(
                    agentId = "claude_risk_desk",
                    agentName = "Claude Finance & Risk",
                    providerRole = "Anthropic + Blockworks + Debate",
                    accentHex = 0xFFD97757,
                    focusPrompt = "Audit macro catalysts, Blockworks TVL/fundamentals, Bull vs Bear invalidation, and >=2:1 R:R compliance.",
                    assignedSkills = claudeSkills
                ),
                WorkerDeskSpec(
                    agentId = "codex_signal_desk",
                    agentName = "Codex Execution & ML",
                    providerRole = "OpenAI Codex + HF + T3Code",
                    accentHex = 0xFF10A37F,
                    focusPrompt = "Evaluate momentum velocity, factor turnover, and deterministic Codex webhook pre-flight triggers.",
                    assignedSkills = codexSkills
                ),
                WorkerDeskSpec(
                    agentId = "open_quant_edge_desk",
                    agentName = "Open Quant & Edge Committee",
                    providerRole = "NVIDIA + EVT/GPD + Cloudflare + NOFX",
                    accentHex = 0xFF00E5FF,
                    focusPrompt = "Run GPD fat-tail stress test, ATR volatility bands, NOFX drawdown checks, and sub-20ms Workers execution bounds.",
                    assignedSkills = openQuantSkills
                )
            )
        }

        /**
         * Pure deterministic AWS Supervisor consensus aggregator over parallel worker verdicts.
         */
        fun aggregateSupervisorConsensus(
            ticker: MarketTicker,
            riskProfile: RiskProfile,
            activeSkills: List<AgentSkill>,
            verdicts: List<AgentWorkerVerdict>,
            orchestrationLatencyMs: Long,
            userDirective: String
        ): MultiAgentConsensusResult {
            val safeVerdicts = verdicts.ifEmpty {
                listOf(
                    AgentWorkerVerdict(
                        agentId = "fallback",
                        agentName = "Supervisor Fallback",
                        providerRole = "AWS CLI Boss",
                        accentHex = 0xFFFF9900,
                        proposedAction = SignalAction.HOLD,
                        confidence = 50,
                        riskSeverity = AgentRiskSeverity.ELEVATED,
                        suggestedTargetPct = 4.0,
                        suggestedStopPct = 2.0,
                        rationale = "No worker verdicts collected.",
                        citedSkillSlugs = emptyList(),
                        latencyMs = 1L
                    )
                )
            }

            val totalWeight = safeVerdicts.sumOf { it.confidence.coerceAtLeast(1) }.toDouble()
            val buyWeight = safeVerdicts.filter { it.proposedAction == SignalAction.BUY }.sumOf { it.confidence }.toDouble()
            val sellWeight = safeVerdicts.filter { it.proposedAction == SignalAction.SELL }.sumOf { it.confidence }.toDouble()
            val holdWeight = safeVerdicts.filter { it.proposedAction == SignalAction.HOLD }.sumOf { it.confidence }.toDouble()

            val hasCriticalVeto = safeVerdicts.any { it.riskSeverity == AgentRiskSeverity.CRITICAL }
            val elevatedCount = safeVerdicts.count { it.riskSeverity == AgentRiskSeverity.ELEVATED }

            val leadingAction = when {
                buyWeight >= sellWeight && buyWeight >= holdWeight -> SignalAction.BUY
                sellWeight > buyWeight && sellWeight >= holdWeight -> SignalAction.SELL
                else -> SignalAction.HOLD
            }
            val winningWeight = when (leadingAction) {
                SignalAction.BUY -> buyWeight
                SignalAction.SELL -> sellWeight
                SignalAction.HOLD -> holdWeight
            }
            val consensusPct = ((winningWeight / totalWeight) * 100.0).roundToInt().coerceIn(0, 100)

            val finalAction = when {
                hasCriticalVeto -> SignalAction.HOLD
                leadingAction != SignalAction.HOLD && consensusPct < 55 -> SignalAction.HOLD
                else -> leadingAction
            }

            val avgConfidence = safeVerdicts.map { it.confidence }.average().roundToInt().coerceIn(25, 96)
            val entry = ticker.priceUsd.coerceAtLeast(0.0001)
            val avgStopPct = (safeVerdicts.map { abs(it.suggestedStopPct) }.average() / 100.0)
                .coerceIn(0.01, 0.12)
            val avgTargetPct = (safeVerdicts.map { abs(it.suggestedTargetPct) }.average() / 100.0)
                .coerceAtLeast(avgStopPct * 1.8)
                .coerceAtMost(0.30)

            val target = when (finalAction) {
                SignalAction.SELL -> entry * (1.0 - avgTargetPct)
                else -> entry * (1.0 + avgTargetPct)
            }
            val stop = when (finalAction) {
                SignalAction.SELL -> entry * (1.0 + avgStopPct)
                else -> entry * (1.0 - avgStopPct)
            }

            val baseSizePct = riskProfile.maxPositionPct * 100.0
            val adjustedSizePct = when {
                finalAction == SignalAction.HOLD -> (baseSizePct * 0.35).coerceIn(2.0, 10.0)
                elevatedCount >= 2 -> (baseSizePct * 0.60).coerceIn(2.0, 20.0)
                consensusPct >= 80 -> baseSizePct.coerceIn(4.0, 30.0)
                else -> (baseSizePct * 0.78).coerceIn(3.0, 25.0)
            }

            val vetoNote = when {
                hasCriticalVeto -> "AWS Supervisor CRITICAL RISK VETO applied -> forced HOLD."
                finalAction == SignalAction.HOLD && leadingAction != SignalAction.HOLD ->
                    "Consensus ($consensusPct%) below threshold -> holding neutral."
                elevatedCount >= 2 -> "Elevated risk consensus; position scaled conservatively."
                else -> "Quorum cleared (${consensusPct}% weighted agreement)."
            }

            val combinedRationale = buildString {
                append(vetoNote)
                append(" ")
                safeVerdicts.forEach { v ->
                    append("[${v.agentName}: ${v.proposedAction.name} ${v.confidence}% (${v.riskSeverity.label})] ${v.rationale} ")
                }
            }.trim().take(1200)

            val agentsMd = buildString {
                appendLine("---")
                appendLine("orchestrator: awslabs/cli-agent-orchestrator")
                appendLine("symbol: ${ticker.symbol}")
                appendLine("action: ${finalAction.name}")
                appendLine("consensus_pct: $consensusPct")
                appendLine("risk_profile: ${riskProfile.name}")
                appendLine("edge_runtime: cloudflare/workers")
                appendLine("---")
                appendLine("# Multi-Agent Parallel Swarm Manifest (${safeVerdicts.size} Desks)")
                appendLine("- Directive: ${userDirective.take(120).ifBlank { "Supersonic consensus" }}")
                appendLine("- Entry: ${String.format(Locale.US, "%.4f", entry)} | Target: ${String.format(Locale.US, "%.4f", target)} | Stop: ${String.format(Locale.US, "%.4f", stop)}")
                safeVerdicts.forEach { v ->
                    appendLine("- ${v.agentName} (${v.latencyMs}ms): ${v.proposedAction.name} ${v.confidence}% [${v.riskSeverity.label}] -> ${v.citedSkillSlugs.joinToString()}")
                }
            }.trim()

            val synthesis = BotSignalSynthesis(
                strategyName = "${ticker.symbol} AWS Swarm Mix".take(60),
                symbol = ticker.symbol,
                signalAction = finalAction,
                confidence = if (hasCriticalVeto) 45 else avgConfidence,
                entryPrice = entry,
                targetPrice = target,
                stopLoss = stop,
                positionSizePct = adjustedSizePct,
                rationale = combinedRationale,
                agentsMd = agentsMd,
                skillIds = activeSkills.map { it.id }
            )

            return MultiAgentConsensusResult(
                synthesis = synthesis,
                workerVerdicts = safeVerdicts,
                consensusScorePct = consensusPct,
                supervisorNotes = vetoNote,
                orchestrationLatencyMs = orchestrationLatencyMs
            )
        }
    }
}
