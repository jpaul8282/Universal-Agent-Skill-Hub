package com.example.data.skills

import com.example.data.model.AgentSkill
import com.example.data.model.AgentSkillRepo
import com.example.data.model.IntegratedWorkflow
import com.example.data.model.SkillCategory
import com.example.data.model.SkillFormat
import com.example.data.model.WorkflowStage
import com.example.data.model.WorkflowStageSnapshot

object AgentSkillCatalog {
    val allRepos: List<AgentSkillRepo> = listOf(
        AgentSkillRepo(
            id = "aws_boss_orch",
            provider = "AWS",
            repoTitle = "CLI Agent Orchestrator",
            repoPath = "github.com/awslabs/cli-agent-orchestrator",
            starsLabel = "1.7K",
            skillCountLabel = "Boss Router",
            category = SkillCategory.ORCHESTRATOR,
            tagline = "One boss agent orchestrates Claude Code, Codex, and Kiro in parallel.",
            skillDirective = "Coordinate sub-agents concurrently, resolve conflicting bullish/bearish signals via weighted consensus, and emit deterministic order routing steps.",
            skillMarkdownPreview = """
                ---
                name: aws-cli-boss-orchestrator
                format: AGENTS.md / SKILL.md
                role: multi-agent-supervisor
                ---
                # Boss Agent Routing
                1. Dispatch sentiment & quant skills in parallel.
                2. Gate execution behind consensus >= 70%.
                3. Enforce hard stop-loss invariants before commit.
            """.trimIndent(),
            accentHex = 0xFFFF9900
        ),
        AgentSkillRepo(
            id = "anthropic_finance",
            provider = "Anthropic",
            repoTitle = "Knowledge Work Plugins",
            repoPath = "github.com/anthropics/knowledge-work-plugins",
            starsLabel = "37K",
            skillCountLabel = "Finance Spec",
            category = SkillCategory.FINANCE,
            tagline = "Turns agents into institutional finance, macro, and risk specialists.",
            skillDirective = "Evaluate macro liquidity, risk-reward asymmetry (minimum 2:1 R:R), drawdown limits, and institutional order-flow context.",
            skillMarkdownPreview = """
                ---
                name: anthropic-finance-specialist
                format: SKILL.md
                role: macro-risk-analyst
                ---
                # Finance Risk Protocol
                - Require Risk:Reward >= 2.0 before BUY/SELL.
                - Cap portfolio exposure per asset class.
                - Document macro catalysts & invalidation levels.
            """.trimIndent(),
            accentHex = 0xFFD97757
        ),
        AgentSkillRepo(
            id = "hf_finbert",
            provider = "Hugging Face",
            repoTitle = "Hugging Face Skills",
            repoPath = "github.com/huggingface/skills",
            starsLabel = "11K",
            skillCountLabel = "Train & Ship",
            category = SkillCategory.ML_QUANT,
            tagline = "Train, fine-tune, and run sentiment/momentum models without notebooks.",
            skillDirective = "Apply FinBERT-style market regime classification and momentum factor scoring across 24h vs 7d price velocity.",
            skillMarkdownPreview = """
                ---
                name: hf-quant-sentiment-pipeline
                format: SKILL.md
                role: ml-signal-scorer
                ---
                # Model Inference Skill
                - Compute 7d sparkline z-score & momentum slope.
                - Classify regime: TRENDING_UP, MEAN_REVERT, CHOP.
                - Output calibrated probability score [0..100].
            """.trimIndent(),
            accentHex = 0xFFFFD21E
        ),
        AgentSkillRepo(
            id = "nvidia_cuda_quant",
            provider = "NVIDIA",
            repoTitle = "NVIDIA Skills",
            repoPath = "github.com/NVIDIA/skills",
            starsLabel = "4K",
            skillCountLabel = "500+ Skills",
            category = SkillCategory.ML_QUANT,
            tagline = "500+ accelerated compute, TensorRT, and quantitative simulation skills.",
            skillDirective = "Run high-frequency Monte Carlo volatility bands, ATR-adjusted stop-loss bounds, and liquidity-aware slippage estimation.",
            skillMarkdownPreview = """
                ---
                name: nvidia-accelerated-quant
                format: SKILL.md
                role: volatility-monte-carlo
                ---
                # Accelerated Quant Bounds
                - Estimate 24h range expansion from High/Low spread.
                - Place stop-loss outside 1.5x intraday noise floor.
                - Verify volume-to-market-cap liquidity ratio.
            """.trimIndent(),
            accentHex = 0xFF76B900
        ),
        AgentSkillRepo(
            id = "cloudflare_edge",
            provider = "Cloudflare",
            repoTitle = "Cloudflare Skills",
            repoPath = "github.com/cloudflare/skills",
            starsLabel = "3K",
            skillCountLabel = "Workers Edge",
            category = SkillCategory.EDGE_CLOUD,
            tagline = "Build and ship ultra-low-latency execution bots directly on Workers.",
            skillDirective = "Optimize execution routing for sub-20ms edge trigger latency, idempotent order keys, and circuit-breaker rate limits.",
            skillMarkdownPreview = """
                ---
                name: cloudflare-workers-edge-exec
                format: SKILL.md
                role: edge-order-router
                ---
                # Workers Edge Execution
                - Enforce idempotency key per trade window.
                - Trigger limit-chase only when spread < 15 bps.
                - Fail closed on stale telemetry (> 60s).
            """.trimIndent(),
            accentHex = 0xFFF38020
        ),
        AgentSkillRepo(
            id = "anthropic_docs",
            provider = "Anthropic",
            repoTitle = "Anthropic Skills",
            repoPath = "github.com/anthropics/skills",
            starsLabel = "201K",
            skillCountLabel = "Docs & Audit",
            category = SkillCategory.REPORTING,
            tagline = "Generates audit-ready Word, PDF, PowerPoint, and Excel trade reports.",
            skillDirective = "Produce crisp, structured trade thesis documentation, tabular entry/exit audit trails, and compliance-ready post-trade summaries.",
            skillMarkdownPreview = """
                ---
                name: anthropic-audit-ledger-skill
                format: SKILL.md
                role: trade-audit-reporter
                ---
                # Audit & Ledger Export
                - Structure entry, target, stop, and sizing clearly.
                - Tag every execution with skill provenance IDs.
            """.trimIndent(),
            accentHex = 0xFFE89B7E
        ),
        AgentSkillRepo(
            id = "openai_codex",
            provider = "OpenAI",
            repoTitle = "OpenAI Plugins",
            repoPath = "github.com/openai/plugins",
            starsLabel = "8K",
            skillCountLabel = "62 Plugins",
            category = SkillCategory.ORCHESTRATOR,
            tagline = "62 ready Codex plugins for Notion, Figma, and automated workflow hooks.",
            skillDirective = "Format execution triggers as webhook-ready Codex actions with clear pre-flight checklists and alert notifications.",
            skillMarkdownPreview = """
                ---
                name: openai-codex-trade-hooks
                format: AGENTS.md
                role: workflow-automation
                ---
                # Codex Hook Triggers
                - Emit structured JSON payload for position alerts.
                - Log thesis snapshot to strategy journal.
            """.trimIndent(),
            accentHex = 0xFF10A37F
        ),
        AgentSkillRepo(
            id = "vercel_ui",
            provider = "Vercel",
            repoTitle = "Agent Skills by Vercel",
            repoPath = "github.com/vercel-labs/agent-skills",
            starsLabel = "35K",
            skillCountLabel = "UI & Review",
            category = SkillCategory.REPORTING,
            tagline = "Senior-engineer telemetry review, precision UI state, and edge streaming.",
            skillDirective = "Validate numerical precision, eliminate stale UI state assertions, and summarize key risk metrics cleanly for mobile glanceability.",
            skillMarkdownPreview = """
                ---
                name: vercel-telemetry-reviewer
                format: SKILL.md
                role: precision-state-auditor
                ---
                # Telemetry Integrity
                - Verify non-zero prices & finite ratios.
                - Keep signal summary concise and scannable.
            """.trimIndent(),
            accentHex = 0xFF00E5FF
        ),
        AgentSkillRepo(
            id = "microsoft_azure",
            provider = "Microsoft",
            repoTitle = "Microsoft Skills",
            repoPath = "github.com/microsoft/skills",
            starsLabel = "3K",
            skillCountLabel = "175 Skills",
            category = SkillCategory.EDGE_CLOUD,
            tagline = "175 enterprise AGENTS.md templates and cloud telemetry guardrails.",
            skillDirective = "Apply enterprise cloud fault-tolerance, zero-trust validation checks, and deterministic fallback rules across bot runs.",
            skillMarkdownPreview = """
                ---
                name: microsoft-azure-guardrails
                format: AGENTS.md
                role: enterprise-resilience
                ---
                # Zero-Trust Guardrails
                - Validate every order bound before commit.
                - Maintain immutable audit timestamps.
            """.trimIndent(),
            accentHex = 0xFF0078D4
        )
    )

