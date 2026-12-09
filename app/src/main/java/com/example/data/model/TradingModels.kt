package com.example.data.model

import androidx.annotation.Keep
import com.google.firebase.Timestamp
import com.google.firebase.firestore.DocumentId
import com.google.firebase.firestore.IgnoreExtraProperties
import com.google.firebase.firestore.ServerTimestamp

enum class RiskProfile(val label: String, val maxPositionPct: Double, val stopLossPct: Double) {
    CONSERVATIVE("Conservative", 0.08, 0.02),
    BALANCED("Balanced", 0.15, 0.04),
    SUPERSONIC("Supersonic", 0.30, 0.06);

    companion object {
        fun fromRaw(raw: String?): RiskProfile =
            entries.firstOrNull { it.name == raw } ?: SUPERSONIC
    }
}

enum class SignalAction {
    BUY,
    SELL,
    HOLD;

    companion object {
        fun fromRaw(raw: String?): SignalAction =
            entries.firstOrNull { it.name == raw?.uppercase() } ?: HOLD
    }
}

enum class StrategyStatus {
    ACTIVE,
    PAUSED,
    ARCHIVED;

    companion object {
        fun fromRaw(raw: String?): StrategyStatus =
            entries.firstOrNull { it.name == raw } ?: ACTIVE
    }
}

enum class TradeSide {
    BUY,
    SELL;

    companion object {
        fun fromRaw(raw: String?): TradeSide =
            entries.firstOrNull { it.name == raw } ?: BUY
    }
}

enum class TradeStatus {
    FILLED,
    CLOSED;

    companion object {
        fun fromRaw(raw: String?): TradeStatus =
            entries.firstOrNull { it.name == raw } ?: FILLED
    }
}

@Keep
@IgnoreExtraProperties
data class TradingAccount(
    @DocumentId val id: String = "",
    val userId: String = "",
    val displayName: String = "Quant Trader",
    val cashBalanceUsd: Double = 100000.0,
    val riskProfile: String = RiskProfile.SUPERSONIC.name,
    val activeBotName: String = "Mach-3 Alpha Stack",
    val activeSkillIds: List<String> = listOf(
        "aws_boss_orch",
        "anthropic_finance",
        "hf_finbert",
        "nvidia_cuda_quant",
        "cloudflare_edge"
    ),
    @ServerTimestamp val createdAt: Timestamp? = null,
    @ServerTimestamp val updatedAt: Timestamp? = null
)

@Keep
@IgnoreExtraProperties
data class BotStrategy(
    @DocumentId val id: String = "",
    val userId: String = "",
    val name: String = "",
    val symbol: String = "BTC",
    val signalAction: String = SignalAction.HOLD.name,
    val confidence: Long = 0L,
    val entryPrice: Double = 0.0,
    val targetPrice: Double = 0.0,
    val stopLoss: Double = 0.0,
    val rationale: String = "",
    val agentsMd: String = "",
    val skillIds: List<String> = emptyList(),
    val status: String = StrategyStatus.ACTIVE.name,
    @ServerTimestamp val createdAt: Timestamp? = null,
    @ServerTimestamp val updatedAt: Timestamp? = null
)

@Keep
@IgnoreExtraProperties
data class PaperTrade(
    @DocumentId val id: String = "",
    val userId: String = "",
    val symbol: String = "",
    val assetName: String = "",
    val side: String = TradeSide.BUY.name,
    val quantity: Double = 0.0,
    val priceUsd: Double = 0.0,
    val totalUsd: Double = 0.0,
    val strategyName: String = "",
    val skillComboSummary: String = "",
    val executionLatencyMs: Long = 12L,
    val realizedPnlUsd: Double = 0.0,
    val status: String = TradeStatus.FILLED.name,
    @ServerTimestamp val createdAt: Timestamp? = null,
    @ServerTimestamp val updatedAt: Timestamp? = null
)

enum class SkillCategory(val label: String) {
    ORCHESTRATOR("Boss Orchestrator"),
    FINANCE("Finance & Research"),
    ML_QUANT("ML & GPU Quant"),
    EDGE_CLOUD("Edge & Cloud Infra"),
    REPORTING("Docs & Telemetry")
}

enum class SkillFormat(val badge: String) {
    SKILL_MD("SKILL.md"),
    AGENTS_MD("AGENTS.md"),
    HYBRID("SKILL.md + AGENTS.md")
}

enum class WorkflowStage(
    val stepNumber: Int,
    val shortLabel: String,
    val fullTitle: String
) {
    SIGNAL_ML(1, "Signal & ML", "Signal Detection & ML Scoring"),
    RISK_QUANT(2, "Risk & Quant", "Institutional Risk & GPU Quant"),
    ORCHESTRATION(3, "Boss AI", "Multi-Agent Consensus & Routing"),
    EXECUTION_AUDIT(4, "Edge & Audit", "Edge Execution & Telemetry Audit")
}

