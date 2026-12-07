# EVT & Generalized Pareto Distribution (GPD) Tail Risk

Hypersonic Bot replaces thin-tailed Gaussian assumptions with **Extreme Value Theory (EVT)** and **Peaks-Over-Threshold (POT)** Generalized Pareto fitting (`raw/hypersonic-evt-gpd-spec.md`).

## Core Equations
1. **Log Returns:** $r_t = \ln(S_t / S_{t-1})$ (`EvtGpdEngine.computeLogReturns`).
2. **Directional Tail Split:** Upper breakout magnitudes ($r > 0$) and lower crash magnitudes ($-r > 0$) are fitted separately above quantile threshold $u$.
3. **Exceedance Probability:**
   $$P(M > x) \approx p_u \left[1 + \xi \frac{x - u}{\beta}\right]^{-1/\xi}$$
   where $p_u = N_u / N$, $\xi$ is the Pareto tail shape parameter, and $\beta > 0$ is scale (`raw/hypersonic-evt-gpd-spec.md`).

## Workflow Integration
- Powers live contract edge scanning alongside [[quant-trading-stack]] (`Polymarket Agents`) and feeds asymmetric tail bounds directly to the Boss AI orchestrator in [[agent-skill-registry]].
- Regime outcomes are logged via [[claude-mem-and-t3code]].
