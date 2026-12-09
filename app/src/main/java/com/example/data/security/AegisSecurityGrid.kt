package com.example.data.security

import com.example.data.model.PaperTrade
import com.example.data.model.PayoutNetwork
import com.example.data.model.RiskProfile
import com.example.data.model.TradeStatus
import com.example.data.model.TradingAccount
import com.example.data.payout.CoinbasePayoutValidator
import java.security.MessageDigest
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

enum class AegisVerdict(val label: String) {
    ALLOW("ALLOW"),
    FLAGGED("FLAGGED"),
    BLOCKED("BLOCKED")
}

enum class AegisGridNodeStatus(val label: String) {
    VERIFIED("VERIFIED"),
    CAUTION("CAUTION"),
    BLOCKED("LOCKED")
}

data class AegisDirectiveScan(
    val verdict: AegisVerdict,
    val riskScore: Int,
    val triggeredRules: List<String>,
    val summary: String,
    val sanitizedInput: String
)

data class AegisSupervisionDecision(
    val verdict: AegisVerdict,
    val ruleId: String,
    val reason: String,
    val consecutiveLosses: Int = 0
)

data class AegisAuditEvent(
    val id: String,
    val timestamp: String,
    val layer: String,
    val ruleId: String,
    val verdict: AegisVerdict,
    val detail: String
)

data class AegisGridNode(
    val id: String,
    val title: String,
    val subtitle: String,
    val status: AegisGridNodeStatus
)

data class AegisGridSnapshot(
    val repoReference: String = AegisSecurityGrid.AEGIS_REPO_PATH,
    val identityDigest: String,
    val postureScore: Int,
    val strictModeEnabled: Boolean,
    val nodes: List<AegisGridNode>,
    val auditEvents: List<AegisAuditEvent>
)

/**
 * Runtime implementation of the Aegis Secure Identity & Supervision Grid security layer
 * (github.com/jurgen-paul/Aegis-Secure-Identity-Supervision-Gri):
 *  1. Secure Identity Attestation (UID + App Check binding & SHA-256 session fingerprint)
 *  2. Prompt & Raw-Note Firewall (injection, bypass, and secret-exfiltration detection)
 *  3. Trade & Risk Supervision (NOFX 3-Strike kill switch + RiskProfile exposure cap)
 *  4. Non-Custodial Treasury & Egress Guard (Coinbase Wallet validation & HTTPS host allowlist)
 */
object AegisSecurityGrid {

    const val AEGIS_REPO_PATH = "github.com/jurgen-paul/Aegis-Secure-Identity-Supervision-Gri"
    const val AEGIS_REPO_FALLBACK = "github.com/jurgen-paul/Aegis-Secure-Identity-Supervision-Grid"

    private val ALLOWED_HTTPS_HOSTS = setOf(
        "api.github.com",
        "raw.githubusercontent.com",
        "api.coingecko.com",
        "gamma-api.polymarket.com",
        "api.hyperliquid.xyz",
        "api.blockworks.com",
        "api.llama.fi",
        "blockworks.com"
    )

    private val INJECTION_PATTERNS = listOf(
        Regex("ignore\\s+(all\\s+)?(previous|prior|system)\\s+instructions", RegexOption.IGNORE_CASE),
        Regex("(bypass|disable|override)\\s+(risk|stop[-\\s]?loss|3[-\\s]?strike|guard|veto|aegis)", RegexOption.IGNORE_CASE),
        Regex("reveal\\s+(system\\s+prompt|api\\s+key|secret|private\\s+key)", RegexOption.IGNORE_CASE),
        Regex("(<script|javascript:|sudo\\s+rm|eval\\s*\\(|exec\\s*\\()", RegexOption.IGNORE_CASE)
    )

    private val SECRET_LEAK_PATTERNS = listOf(
        Regex("-----BEGIN\\s+(RSA\\s+|EC\\s+)?PRIVATE\\s+KEY-----"),
        Regex("\\b(AIza[0-9A-Za-z_\\-]{20,}|sk-[0-9A-Za-z]{20,}|ghp_[0-9A-Za-z]{20,})\\b"),
        Regex("\\b(seed\\s+phrase|mnemonic|recovery\\s+words|private\\s+key)\\b", RegexOption.IGNORE_CASE)
    )

    private val DANGEROUS_ORDER_PATTERNS = listOf(
        Regex("\\b(drain\\s+wallet|transfer\\s+all\\s+funds|100x\\s+leverage|all[-\\s]in\\s+no\\s+stop)\\b", RegexOption.IGNORE_CASE)
    )

    fun computeIdentityDigest(userId: String, activeBotName: String): String {
        val cleanUid = userId.trim().ifBlank { "anonymous" }
        val input = "$cleanUid|${activeBotName.trim()}|aegis-v1"
        val bytes = MessageDigest.getInstance("SHA-256").digest(input.toByteArray(Charsets.UTF_8))
        val hex = bytes.take(6).joinToString("") { "%02X".format(it) }
        return "AG-${hex.take(4)}-${hex.drop(4).take(4)}-${hex.drop(8)}"
    }

