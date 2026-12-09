<div align="center">

<img src="docs/images/supersonic-hero.jpg" alt="Supersonic Bot Command Center" width="100%" />

# Supersonic Bot (`com.aistudio.supersonicbot.kzvqmr`)

**Multi-Agent `SKILL.md` Swarm • EVT/GPD Tail-Risk • Blockworks • AWS CLI + Cloudflare HFT • Aegis Security Grid • Coinbase Wallet Treasury**

[![OpenSSF Best Practices](https://img.shields.io/badge/OpenSSF-Best%20Practices%20Aligned-00E676?style=for-the-badge&logo=openssf&logoColor=white)](docs/SECURITY_AND_PROGUARD.md)
[![Aegis Security Grid](https://img.shields.io/badge/Aegis-Identity%20%26%20Supervision%20Grid-10B981?style=for-the-badge&logo=shield&logoColor=white)](app/src/main/java/com/example/data/security/AegisSecurityGrid.kt)
[![Google Play Ready](https://img.shields.io/badge/Google%20Play-AAB%20%2B%20Deobfuscation%20Symbols-414141?style=for-the-badge&logo=googleplay&logoColor=white)](docs/PLAY_STORE_GO_LIVE.md)
[![ProGuard R8 Hardened](https://img.shields.io/badge/R8%20%2F%20ProGuard-Minify%20%2B%20Shrink-FFB020?style=for-the-badge&logo=android&logoColor=black)](app/proguard-rules.pro)
[![SSF Zero-Trust Auth](https://img.shields.io/badge/SSF-Zero--Trust%20Firestore%20%2B%20App%20Check-76B900?style=for-the-badge&logo=firebase&logoColor=white)](firestore.rules)
[![Kotlin & Jetpack Compose](https://img.shields.io/badge/Android-API%2024--36%20Compose-3DDC84?style=for-the-badge&logo=kotlin&logoColor=white)](app/build.gradle.kts)

[User Manual](docs/USER_MANUAL.md) · [Play Store Go-Live Guide](docs/PLAY_STORE_GO_LIVE.md) · [Security & ProGuard Guide](docs/SECURITY_AND_PROGUARD.md) · [Security Policy](SECURITY.md) · [Karpathy LLM Wiki Index](wiki/index.md) · [`CLAUDE.md`](CLAUDE.md)

</div>

---

## Overview

**Supersonic Bot** is a production-hardened Kotlin & Jetpack Compose Android application combining 21 open-source AI agent skill repositories (23 modular `SKILL.md` & `AGENTS.md` skills), Extreme Value Theory (EVT) & Generalized Pareto Distribution (GPD) tail-risk modeling, **Blockworks institutional assets**, an **AWS CLI parallel multi-agent orchestrator**, a **Cloudflare Workers HFT edge deploy bundle**, a **Karpathy LLM Wiki**, **Coinbase Wallet paper treasury payouts**, and the **Aegis Secure Identity & Supervision Grid**.

### Core Capabilities
- **21 Skill Repositories / 23 Modular Skills:** Mix skills across Anthropic, OpenAI, NVIDIA, Hugging Face, Cloudflare, Vercel, AWS, Microsoft, Google, `claude-mem`, `t3code`, Blockworks, Aegis Security Grid, and the 10-repo Quant Trading Desk.
- **AWS CLI Parallel Agent Swarm (`AwsCliAgentOrchestrator.kt`):** Concurrently fans out Claude, Codex, and Open Quant/Edge desks via structured Gemini AI Logic schemas and enforces weighted consensus + **CRITICAL Risk Vetoes**.
- **Cloudflare Workers HFT Deploy Bundle (`cloudflare-worker/`):** Generates `wrangler.toml`, edge order-guard Durable Objects (`EdgeOrderGuardDO`), dispatch manifests, and `./deploy.sh`.
- **Aegis Secure Identity & Supervision Grid (`AegisSecurityGrid.kt`):** Runtime security layer integrating [`jurgen-paul/Aegis-Secure-Identity-Supervision-Gri`](https://github.com/jurgen-paul/Aegis-Secure-Identity-Supervision-Gri) concepts — UID/App Check attestation, prompt-injection & key-leak firewall, 3-strike kill switch, and pinned HTTPS egress.
- **Coinbase Wallet Paper Treasury (`CoinbasePayoutSection.kt`):** Validated Base/Arbitrum/Ethereum/Solana USDC simulated settlements with `.cb.id` / `.base.eth` / `0x` / Base58 validation, atomic Firestore receipts, and non-custodial Coinbase Wallet app handoff.
- **Live EVT / GPD Fat-Tail Edge Engine & Blockworks Assets:** Peaks-Over-Threshold Generalized Pareto tail modeling ($r = \ln(S_t / S_0)$) paired with Blockworks protocol TVL, MCap/TVL valuation ratios, and research briefs.
- **Karpathy LLM Wiki (`raw/` + `wiki/`):** Read-only `raw/` sources, `<40`-line `CLAUDE.md` rulebook, interactive Gemini **Ingest**, citation-honest **Query**, and report-only **Lint**.

---

## System Architecture

<p align="center">
  <img src="docs/images/second-brain-wiki-architecture.jpg" alt="Second Brain and Supersonic Orchestrator Architecture" width="100%" />
</p>

```mermaid
flowchart LR
    MKT["Live Spot, Polymarket, Hyperliquid & Blockworks"] --> EVT["EVT / GPD Tail Engine<br/>EvtGpdEngine.kt"]
    SKL["Skill Mixer<br/>21 Repos / 23 Skills"] --> AEGIS["Aegis Supervision Grid<br/>Identity + Firewall + Kill Switch"]
    WIKI["Karpathy LLM Wiki<br/>raw/ to wiki/"] --> AEGIS
    EVT --> AEGIS
    AEGIS --> AWS["AWS CLI Parallel Swarm<br/>Claude + Codex + Open Quant"]
    AWS --> CF["Cloudflare Workers HFT<br/>wrangler.toml + deploy.sh"]
    AWS --> SYNC["Zero-Trust Firestore<br/>users / uid"]
    SYNC --> PAY["Coinbase Wallet Treasury<br/>Base / Eth / Arb / Sol USDC"]
```

---

## Hypersonic EVT & Generalized Pareto Distribution (GPD) Engine

<p align="center">
  <img src="docs/images/evt-gpd-tail-architecture.jpg" alt="Generalized Pareto Distribution Fat-Tail Model" width="100%" />
</p>

Instead of assuming Gaussian normality, `EvtGpdEngine.kt` fits upper and lower Peaks-Over-Threshold (POT) Generalized Pareto distributions from log returns $r_t = \ln(S_t / S_{t-1})$:

$$P(M > x) \approx p_u \left[1 + \xi \frac{x - u}{\beta}\right]^{-1/\xi}$$

Comparing $P(M > x)$ against implied prediction-market probabilities yields fee-adjusted **Net Edge** and **Kelly sizing**, ready to dispatch directly into the Boss AI prompt box.

---

## Security, ProGuard & Google Play Store Readiness

- **Release R8 Shrinking & Deobfuscation Symbols:** `app/build.gradle.kts` enables `isMinifyEnabled = true`, `isShrinkResources = true`, `ndk { debugSymbolLevel = "FULL" }`, and hardened [`app/proguard-rules.pro`](app/proguard-rules.pro) rules so `app-release.aab` embeds both R8 `mapping.txt` and full native debug symbols for Play Console.
- **OS-Level & Cloud Hardening:** Enforces `android:usesCleartextTraffic="false"`, excludes all `sharedpref` files from backups (`backup_rules.xml`, `data_extraction_rules.xml`), authenticates strictly via Google Credential Manager (`GetSignInWithGoogleOption`), attests requests via Firebase App Check, and isolates every Firestore subcollection (`strategies`, `trades`, `wikiPages`, `wikiLogs`, `evtScans`, `payouts`) under owner-only [`firestore.rules`](firestore.rules).
- **Secrets & Git Hygiene:** Strictly enforced via root [`.gitignore`](.gitignore) and [`cloudflare-worker/.gitignore`](cloudflare-worker/.gitignore) (keystores, `.env`, `local.properties`, debug logs, build artifacts, and `.wrangler` outputs excluded).

See [`docs/PLAY_STORE_GO_LIVE.md`](docs/PLAY_STORE_GO_LIVE.md) for the complete step-by-step Google Play Console release and symbol-upload checklist.

---

## Verification & Release Commands

```bash
# Run JVM & Robolectric unit tests (EvtGpdEngine, AgentSkillCatalog, BackendConnector, CoinbasePayout, AegisSecurityGrid)
./gradlew :app:testDebugUnitTest --rerun-tasks

# Verify Firestore security rules against local emulator (port 8085)
FIRESTORE_EMULATOR_HOST="127.0.0.1:8085" node --test firestore.test.js

# Build hardened release Android App Bundle (.aab) + mapping.txt + native debug symbols
./gradlew :app:bundleRelease

# Validate Cloudflare Workers HFT deployment script
bash -n cloudflare-worker/deploy.sh
```
