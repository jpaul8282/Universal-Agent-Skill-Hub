package com.example.data.wiki

data class WikiRawSource(
    val filename: String,
    val title: String,
    val content: String
)

data class WikiPage(
    val slug: String,
    val title: String,
    val oneLineSummary: String,
    val bodyMarkdown: String,
    val citedRawFiles: List<String>,
    val linkedSlugs: List<String>
)

data class WikiLogEntry(
    val timestamp: String,
    val action: String,
    val target: String,
    val detail: String
)

data class WikiLintIssue(
    val severity: String,
    val pageSlug: String,
    val description: String
)

data class WikiQueryResult(
    val answer: String,
    val usedPages: List<WikiPage>,
    val canPromoteToPage: Boolean,
    val suggestedSlug: String
)

object KarpathyWikiEngine {

    const val CLAUDE_MD_RULES: String = """# CLAUDE.md — Karpathy LLM Wiki Rules (<40 lines)
1. raw/ is strictly READ-ONLY forever; never edit or delete files in raw/.
2. Write every knowledge page in wiki/ with lowercase-hyphen filenames (e.g. evt-gpd-tail-risk.md), one topic per page.
3. Always [[wikilink]] people, projects, repos, and core ideas.
4. Cite the exact raw/ source filename for every factual claim.
5. Keep wiki/index.md with exactly one line per page and wiki/log.md with one line per change.
6. INGEST: Read raw/ drop, extract 3 key takeaways, update every wiki/ page touched, append log.
7. QUERY: Search wiki/ first and answer citing used pages; promote high-signal answers to wiki/.
8. LINT: Report contradictions, stale claims, and orphan pages ONLY — change nothing.
9. HONESTY: If wiki/ does not know, state it plainly. Never invent a source."""

    val seedRawSources: List<WikiRawSource> = listOf(
        WikiRawSource(
            filename = "raw/hypersonic-evt-gpd-spec.md",
            title = "Hypersonic EVT & Generalized Pareto Distribution Spec",
            content = "Models fat-tailed crypto and prediction market moves via log returns r = ln(S_t / S_0), separating upper and lower tails above threshold u and fitting GPD exceedance P(M > x) ~= p_u * [1 + xi*(x-u)/beta]^(-1/xi) to uncover mispriced tail odds minus fees."
        ),
        WikiRawSource(
            filename = "raw/agent-skill-ecosystems.md",
            title = "Open-Source SKILL.md & Agent Ecosystems",
            content = "Portable SKILL.md and AGENTS.md repositories across Anthropic, OpenAI, NVIDIA, Hugging Face, Cloudflare, Vercel, AWS, Microsoft, plus google/skills, thedotmack/claude-mem persistent memory, and pingdotgg/t3code fast coding agents."
        ),
        WikiRawSource(
            filename = "raw/second-brain-layers.md",
            title = "9 Concepts Behind Every Second Brain (3 Layers)",
            content = "Layer 1 (Get It In): docling, chonkie, FlagEmbedding. Layer 2 (Find It): qmd, graphiti, rerankers. Layer 3 (Remember + Trust): mem0, ragas, ollama local inference."
        ),
        WikiRawSource(
            filename = "raw/quant-desk-playbooks.md",
            title = "10-Repo Quant Stack & Safety Architecture",
            content = "Combines TradingAgents bull/bear debate, NOFX 3-strike loss kill switch, HyperGrok 7-agent human approval gate, Polymarket Agents edge scanning, NautilusTrader, Freqtrade, Hummingbot MCP, and Kronos K-line forecasting."
        ),
        WikiRawSource(
            filename = "raw/blockworks-assets-ecosystem.md",
            title = "Blockworks Unified Assets, BWR Plots & MCP Research Spec",
            content = "Blockworks-Projects ships claude-plugin MCP, bwr-plots branded institutional charting, and api-docs for /v1/assets covering 40,000+ assets, DeFi protocol TVL, MCap/TVL valuation, token unlocks, RWA traction, and live research feeds (blockworks.com/feed/)."
        )
    )

