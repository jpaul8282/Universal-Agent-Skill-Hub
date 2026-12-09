<div align="center">

<img src="docs/images/supersonic-hero.jpg" alt="Supersonic Bot Command Center" width="100%" />

# Supersonic Bot (`com.aistudio.supersonicbot.kzvqmr`)

**Multi-Agent `SKILL.md` Swarm • User Profile & Account Settings • EVT/GPD Tail-Risk • Blockworks • AWS CLI + Cloudflare HFT • Aegis Security Grid • Coinbase Wallet Treasury**

[![OpenSSF Best Practices](https://img.shields.io/badge/OpenSSF-Best%20Practices%20Aligned-00E676?style=for-the-badge&logo=openssf&logoColor=white)](docs/SECURITY_AND_PROGUARD.md)
[![Aegis Security Grid](https://img.shields.io/badge/Aegis-Identity%20%26%20Supervision%20Grid-10B981?style=for-the-badge&logo=shield&logoColor=white)](app/src/main/java/com/example/data/security/AegisSecurityGrid.kt)
[![Google Play Ready](https://img.shields.io/badge/Google%20Play-AAB%20%2B%20Deobfuscation%20Symbols-414141?style=for-the-badge&logo=googleplay&logoColor=white)](docs/PLAY_STORE_GO_LIVE.md)
[![ProGuard R8 Hardened](https://img.shields.io/badge/R8%20%2F%20ProGuard-Minify%20%2B%20Shrink-FFB020?style=for-the-badge&logo=android&logoColor=black)](app/proguard-rules.pro)
[![SSF Zero-Trust Auth](https://img.shields.io/badge/SSF-Zero--Trust%20Firestore%20%2B%20App%20Check-76B900?style=for-the-badge&logo=firebase&logoColor=white)](firestore.rules)
[![Kotlin & Jetpack Compose](https://img.shields.io/badge/Android-API%2024--36%20Compose-3DDC84?style=for-the-badge&logo=kotlin&logoColor=white)](app/build.gradle.kts)

[User Profile & Settings](#user-profile--account-settings) · [User Manual](docs/USER_MANUAL.md) · [Play Store Go-Live Guide](docs/PLAY_STORE_GO_LIVE.md) · [Security & ProGuard Guide](docs/SECURITY_AND_PROGUARD.md) · [Security Policy](SECURITY.md) · [Karpathy LLM Wiki Index](wiki/index.md) · [`CLAUDE.md`](CLAUDE.md)

</div>

---

## Table of Contents

1. [Overview](#overview)
2. [User Profile & Account Settings](#user-profile--account-settings)
3. [System Architecture](#system-architecture)
4. [Integrated AI Agent Skill Ecosystems (21 Repos / 23 Skills)](#integrated-ai-agent-skill-ecosystems-21-repos--23-skills)
5. [AWS CLI Parallel Agent Swarm & Cloudflare Workers HFT](#aws-cli-parallel-agent-swarm--cloudflare-workers-hft)
6. [Hypersonic EVT & Generalized Pareto Distribution (GPD) Engine](#hypersonic-evt--generalized-pareto-distribution-gpd-engine)
7. [Karpathy LLM Wiki & 9-Repo Second Brain Architecture](#karpathy-llm-wiki--9-repo-second-brain-architecture)
8. [Blockworks Institutional Assets & Live Market Connectors](#blockworks-institutional-assets--live-market-connectors)
9. [Coinbase Wallet USDC Treasury Payouts](#coinbase-wallet-usdc-treasury-payouts)
10. [Aegis Secure Identity & Supervision Grid](#aegis-secure-identity--supervision-grid)
11. [ProGuard, R8 & Google Play Store Go-Live](#proguard-r8--google-play-store-go-live)
12. [Verification & Release Commands](#verification--release-commands)

---

## Overview

**Supersonic Bot** is a production-hardened Kotlin and Jetpack Compose Android trading command center combining **21 open-source AI agent skill repositories (23 modular `SKILL.md` / `AGENTS.md` skills)**, **User Profile & Account Settings**, **Extreme Value Theory (EVT) & Generalized Pareto Distribution (GPD)** tail-risk modeling, **Blockworks institutional assets**, an **AWS CLI parallel multi-agent orchestrator**, a **Cloudflare Workers HFT edge deploy bundle**, a **Karpathy LLM Wiki**, **Coinbase Wallet paper treasury payouts**, and the **Aegis Secure Identity & Supervision Grid**.

---

## User Profile & Account Settings

Located inside the **Portfolio** tab ([`UserProfileSettingsCard.kt`](app/src/main/java/com/example/ui/components/UserProfileSettingsCard.kt)), the **User Profile & Account Settings** module provides real-time, zero-trust cloud identity and desk customization backed by Cloud Firestore (`/users/{uid}`):

### User Profile Identity Surface
- **Monogram Avatar & Identity Header:** Dynamically renders trader initials, editable display name, and authenticated Google Credential Manager email address (`Firebase.auth.currentUser?.email`).
- **Aegis Session Digest Pill:** Displays the deterministic SHA-256 **Aegis Identity Digest** (`AG-XXXXXXXX`) binding the user's Google Auth UID with the active bot desk name.
- **Copyable Cloud UID & Active Skill Telemetry:** Shows live active workflow skill count (`X/12 Skills`), active `RiskProfile`, and one-tap UID clipboard copy (`Modifier.testTag("copy_uid_pill")`).

### Account Settings Controls
| Setting | Constraints & Rule Enforcement | Downstream Modules Updated |
| :--- | :--- | :--- |
| **Trader Display Name** | `1..80` characters; Aegis-inspected before persistence | Portfolio Ledger Header, Firestore `/users/{uid}.displayName` |
| **Active Bot Desk Name** | `1..60` characters; Aegis-inspected before persistence | Boss AI Orchestrator, Paper Trade Tickets, Cloudflare Worker `workerName` |
| **Default Risk Profile** | `CONSERVATIVE` (8% max / 2% stop), `BALANCED` (15% max / 4% stop), `SUPERSONIC` (30% max / 6% stop) | Terminal Sizing, Boss AI Risk Gate, Aegis Trade Supervisor (`AEGIS-CAP-04`), Cloudflare `maxSpreadBps` |
| **Session & Paper Treasury Actions** | **Reset $100K** paper cash balance and **Sign Out** via `NonCancellable` Credential Manager flow | Paper Cash Balance & Active Auth Session |

### Account Security & Sync Guarantees
- **Authentication:** Exclusively uses Google Sign-In via Jetpack `CredentialManager` (`GetSignInWithGoogleOption`); anonymous authentication is disabled.
- **Owner-Only Firestore Updates:** [`TradingRepository.updateAccountProfile`](app/src/main/java/com/example/data/firestore/TradingRepository.kt) updates only `displayName`, `activeBotName`, `riskProfile`, and server-validated `updatedAt`, enforced by [`firestore.rules`](firestore.rules).
- **Aegis Audit Trail:** Every saved profile update runs through [`AegisSecurityGrid.inspectDirective`](app/src/main/java/com/example/data/security/AegisSecurityGrid.kt) and appends an `AEGIS-PROF-01` audit event (`ALLOW` or `BLOCKED`).

---

## System Architecture

<p align="center">
  <img src="docs/images/second-brain-wiki-architecture.jpg" alt="Second Brain and Supersonic Orchestrator Architecture" width="100%" />
</p>

```mermaid
flowchart LR
    AUTH["Google Credential Manager<br/>User Profile and Settings"] --> AEGIS["Aegis Supervision Grid<br/>Identity + Firewall + Kill Switch"]
    MKT["Live Spot, Polymarket, Hyperliquid and Blockworks"] --> EVT["EVT / GPD Tail Engine<br/>EvtGpdEngine.kt"]
    SKL["Skill Mixer<br/>21 Repos / 23 Skills"] --> AEGIS
    WIKI["Karpathy LLM Wiki<br/>raw/ to wiki/"] --> AEGIS
    EVT --> AEGIS
    AEGIS --> AWS["AWS CLI Parallel Swarm<br/>Claude + Codex + Open Quant"]
    AWS --> CF["Cloudflare Workers HFT<br/>wrangler.toml + deploy.sh"]
    AWS --> SYNC["Zero-Trust Firestore<br/>users / uid"]
    SYNC --> PAY["Coinbase Wallet Treasury<br/>Base / Eth / Arb / Sol USDC"]
```

---

## Integrated AI Agent Skill Ecosystems (21 Repos / 23 Skills)

[`AgentSkillCatalog.kt`](app/src/main/java/com/example/data/skills/AgentSkillCatalog.kt) and [`SkillBackendRepository.kt`](app/src/main/java/com/example/data/network/SkillBackendRepository.kt) fetch live stars, branches, topics, and `SKILL.md` / `AGENTS.md` manifests directly from GitHub:

| Provider | Repository | Role in Supersonic Bot |
| :--- | :--- | :--- |
| **AWS** | `awslabs/cli-agent-orchestrator` | Boss supervisor coordinating parallel sub-agent desks |
| **Anthropic** | `anthropics/knowledge-work-plugins` & `anthropics/skills` | Macro risk asymmetry (`>= 2:1` R:R) & post-trade audit export |
| **OpenAI** | `openai/plugins` | Webhook-ready Codex pre-flight checklists & trade triggers |
| **Google** | `google/skills` | Grounded JSON schemas & zero-hallucination citations |
| **NVIDIA** | `NVIDIA/skills` | Volatility compression squeezes & ATR stop bounds |
| **Hugging Face** | `huggingface/skills` | FinBERT regime scoring & factor velocity weighting |
| **Cloudflare** | `cloudflare/skills` | Sub-20ms HFT Worker execution & Durable Object rate limits |
| **Vercel** | `vercel-labs/agent-skills` | Precision telemetry auditing & mobile glanceability |
| **Microsoft** | `microsoft/skills` | Enterprise resilience & zero-trust order invariants |
| **Claude-Mem** | `thedotmack/claude-mem` | Persistent episodic session memory & failure post-mortems |
| **Ping.gg** | `pingdotgg/t3code` | Minimalist rapid terminal execution hooks (`t3code`) |
| **Blockworks** | `Blockworks-Projects/claude-plugin`, `bwr-plots`, `api-docs` | Institutional asset valuation, TVL/MCap ratios & BWR tables |
| **Quant Stack** | `TauricResearch/TradingAgents`, `NoFxAiOS/nofx`, `HyperGrok/hypergrok`, `Polymarket/agents`, `shiyu-coder/Kronos` | Bull/Bear debate, 3-strike kill switch, 7-agent perp gate, EVT tail edge, K-line forecasting |
| **Aegis** | `jurgen-paul/Aegis-Secure-Identity-Supervision-Gri` | Identity attestation, prompt firewall, 3-strike supervision & treasury guard |

---

## AWS CLI Parallel Agent Swarm & Cloudflare Workers HFT

### Parallel Multi-Agent Consensus ([`AwsCliAgentOrchestrator.kt`](app/src/main/java/com/example/data/ai/AwsCliAgentOrchestrator.kt))
- Dispatches **Claude** (Macro & Risk), **Codex** (Execution & Triggers), and **Open Quant / Edge** (Volatility & Tail-Risk) worker desks concurrently with `coroutineScope` + `async` against Firebase AI Logic (`Firebase.ai`).
- Synthesizes weighted direction, confidence, entry/target/stop-loss bounds, and auto-enforces **CRITICAL Risk Vetoes** that force `HOLD` whenever any worker flags severe drawdown or macro invalidation risk.

### Cloudflare Workers HFT Bundle ([`CloudflareDeployConfigGenerator.kt`](app/src/main/java/com/example/data/ai/CloudflareDeployConfigGenerator.kt) & [`cloudflare-worker/`](cloudflare-worker/))
- Generates customized `wrangler.toml` with Smart Placement (`mode = "smart"`) and Durable Object order gating (`EdgeOrderGuardDO`), plus edge dispatch JSON tuned to the user's active bot desk name and `RiskProfile` spread limits (`8–25 bps`).
- Ships companion deploy artifacts in [`cloudflare-worker/deploy.sh`](cloudflare-worker/deploy.sh), [`cloudflare-worker/src/index.ts`](cloudflare-worker/src/index.ts), and [`cloudflare-worker/wrangler.toml`](cloudflare-worker/wrangler.toml).

---

## Hypersonic EVT & Generalized Pareto Distribution (GPD) Engine

<p align="center">
  <img src="docs/images/evt-gpd-tail-architecture.jpg" alt="Generalized Pareto Distribution Fat-Tail Model" width="100%" />
</p>

Instead of assuming Gaussian normality, [`EvtGpdEngine.kt`](app/src/main/java/com/example/data/quant/EvtGpdEngine.kt) models Peaks-Over-Threshold (POT) extreme crypto moves from log returns $r_t = \ln(S_t / S_{t-1})$:

$$P(M > x) \approx p_u \left[1 + \xi \frac{x - u}{\beta}\right]^{-1/\xi}$$

Comparing $P(M > x)$ against implied prediction-market probabilities yields fee-adjusted **Net Edge** and **fractional Kelly sizing**, with one-tap handoff into the Boss AI prompt box and cloud persistence to `users/{uid}/evtScans`.

---

## Karpathy LLM Wiki & 9-Repo Second Brain Architecture

Implemented in [`KarpathyWikiEngine.kt`](app/src/main/java/com/example/data/wiki/KarpathyWikiEngine.kt), [`CLAUDE.md`](CLAUDE.md), [`raw/`](raw/), and [`wiki/`](wiki/):
1. **Immutable `raw/` Layer:** Preserves source research (`raw/` is read-only for the agent).
2. **`<40`-Line `CLAUDE.md`:** Enforces one topic per page, `lowercase-hyphen` filenames, `[[wiki-links]]`, and mandatory `raw/` citations.
3. **Interactive Workflows:** Supports Gemini-backed **Ingest** (3 takeaways + index/log updates), citation-honest **Query** (no invented sources, promotable to `wiki/`), and report-only **Lint** (detects contradictions, orphans, and uncited claims).
4. **9 Second Brain Concepts & HF Model Pack:** In-app reference hub covering Parsing (`docling`), Chunking (`chonkie`), Embeddings (`BGE`), Hybrid Search (`qmd`), Knowledge Graphs (`graphiti`), Reranking (`rerankers`), Memory (`mem0`), Evals (`ragas`), Local Execution (`ollama`), and one-line `hf download` manifests.

---

## Blockworks Institutional Assets & Live Market Connectors

[`BlockworksRepository.kt`](app/src/main/java/com/example/data/network/BlockworksRepository.kt) & [`MarketRepository.kt`](app/src/main/java/com/example/data/network/MarketRepository.kt) connect live telemetry across:
- **CoinGecko Spot Feed** (live pricing + 7-day sparklines)
- **Polymarket Gamma API** (active BTC/crypto prediction market contracts)
- **Hyperliquid Perps Info API** (funding rates, open interest, mark prices)
- **Blockworks Unified Assets & Research RSS** (protocol TVL, MCap/TVL valuation ratios, chain footprints, and institutional macro briefs; optional `BLOCKWORKS_API_KEY` via Secrets)

---

## Coinbase Wallet USDC Treasury Payouts

[`CoinbasePayoutSection.kt`](app/src/main/java/com/example/ui/components/CoinbasePayoutSection.kt) & [`CoinbasePayoutValidator.kt`](app/src/main/java/com/example/data/payout/CoinbasePayoutValidator.kt) provide non-custodial paper USDC settlement simulation:
- **Supported Rails:** `Base • USDC` (`$0.02` fee, `$5` min), `Arbitrum • USDC` (`$0.05` fee, `$5` min), `Ethereum • USDC` (`$2.50` fee, `$10` min), and `Solana • USDC` (`$0.01` fee, `$5` min).
- **Strict Destination Guard:** Validates `0x...` EVM hex addresses, Solana Base58 addresses, `.cb.id`, and `.base.eth` names while rejecting embedded URLs/schemes and enforcing zero private-key handling.
- **Atomic Firestore Receipts & Wallet Handoff:** Atomically debits paper balance and writes an immutable receipt under `users/{uid}/payouts/{payoutId}`, with deep-link handoff to **Coinbase Wallet** (`cbwallet://`).

---

## Aegis Secure Identity & Supervision Grid

[`AegisSecurityGrid.kt`](app/src/main/java/com/example/data/security/AegisSecurityGrid.kt) & [`AegisSecurityGridPanel.kt`](app/src/main/java/com/example/ui/components/AegisSecurityGridPanel.kt) enforce 4 continuous security nodes:
1. **`AEGIS-ID-01` (Identity Mesh):** Deterministic SHA-256 session binding across Google UID, active bot profile, and App Check posture.
2. **`AEGIS-INJ-01` / `AEGIS-SEC-02` (Prompt & Wiki Firewall):** Scans Boss AI directives, Profile inputs, and `raw/` wiki notes to block prompt injection and mnemonic/key leaks.
3. **`AEGIS-KILL-03` / `AEGIS-CAP-04` (Trade Supervisor):** Enforces the NOFX 3-strike consecutive loss halt and RiskProfile exposure limits.
4. **`AEGIS-PAY-01..03` (Treasury & Egress Guard):** Enforces destination syntax, balance bounds, and strict HTTPS host allowlists.

---

## ProGuard, R8 & Google Play Store Go-Live

- **Release R8 Shrinking & Deobfuscation Symbols:** [`app/build.gradle.kts`](app/build.gradle.kts) enables `isMinifyEnabled = true`, `isShrinkResources = true`, `ndk { debugSymbolLevel = "FULL" }`, and hardened [`app/proguard-rules.pro`](app/proguard-rules.pro) rules so `app-release.aab` embeds both R8 `mapping.txt` and full native debug symbols for Play Console crash ReTrace.
- **OS-Level & Cloud Hardening:** Enforces `android:usesCleartextTraffic="false"`, excludes all `sharedpref` files from backups ([`backup_rules.xml`](app/src/main/res/xml/backup_rules.xml), [`data_extraction_rules.xml`](app/src/main/res/xml/data_extraction_rules.xml)), and secures every Firestore subcollection (`strategies`, `trades`, `wikiPages`, `wikiLogs`, `evtScans`, `payouts`) under owner-only [`firestore.rules`](firestore.rules).
- **Secrets & Git Hygiene:** Enforced via root [`.gitignore`](.gitignore) and [`cloudflare-worker/.gitignore`](cloudflare-worker/.gitignore) (keystores, `.env`, `local.properties`, debug logs, build artifacts, and `.wrangler` outputs excluded).

See [`docs/PLAY_STORE_GO_LIVE.md`](docs/PLAY_STORE_GO_LIVE.md) and [`docs/SECURITY_AND_PROGUARD.md`](docs/SECURITY_AND_PROGUARD.md) for the complete Play Console release and symbol-upload checklist.

---

## Verification & Release Commands

```bash
# Run JVM & Robolectric unit tests (EvtGpdEngine, AgentSkillCatalog, BackendConnector, CoinbasePayout, AegisSecurityGrid)
./gradlew :app:testDebugUnitTest --rerun-tasks

# Verify Firestore zero-trust security rules against local emulator (port 8085)
FIRESTORE_EMULATOR_HOST="127.0.0.1:8085" node --test firestore.test.js

# Build hardened release Android App Bundle (.aab) + mapping.txt + native debug symbols
./gradlew :app:bundleRelease

# Validate Cloudflare Workers HFT deployment script
bash -n cloudflare-worker/deploy.sh
```