    val allSkills: List<AgentSkill> = listOf(
        // Stage 1: Signal & ML
        AgentSkill(
            id = "hf_finbert",
            repoId = "hf_finbert",
            provider = "Hugging Face",
            name = "FinBERT Regime & Momentum Scorer",
            slug = "hf/finbert-regime-scorer",
            version = "v2.4.1",
            format = SkillFormat.SKILL_MD,
            category = SkillCategory.ML_QUANT,
            workflowStage = WorkflowStage.SIGNAL_ML,
            latencyImpactMs = 4,
            starsLabel = "11K",
            repoPath = "github.com/huggingface/skills",
            summary = "Classifies trending vs mean-reverting regimes and outputs calibrated probability scores from 7-day price velocity.",
            capabilities = listOf("Regime Classification", "Z-Score Velocity", "Confidence Calibration"),
            skillDirective = "Apply FinBERT-style market regime classification and momentum factor scoring across 24h vs 7d price velocity.",
            skillMarkdown = """
                ---
                name: finbert-regime-scorer
                source: github.com/huggingface/skills
                stage: SIGNAL_ML
                format: SKILL.md
                ---
                # FinBERT Regime & Momentum Scorer
                - Compute 7d sparkline slope & intraday z-score.
                - Classify regime: TRENDING_UP, MEAN_REVERT, CHOP.
                - Emit calibrated conviction [0..100] to Boss Router.
            """.trimIndent(),
            accentHex = 0xFFFFD21E
        ),
        AgentSkill(
            id = "hf_trainer_rebalance",
            repoId = "hf_finbert",
            provider = "Hugging Face",
            name = "AutoTrain Factor Rebalancer",
            slug = "hf/autotrain-factor-rebalance",
            version = "v1.9.0",
            format = SkillFormat.SKILL_MD,
            category = SkillCategory.ML_QUANT,
            workflowStage = WorkflowStage.SIGNAL_ML,
            latencyImpactMs = 5,
            starsLabel = "11K",
            repoPath = "github.com/huggingface/skills",
            summary = "Dynamically weights cross-asset momentum and volume surges without offline notebook retraining.",
            capabilities = listOf("Factor Weighting", "Volume Surge Alpha", "Cross-Asset Rank"),
            skillDirective = "Score cross-asset relative strength using 24h volume-to-market-cap turnover ratios to prioritize liquid breakouts.",
            skillMarkdown = """
                ---
                name: autotrain-factor-rebalance
                source: github.com/huggingface/skills
                stage: SIGNAL_ML
                format: SKILL.md
                ---
                # AutoTrain Factor Rebalancer
                - Rank assets by volume/mcap velocity.
                - Down-weight low-liquidity wicks.
            """.trimIndent(),
            accentHex = 0xFFFFD21E
        ),
        AgentSkill(
            id = "nvidia_tensorrt_alpha",
            repoId = "nvidia_cuda_quant",
            provider = "NVIDIA",
            name = "TensorRT Microstructure Scanner",
            slug = "nvidia/tensorrt-microstructure",
            version = "v3.1.0",
            format = SkillFormat.SKILL_MD,
            category = SkillCategory.ML_QUANT,
            workflowStage = WorkflowStage.SIGNAL_ML,
            latencyImpactMs = 2,
            starsLabel = "4K",
            repoPath = "github.com/NVIDIA/skills",
            summary = "Detects intraday range expansion and volatility compression squeezes with GPU-accelerated inference patterns.",
            capabilities = listOf("Squeeze Detection", "Range Expansion", "Sub-3ms Scoring"),
            skillDirective = "Identify 24h range compression vs expansion breakouts and flag asymmetric squeeze setups.",
            skillMarkdown = """
                ---
                name: tensorrt-microstructure
                source: github.com/NVIDIA/skills
                stage: SIGNAL_ML
                format: SKILL.md
                ---
                # TensorRT Microstructure Scanner
                - Measure (high24h - low24h) / priceUsd compression.
                - Trigger breakout watch when price nears 24h extremes.
            """.trimIndent(),
            accentHex = 0xFF76B900
        ),

        // Stage 2: Risk & Quant
        AgentSkill(
            id = "anthropic_finance",
            repoId = "anthropic_finance",
            provider = "Anthropic",
            name = "Institutional Macro & R:R Specialist",
            slug = "anthropic/finance-rr-specialist",
            version = "v4.0.2",
            format = SkillFormat.SKILL_MD,
            category = SkillCategory.FINANCE,
            workflowStage = WorkflowStage.RISK_QUANT,
            latencyImpactMs = 3,
            starsLabel = "37K",
            repoPath = "github.com/anthropics/knowledge-work-plugins",
            summary = "Enforces 2:1+ reward-to-risk asymmetry, macro liquidity checks, and explicit trade invalidation levels.",
            capabilities = listOf("2:1+ R:R Gate", "Macro Liquidity", "Invalidation Levels"),
            skillDirective = "Evaluate macro liquidity, risk-reward asymmetry (minimum 2:1 R:R), drawdown limits, and institutional order-flow context.",
            skillMarkdown = """
                ---
                name: finance-rr-specialist
                source: github.com/anthropics/knowledge-work-plugins
                stage: RISK_QUANT
                format: SKILL.md
                ---
                # Institutional Macro & R:R Specialist
                - Enforce Reward:Risk >= 2.0 before BUY or SELL.
                - Reject setups with ambiguous invalidation price.
            """.trimIndent(),
            accentHex = 0xFFD97757
        ),
        AgentSkill(
            id = "nvidia_cuda_quant",
            repoId = "nvidia_cuda_quant",
            provider = "NVIDIA",
            name = "CUDA Monte Carlo Volatility Bands",
            slug = "nvidia/cuda-monte-carlo-bands",
            version = "v3.4.0",
            format = SkillFormat.SKILL_MD,
            category = SkillCategory.ML_QUANT,
            workflowStage = WorkflowStage.RISK_QUANT,
            latencyImpactMs = 2,
            starsLabel = "4K",
            repoPath = "github.com/NVIDIA/skills",
            summary = "Models intraday tail-risk paths to place ATR-calibrated stop-losses outside normal market noise.",
            capabilities = listOf("Monte Carlo VaR", "ATR Stop Sizing", "Slippage Guard"),
            skillDirective = "Run high-frequency Monte Carlo volatility bands, ATR-adjusted stop-loss bounds, and liquidity-aware slippage estimation.",
            skillMarkdown = """
                ---
                name: cuda-monte-carlo-bands
                source: github.com/NVIDIA/skills
                stage: RISK_QUANT
                format: SKILL.md
                ---
                # CUDA Monte Carlo Volatility Bands
                - Place stopLoss outside 1.5x intraday noise floor.
                - Scale position size inversely with 24h range width.
            """.trimIndent(),
            accentHex = 0xFF76B900
        ),
        AgentSkill(
            id = "anthropic_legal_compliance",
            repoId = "anthropic_finance",
            provider = "Anthropic",
            name = "Portfolio Drawdown Circuit Breaker",
            slug = "anthropic/drawdown-circuit-breaker",
            version = "v2.2.0",
            format = SkillFormat.SKILL_MD,
            category = SkillCategory.FINANCE,
            workflowStage = WorkflowStage.RISK_QUANT,
            latencyImpactMs = 2,
            starsLabel = "37K",
            repoPath = "github.com/anthropics/knowledge-work-plugins",
            summary = "Caps single-asset allocation per risk profile and halves sizing during high-volatility drawdowns.",
            capabilities = listOf("Drawdown Cap", "Exposure Limit", "Kelly Fraction"),
            skillDirective = "Strictly cap single-trade exposure under the user's RiskProfile limit and recommend HOLD if risk-reward is degraded.",
            skillMarkdown = """
                ---
                name: drawdown-circuit-breaker
                source: github.com/anthropics/knowledge-work-plugins
                stage: RISK_QUANT
                format: SKILL.md
                ---
                # Portfolio Drawdown Circuit Breaker
                - Never exceed RiskProfile maxPositionPct.
                - Default to HOLD when confidence < 62%.
            """.trimIndent(),
            accentHex = 0xFFD97757
        ),

        // Stage 3: Boss Orchestration
        AgentSkill(
            id = "aws_boss_orch",
            repoId = "aws_boss_orch",
            provider = "AWS",
            name = "CLI Boss Multi-Agent Consensus",
            slug = "awslabs/cli-boss-consensus",
            version = "v1.7.4",
            format = SkillFormat.HYBRID,
            category = SkillCategory.ORCHESTRATOR,
            workflowStage = WorkflowStage.ORCHESTRATION,
            latencyImpactMs = 3,
            starsLabel = "1.7K",
            repoPath = "github.com/awslabs/cli-agent-orchestrator",
            summary = "Supervises Claude, Codex, and quant sub-agents concurrently and synthesizes a unified AGENTS.md execution plan.",
            capabilities = listOf("Parallel Fan-Out", "Weighted Consensus", "AGENTS.md Compiler"),
            skillDirective = "Coordinate sub-agents concurrently, resolve conflicting bullish/bearish signals via weighted consensus, and emit deterministic order routing steps.",
            skillMarkdown = """
                ---
                name: cli-boss-consensus
                source: github.com/awslabs/cli-agent-orchestrator
                stage: ORCHESTRATION
                format: AGENTS.md / SKILL.md
                ---
                # CLI Boss Multi-Agent Consensus
                1. Dispatch ML, Risk, and Edge agents in parallel.
                2. Synthesize unified entry, target, and stop-loss.
                3. Compile portable AGENTS.md execution manifest.
            """.trimIndent(),
            accentHex = 0xFFFF9900
        ),
        AgentSkill(
            id = "openai_codex",
            repoId = "openai_codex",
            provider = "OpenAI",
            name = "Codex Webhook & Alert Router",
            slug = "openai/codex-webhook-router",
            version = "v2.1.0",
            format = SkillFormat.AGENTS_MD,
            category = SkillCategory.ORCHESTRATOR,
            workflowStage = WorkflowStage.ORCHESTRATION,
            latencyImpactMs = 3,
            starsLabel = "8K",
            repoPath = "github.com/openai/plugins",
            summary = "Formats synthesized signals into structured webhook triggers for Notion trade journals and alert channels.",
            capabilities = listOf("JSON Action Hooks", "Journal Sync", "Pre-Flight Check"),
            skillDirective = "Format execution triggers as webhook-ready Codex actions with clear pre-flight checklists and alert notifications.",
            skillMarkdown = """
                ---
                name: codex-webhook-router
                source: github.com/openai/plugins
                stage: ORCHESTRATION
                format: AGENTS.md
                ---
                # Codex Webhook & Alert Router
                - Emit structured pre-flight trade checklist.
                - Tag strategy for downstream journal hooks.
            """.trimIndent(),
            accentHex = 0xFF10A37F
        ),
        AgentSkill(
            id = "microsoft_azure",
            repoId = "microsoft_azure",
            provider = "Microsoft",
            name = "Azure Zero-Trust Execution Guard",
            slug = "microsoft/azure-zerotrust-guard",
            version = "v3.0.1",
            format = SkillFormat.AGENTS_MD,
            category = SkillCategory.ORCHESTRATOR,
            workflowStage = WorkflowStage.ORCHESTRATION,
            latencyImpactMs = 2,
            starsLabel = "3K",
            repoPath = "github.com/microsoft/skills",
            summary = "Applies enterprise AGENTS.md state-machine invariants, finite bounds validation, and deterministic fallback rules.",
            capabilities = listOf("Zero-Trust Bounds", "Fallback Policy", "State Invariants"),
            skillDirective = "Apply enterprise cloud fault-tolerance, zero-trust validation checks, and deterministic fallback rules across bot runs.",
            skillMarkdown = """
                ---
                name: azure-zerotrust-guard
                source: github.com/microsoft/skills
                stage: ORCHESTRATION
                format: AGENTS.md
                ---
                # Azure Zero-Trust Execution Guard
                - Verify entry, target, and stop are strictly positive.
                - Ensure deterministic fallback on partial telemetry.
            """.trimIndent(),
            accentHex = 0xFF0078D4
        ),

        // Stage 4: Edge Execution & Audit
        AgentSkill(
            id = "cloudflare_edge",
            repoId = "cloudflare_edge",
            provider = "Cloudflare",
            name = "Workers Sub-20ms Order Router",
            slug = "cloudflare/workers-edge-router",
            version = "v2.8.0",
            format = SkillFormat.SKILL_MD,
            category = SkillCategory.EDGE_CLOUD,
            workflowStage = WorkflowStage.EXECUTION_AUDIT,
            latencyImpactMs = 1,
            starsLabel = "3K",
            repoPath = "github.com/cloudflare/skills",
            summary = "Dispatches idempotent edge orders with circuit-breaker rate limits and sub-20ms regional routing.",
            capabilities = listOf("Sub-20ms Edge", "Idempotency Keys", "Circuit Breaker"),
            skillDirective = "Optimize execution routing for sub-20ms edge trigger latency, idempotent order keys, and circuit-breaker rate limits.",
            skillMarkdown = """
                ---
                name: workers-edge-router
                source: github.com/cloudflare/skills
                stage: EXECUTION_AUDIT
                format: SKILL.md
                ---
                # Workers Sub-20ms Order Router
                - Attach idempotency key per execution ticket.
                - Fail closed if market feed age > 60 seconds.
            """.trimIndent(),
            accentHex = 0xFFF38020
        ),
        AgentSkill(
            id = "anthropic_docs",
            repoId = "anthropic_docs",
            provider = "Anthropic",
            name = "Institutional Trade Audit Exporter",
            slug = "anthropic/audit-ledger-exporter",
            version = "v5.1.0",
            format = SkillFormat.SKILL_MD,
            category = SkillCategory.REPORTING,
            workflowStage = WorkflowStage.EXECUTION_AUDIT,
            latencyImpactMs = 2,
            starsLabel = "201K",
            repoPath = "github.com/anthropics/skills",
            summary = "Structures every trade thesis, entry/exit table, and skill provenance into audit-ready executive summaries.",
            capabilities = listOf("Thesis Summary", "Skill Provenance", "Ledger Formatting"),
            skillDirective = "Produce crisp, structured trade thesis documentation, tabular entry/exit audit trails, and compliance-ready post-trade summaries.",
            skillMarkdown = """
                ---
                name: audit-ledger-exporter
                source: github.com/anthropics/skills
                stage: EXECUTION_AUDIT
                format: SKILL.md
                ---
                # Institutional Trade Audit Exporter
                - Record exact entry, target, stop, and sizing.
                - Preserve full skill provenance in trade ledger.
            """.trimIndent(),
            accentHex = 0xFFE89B7E
        ),
        AgentSkill(
            id = "vercel_ui",
            repoId = "vercel_ui",
            provider = "Vercel",
            name = "Telemetry Precision & State Auditor",
            slug = "vercel/telemetry-state-auditor",
            version = "v3.2.0",
            format = SkillFormat.SKILL_MD,
            category = SkillCategory.REPORTING,
            workflowStage = WorkflowStage.EXECUTION_AUDIT,
            latencyImpactMs = 1,
            starsLabel = "35K",
            repoPath = "github.com/vercel-labs/agent-skills",
            summary = "Audits numeric precision, finite ratios, and crisp mobile terminal summaries with zero stale telemetry.",
            capabilities = listOf("Precision Audit", "Stale Data Guard", "Glanceable Copy"),
            skillDirective = "Validate numerical precision, eliminate stale UI state assertions, and summarize key risk metrics cleanly for mobile glanceability.",
            skillMarkdown = """
                ---
                name: telemetry-state-auditor
                source: github.com/vercel-labs/agent-skills
                stage: EXECUTION_AUDIT
                format: SKILL.md
                ---
                # Telemetry Precision & State Auditor
                - Enforce finite USD precision on all targets.
                - Keep terminal rationale sharp and scannable.
            """.trimIndent(),
            accentHex = 0xFF00E5FF
        )
    )

