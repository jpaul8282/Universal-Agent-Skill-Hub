# Supersonic Bot — User Manual

Welcome to **Supersonic Bot**, your mobile quantitative trading terminal, multi-repo `SKILL.md` mixer, EVT/GPD tail-risk analyzer, and Karpathy LLM Wiki workspace.

---

## 1. Signing In (Google Credential Manager)
1. Launch **Supersonic Bot** and tap **Sign in with Google**.
2. Your paper trading account is automatically provisioned in Cloud Firestore with **$100,000.00** starting paper cash and a default 5-skill starter stack.

---

## 2. Terminal Tab — Live Markets, EVT/GPD Engine & Paper Orders
1. **Equity & Workflow Sync Card:** Monitor your live paper equity, cash balance, and currently synced skills across the 4 pipeline stages (`Signal & ML`, `Risk & Quant`, `Boss AI`, `Edge & Audit`).
2. **Risk Profile Chips:** Choose `Conservative` (8% max / 2% stop), `Balanced` (15% max / 4% stop), or `Supersonic` (30% max / 6% stop).
3. **Live Watchlist & Sparkline:** Tap any asset pill (`BTC`, `ETH`, `SOL`, etc.) to inspect its 7-day price trajectory, 24h range, and volume.
4. **Instant Paper Ticket:** Enter a USD notional amount (or tap `$500`, `$2500`, `$10000`, or `Risk %`) and tap **BUY** or **SHORT**.
5. **EVT / GPD Fat-Tail Engine Card:**
   - Automatically fits upper & lower Generalized Pareto parameters ($\xi$, $\beta$, threshold $u$, exceedance rate $p_u$) from the asset's live log-returns.
   - Enter any **Target Price ($)** and **Market Implied Odds (%)** (or tap `-4%`, `+3.5%`, `+8%` quick presets).
   - Review `LOG RETURN r`, `GPD P(M > x)`, `NET EDGE` (after 2% fee margin), and Kelly allocation.
   - Tap **Dispatch EVT Edge Setup to Boss AI** to send the exact EVT numbers into the Boss AI prompt box.

---

## 3. Skill Mix Tab — 4 Workspace Modes
1. **Skills (20) & Repos (17):**
   - Search by capability, filter by pipeline stage (`1..4`) or provider (`Anthropic`, `Google`, `Claude-Mem`, `Ping.gg`, `Polymarket`, `NOFX`, `HyperGrok`, `Kronos`, etc.).
   - Tap any skill card to inspect its `SKILL.md` / `AGENTS.md` manifest in the bottom sheet.
   - Stage changes (up to **12 simultaneous active skills**) and tap **Sync Workflow** in the bottom bar to push to Cloud Firestore, Terminal, and Boss AI.
   - Or use **One-Tap Presets** (`Hypersonic EVT + 3-Strike`, `Claude-Mem + Google + T3`, `Mach-3 Edge Quant`).
2. **HF + Brain:**
   - Filter Hugging Face models by `LLMs (3-Variant)`, `Image Gen`, `Video Gen`, or `Voice / Music / STT`.
   - Tap any model variant card (Original, GGUF, or Abliterated GGUF) to copy its exact `hf download` command to your clipboard.
   - Scroll below to explore the **9 Second Brain Concepts (3 Layers)** and **Quant Desk Safety Playbooks**.
3. **LLM Wiki (Karpathy Workflow):**
   - Tap **CLAUDE.md (<40L)** to inspect the active governance rules.
   - **Query Wiki:** Type a question and tap **Query Wiki** — searches compiled pages first and refuses to invent facts on misses. Promote useful answers into a new `[[slug]]` page.
   - **Lint (Read-Only):** Checks for orphan pages, broken `[[wikilink]]` targets, or missing `raw/` citations without modifying any files.
   - **Ingest Source into `raw/`:** Enter a filename and paste a market brief or thesis; Gemini AI Logic summarizes 3 takeaways, updates `wiki/index.md`, and appends to `wiki/log.md`.

---

## 4. Boss AI Orchestrator Tab
1. Verify your synced skills and target asset.
2. Pick a quick strategy chip (`Momentum Breakout`, `Mean Reversion`, `Volatility Hedge`) or use the EVT directive dispatched from the Terminal.
3. Tap **Run Boss Agent** to stream a structured JSON signal (`BUY`/`SELL`/`HOLD`, Entry, Target, Stop-Loss, Sizing, Rationale, and compiled `AGENTS.md`).
4. Tap **Execute Paper Order** or **Save** to archive the playbook in Cloud Firestore (`ACTIVE` / `PAUSED` / `ARCHIVED`).

---

## 5. Portfolio Tab — Ledger & NOFX 3-Strike Guard
- Track **Unrealized PnL**, **Realized PnL**, and **NOFX 3-Strike Guard** (`ARMED (0/3)` -> `HALT (3/3)` if 3 consecutive closed losses occur).
- Tap **Close Position** to lock in PnL, or **Reset $100K** / **Sign Out** anytime.
