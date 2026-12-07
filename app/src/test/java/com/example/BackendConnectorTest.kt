package com.example

import com.example.data.model.CloudWikiLog
import com.example.data.model.CloudWikiPage
import com.example.data.model.ConnectorHealth
import com.example.data.model.EvtEdgeScan
import com.example.data.network.MarketRepository
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class BackendConnectorTest {

    @Test
    fun connectorTelemetryReportsConnectedWhenFeedsSucceed() {
        val repo = MarketRepository()
        val statuses = repo.buildConnectorTelemetry(
            spotSourceLabel = "CoinGecko Live",
            spotOk = true,
            polyCount = 12,
            polyOk = true,
            hlCount = 140,
            hlOk = true
        )

        assertEquals(3, statuses.size)
        assertTrue(statuses.all { it.health == ConnectorHealth.CONNECTED })
        assertEquals("CoinGecko Live", statuses[0].name)
        assertEquals("12 live contracts synced", statuses[1].detail)
        assertEquals("140 perp funding feeds", statuses[2].detail)
    }

    @Test
    fun connectorTelemetryReportsDegradedWhenFeedUnavailable() {
        val repo = MarketRepository()
        val statuses = repo.buildConnectorTelemetry(
            spotSourceLabel = null,
            spotOk = false,
            polyCount = 0,
            polyOk = false,
            hlCount = 0,
            hlOk = false
        )

        assertEquals(3, statuses.size)
        assertTrue(statuses.all { it.health == ConnectorHealth.DEGRADED })
    }

    @Test
    fun firestoreModelsProvideSafeNoArgDefaults() {
        val page = CloudWikiPage()
        val log = CloudWikiLog()
        val scan = EvtEdgeScan()

        assertEquals("", page.slug)
        assertEquals("INGEST", log.action)
        assertEquals("BTC", scan.symbol)
        assertEquals("FAIR_VALUE", scan.verdict)
    }
}
