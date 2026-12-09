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
        ),
        AgentSkillRepo(
            id = "claude_mem",
            provider = "Claude-Mem",
            repoTitle = "Claude Persistent Memory",
            repoPath = "github.com/thedotmack/claude-mem",
            starsLabel = "Community",
            skillCountLabel = "Session Memory",
            category = SkillCategory.ORCHESTRATOR,
            tagline = "Captures episodic agent sessions, observations, and strategy post-mortems across runs.",
            skillDirective = "Persist trading theses, failure post-mortems, and regime observations across sessions for continuous bot recall.",
            skillMarkdownPreview = """
                ---
                name: claude-mem-episodic-recall
                format: SKILL.md
                role: cross-session-memory
                ---
                # Claude-Mem Session Hooks
                - Capture thesis outcome & EVT regime context.
                - Surface past slippage/loss lessons pre-trade.
            """.trimIndent(),
            accentHex = 0xFFA855F7
        ),
        AgentSkillRepo(
            id = "google_skills",
            provider = "Google",
            repoTitle = "Google Agent Skills",
            repoPath = "github.com/google/skills",
            starsLabel = "Official",
            skillCountLabel = "Structured Tools",
            category = SkillCategory.ORCHESTRATOR,
            tagline = "Portable SKILL.md tool definitions, grounded search, and multimodal workspace specs.",
            skillDirective = "Use grounded structured schemas, zero-hallucination citations, and clean tool boundaries.",
            skillMarkdownPreview = """
                ---
                name: google-grounded-skills
                format: SKILL.md
                role: grounded-tool-executor
                ---
                # Google Skills Protocol
                - Ground every claim in telemetry or raw/ docs.
                - Enforce strict JSON Schema contracts.
            """.trimIndent(),
            accentHex = 0xFF4285F4
        ),
        AgentSkillRepo(
            id = "t3code",
            provider = "Ping.gg",
            repoTitle = "T3 Code Agent CLI",
            repoPath = "github.com/pingdotgg/t3code",
            starsLabel = "Open Source",
            skillCountLabel = "Fast Coding",
            category = SkillCategory.EDGE_CLOUD,
            tagline = "Minimalist, razor-fast terminal agent harness for shipping trading scripts & hooks.",
            skillDirective = "Generate ultra-clean Kotlin/TypeScript execution hooks with zero boilerplate and deterministic error handling.",
            skillMarkdownPreview = """
                ---
                name: pingdotgg-t3code-harness
                format: AGENTS.md
                role: fast-code-builder
                ---
                # T3Code Rapid Harness
                - Emit compact, type-safe execution specs.
                - Verify bounds before dispatching scripts.
            """.trimIndent(),
            accentHex = 0xFFEC4899
        ),
        AgentSkillRepo(
            id = "trading_agents_repo",
            provider = "TauricResearch",
            repoTitle = "TradingAgents",
            repoPath = "github.com/TauricResearch/TradingAgents",
            starsLabel = "124K",
            skillCountLabel = "Multi-Agent Desk",
            category = SkillCategory.FINANCE,
            tagline = "Full institutional firm simulation: Analyst, Bull/Bear Debate, Trader & Risk Team.",
            skillDirective = "Run structured Bull vs Bear thesis debate before approving directional paper trades.",
            skillMarkdownPreview = """
                ---
                name: trading-agents-debate
                format: AGENTS.md
                role: multi-agent-firm
                ---
                # Bull vs Bear Debate Protocol
                - Require counter-thesis stress test pre-entry.
            """.trimIndent(),
            accentHex = 0xFF00E5FF
        ),
        AgentSkillRepo(
            id = "nofx_guard",
            provider = "NOFX",
            repoTitle = "NOFX 3-Strike Safety Engine",
            repoPath = "github.com/NoFxAiOS/nofx",
            starsLabel = "11K",
            skillCountLabel = "3-Strike Guard",
            category = SkillCategory.EDGE_CLOUD,
            tagline = "Open-source autonomous execution with 3-strike losing streak kill switch.",
            skillDirective = "Monitor consecutive losing trades; pause high-conviction leverage after 3 strikes until human review.",
            skillMarkdownPreview = """
                ---
                name: nofx-three-strike-guard
                format: SKILL.md
                role: drawdown-killswitch
                ---
                # 3-Strike Kill Switch
                - Count consecutive closed losses.
                - Pause auto-sizing at strike == 3.
            """.trimIndent(),
            accentHex = 0xFFFF5252
        ),
        AgentSkillRepo(
            id = "hypergrok_desk",
            provider = "HyperGrok",
            repoTitle = "HyperGrok 7-Agent Desk",
            repoPath = "github.com/HyperGrok/hypergrok",
            starsLabel = "300",
            skillCountLabel = "7-Agent Perps",
            category = SkillCategory.ORCHESTRATOR,
            tagline = "7-agent Hyperliquid trading desk with explicit human approval gate before commit.",
            skillDirective = "Enforce human-in-the-loop order confirmation and explicit leverage/liquidation sanity checks.",
            skillMarkdownPreview = """
                ---
                name: hypergrok-approval-gate
                format: AGENTS.md
                role: human-gated-desk
                ---
                # HyperGrok Approval Gate
                - Require explicit trader confirmation on tail plays.
            """.trimIndent(),
            accentHex = 0xFFFFB020
        ),
        AgentSkillRepo(
            id = "polymarket_evt",
            provider = "Polymarket",
            repoTitle = "Polymarket Agents + EVT",
            repoPath = "github.com/Polymarket/agents",
            starsLabel = "3.8K",
            skillCountLabel = "Binary Tail Edge",
            category = SkillCategory.ML_QUANT,
            tagline = "Autonomous prediction market edge detection combining GPD tail math and implied odds.",
            skillDirective = "Evaluate GPD tail exceedance P(M > x) vs market-implied odds after fees before allocating.",
            skillMarkdownPreview = """
                ---
                name: polymarket-evt-edge
                format: SKILL.md
                role: tail-probability-arb
                ---
                # EVT / GPD Tail Arb
                - Compute r = ln(S_target / S_0).
                - Trade only when Net Edge >= +2.5%.
            """.trimIndent(),
            accentHex = 0xFF00E676
        ),
        AgentSkillRepo(
            id = "kronos_quant",
            provider = "Kronos",
            repoTitle = "Kronos Foundation Candles",
            repoPath = "github.com/shiyu-coder/Kronos",
            starsLabel = "AAAI 2026",
            skillCountLabel = "K-Line Model",
            category = SkillCategory.ML_QUANT,
            tagline = "Open K-line foundation model alongside Freqtrade (50K★), NautilusTrader (31K★) & Hummingbot MCP.",
            skillDirective = "Extract multi-horizon candle volatility regimes and feed fat-tail thresholds into risk sizing.",
            skillMarkdownPreview = """
                ---
                name: kronos-kline-forecaster
                format: SKILL.md
                role: candle-foundation-model
                ---
                # Kronos K-Line Forecasting
                - Estimate fat-tail volatility clusters from price series.
            """.trimIndent(),
            accentHex = 0xFF38BDF8
        ),
        AgentSkillRepo(
            id = "blockworks_claude_plugin",
            provider = "Blockworks",
            repoTitle = "Blockworks Assets & MCP Plugin",
            repoPath = "github.com/Blockworks-Projects/claude-plugin",
            starsLabel = "Official",
            skillCountLabel = "40K+ Assets",
            category = SkillCategory.FINANCE,
            tagline = "Institutional crypto assets, protocol revenue, token unlocks, and Blockworks Research MCP.",
            skillDirective = "Cross-check TVL, sector classification, market-cap-to-TVL valuation, and Blockworks macro catalysts before sizing.",
            skillMarkdownPreview = """
                ---
                name: blockworks-assets-mcp
                format: SKILL.md / MCP
                role: institutional-asset-research
                ---
                # Blockworks Assets & Fundamentals
                - Query sector TVL, MCap/TVL valuation & chain dispersion.
                - Track DeFi revenue, RWA traction & token unlock overhangs.
            """.trimIndent(),
            accentHex = 0xFFEAB308
        ),
        AgentSkillRepo(
            id = "blockworks_bwr_plots",
            provider = "Blockworks",
            repoTitle = "Blockworks Research Plots (bwr-plots)",
            repoPath = "github.com/Blockworks-Projects/bwr-plots",
            starsLabel = "Open Source",
            skillCountLabel = "BWR Charts",
            category = SkillCategory.REPORTING,
            tagline = "Canonical Blockworks Research chart & institutional financial table telemetry engine.",
            skillDirective = "Format treasury snapshots, TVL breakdowns, and asset risk tables with crisp institutional rigor.",
            skillMarkdownPreview = """
                ---
                name: blockworks-bwr-plots
                format: SKILL.md
                role: research-chart-packager
                ---
                # BWR Plots Telemetry
                - Render structured asset valuation & sector allocation tables.
                - Highlight outlier MCap/TVL ratios & fee momentum.
            """.trimIndent(),
            accentHex = 0xFFF59E0B
        ),
        AgentSkillRepo(
            id = "blockworks_api_docs",
            provider = "Blockworks",
            repoTitle = "Blockworks Unified API Docs",
            repoPath = "github.com/Blockworks-Projects/api-docs",
            starsLabel = "Unified API",
            skillCountLabel = "api.blockworks.com",
            category = SkillCategory.FINANCE,
            tagline = "Unified schema across 40,000+ crypto assets, 200+ DeFi protocols, RWAs & market mindshare.",
            skillDirective = "Standardize multi-chain asset IDs, spot/perp venue spreads, and protocol financial metrics.",
            skillMarkdownPreview = """
                ---
                name: blockworks-unified-api
                format: AGENTS.md
                role: schema-standardizer
                ---
                # Blockworks Unified Assets Schema
                - Map `/v1/assets` sector, TVL, MCap & chain footprint.
            """.trimIndent(),
            accentHex = 0xFFFBBF24
        ),
        AgentSkillRepo(
            id = "aegis_security_grid",
            provider = "Aegis",
            repoTitle = "Aegis Identity & Supervision Grid",
            repoPath = "github.com/jurgen-paul/Aegis-Secure-Identity-Supervision-Gri",
            starsLabel = "Security",
            skillCountLabel = "Zero-Trust Layer",
            category = SkillCategory.EDGE_CLOUD,
            tagline = "Zero-trust identity attestation, prompt firewall, 3-strike supervision, and non-custodial wallet guard.",
            skillDirective = "Enforce zero-trust identity binding, block prompt-injection or key leaks, and supervise position/payout bounds before commit.",
            skillMarkdownPreview = """
                ---
                name: aegis-secure-identity-supervision-grid
                source: github.com/jurgen-paul/Aegis-Secure-Identity-Supervision-Gri
                format: SKILL.md + AGENTS.md
                role: zero-trust-security-layer
                ---
                # Aegis Supervision Invariants
                1. Attest Google Auth UID + App Check hardware/debug posture.
                2. Firewall Boss AI directives & raw notes for injections/secrets.
                3. Gate orders against 3-strike kill switch & non-custodial wallet bounds.
            """.trimIndent(),
            accentHex = 0xFF10B981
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
        ),
        AgentSkill(
            id = "polymarket_evt",
            repoId = "polymarket_evt",
            provider = "Polymarket",
            name = "Hypersonic EVT / GPD Tail Edge Scanner",
            slug = "polymarket/evt-gpd-edge-scanner",
            version = "v2.0.0",
            format = SkillFormat.SKILL_MD,
            category = SkillCategory.ML_QUANT,
            workflowStage = WorkflowStage.SIGNAL_ML,
            latencyImpactMs = 3,
            starsLabel = "3.8K",
            repoPath = "github.com/Polymarket/agents",
            summary = "Computes Peaks-Over-Threshold GPD exceedance P(M > x) from log returns r=ln(S_t/S_0) without Gaussian assumptions.",
            capabilities = listOf("EVT Log-Returns", "GPD Fat Tail", "Fee-Adjusted Edge"),
            skillDirective = "Compare GPD tail exceedance P(M > x) = p_u * [1 + xi*(x-u)/beta]^(-1/xi) against implied market odds and flag positive edge.",
            skillMarkdown = """
                ---
                name: evt-gpd-edge-scanner
                source: github.com/Polymarket/agents
                stage: SIGNAL_ML
                format: SKILL.md
                ---
                # Hypersonic EVT / GPD Tail Scanner
                - Split upper/lower tail log returns r = ln(S_t / S_0).
                - Require Net Edge >= +2.5% above fees before signal.
            """.trimIndent(),
            accentHex = 0xFF00E676
        ),
        AgentSkill(
            id = "kronos_quant",
            repoId = "kronos_quant",
            provider = "Kronos",
            name = "Kronos K-Line Volatility Tokenizer",
            slug = "kronos/kline-volatility-model",
            version = "v1.4.0",
            format = SkillFormat.SKILL_MD,
            category = SkillCategory.ML_QUANT,
            workflowStage = WorkflowStage.SIGNAL_ML,
            latencyImpactMs = 4,
            starsLabel = "AAAI 2026",
            repoPath = "github.com/shiyu-coder/Kronos",
            summary = "Foundation candlestick model projecting upper/lower volatility expansion clusters into EVT thresholds.",
            capabilities = listOf("K-Line Tokens", "Tail Cluster", "Volatility Regime"),
            skillDirective = "Tokenize recent OHLC sparkline clusters to calibrate EVT threshold u and breakout target dispersion.",
            skillMarkdown = """
                ---
                name: kronos-kline-volatility
                source: github.com/shiyu-coder/Kronos
                stage: SIGNAL_ML
                format: SKILL.md
                ---
                # Kronos K-Line Volatility Tokenizer
                - Calibrate tail threshold u from 7d clustered volatility.
            """.trimIndent(),
            accentHex = 0xFF38BDF8
        ),
        AgentSkill(
            id = "trading_agents_debate",
            repoId = "trading_agents_repo",
            provider = "TauricResearch",
            name = "TradingAgents Bull / Bear Debate",
            slug = "tauric/bull-bear-committee",
            version = "v3.0.0",
            format = SkillFormat.AGENTS_MD,
            category = SkillCategory.FINANCE,
            workflowStage = WorkflowStage.RISK_QUANT,
            latencyImpactMs = 4,
            starsLabel = "124K",
            repoPath = "github.com/TauricResearch/TradingAgents",
            summary = "Runs adversarial Bull vs Bear research debate before Risk Committee approves position sizing.",
            capabilities = listOf("Bull/Bear Debate", "Adversarial Risk", "Thesis Gate"),
            skillDirective = "Explicitly weigh both the Bull catalyst and Bear invalidation case before sizing.",
            skillMarkdown = """
                ---
                name: tradingagents-bull-bear-committee
                source: github.com/TauricResearch/TradingAgents
                stage: RISK_QUANT
                format: AGENTS.md
                ---
                # TradingAgents Bull / Bear Committee
                - Include strongest Bear counter-argument in rationale.
            """.trimIndent(),
            accentHex = 0xFF00E5FF
        ),
        AgentSkill(
            id = "nofx_three_strike",
            repoId = "nofx_guard",
            provider = "NOFX",
            name = "NOFX 3-Strike Drawdown Kill Switch",
            slug = "nofx/three-strike-killswitch",
            version = "v1.8.0",
            format = SkillFormat.SKILL_MD,
            category = SkillCategory.EDGE_CLOUD,
            workflowStage = WorkflowStage.RISK_QUANT,
            latencyImpactMs = 1,
            starsLabel = "11K",
            repoPath = "github.com/NoFxAiOS/nofx",
            summary = "Automatically halts high-leverage auto-execution after 3 consecutive closed losing trades.",
            capabilities = listOf("3-Strike Halt", "Streak Monitor", "Loss Cap"),
            skillDirective = "Enforce conservative sizing or HOLD if recent trade streak shows 3 consecutive realized losses.",
            skillMarkdown = """
                ---
                name: nofx-three-strike-killswitch
                source: github.com/NoFxAiOS/nofx
                stage: RISK_QUANT
                format: SKILL.md
                ---
                # NOFX 3-Strike Kill Switch
                - Count consecutive closed losses.
                - Require manual trader unlock at strike >= 3.
            """.trimIndent(),
            accentHex = 0xFFFF5252
        ),
        AgentSkill(
            id = "claude_mem",
            repoId = "claude_mem",
            provider = "Claude-Mem",
            name = "Claude-Mem Persistent Strategy Recall",
            slug = "thedotmack/claude-mem-recall",
            version = "v1.3.0",
            format = SkillFormat.SKILL_MD,
            category = SkillCategory.ORCHESTRATOR,
            workflowStage = WorkflowStage.ORCHESTRATION,
            latencyImpactMs = 2,
            starsLabel = "Open Source",
            repoPath = "github.com/thedotmack/claude-mem",
            summary = "Retains episodic trade lessons, winning skill mixes, and regime memory across bot sessions.",
            capabilities = listOf("Episodic Memory", "Post-Mortem Sync", "Wiki Hook"),
            skillDirective = "Reference prior regime lessons and [[wikilink]] institutional knowledge before emitting signal.",
            skillMarkdown = """
                ---
                name: claude-mem-recall
                source: github.com/thedotmack/claude-mem
                stage: ORCHESTRATION
                format: SKILL.md
                ---
                # Claude-Mem Persistent Recall
                - Capture trade rationale + EVT tail state into wiki/.
            """.trimIndent(),
            accentHex = 0xFFA855F7
        ),
        AgentSkill(
            id = "google_skills",
            repoId = "google_skills",
            provider = "Google",
            name = "Google Grounded Agent Primitives",
            slug = "google/grounded-skill-core",
            version = "v2.5.0",
            format = SkillFormat.SKILL_MD,
            category = SkillCategory.ORCHESTRATOR,
            workflowStage = WorkflowStage.ORCHESTRATION,
            latencyImpactMs = 2,
            starsLabel = "Official",
            repoPath = "github.com/google/skills",
            summary = "Official Google skill definitions enforcing source grounding, schema fidelity, and honest unknowns.",
            capabilities = listOf("Grounded Citations", "Schema Strict", "No Hallucination"),
            skillDirective = "Cite only verified live telemetry and wiki/ facts; emit HOLD if conviction lacks grounded evidence.",
            skillMarkdown = """
                ---
                name: google-grounded-skill-core
                source: github.com/google/skills
                stage: ORCHESTRATION
                format: SKILL.md
                ---
                # Google Grounded Primitives
                - Cite telemetry & raw/ evidence only; never invent figures.
            """.trimIndent(),
            accentHex = 0xFF4285F4
        ),
        AgentSkill(
            id = "hypergrok_approval",
            repoId = "hypergrok_desk",
            provider = "HyperGrok",
            name = "HyperGrok 7-Agent Human Approval",
            slug = "hypergrok/human-approval-gate",
            version = "v1.1.0",
            format = SkillFormat.AGENTS_MD,
            category = SkillCategory.ORCHESTRATOR,
            workflowStage = WorkflowStage.ORCHESTRATION,
            latencyImpactMs = 2,
            starsLabel = "300",
            repoPath = "github.com/HyperGrok/hypergrok",
            summary = "Coordinates 7 specialist trading agents with explicit human approval prior to execution.",
            capabilities = listOf("7-Agent Desk", "Human Sign-Off", "Liquidation Check"),
            skillDirective = "Present clear entry, target, and stop-loss parameters for trader sign-off prior to order dispatch.",
            skillMarkdown = """
                ---
                name: hypergrok-human-approval-gate
                source: github.com/HyperGrok/hypergrok
                stage: ORCHESTRATION
                format: AGENTS.md
                ---
                # HyperGrok Human Approval Gate
                - Require explicit confirmation on aggressive allocations.
            """.trimIndent(),
            accentHex = 0xFFFFB020
        ),
        AgentSkill(
            id = "t3code_harness",
            repoId = "t3code",
            provider = "Ping.gg",
            name = "T3Code Supersonic Hook Compiler",
            slug = "pingdotgg/t3code-hook-compiler",
            version = "v1.6.0",
            format = SkillFormat.AGENTS_MD,
            category = SkillCategory.EDGE_CLOUD,
            workflowStage = WorkflowStage.EXECUTION_AUDIT,
            latencyImpactMs = 1,
            starsLabel = "Open Source",
            repoPath = "github.com/pingdotgg/t3code",
            summary = "Compiles ultra-compact deterministic execution webhooks alongside Freqtrade & Hummingbot MCP specs.",
            capabilities = listOf("Fast Harness", "Hummingbot MCP", "Zero Boilerplate"),
            skillDirective = "Emit razor-clean, deterministic AGENTS.md execution hooks with zero redundant fluff.",
            skillMarkdown = """
                ---
                name: t3code-hook-compiler
                source: github.com/pingdotgg/t3code
                stage: EXECUTION_AUDIT
                format: AGENTS.md
                ---
                # T3Code Supersonic Hook Compiler
                - Compile concise executable AGENTS.md spec (<15 lines).
            """.trimIndent(),
            accentHex = 0xFFEC4899
        ),
        AgentSkill(
            id = "blockworks_assets_intel",
            repoId = "blockworks_claude_plugin",
            provider = "Blockworks",
            name = "Blockworks Assets & Fundamentals MCP",
            slug = "blockworks/assets-fundamentals-mcp",
            version = "v2.3.0",
            format = SkillFormat.SKILL_MD,
            category = SkillCategory.FINANCE,
            workflowStage = WorkflowStage.SIGNAL_ML,
            latencyImpactMs = 3,
            starsLabel = "Official",
            repoPath = "github.com/Blockworks-Projects/claude-plugin",
            summary = "Streams institutional crypto asset fundamentals, sector TVL, MCap/TVL ratios, and Blockworks Research catalysts.",
            capabilities = listOf("40K+ Assets", "TVL / MCap Alpha", "Research Briefs"),
            skillDirective = "Verify underlying protocol TVL momentum, MCap/TVL valuation ratio, and Blockworks Research headline sentiment.",
            skillMarkdown = """
                ---
                name: blockworks-assets-fundamentals
                source: github.com/Blockworks-Projects/claude-plugin
                stage: SIGNAL_ML
                format: SKILL.md
                ---
                # Blockworks Assets & Fundamentals MCP
                - Audit sector TVL (Lending, DEX, Liquid Staking, RWA).
                - Flag assets where MCap/TVL < 1.2 with positive 7d flow.
            """.trimIndent(),
            accentHex = 0xFFEAB308
        ),
        AgentSkill(
            id = "blockworks_bwr_tables",
            repoId = "blockworks_bwr_plots",
            provider = "Blockworks",
            name = "Blockworks Research Table & Chart Spec",
            slug = "blockworks/bwr-plots-telemetry",
            version = "v1.5.0",
            format = SkillFormat.SKILL_MD,
            category = SkillCategory.REPORTING,
            workflowStage = WorkflowStage.EXECUTION_AUDIT,
            latencyImpactMs = 2,
            starsLabel = "BWR",
            repoPath = "github.com/Blockworks-Projects/bwr-plots",
            summary = "Structures treasury metrics, multi-chain asset comparisons, and post-trade fundamentals in BWR institutional style.",
            capabilities = listOf("BWR Tables", "Treasury Audit", "Sector Comp"),
            skillDirective = "Include concise fundamental comps (TVL, Sector, Chain footprint) in every post-trade rationale.",
            skillMarkdown = """
                ---
                name: blockworks-bwr-plots-telemetry
                source: github.com/Blockworks-Projects/bwr-plots
                stage: EXECUTION_AUDIT
                format: SKILL.md
                ---
                # BWR Plots & Treasury Audit
                - Compare target asset against sector TVL & chain peers.
            """.trimIndent(),
            accentHex = 0xFFF59E0B
        ),
        AgentSkill(
            id = "aegis_identity_guard",
            repoId = "aegis_security_grid",
            provider = "Aegis",
            name = "Aegis Identity & Supervision Guard",
            slug = "aegis/identity-supervision-grid",
            version = "v1.0.0",
            format = SkillFormat.HYBRID,
            category = SkillCategory.EDGE_CLOUD,
            workflowStage = WorkflowStage.EXECUTION_AUDIT,
            latencyImpactMs = 2,
            starsLabel = "Security",
            repoPath = "github.com/jurgen-paul/Aegis-Secure-Identity-Supervision-Gri",
            summary = "Runs real-time UID/App Check attestation, prompt-injection firewalling, and non-custodial payout supervision across all agents.",
            capabilities = listOf("Identity Mesh", "Prompt Firewall", "3-Strike Supervision"),
            skillDirective = "Attest trader identity, filter prompt injections/secret leaks, and enforce hard exposure + payout guardrails.",
            skillMarkdown = """
                ---
                name: aegis-identity-supervision-guard
                source: github.com/jurgen-paul/Aegis-Secure-Identity-Supervision-Gri
                stage: EXECUTION_AUDIT
                format: SKILL.md + AGENTS.md
                ---
                # Aegis Identity & Supervision Guard
                - Verify authenticated UID + App Check token before mutations.
                - Scan Boss AI directives for jailbreak or private-key leakage.
                - Enforce NOFX 3-strike kill switch & non-custodial Coinbase Wallet checks.
            """.trimIndent(),
            accentHex = 0xFF10B981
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