data class AgentSkillRepo(
    val id: String,
    val provider: String,
    val repoTitle: String,
    val repoPath: String,
    val starsLabel: String,
    val skillCountLabel: String,
    val category: SkillCategory,
    val tagline: String,
    val skillDirective: String,
    val skillMarkdownPreview: String,
    val accentHex: Long
)

data class AgentSkill(
    val id: String,
    val repoId: String,
    val provider: String,
    val name: String,
    val slug: String,
    val version: String,
    val format: SkillFormat,
    val category: SkillCategory,
    val workflowStage: WorkflowStage,
    val latencyImpactMs: Int,
    val starsLabel: String,
    val repoPath: String,
    val summary: String,
    val capabilities: List<String>,
    val skillDirective: String,
    val skillMarkdown: String,
    val accentHex: Long
)

data class WorkflowStageSnapshot(
    val stage: WorkflowStage,
    val activeSkills: List<AgentSkill>
) {
    val isCovered: Boolean get() = activeSkills.isNotEmpty()
}

data class IntegratedWorkflow(
    val botName: String,
    val syncedSkills: List<AgentSkill>,
    val stages: List<WorkflowStageSnapshot>,
    val estimatedLatencyMs: Int,
    val coveredStageCount: Int,
    val totalStageCount: Int = WorkflowStage.entries.size
) {
    val readinessPct: Int
        get() = ((coveredStageCount.toFloat() / totalStageCount.toFloat()) * 100f).toInt()
}

sealed interface WorkflowSyncStatus {
    data object Synced : WorkflowSyncStatus
    data object Syncing : WorkflowSyncStatus
    data class PendingChanges(val stagedIds: List<String>) : WorkflowSyncStatus
}

data class MarketTicker(
    val id: String,
    val symbol: String,
    val name: String,
    val priceUsd: Double,
    val change24hPct: Double,
    val high24h: Double,
    val low24h: Double,
    val volume24hUsd: Double,
    val marketCapUsd: Double,
    val sparkline7d: List<Double>,
    val sourceLabel: String
)

data class BotSignalSynthesis(
    val strategyName: String,
    val symbol: String,
    val signalAction: SignalAction,
    val confidence: Int,
    val entryPrice: Double,
    val targetPrice: Double,
    val stopLoss: Double,
    val positionSizePct: Double,
    val rationale: String,
    val agentsMd: String,
    val skillIds: List<String>
)

@Keep
@IgnoreExtraProperties
data class CloudWikiPage(
    @DocumentId val id: String = "",
    val userId: String = "",
    val slug: String = "",
    val title: String = "",
    val oneLineSummary: String = "",
    val bodyMarkdown: String = "",
    val citedRawFiles: List<String> = emptyList(),
    val linkedSlugs: List<String> = emptyList(),
    @ServerTimestamp val createdAt: Timestamp? = null,
    @ServerTimestamp val updatedAt: Timestamp? = null
)

@Keep
@IgnoreExtraProperties
data class CloudWikiLog(
    @DocumentId val id: String = "",
    val userId: String = "",
    val action: String = "INGEST",
    val target: String = "",
    val detail: String = "",
    @ServerTimestamp val createdAt: Timestamp? = null
)

@Keep
@IgnoreExtraProperties
data class EvtEdgeScan(
    @DocumentId val id: String = "",
    val userId: String = "",
    val symbol: String = "BTC",
    val currentPrice: Double = 0.0,
    val targetPrice: Double = 0.0,
    val requiredMovePct: Double = 0.0,
    val modelTailProbPct: Double = 0.0,
    val marketImpliedProbPct: Double = 0.0,
    val netEdgePct: Double = 0.0,
    val verdict: String = "FAIR_VALUE",
    val sourceContract: String = "Custom Target",
    @ServerTimestamp val createdAt: Timestamp? = null
)

data class PolymarketContract(
    val id: String,
    val question: String,
    val slug: String,
    val impliedYesOddsPct: Double,
    val volume24hUsd: Double
)

data class HyperliquidPerpMetric(
    val symbol: String,
    val markPrice: Double,
    val fundingRateHourly: Double,
    val openInterest: Double
)

enum class ConnectorHealth(val label: String) {
    CONNECTED("CONNECTED"),
    DEGRADED("DEGRADED"),
    CONNECTING("CONNECTING")
}

data class BackendConnectorStatus(
    val id: String,
    val name: String,
    val endpoint: String,
    val health: ConnectorHealth,
    val detail: String
)

