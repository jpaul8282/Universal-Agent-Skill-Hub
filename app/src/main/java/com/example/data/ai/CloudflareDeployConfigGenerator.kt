package com.example.data.ai

import com.example.data.model.AgentSkill
import com.example.data.model.BotSignalSynthesis
import com.example.data.model.CloudflareWorkerConfigSpec
import com.example.data.model.RiskProfile
import org.json.JSONArray
import org.json.JSONObject
import java.util.Locale

/**
 * Generates Cloudflare Workers edge deployment configuration (`wrangler.toml`) and
 * HFT dispatch JSON manifests aligned with `github.com/cloudflare/skills`.
 */
object CloudflareDeployConfigGenerator {

    fun buildConfig(
        botName: String,
        riskProfile: RiskProfile,
        activeSkills: List<AgentSkill>,
        latestSynthesis: BotSignalSynthesis?,
        consensusScorePct: Int = latestSynthesis?.confidence ?: 75
    ): CloudflareWorkerConfigSpec {
        val sanitizedWorkerName = botName.lowercase(Locale.US)
            .replace(Regex("[^a-z0-9\\-]+"), "-")
            .trim('-')
            .ifBlank { "supersonic-trading-bot" }
            .let { if (it.endsWith("-worker")) it else "$it-worker" }
            .take(54)

        val maxSpreadBps = when (riskProfile) {
            RiskProfile.CONSERVATIVE -> 10
            RiskProfile.BALANCED -> 15
            RiskProfile.SUPERSONIC -> 20
        }
        val minConsensusPct = when (riskProfile) {
            RiskProfile.CONSERVATIVE -> 75
            RiskProfile.BALANCED -> 68
            RiskProfile.SUPERSONIC -> 65
        }

        val wranglerToml = """
            name = "$sanitizedWorkerName"
            main = "src/index.ts"
            compatibility_date = "2026-12-01"
            compatibility_flags = ["nodejs_compat"]

            [placement]
            mode = "smart"

            [observability]
            enabled = true

            [vars]
            BOT_ENV = "production"
            MAX_SPREAD_BPS = "$maxSpreadBps"
            MAX_TELEMETRY_AGE_MS = "60000"
            MIN_CONSENSUS_PCT = "$minConsensusPct"
            THREE_STRIKE_LIMIT = "3"
            SYNCED_SKILLS = "${activeSkills.joinToString(",") { it.id }}"

            [[durable_objects.bindings]]
            name = "ORDER_GUARD"
            class_name = "EdgeOrderGuardDO"

            [[migrations]]
            tag = "v1"
            new_sqlite_classes = ["EdgeOrderGuardDO"]
        """.trimIndent()

        val symbol = latestSynthesis?.symbol ?: "BTC"
        val action = latestSynthesis?.signalAction?.name ?: "BUY"
        val entry = latestSynthesis?.entryPrice ?: 95000.0
        val target = latestSynthesis?.targetPrice ?: (entry * 1.06)
        val stop = latestSynthesis?.stopLoss ?: (entry * 0.97)
        val sizePct = latestSynthesis?.positionSizePct ?: (riskProfile.maxPositionPct * 100.0)

        val dispatchJson = JSONObject().apply {
            put("idempotencyKey", "cf_${symbol.lowercase(Locale.US)}_${System.currentTimeMillis() / 60_000L}")
            put("symbol", symbol)
            put("signalAction", action)
            put("consensusPct", consensusScorePct)
            put("entryPrice", entry)
            put("targetPrice", target)
            put("stopLoss", stop)
            put("positionSizePct", sizePct)
            put("spreadBps", 6)
            put("workersUsed", JSONArray(activeSkills.map { it.slug }.take(8)))
        }.toString(2)

        return CloudflareWorkerConfigSpec(
            workerName = sanitizedWorkerName,
            maxSpreadBps = maxSpreadBps,
            minConsensusPct = minConsensusPct,
            maxTelemetryAgeMs = 60_000L,
            threeStrikeLimit = 3,
            wranglerToml = wranglerToml,
            edgeDispatchJson = dispatchJson,
            deployCommand = "cd cloudflare-worker && chmod +x deploy.sh && ./deploy.sh"
        )
    }
}
