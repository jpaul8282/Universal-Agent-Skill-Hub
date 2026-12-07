package com.example.data.quant

import kotlin.math.abs
import kotlin.math.exp
import kotlin.math.ln
import kotlin.math.max
import kotlin.math.pow
import kotlin.math.sqrt

enum class TailSide(val label: String) {
    UPPER("Upside Tail (Long)"),
    LOWER("Downside Tail (Crash/Short)")
}

enum class EdgeVerdict(val label: String) {
    POSITIVE_EDGE("POSITIVE EDGE"),
    FAIR_VALUE("FAIR / NEUTRAL"),
    NEGATIVE_EDGE("NO EDGE")
}

data class GpdTailFit(
    val tailSide: TailSide,
    val sampleCount: Int,
    val exceedanceCount: Int,
    val thresholdU: Double,       // Threshold return magnitude u (decimal log-return)
    val exceedanceRatePu: Double, // p_u = N_u / N
    val shapeXi: Double,          // \xi (tail heaviness; >0 = fat/Pareto tail)
    val scaleBeta: Double         // \beta > 0 (tail dispersion)
)

data class EvtContractEvaluation(
    val symbol: String,
    val currentPrice: Double,
    val targetPrice: Double,
    val requiredLogReturn: Double,
    val requiredMovePct: Double,
    val tailFit: GpdTailFit,
    val modelTailProbabilityPct: Double,
    val marketImpliedProbabilityPct: Double,
    val feeAdjustedEdgePct: Double,
    val kellyFractionPct: Double,
    val verdict: EdgeVerdict
)

/**
 * Extreme Value Theory (EVT) & Generalized Pareto Distribution (GPD) tail-risk engine.
 *
 * Implements Peaks-Over-Threshold (POT) modeling without assuming Gaussian normality:
 * 1. Log returns: r_t = ln(S_t / S_{t-1})
 * 2. Directional tail extraction: M = r for upside, M = -r for downside
 * 3. Threshold exceedance rate: p_u = N_u / N above quantile cutoff u
 * 4. GPD exceedance probability:
 *      P(M > x) ~= p_u * [1 + xi * (x - u) / beta]^(-1 / xi)
 */
object EvtGpdEngine {

    fun computeLogReturns(prices: List<Double>): List<Double> {
        if (prices.size < 2) return emptyList()
        val returns = ArrayList<Double>(prices.size - 1)
        for (i in 1 until prices.size) {
            val prev = prices[i - 1]
            val curr = prices[i]
            if (prev > 0.0 && curr > 0.0 && prev.isFinite() && curr.isFinite()) {
                returns.add(ln(curr / prev))
            }
        }
        return returns
    }

    /**
     * Fits a Generalized Pareto Distribution (GPD) via Peaks-Over-Threshold (POT)
     * using Probability-Weighted Moments (Hosking & Wallis, 1987) with safe fallback bounds.
     */
    fun fitTailPot(
        prices: List<Double>,
        tailSide: TailSide,
        quantileCutoff: Double = 0.78
    ): GpdTailFit {
        val logReturns = computeLogReturns(prices)
        if (logReturns.isEmpty()) {
            return GpdTailFit(
                tailSide = tailSide,
                sampleCount = 0,
                exceedanceCount = 0,
                thresholdU = 0.01,
                exceedanceRatePu = 0.20,
                shapeXi = 0.18,
                scaleBeta = 0.015
            )
        }

        // Extract directional positive magnitudes (upper tail vs lower crash tail)
        val magnitudes = logReturns.map { r ->
            when (tailSide) {
                TailSide.UPPER -> max(0.0, r)
                TailSide.LOWER -> max(0.0, -r)
            }
        }.sorted()

        val n = magnitudes.size
        val qIdx = ((n - 1) * quantileCutoff.coerceIn(0.55, 0.92)).toInt().coerceIn(0, n - 1)
        val rawU = magnitudes[qIdx]
        val thresholdU = if (rawU > 1e-5) rawU else {
            val nonZero = magnitudes.filter { it > 1e-6 }
            if (nonZero.isNotEmpty()) nonZero[(nonZero.size * 0.5).toInt()] else 0.0025
        }

        val exceedances = magnitudes.filter { it > thresholdU }.map { it - thresholdU }.sorted()
        val nu = exceedances.size
        val pu = if (n > 0) (nu.toDouble() / n.toDouble()).coerceIn(0.03, 0.45) else 0.20

        if (nu < 3) {
            val meanFallback = exceedances.average().takeIf { !it.isNaN() && it > 1e-5 } ?: (thresholdU * 0.6).coerceAtLeast(0.005)
            return GpdTailFit(
                tailSide = tailSide,
                sampleCount = n,
                exceedanceCount = nu,
                thresholdU = thresholdU,
                exceedanceRatePu = pu,
                shapeXi = 0.15,
                scaleBeta = meanFallback
            )
        }

        // PWM estimator for GPD:
        // b0 = mean(y), b1 = sum_{i=0..k-1} ((k - 1 - i) / (k * (k - 1))) * y_(i)
        // xi = 2 - b0 / (b0 - 2 * b1), beta = 2 * b0 * b1 / (b0 - 2 * b1)
        val k = exceedances.size
        val b0 = exceedances.average().coerceAtLeast(1e-6)
        var weightedSum = 0.0
        for (i in 0 until k) {
            val weight = (k - 1 - i).toDouble() / (k.toDouble() * (k - 1).toDouble())
            weightedSum += weight * exceedances[i]
        }
        val b1 = weightedSum.coerceAtLeast(1e-7)
        val denom = b0 - 2.0 * b1

        val (rawXi, rawBeta) = if (abs(denom) > 1e-7 && b1 > 0.0) {
            val estXi = 2.0 - (b0 / denom)
            val estBeta = (2.0 * b0 * b1) / denom
            estXi to estBeta
        } else {
            // Method-of-moments fallback
            val variance = exceedances.map { (it - b0) * (it - b0) }.average().coerceAtLeast(1e-9)
            val ratio = (b0 * b0) / variance
            0.5 * (1.0 - ratio) to 0.5 * b0 * (1.0 + ratio)
        }

        // Clamp shape parameter into stable financial fat-tail domain (-0.35 .. 0.65)
        val safeXi = rawXi.takeIf { it.isFinite() }?.coerceIn(-0.35, 0.65) ?: 0.15
        val safeBeta = rawBeta.takeIf { it.isFinite() && it > 1e-6 }?.coerceAtLeast(thresholdU * 0.25) ?: b0

        return GpdTailFit(
            tailSide = tailSide,
            sampleCount = n,
            exceedanceCount = nu,
            thresholdU = thresholdU,
            exceedanceRatePu = pu,
            shapeXi = safeXi,
            scaleBeta = safeBeta
        )
    }