    val seedWikiPages: List<WikiPage> = listOf(
        WikiPage(
            slug = "evt-gpd-tail-risk",
            title = "EVT & Generalized Pareto Tail Risk",
            oneLineSummary = "Models extreme asset moves with log returns r=ln(S_t/S_0) and GPD exceedance above threshold u.",
            bodyMarkdown = """
                # EVT & Generalized Pareto Tail Risk
                Replaces Gaussian normality assumptions with Peaks-Over-Threshold tail modeling (`[[quant-trading-stack]]`).
                - Directional log returns: `r = ln(S_t / S_0)`, split into upper breakout tail and lower crash tail.
                - Tail formula: `P(M > x) ~= p_u * [1 + xi * (x - u) / beta]^(-1 / xi)`.
                - Compared against implied odds in `[[polymarket-edge-scanner]]` after fees and fed to `[[claude-mem-and-t3code]]` memory.
                
                **Source:** `raw/hypersonic-evt-gpd-spec.md`
            """.trimIndent(),
            citedRawFiles = listOf("raw/hypersonic-evt-gpd-spec.md"),
            linkedSlugs = listOf("quant-trading-stack", "karpathy-llm-wiki")
        ),
        WikiPage(
            slug = "agent-skill-registry",
            title = "Portable SKILL.md & Google/Claude-Mem Stack",
            oneLineSummary = "Unifies 1,200+ SKILL.md skills with google/skills, claude-mem, and t3code.",
            bodyMarkdown = """
                # Portable SKILL.md & Google/Claude-Mem Stack
                Combines 9 core enterprise repos plus `[[claude-mem-and-t3code]]` and `[[second-brain-stack]]`.
                - `github.com/google/skills`: Google official agent skill templates and tool protocols.
                - `github.com/thedotmack/claude-mem`: Persistent episodic memory capture across agent sessions.
                - `github.com/pingdotgg/t3code`: Minimalist rapid coding & agent workspace tooling.
                
                **Source:** `raw/agent-skill-ecosystems.md`
            """.trimIndent(),
            citedRawFiles = listOf("raw/agent-skill-ecosystems.md"),
            linkedSlugs = listOf("claude-mem-and-t3code", "second-brain-stack")
        ),
        WikiPage(
            slug = "second-brain-stack",
            title = "Three-Layer Second Brain Stack",
            oneLineSummary = "9 open-source repos across Ingestion, Hybrid/Graph Retrieval, and Memory/Evals/Local.",
            bodyMarkdown = """
                # Three-Layer Second Brain Stack
                Organized across 3 architectural layers complementing `[[karpathy-llm-wiki]]`:
                1. **Get It In:** `docling` (parsing), `chonkie` (chunking), `FlagEmbedding` (BGE vectors).
                2. **Find It:** `qmd` (hybrid search), `graphiti` (temporal knowledge graph), `rerankers`.
                3. **Remember + Trust:** `mem0` (memory), `ragas` (grounded evals), `ollama` (local GGUF runtime).
                
                **Source:** `raw/second-brain-layers.md`
            """.trimIndent(),
            citedRawFiles = listOf("raw/second-brain-layers.md"),
            linkedSlugs = listOf("karpathy-llm-wiki", "agent-skill-registry")
        ),
        WikiPage(
            slug = "quant-trading-stack",
            title = "10-Repo Quant Desk & Safety Guardrails",
            oneLineSummary = "Multi-agent debate (TradingAgents), NOFX 3-strike kill switch, HyperGrok approval, and Kronos.",
            bodyMarkdown = """
                # 10-Repo Quant Desk & Safety Guardrails
                Integrates `[[evt-gpd-tail-risk]]` with battle-tested execution safeguards:
                - `NOFX`: 3-strike consecutive-loss kill switch halts aggressive sizing.
                - `HyperGrok`: 7-agent derivatives desk with explicit human approval gate.
                - `TradingAgents` & `ai-hedge-fund`: Bull/Bear thesis debate before order commit.
                - `Kronos` + `NautilusTrader` + `Freqtrade` + `Hummingbot MCP`.
                
                **Source:** `raw/quant-desk-playbooks.md`
            """.trimIndent(),
            citedRawFiles = listOf("raw/quant-desk-playbooks.md"),
            linkedSlugs = listOf("evt-gpd-tail-risk")
        ),
        WikiPage(
            slug = "karpathy-llm-wiki",
            title = "Karpathy LLM Wiki Architecture",
            oneLineSummary = "Read-only raw/ inbox compiled into cross-linked [[wikilink]] Markdown pages with index & lint.",
            bodyMarkdown = """
                # Karpathy LLM Wiki Architecture
                Compiles raw notes into structured Markdown without inventing sources (`CLAUDE.md` < 40 lines).
                - `raw/` remains immutable; `wiki/index.md` tracks one line per page; `wiki/log.md` audits every ingest.
                - Links tightly with `[[second-brain-stack]]` and `[[agent-skill-registry]]`.
                
                **Source:** `raw/second-brain-layers.md`, `raw/agent-skill-ecosystems.md`
            """.trimIndent(),
            citedRawFiles = listOf("raw/second-brain-layers.md", "raw/agent-skill-ecosystems.md"),
            linkedSlugs = listOf("second-brain-stack", "agent-skill-registry")
        ),
        WikiPage(
            slug = "claude-mem-and-t3code",
            title = "Claude-Mem, Google Skills & T3Code",
            oneLineSummary = "Episodic session memory, Google skill primitives, and fast developer agent workflows.",
            bodyMarkdown = """
                # Claude-Mem, Google Skills & T3Code
                Unites memory retention (`thedotmack/claude-mem`), structured capabilities (`google/skills`), and rapid iteration (`pingdotgg/t3code`) inside `[[agent-skill-registry]]` and `[[evt-gpd-tail-risk]]`.
                
                **Source:** `raw/agent-skill-ecosystems.md`
            """.trimIndent(),
            citedRawFiles = listOf("raw/agent-skill-ecosystems.md"),
            linkedSlugs = listOf("agent-skill-registry", "evt-gpd-tail-risk")
        ),
        WikiPage(
            slug = "blockworks-assets-intelligence",
            title = "Blockworks Assets, BWR Plots & Research MCP",
            oneLineSummary = "Tracks crypto assets, TVL, MCap/TVL ratios, Blockworks-Projects MCP plugins, and live BWR research feeds.",
            bodyMarkdown = """
                # Blockworks Assets, BWR Plots & Research MCP
                Grounds `[[agent-skill-registry]]` and `[[quant-trading-stack]]` with institutional fundamentals:
                - `github.com/Blockworks-Projects/claude-plugin`: MCP access to asset metrics, sector revenues & unlocks.
                - `github.com/Blockworks-Projects/bwr-plots`: Institutional chart & financial table layouts.
                - `api.blockworks.com/v1/assets` + public on-chain TVL & `blockworks.com/feed/` live research stream.
                
                **Source:** `raw/blockworks-assets-ecosystem.md`
            """.trimIndent(),
            citedRawFiles = listOf("raw/blockworks-assets-ecosystem.md"),
            linkedSlugs = listOf("agent-skill-registry", "quant-trading-stack")
        )
    )