enum class RepoFetchState(val label: String) {
    LOADING("Syncing"),
    LIVE("Live Repo"),
    RATE_LIMITED("Rate Limited"),
    OFFLINE("Cached")
}

data class RepoBackendDetails(
    val repoPath: String,
    val fullName: String,
    val description: String = "",
    val starsCount: Int = 0,
    val forksCount: Int = 0,
    val openIssuesCount: Int = 0,
    val defaultBranch: String = "main",
    val language: String = "",
    val pushedAt: String = "",
    val topics: List<String> = emptyList(),
    val htmlUrl: String = "",
    val remoteManifestPreview: String = "",
    val fetchState: RepoFetchState = RepoFetchState.LOADING
)

enum class BlockworksDataSource(val label: String) {
    BLOCKWORKS_UNIFIED_API("Blockworks API v1"),
    DEFILLAMA_PUBLIC("Institutional On-Chain"),
    CACHED_SNAP("Cached Snapshot")
}

data class BlockworksAssetSummary(
    val id: String,
    val symbol: String,
    val name: String,
    val sector: String,
    val tvlUsd: Double,
    val marketCapUsd: Double?,
    val change1dPct: Double,
    val change7dPct: Double,
    val chains: List<String>,
    val mcapToTvlRatio: Double?,
    val source: BlockworksDataSource,
    val slug: String = ""
)

data class BlockworksResearchBrief(
    val id: String,
    val title: String,
    val link: String,
    val publishedAt: String,
    val category: String,
    val summary: String
)

enum class AgentRiskSeverity(val label: String) {
    LOW("LOW RISK"),
    MODERATE("MODERATE"),
    ELEVATED("ELEVATED"),
    CRITICAL("CRITICAL VETO");

    companion object {
        fun fromRaw(raw: String?): AgentRiskSeverity =
            entries.firstOrNull { it.name == raw?.uppercase() } ?: MODERATE
    }
}

data class AgentWorkerVerdict(
    val agentId: String,
    val agentName: String,
    val providerRole: String,
    val accentHex: Long,
    val proposedAction: SignalAction,
    val confidence: Int,
    val riskSeverity: AgentRiskSeverity,
    val suggestedTargetPct: Double,
    val suggestedStopPct: Double,
    val rationale: String,
    val citedSkillSlugs: List<String>,
    val latencyMs: Long,
    val succeeded: Boolean = true
)

data class MultiAgentConsensusResult(
    val synthesis: BotSignalSynthesis,
    val workerVerdicts: List<AgentWorkerVerdict>,
    val consensusScorePct: Int,
    val supervisorNotes: String,
    val orchestrationLatencyMs: Long,
    val topologyLabel: String = "AWS CLI Supervisor -> Parallel Fan-Out"
)

data class CloudflareWorkerConfigSpec(
    val workerName: String = "supersonic-trading-bot-worker",
    val maxSpreadBps: Int = 15,
    val minConsensusPct: Int = 65,
    val maxTelemetryAgeMs: Long = 60_000L,
    val threeStrikeLimit: Int = 3,
    val wranglerToml: String,
    val edgeDispatchJson: String,
    val deployCommand: String = "cd cloudflare-worker && chmod +x deploy.sh && ./deploy.sh"
)

enum class PayoutNetwork(
    val label: String,
    val tokenSymbol: String,
    val chainName: String,
    val feeUsd: Double,
    val isSolana: Boolean
) {
    BASE_USDC("Base • USDC", "USDC", "Base", 0.02, false),
    ARBITRUM_USDC("Arbitrum • USDC", "USDC", "Arbitrum", 0.12, false),
    ETHEREUM_USDC("Ethereum • USDC", "USDC", "Ethereum", 2.50, false),
    SOLANA_USDC("Solana • USDC", "USDC", "Solana", 0.01, true);

    companion object {
        fun fromRaw(raw: String?): PayoutNetwork =
            entries.firstOrNull { it.name == raw } ?: BASE_USDC
    }
}

enum class PayoutStatus {
    SUBMITTED,
    SETTLED;

    companion object {
        fun fromRaw(raw: String?): PayoutStatus =
            entries.firstOrNull { it.name == raw } ?: SETTLED
    }
}

@Keep
@IgnoreExtraProperties
data class WalletPayout(
    @DocumentId val id: String = "",
    val userId: String = "",
    val walletAddress: String = "",
    val network: String = PayoutNetwork.BASE_USDC.name,
    val tokenSymbol: String = "USDC",
    val amountUsd: Double = 0.0,
    val feeUsd: Double = 0.02,
    val netPayoutUsd: Double = 0.0,
    val txReference: String = "",
    val status: String = PayoutStatus.SETTLED.name,
    @ServerTimestamp val createdAt: Timestamp? = null
)




