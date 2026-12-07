# Hypersonic EVT & GPD Tail-Risk Specification (READ-ONLY RAW SOURCE)

Traditional Gaussian volatility models underestimate crypto and binary-event fat tails.
Hypersonic Bot uses Extreme Value Theory (EVT) with Peaks-Over-Threshold Generalized Pareto Distribution (GPD):

1. Log returns: `r_t = ln(S_t / S_{t-1})` computed across live market series.
2. Directional tail separation: split upside breakouts (`r > 0`) and downside crashes (`-r > 0`) rather than forcing symmetry.
3. Threshold exceedance above quantile cutoff `u`: `p_u = N_u / N`, where `N_u` is count of extreme moves exceeding `u`.
4. Generalized Pareto exceedance probability:
   `P(M > x) ~= p_u * [1 + xi * (x - u) / beta]^(-1 / xi)`
   - `xi` = tail shape parameter (`xi > 0` indicates heavy Pareto tails)
   - `beta` = scale parameter (`beta > 0`)
5. Edge evaluation: compare `P(M > x)` against market-implied contract probability (e.g. Polymarket odds) minus fee/slippage buffer before sizing via fractional Kelly.