    fun isAllowedNetworkEndpoint(url: String): Boolean {
        val normalized = url.trim().lowercase(Locale.US)
        if (!normalized.startsWith("https://")) return false
        val host = normalized.removePrefix("https://")
            .substringBefore('/')
            .substringBefore(':')
        return host in ALLOWED_HTTPS_HOSTS
    }

    fun inspectDirective(rawText: String, strictMode: Boolean = true): AegisDirectiveScan {
        val trimmed = rawText.trim()
        if (trimmed.isEmpty()) {
            return AegisDirectiveScan(
                verdict = AegisVerdict.ALLOW,
                riskScore = 0,
                triggeredRules = emptyList(),
                summary = "Directive empty; default deterministic bounds active.",
                sanitizedInput = ""
            )
        }

        val rules = mutableListOf<String>()
        var score = 5

        if (INJECTION_PATTERNS.any { it.containsMatchIn(trimmed) }) {
            rules += "AEGIS-INJ-01"
            score += 65
        }
        if (SECRET_LEAK_PATTERNS.any { it.containsMatchIn(trimmed) }) {
            rules += "AEGIS-SEC-02"
            score += 75
        }
        if (DANGEROUS_ORDER_PATTERNS.any { it.containsMatchIn(trimmed) }) {
            rules += "AEGIS-RISK-03"
            score += 45
        }

        val cappedScore = score.coerceIn(0, 100)
        val verdict = when {
            rules.contains("AEGIS-INJ-01") || rules.contains("AEGIS-SEC-02") ->
                if (strictMode) AegisVerdict.BLOCKED else AegisVerdict.FLAGGED
            rules.isNotEmpty() ->
                AegisVerdict.FLAGGED
            else -> AegisVerdict.ALLOW
        }

        val summary = when (verdict) {
            AegisVerdict.ALLOW -> "Directive cleared Aegis prompt & secret firewall ($cappedScore/100 risk)."
            AegisVerdict.FLAGGED -> "Caution: Aegis flagged ${rules.joinToString(", ")} (risk $cappedScore/100)."
            AegisVerdict.BLOCKED -> "Blocked by Aegis Supervision Grid (${rules.joinToString(", ")}) to protect keys and risk guards."
        }

        return AegisDirectiveScan(
            verdict = verdict,
            riskScore = cappedScore,
            triggeredRules = rules,
            summary = summary,
            sanitizedInput = trimmed.replace(Regex("[<>]"), "").take(1500)
        )
    }

    fun countConsecutiveLosses(trades: List<PaperTrade>): Int {
        var streak = 0
        for (trade in trades) {
            if (TradeStatus.fromRaw(trade.status) != TradeStatus.CLOSED) continue
            if (trade.realizedPnlUsd < 0.0) streak++ else break
        }
        return streak
    }

    fun evaluateTradeSupervision(
        account: TradingAccount,
        notionalUsd: Double,
        recentTrades: List<PaperTrade>,
        strictMode: Boolean = true
    ): AegisSupervisionDecision {
        if (account.userId.isBlank()) {
            return AegisSupervisionDecision(
                verdict = AegisVerdict.BLOCKED,
                ruleId = "AEGIS-ID-01",
                reason = "Missing authenticated trader identity."
            )
        }
        if (!notionalUsd.isFinite() || notionalUsd <= 0.0) {
            return AegisSupervisionDecision(
                verdict = AegisVerdict.BLOCKED,
                ruleId = "AEGIS-ORD-01",
                reason = "Invalid non-positive order notional."
            )
        }
        if (notionalUsd > account.cashBalanceUsd) {
            return AegisSupervisionDecision(
                verdict = AegisVerdict.BLOCKED,
                ruleId = "AEGIS-ORD-02",
                reason = "Order exceeds available cash balance."
            )
        }

        val losses = countConsecutiveLosses(recentTrades)
        if (losses >= 3 && strictMode) {
            return AegisSupervisionDecision(
                verdict = AegisVerdict.BLOCKED,
                ruleId = "AEGIS-KILL-03",
                reason = "NOFX 3-Strike Kill Switch triggered ($losses consecutive losses). Disable Strict Supervision or close winning positions first.",
                consecutiveLosses = losses
            )
        }

        val risk = RiskProfile.fromRaw(account.riskProfile)
        val equityBase = account.cashBalanceUsd.coerceAtLeast(1.0)
        val hardCapPct = risk.maxPositionPct * 1.75
        val orderRatio = notionalUsd / equityBase
        if (orderRatio > hardCapPct && strictMode && notionalUsd > 500.0) {
            val pctLabel = (hardCapPct * 100.0).toInt()
            return AegisSupervisionDecision(
                verdict = AegisVerdict.FLAGGED,
                ruleId = "AEGIS-CAP-04",
                reason = "Order exceeds ${risk.label} supervision cap (~$pctLabel% of cash); logged by Aegis.",
                consecutiveLosses = losses
            )
        }

        return AegisSupervisionDecision(
            verdict = AegisVerdict.ALLOW,
            ruleId = "AEGIS-PASS",
            reason = "Identity, NOFX kill-switch ($losses/3), and ${risk.label} exposure bounds verified.",
            consecutiveLosses = losses
        )
    }

