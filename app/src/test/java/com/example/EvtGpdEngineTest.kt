package com.example

import com.example.data.quant.EdgeVerdict
import com.example.data.quant.EvtGpdEngine
import com.example.data.quant.TailSide
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test
import kotlin.math.abs

class EvtGpdEngineTest {

    private val btcSampleSeries = listOf(
        82100.0, 82450.0, 81900.0, 82600.0, 83100.0, 82750.0,
        84900.0, 85200.0, 84600.0, 87100.0, 86400.0, 85900.0,
        88500.0, 89200.0, 86800.0, 87400.0, 91200.0, 90400.0,
        88100.0, 89600.0, 92400.0, 91800.0, 94500.0, 93800.0
    )

    @Test
    fun logReturnsMatchLnRatioAndPreserveCount() {
        val prices = listOf(100.0, 110.0, 99.0)
        val returns = EvtGpdEngine.computeLogReturns(prices)
        assertEquals(2, returns.size)
        assertEquals(kotlin.math.ln(1.1), returns[0], 1e-9)
        assertEquals(kotlin.math.ln(99.0 / 110.0), returns[1], 1e-9)
    }

    @Test
    fun gpdFitProducesPositiveScaleAndBoundedShape() {
        val upperFit = EvtGpdEngine.fitTailPot(btcSampleSeries, TailSide.UPPER)
        val lowerFit = EvtGpdEngine.fitTailPot(btcSampleSeries, TailSide.LOWER)

        assertTrue(upperFit.scaleBeta > 0.0)
        assertTrue(upperFit.shapeXi in -0.35..0.65)
        assertTrue(upperFit.exceedanceRatePu in 0.03..0.45)

        assertTrue(lowerFit.scaleBeta > 0.0)
        assertTrue(lowerFit.shapeXi in -0.35..0.65)
        assertTrue(lowerFit.exceedanceRatePu in 0.03..0.45)
    }

    @Test
    fun exceedanceProbabilityMonotonicallyDecreasesForLargerTailMoves() {
        val fit = EvtGpdEngine.fitTailPot(btcSampleSeries, TailSide.UPPER)
        val pSmall = EvtGpdEngine.exceedanceProbability(0.01, fit)
        val pMedium = EvtGpdEngine.exceedanceProbability(0.03, fit)
        val pLarge = EvtGpdEngine.exceedanceProbability(0.07, fit)

        assertTrue("Expected P(M > 1%) >= P(M > 3%)", pSmall >= pMedium)
        assertTrue("Expected P(M > 3%) >= P(M > 7%)", pMedium >= pLarge)
        assertTrue(pLarge in 0.0005..0.995)
    }

    @Test
    fun contractEdgeFlagsPositiveEdgeWhenMarketUnderpricesTail() {
        val eval = EvtGpdEngine.evaluateContractEdge(
            symbol = "BTC",
            currentPrice = 93800.0,
            targetPrice = 96500.0, // ~2.88% upside move
            marketImpliedProbPct = 10.0,
            feePct = 2.0,
            prices = btcSampleSeries
        )

        assertEquals(TailSide.UPPER, eval.tailFit.tailSide)
        assertTrue(abs(eval.requiredMovePct - 2.878) < 0.1)
        assertTrue(eval.modelTailProbabilityPct > 10.0)
        assertEquals(EdgeVerdict.POSITIVE_EDGE, eval.verdict)
        assertTrue(eval.kellyFractionPct > 0.0)
    }
}