    /**
     * Computes P(M > x) using fitted GPD above threshold u, and empirical interpolation below u.
     */
    fun exceedanceProbability(
        magnitudeLogReturn: Double,
        fit: GpdTailFit
    ): Double {
        val x = max(0.0, magnitudeLogReturn)
        if (x == 0.0) return 0.50

        if (x <= fit.thresholdU) {
            // Smooth empirical decay from 0.50 down to p_u at threshold u
            val ratio = (x / fit.thresholdU.coerceAtLeast(1e-6)).coerceIn(0.0, 1.0)
            return (0.50 + (fit.exceedanceRatePu - 0.50) * sqrt(ratio)).coerceIn(0.001, 0.99)
        }

        val excess = x - fit.thresholdU
        val xi = fit.shapeXi
        val beta = fit.scaleBeta.coerceAtLeast(1e-6)

        val tailCondProb = if (abs(xi) < 1e-4) {
            exp(-excess / beta)
        } else {
            val inner = 1.0 + xi * (excess / beta)
            if (inner <= 0.0) {
                0.0
            } else {
                inner.pow(-1.0 / xi)
            }
        }

        return (fit.exceedanceRatePu * tailCondProb).coerceIn(0.0005, 0.995)
    }

    /**
     * Evaluates a directional binary / breakout contract (e.g. Polymarket or limit target)
     * comparing GPD model tail probability against market-implied probability minus fee buffer.
     */
    fun evaluateContractEdge(
        symbol: String,
        currentPrice: Double,
        targetPrice: Double,
        marketImpliedProbPct: Double,
        feePct: Double = 2.0,
        prices: List<Double>
    ): EvtContractEvaluation {
        val safeCurrent = currentPrice.coerceAtLeast(1e-6)
        val safeTarget = targetPrice.coerceAtLeast(1e-6)
        val signedLogReturn = ln(safeTarget / safeCurrent)
        val tailSide = if (signedLogReturn >= 0.0) TailSide.UPPER else TailSide.LOWER
        val magnitudeX = abs(signedLogReturn)
        val requiredMovePct = ((safeTarget - safeCurrent) / safeCurrent) * 100.0

        val fit = fitTailPot(prices = prices, tailSide = tailSide)
        val modelProb = exceedanceProbability(magnitudeX, fit)
        val modelProbPct = (modelProb * 100.0).coerceIn(0.05, 99.5)

        val safeMarketProbPct = marketImpliedProbPct.coerceIn(1.0, 99.0)
        val netEdgePct = modelProbPct - safeMarketProbPct - feePct.coerceAtLeast(0.0)

        // Binary Kelly fraction for implied odds b = (1 - p_mkt) / p_mkt:
        val pModel = modelProbPct / 100.0
        val pMarket = safeMarketProbPct / 100.0
        val oddsB = ((1.0 - pMarket) / pMarket).coerceAtLeast(0.05)
        val rawKelly = ((oddsB * pModel - (1.0 - pModel)) / oddsB) * 100.0
        val cappedKelly = rawKelly.coerceIn(0.0, 25.0)

        val verdict = when {
            netEdgePct >= 2.5 -> EdgeVerdict.POSITIVE_EDGE
            netEdgePct > -1.5 -> EdgeVerdict.FAIR_VALUE
            else -> EdgeVerdict.NEGATIVE_EDGE
        }

        return EvtContractEvaluation(
            symbol = symbol,
            currentPrice = safeCurrent,
            targetPrice = safeTarget,
            requiredLogReturn = signedLogReturn,
            requiredMovePct = requiredMovePct,
            tailFit = fit,
            modelTailProbabilityPct = modelProbPct,
            marketImpliedProbabilityPct = safeMarketProbPct,
            feeAdjustedEdgePct = netEdgePct,
            kellyFractionPct = cappedKelly,
            verdict = verdict
        )
    }
}