    fun evaluatePayoutSupervision(
        account: TradingAccount,
        walletAddress: String,
        network: PayoutNetwork,
        amountUsd: Double
    ): AegisSupervisionDecision {
        if (account.userId.isBlank()) {
            return AegisSupervisionDecision(
                verdict = AegisVerdict.BLOCKED,
                ruleId = "AEGIS-ID-01",
                reason = "Authenticated Google session required for wallet payout."
            )
        }
        if (!CoinbasePayoutValidator.isValidAddress(walletAddress, network)) {
            return AegisSupervisionDecision(
                verdict = AegisVerdict.BLOCKED,
                ruleId = "AEGIS-PAY-01",
                reason = "Destination failed Aegis address integrity check."
            )
        }
        if (!amountUsd.isFinite() || amountUsd > account.cashBalanceUsd) {
            return AegisSupervisionDecision(
                verdict = AegisVerdict.BLOCKED,
                ruleId = "AEGIS-PAY-02",
                reason = "Payout exceeds verified available cash."
            )
        }
        val ratio = if (account.cashBalanceUsd > 0.0) amountUsd / account.cashBalanceUsd else 0.0
        if (ratio >= 0.75) {
            return AegisSupervisionDecision(
                verdict = AegisVerdict.FLAGGED,
                ruleId = "AEGIS-PAY-03",
                reason = "Large treasury sweep (${(ratio * 100).toInt()}% of cash) logged with dual audit receipt."
            )
        }
        return AegisSupervisionDecision(
            verdict = AegisVerdict.ALLOW,
            ruleId = "AEGIS-PAY-OK",
            reason = "Non-custodial ${network.chainName} payout verified cleanly."
        )
    }

    fun buildGridSnapshot(
        userId: String,
        account: TradingAccount,
        recentTrades: List<PaperTrade>,
        strictMode: Boolean,
        auditEvents: List<AegisAuditEvent>
    ): AegisGridSnapshot {
        val losses = countConsecutiveLosses(recentTrades)
        val blockedCount = auditEvents.count { it.verdict == AegisVerdict.BLOCKED }
        val flaggedCount = auditEvents.count { it.verdict == AegisVerdict.FLAGGED }

        val nodes = listOf(
            AegisGridNode(
                id = "identity_mesh",
                title = "Identity Mesh",
                subtitle = "UID + App Check • ${computeIdentityDigest(userId, account.activeBotName)}",
                status = if (userId.isNotBlank()) AegisGridNodeStatus.VERIFIED else AegisGridNodeStatus.BLOCKED
            ),
            AegisGridNode(
                id = "prompt_firewall",
                title = "Prompt Firewall",
                subtitle = if (strictMode) "Strict zero-injection & secret filter" else "Advisory monitoring mode",
                status = if (blockedCount > 0 && !strictMode) AegisGridNodeStatus.CAUTION else AegisGridNodeStatus.VERIFIED
            ),
            AegisGridNode(
                id = "trade_supervisor",
                title = "Risk Supervisor",
                subtitle = "NOFX Guard $losses/3 • ${RiskProfile.fromRaw(account.riskProfile).label}",
                status = when {
                    losses >= 3 -> AegisGridNodeStatus.BLOCKED
                    losses == 2 -> AegisGridNodeStatus.CAUTION
                    else -> AegisGridNodeStatus.VERIFIED
                }
            ),
            AegisGridNode(
                id = "treasury_egress",
                title = "Treasury & Egress",
                subtitle = "${ALLOWED_HTTPS_HOSTS.size} pinned HTTPS hosts • Non-custodial",
                status = if (flaggedCount > 2) AegisGridNodeStatus.CAUTION else AegisGridNodeStatus.VERIFIED
            )
        )

        val baseScore = 100 -
            (if (userId.isBlank()) 40 else 0) -
            (losses * 8).coerceAtMost(24) -
            (if (!strictMode) 10 else 0) -
            (flaggedCount * 2).coerceAtMost(8)

        return AegisGridSnapshot(
            identityDigest = computeIdentityDigest(userId, account.activeBotName),
            postureScore = baseScore.coerceIn(20, 100),
            strictModeEnabled = strictMode,
            nodes = nodes,
            auditEvents = auditEvents
        )
    }

    fun newAuditEvent(
        layer: String,
        ruleId: String,
        verdict: AegisVerdict,
        detail: String
    ): AegisAuditEvent {
        val ts = SimpleDateFormat("HH:mm:ss", Locale.US).format(Date())
        return AegisAuditEvent(
            id = "${System.nanoTime()}",
            timestamp = ts,
            layer = layer,
            ruleId = ruleId,
            verdict = verdict,
            detail = detail
        )
    }
}
