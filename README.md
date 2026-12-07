<div align="center">

<img src="docs/images/supersonic-hero.jpg" alt="Supersonic Bot Command Center" width="100%" />

# Supersonic Bot (`com.aistudio.supersonicbot.kzvqmr`)

**Multi-Agent `SKILL.md` & `AGENTS.md` Trading Command Center • EVT/GPD Tail-Risk Engine • Karpathy LLM Wiki**

[![OpenSSF Best Practices](https://img.shields.io/badge/OpenSSF-Best%20Practices%20Aligned-00E676?style=for-the-badge&logo=openssf&logoColor=white)](docs/SECURITY_AND_PROGUARD.md)
[![OpenSSF Scorecard](https://img.shields.io/badge/OpenSSF-Scorecard%20Hardened-00E5FF?style=for-the-badge&logo=securityscorecard&logoColor=black)](SECURITY.md)
[![SSF Zero-Trust Auth](https://img.shields.io/badge/SSF-Zero--Trust%20Firestore%20%2B%20App%20Check-76B900?style=for-the-badge&logo=firebase&logoColor=white)](firestore.rules)
[![ProGuard R8 Hardened](https://img.shields.io/badge/R8%20%2F%20ProGuard-Hardened-FFB020?style=for-the-badge&logo=android&logoColor=black)](app/proguard-rules.pro)
[![Kotlin & Jetpack Compose](https://img.shields.io/badge/Android-API%2024--36%20Compose-3DDC84?style=for-the-badge&logo=kotlin&logoColor=white)](app/build.gradle.kts)
[![Paper Trading Safe](https://img.shields.io/badge/Execution-Paper%20Trading%20Only-10A37F?style=for-the-badge)](docs/USER_MANUAL.md)

[User Manual](docs/USER_MANUAL.md) · [Security & ProGuard Guide](docs/SECURITY_AND_PROGUARD.md) · [Security Policy](SECURITY.md) · [Karpathy LLM Wiki Index](wiki/index.md) · [`CLAUDE.md`](CLAUDE.md)

</div>

---

## Overview

**Supersonic Bot** is a native Kotlin & Jetpack Compose Android application that unifies portable open-source AI agent skill repositories (`SKILL.md` / `AGENTS.md`), Extreme Value Theory (EVT) & Generalized Pareto Distribution (GPD) quantitative tail-risk math, live market telemetry, Firebase AI Logic streaming orchestration, and a built-in **Karpathy LLM Wiki + 3-Layer Second Brain** workspace.

### Core Capabilities
- **17 Integrated Skill Repositories (20 Modular Skills across 4 Pipeline Stages):** Mix capabilities from Anthropic, OpenAI, NVIDIA, Hugging Face, Cloudflare, Vercel, AWS, Microsoft, `thedotmack/claude-mem`, `google/skills`, `pingdotgg/t3code`, and the open-source Quant Desk stack.
- **Live EVT / GPD Fat-Tail Edge Engine:** Fits upper and lower directional tails from log returns ($r = \ln(S_t / S_0)$) above quantile threshold $u$ without assuming Gaussian normality.
- **Boss AI Multi-Agent Orchestrator:** Streams structured trading syntheses and executable `AGENTS.md` manifests via Firebase AI Logic (`gemini-4-hydrogen` with automatic `gemini-3.5-flash-lite` failover).
- **Karpathy LLM Wiki (`raw/` + `wiki/`):** Immutable `raw/` source inbox, `<40`-line `CLAUDE.md` rulebook, interactive Gemini **Ingest**, citation-honest **Query**, and report-only **Lint**.
- **Cloud Firestore Paper Ledger & NOFX 3-Strike Safety:** Zero-trust per-user portfolio sync gated by Credential Manager Google Sign-In + Firebase App Check.

---

## System Architecture & Visual Diagrams

<p align="center">
  <img src="docs/images/second-brain-wiki-architecture.jpg" alt="Second Brain and Supersonic Orchestrator Architecture" width="100%" />
</p>

```mermaid
flowchart LR
    MKT["Live Spot, Polymarket + Hyperliquid Feeds"] --> EVT["EVT / GPD Tail Engine<br/>EvtGpdEngine.kt"]
    SKL["Skill Mixer<br/>17 Repos / 20 Skills"] --> SYNC["Firestore Sync<br/>users / uid"]
    WIKI["Karpathy LLM Wiki<br/>raw/ to wiki/"] --> SYNC
    WIKI --> AI["Boss AI Orchestrator<br/>Firebase AI Logic"]
    EVT --> SYNC
    EVT --> AI
    SYNC --> AI
    AI --> STRAT["Saved AGENTS.md Strategies"]
    AI --> TRADE["Paper Ledger + NOFX 3-Strike Guard"]
```

---

## Hypersonic EVT & Generalized Pareto Distribution (GPD) Engine

<p align="center">
  <img src="docs/images/evt-gpd-tail-architecture.jpg" alt="Generalized Pareto Distribution Fat-Tail Model" width="100%" />
</p>

Instead of relying on thin-tailed normal approximations, `EvtGpdEngine.kt` separates upside breakout moves from downside crash moves using Peaks-Over-Threshold (POT) EVT modeling:

1. **Log Returns:** $r_t = \ln(S_t / S_{t-1})$
2. **Threshold Exceedance Rate:** $p_u = N_u / N$ for moves exceeding quantile cutoff $u$
3. **Generalized Pareto Tail Probability:**

$$P(M > x) \approx p_u \left[1 + \xi \frac{x - u}{\beta}\right]^{-1/\xi}$$

4. **Edge & Kelly Sizing:** Compares $P(M > x)$ against implied market odds minus fees to classify `POSITIVE EDGE`, `FAIR / NEUTRAL`, or `NO EDGE` and dispatches directly into the Boss AI prompt.

---

## Integrated Agent Skill Repositories

### 9 Core Labs + Claude-Mem, Google Skills & T3Code

| Provider / Ecosystem | Repository | Format | Pipeline Stage |
| :--- | :--- | :--- | :--- |
| **Anthropic** (`201K★`) | [`anthropics/skills`](https://github.com/anthropics/skills) | `SKILL.md` | Edge & Audit |
| **Anthropic Finance** (`37K★`) | [`anthropics/knowledge-work-plugins`](https://github.com/anthropics/knowledge-work-plugins) | `SKILL.md` | Risk & Quant |
| **Vercel** (`35K★`) | [`vercel-labs/agent-skills`](https://github.com/vercel-labs/agent-skills) | `SKILL.md` | Edge & Audit |
| **Hugging Face** (`11K★`) | [`huggingface/skills`](https://github.com/huggingface/skills) | `SKILL.md` | Signal & ML |
| **OpenAI** (`8K★`) | [`openai/plugins`](https://github.com/openai/plugins) | `AGENTS.md` | Boss AI |
| **NVIDIA** (`4K★`) | [`NVIDIA/skills`](https://github.com/NVIDIA/skills) | `SKILL.md` | Signal & Risk |
| **Cloudflare** (`3K★`) | [`cloudflare/skills`](https://github.com/cloudflare/skills) | `SKILL.md` | Edge & Audit |
| **Microsoft** (`3K★`) | [`microsoft/skills`](https://github.com/microsoft/skills) | `AGENTS.md` | Boss AI |
| **AWS** (`1.7K★`) | [`awslabs/cli-agent-orchestrator`](https://github.com/awslabs/cli-agent-orchestrator) | `Hybrid` | Boss AI |
| **Claude-Mem** | [`thedotmack/claude-mem`](https://github.com/thedotmack/claude-mem.git) | `SKILL.md` | Boss AI Memory |
| **Google** | [`google/skills`](https://github.com/google/skills.git) | `SKILL.md` | Grounded Primitives |
| **Ping.gg T3Code** | [`pingdotgg/t3code`](https://github.com/pingdotgg/t3code.git) | `AGENTS.md` | Execution Compiler |

---

## 10-Repo Quant Trading Stack & Safety Playbooks

| Repo | Stars | Role in Supersonic Bot |
| :--- | :--- | :--- |
| **TradingAgents** | `124K★` | Adversarial Bull vs Bear committee debate before sizing |
| **ai-hedge-fund** | `58K★` | Multi-persona macro & valuation signal synthesis |
| **Freqtrade** | `50K★` | Strategy backtesting & FreqAI live execution patterns |
| **NautilusTrader** | `31K★` | Event-driven low-latency execution state checks |
| **Vibe-Trading** | `12K★` | Rapid natural-language strategy prototyping |
| **NOFX** | `11K★` | **3-Strike Loss Kill Switch** (`HALT 3/3` on Portfolio) |
| **Polymarket Agents** | `3.8K★` | EVT/GPD binary contract implied-odds edge scanner |
| **HyperGrok** | `300★` | 7-agent derivatives desk with explicit human approval |
| **Hummingbot MCP** | `300+ venues` | Multi-exchange MCP market-making connectivity specs |
| **Kronos** | `AAAI 2026` | Open foundation model for K-line candle volatility |

---

## Karpathy LLM Wiki & 9-Repo Second Brain Stack

Both the repository workspace ([`CLAUDE.md`](CLAUDE.md), [`raw/`](raw/), [`wiki/index.md`](wiki/index.md), [`wiki/log.md`](wiki/log.md)) and the in-app **Skill Mix -> LLM Wiki** tab implement Andrej Karpathy's LLM Wiki architecture:

1. **Layer 1 — Get It In:** `docling` (`71.5K★` parsing), `chonkie` (`4.9K★` chunking), `BGE / FlagEmbedding` (`12.4K★` embeddings)
2. **Layer 2 — Find It:** `qmd` (`31.9K★` hybrid search), `graphiti` (`33.3K★` temporal graph), `rerankers` (`1.6K★` reranking)
3. **Layer 3 — Remember + Trust:** `mem0` (`70.1K★` persistent memory), `ragas` (`16.5K★` evals), `ollama` (`189.3K★` local inference)

---

## Hugging Face Local Multi-Modal & 3-Variant LLM Pack

Inside **Skill Mix -> HF + Brain**, tap any command to copy its `hf download` snippet:
- **LLMs (Original / GGUF / Abliterated GGUF):** `Qwen3.8 27B`, `Qwen3.8 Flash-Next` (Strata quants), `GLM-5.3-Flash` (Maya-M quants), `DeepSeek V4.1 Flash 1017`
- **Image Gen:** `Qwen-Image 2.1`, `MOSS-Image Base` (Apache 2.0), `FLUX.3 Klein` (gated)
- **Video Gen:** `Wan 2.2 T2V A14B`, `Wan 2.2 I2V A14B`, `HunyuanVideo 1.5`, `LTX-2.5`
- **Voice, Music & STT:** `Fish Audio S2 Pro`, `Qwen3-TTS 12Hz 1.7B Base`, `ACE-Step 1.5`, `YuE2`, `Whisper Large v3 Turbo`

---

## Security & Build Verification

- **App Check & Zero-Trust Firestore:** Enforces Firebase App Check (`AppCheckInit.kt`) and schema-validated ownership rules (`firestore.rules`).
- **ProGuard / R8 Rules:** Hardened rules in [`app/proguard-rules.pro`](app/proguard-rules.pro) preserve `@Keep` Firestore entities, Moshi DTOs, and Credential Manager classes while stripping `Log.d`/`Log.v` in release builds. See [Security & ProGuard Guide](docs/SECURITY_AND_PROGUARD.md).

```bash
# Run JVM & Robolectric unit tests (including EvtGpdEngineTest & AgentSkillCatalogTest)
./gradlew :app:testDebugUnitTest

# Build Android debug APK
./gradlew :app:assembleDebug
```