    val seedLogs: List<WikiLogEntry> = listOf(
        WikiLogEntry("2026-12-07 09:00", "INGEST", "raw/hypersonic-evt-gpd-spec.md", "Created evt-gpd-tail-risk.md"),
        WikiLogEntry("2026-12-07 09:15", "INGEST", "raw/agent-skill-ecosystems.md", "Linked google/skills, claude-mem, t3code"),
        WikiLogEntry("2026-12-07 09:30", "INGEST", "raw/second-brain-layers.md", "Indexed 9-repo 3-layer stack"),
        WikiLogEntry("2026-12-07 09:45", "INGEST", "raw/quant-desk-playbooks.md", "Added NOFX 3-strike & HyperGrok gates"),
        WikiLogEntry("2026-12-07 11:15", "INGEST", "raw/blockworks-assets-ecosystem.md", "Indexed Blockworks Assets, bwr-plots & MCP")
    )

    fun queryWiki(query: String, pages: List<WikiPage>): WikiQueryResult {
        val stopWords = setOf("the", "and", "for", "with", "how", "what", "why", "are", "was", "from", "into", "this", "that")
        val tokens = query.lowercase()
            .split(Regex("[^a-z0-9]+"))
            .filter { it.length >= 3 && it !in stopWords }
            .distinct()

        if (tokens.isEmpty()) {
            return WikiQueryResult(
                answer = "Enter a specific question or topic so the wiki can search cited pages.",
                usedPages = emptyList(),
                canPromoteToPage = false,
                suggestedSlug = "query-note"
            )
        }

        val scored = pages.map { page ->
            val words = "${page.slug} ${page.title} ${page.oneLineSummary} ${page.bodyMarkdown}"
                .lowercase()
                .split(Regex("[^a-z0-9]+"))
                .filter { it.isNotEmpty() }
                .toSet()
            val hits = tokens.count { tok -> tok in words || words.any { it.startsWith(tok) && tok.length >= 4 } }
            page to hits
        }.filter { it.second > 0 }.sortedByDescending { it.second }

        if (scored.isEmpty()) {
            return WikiQueryResult(
                answer = "No wiki page currently covers \"$query\". Per rule #7 (Stay honest), no unverified source was invented — drop a note into raw/ to ingest it.",
                usedPages = emptyList(),
                canPromoteToPage = false,
                suggestedSlug = tokens.take(3).joinToString("-")
            )
        }

        val topPages = scored.take(3).map { it.first }
        val answerText = buildString {
            append("Answered from ${topPages.size} cited wiki page(s):\n\n")
            topPages.forEach { p ->
                append("• [[${p.slug}]] (${p.citedRawFiles.joinToString()}): ${p.oneLineSummary}\n")
            }
        }.trim()

        val slug = tokens.take(4).joinToString("-").ifBlank { "wiki-synthesis" }
        return WikiQueryResult(
            answer = answerText,
            usedPages = topPages,
            canPromoteToPage = true,
            suggestedSlug = slug
        )
    }