    private val skillMap: Map<String, AgentSkill> by lazy { allSkills.associateBy { it.id } }
    private val repoMap: Map<String, AgentSkillRepo> by lazy { allRepos.associateBy { it.id } }

    fun skillById(id: String): AgentSkill? = skillMap[id]

    fun skillsByIds(ids: List<String>): List<AgentSkill> = ids.mapNotNull { skillMap[it] }

    fun skillsForRepo(repoId: String): List<AgentSkill> = allSkills.filter { it.repoId == repoId }

    fun byIds(ids: List<String>): List<AgentSkillRepo> {
        val directRepos = ids.mapNotNull { repoMap[it] }
        if (directRepos.isNotEmpty() && directRepos.size == ids.size) return directRepos
        val resolvedRepoIds = ids.mapNotNull { id ->
            skillMap[id]?.repoId ?: repoMap[id]?.id
        }.distinct()
        return resolvedRepoIds.mapNotNull { repoMap[it] }
    }

    fun buildIntegratedWorkflow(botName: String, activeSkillIds: List<String>): IntegratedWorkflow {
        val resolved = skillsByIds(activeSkillIds)
        val stageSnapshots = WorkflowStage.entries.map { stage ->
            WorkflowStageSnapshot(
                stage = stage,
                activeSkills = resolved.filter { it.workflowStage == stage }
            )
        }
        val latency = (6 + resolved.sumOf { it.latencyImpactMs }).coerceAtMost(45)
        val covered = stageSnapshots.count { it.isCovered }
        return IntegratedWorkflow(
            botName = botName.ifBlank { "Supersonic Alpha" },
            syncedSkills = resolved,
            stages = stageSnapshots,
            estimatedLatencyMs = latency,
            coveredStageCount = covered
        )
    }

    fun buildComboSummary(ids: List<String>): String {
        val providers = skillsByIds(ids).map { it.provider }.distinct()
            .ifEmpty { byIds(ids).map { it.provider }.distinct() }
        return if (providers.isEmpty()) {
            "Default Quant Stack"
        } else {
            providers.joinToString(" + ").take(235)
        }
    }
}
