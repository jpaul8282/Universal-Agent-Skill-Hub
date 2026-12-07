# Quant Trading Stack & Safety Playbooks

Combines 10 specialized open-source trading repositories with [[evt-gpd-tail-risk]] mathematical bounds (`raw/quant-desk-playbooks.md`).

## Highlighted Guardrails
- **NOFX 3-Strike Kill Switch:** Tracks consecutive closed losses on the portfolio ledger; triggers `HALT (3/3)` alert to prevent tilt over-sizing (`raw/quant-desk-playbooks.md`).
- **HyperGrok 7-Agent Gate:** Enforces explicit human trader sign-off prior to routing leveraged orders (`raw/quant-desk-playbooks.md`).
- **TradingAgents & ai-hedge-fund:** Structured Bull vs Bear thesis debate integrated into [[agent-skill-registry]].
- **Execution & Forecasting:** `Freqtrade` (50K★), `NautilusTrader` (31K★), `Vibe-Trading` (12K★), `Hummingbot MCP`, `Polymarket Agents` (3.8K★), and `Kronos` (AAAI 2026).