    /**
     * Read-only Lint per Karpathy rule #6: finds orphan pages, missing [[wikilink]] targets, and missing raw/ citations.
     */
    fun lintWiki(pages: List<WikiPage>): List<WikiLintIssue> {
        val issues = mutableListOf<WikiLintIssue>()
        val slugSet = pages.map { it.slug }.toSet()
        val inboundCount = mutableMapOf<String, Int>()
        pages.forEach { inboundCount[it.slug] = 0 }

        val linkRegex = Regex("\\[\\[([a-z0-9\\-]+)]]")
        pages.forEach { page ->
            if (page.citedRawFiles.isEmpty()) {
                issues.add(
                    WikiLintIssue(
                        severity = "WARN",
                        pageSlug = page.slug,
                        description = "Missing raw/ source citation."
                    )
                )
            }
            val foundLinks = linkRegex.findAll(page.bodyMarkdown).map { it.groupValues[1] }.toList()
            foundLinks.forEach { target ->
                if (target !in slugSet) {
                    issues.add(
                        WikiLintIssue(
                            severity = "INFO",
                            pageSlug = page.slug,
                            description = "Broken [[$target]] target — page not created yet."
                        )
                    )
                } else if (target != page.slug) {
                    inboundCount[target] = (inboundCount[target] ?: 0) + 1
                }
            }
        }

        pages.forEach { page ->
            val inbound = inboundCount[page.slug] ?: 0
            if (inbound == 0 && page.linkedSlugs.isEmpty()) {
                issues.add(
                    WikiLintIssue(
                        severity = "WARN",
                        pageSlug = page.slug,
                        description = "Orphan page with zero inbound or outbound [[wikilinks]]."
                    )
                )
            }
        }
        return issues
    }
}
