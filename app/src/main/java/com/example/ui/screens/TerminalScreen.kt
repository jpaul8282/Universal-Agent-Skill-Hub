package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.TrendingDown
import androidx.compose.material.icons.automirrored.rounded.TrendingUp
import androidx.compose.material.icons.rounded.AutoAwesome
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.Hub
import androidx.compose.material.icons.rounded.Refresh
import androidx.compose.material.icons.rounded.Sync
import androidx.compose.material.icons.rounded.Tune
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.FilledTonalButton
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.data.model.BackendConnectorStatus
import com.example.data.model.BlockworksAssetSummary
import com.example.data.model.BlockworksResearchBrief
import com.example.data.model.ConnectorHealth
import com.example.data.model.EvtEdgeScan
import com.example.data.model.HyperliquidPerpMetric
import com.example.data.model.MarketTicker
import com.example.data.model.PaperTrade
import com.example.data.model.PolymarketContract
import com.example.data.model.RiskProfile
import com.example.data.model.TradeSide
import com.example.data.model.TradeStatus
import com.example.data.model.TradingAccount
import com.example.data.model.WorkflowSyncStatus
import com.example.data.quant.EvtContractEvaluation
import com.example.data.skills.AgentSkillCatalog
import com.example.ui.components.SparklineChart
import com.example.ui.components.TerminalBlockworksStrip
import com.example.ui.components.formatCompactUsd
import com.example.ui.components.formatPct
import com.example.ui.components.formatUsd
import com.example.ui.theme.CrimsonCoral
import com.example.ui.theme.DeepAmberContainer
import com.example.ui.theme.DeepCrimsonContainer
import com.example.ui.theme.DeepCyanContainer
import com.example.ui.theme.DeepMintContainer
import com.example.ui.theme.ElectricCyan
import com.example.ui.theme.ObsidianVoid
import com.example.ui.theme.SlateBorder
import com.example.ui.theme.SlateCardElevated
import com.example.ui.theme.SlateSurface
import com.example.ui.theme.SolarAmber
import com.example.ui.theme.SupersonicMint
import com.example.ui.viewmodel.MarketFeedState
import java.util.Locale

@Composable
fun TerminalScreen(
    account: TradingAccount,
    marketState: MarketFeedState,
    selectedSymbol: String,
    openTrades: List<PaperTrade>,
    workflowSyncStatus: WorkflowSyncStatus,
    isMutating: Boolean,
    onSelectTicker: (String) -> Unit,
    onRefreshMarkets: () -> Unit,
    onSetRiskProfile: (RiskProfile) -> Unit,
    onExecuteOrder: (MarketTicker, TradeSide, Double) -> Unit,
    onSyncPendingWorkflow: () -> Unit,
    onOpenBossAi: () -> Unit,
    onOpenSkillMixer: () -> Unit,
    onOpenBlockworks: () -> Unit = {},
    onSendEvtToBoss: (String) -> Unit = {},
    connectorStatuses: List<BackendConnectorStatus> = emptyList(),
    polymarketContracts: List<PolymarketContract> = emptyList(),
    hyperliquidPerps: Map<String, HyperliquidPerpMetric> = emptyMap(),
    blockworksAssets: List<BlockworksAssetSummary> = emptyList(),
    blockworksBriefs: List<BlockworksResearchBrief> = emptyList(),
    evtScans: List<EvtEdgeScan> = emptyList(),
    onSaveEvtScan: (EvtContractEvaluation, String) -> Unit = { _, _ -> },
    modifier: Modifier = Modifier
) {
    val tickers = (marketState as? MarketFeedState.Ready)?.tickers.orEmpty()
    val priceMap = remember(tickers) { tickers.associateBy { it.symbol } }
    val selectedTicker = tickers.firstOrNull { it.symbol == selectedSymbol } ?: tickers.firstOrNull()

    val integratedWorkflow = remember(account.activeBotName, account.activeSkillIds) {
        AgentSkillCatalog.buildIntegratedWorkflow(account.activeBotName, account.activeSkillIds)
    }

    val openPositionValue = remember(openTrades, priceMap) {
        openTrades.filter { TradeStatus.fromRaw(it.status) == TradeStatus.FILLED }
            .sumOf { trade ->
                val mark = priceMap[trade.symbol]?.priceUsd ?: trade.priceUsd
                val pnl = when (TradeSide.fromRaw(trade.side)) {
                    TradeSide.BUY -> (mark - trade.priceUsd) * trade.quantity
                    TradeSide.SELL -> (trade.priceUsd - mark) * trade.quantity
                }
                (trade.totalUsd + pnl).coerceAtLeast(0.0)
            }
    }
    val totalEquity = account.cashBalanceUsd + openPositionValue
    val totalPnlPct = ((totalEquity - 100_000.0) / 100_000.0) * 100.0
    val currentRisk = RiskProfile.fromRaw(account.riskProfile)

    var orderAmountInput by remember { mutableStateOf("2500") }

    LazyColumn(
        modifier = modifier.fillMaxSize(),
        contentPadding = PaddingValues(horizontal = 16.dp, vertical = 12.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        // 1. Supersonic Equity Hero Card
        item {
            Card(
                shape = MaterialTheme.shapes.large,
                colors = CardDefaults.cardColors(containerColor = SlateSurface),
                border = BorderStroke(1.dp, SlateBorder)
            ) {
                Box(modifier = Modifier.fillMaxWidth()) {
                    Image(
                        painter = painterResource(id = R.drawable.img_supersonic_banner),
                        contentDescription = null,
                        contentScale = ContentScale.Crop,
                        modifier = Modifier
                            .matchParentSize()
                            .alpha(0.22f)
                    )
                    Box(
                        modifier = Modifier
                            .matchParentSize()
                            .background(
                                Brush.horizontalGradient(
                                    colors = listOf(
                                        ObsidianVoid.copy(alpha = 0.92f),
                                        SlateSurface.copy(alpha = 0.72f)
                                    )
                                )
                            )
                    )
                    Column(modifier = Modifier.padding(16.dp)) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Column {
                                Text(
                                    text = account.activeBotName.uppercase(),
                                    style = MaterialTheme.typography.labelMedium,
                                    color = ElectricCyan
                                )
                                Text(
                                    text = formatUsd(totalEquity),
                                    style = MaterialTheme.typography.displaySmall,
                                    color = MaterialTheme.colorScheme.onSurface
                                )
                            }
                            Surface(
                                color = if (totalPnlPct >= 0.0) DeepMintContainer else DeepCrimsonContainer,
                                shape = RoundedCornerShape(50),
                                border = BorderStroke(
                                    1.dp,
                                    if (totalPnlPct >= 0.0) SupersonicMint.copy(alpha = 0.45f)
                                    else CrimsonCoral.copy(alpha = 0.45f)
                                )
                            ) {
                                Text(
                                    text = formatPct(totalPnlPct),
                                    style = MaterialTheme.typography.labelLarge,
                                    color = if (totalPnlPct >= 0.0) SupersonicMint else CrimsonCoral,
                                    modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp)
                                )
                            }
                        }

                        Spacer(modifier = Modifier.height(10.dp))

                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(
                                text = "Cash ${formatUsd(account.cashBalanceUsd)} • Open ${openTrades.count { TradeStatus.fromRaw(it.status) == TradeStatus.FILLED }}",
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                            Surface(
                                modifier = Modifier
                                    .clip(RoundedCornerShape(50))
                                    .clickable(onClick = onOpenSkillMixer)
                                    .testTag("open_skill_mixer_chip"),
                                color = SlateCardElevated,
                                border = BorderStroke(1.dp, ElectricCyan.copy(alpha = 0.35f))
                            ) {
                                Row(
                                    modifier = Modifier.padding(horizontal = 10.dp, vertical = 5.dp),
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Icon(
                                        imageVector = Icons.Rounded.Tune,
                                        contentDescription = null,
                                        tint = ElectricCyan,
                                        modifier = Modifier.size(14.dp)
                                    )
                                    Spacer(modifier = Modifier.width(5.dp))
                                    Text(
                                        text = "${integratedWorkflow.syncedSkills.size} Skills Synced",
                                        style = MaterialTheme.typography.labelSmall,
                                        color = ElectricCyan
                                    )
                                }
                            }
                        }

                        Spacer(modifier = Modifier.height(12.dp))

                        Row(
                            modifier = Modifier.horizontalScroll(rememberScrollState()),
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            RiskProfile.entries.forEach { profile ->
                                val selected = profile == currentRisk
                                FilterChip(
                                    selected = selected,
                                    onClick = { onSetRiskProfile(profile) },
                                    label = {
                                        Text(
                                            text = profile.label,
                                            style = MaterialTheme.typography.labelSmall
                                        )
                                    },
                                    colors = FilterChipDefaults.filterChipColors(
                                        selectedContainerColor = DeepCyanContainer,
                                        selectedLabelColor = ElectricCyan
                                    ),
                                    modifier = Modifier.testTag("risk_chip_${profile.name.lowercase()}")
                                )
                            }
                        }
                    }
                }
            }
        }

        // 2. Synced Agent Workflow Pipeline Card
        item {
            Card(
                shape = MaterialTheme.shapes.large,
                colors = CardDefaults.cardColors(containerColor = SlateSurface),
                border = BorderStroke(1.dp, SlateBorder),
                modifier = Modifier.testTag("dashboard_workflow_card")
            ) {
                Column(modifier = Modifier.padding(16.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Icon(
                                imageVector = Icons.Rounded.Hub,
                                contentDescription = null,
                                tint = ElectricCyan,
                                modifier = Modifier.size(18.dp)
                            )
                            Spacer(modifier = Modifier.width(6.dp))
                            Text(
                                text = "SYNCED AGENT WORKFLOW",
                                style = MaterialTheme.typography.labelMedium,
                                color = ElectricCyan
                            )
                        }

                        when (workflowSyncStatus) {
                            WorkflowSyncStatus.Synced -> {
                                Surface(
                                    color = DeepMintContainer,
                                    shape = RoundedCornerShape(50)
                                ) {
                                    Row(
                                        modifier = Modifier.padding(horizontal = 9.dp, vertical = 4.dp),
                                        verticalAlignment = Alignment.CenterVertically
                                    ) {
                                        Icon(
                                            imageVector = Icons.Rounded.CheckCircle,
                                            contentDescription = null,
                                            tint = SupersonicMint,
                                            modifier = Modifier.size(12.dp)
                                        )
                                        Spacer(modifier = Modifier.width(4.dp))
                                        Text(
                                            text = "SYNCED • ${integratedWorkflow.estimatedLatencyMs}ms",
                                            style = MaterialTheme.typography.labelSmall,
                                            color = SupersonicMint
                                        )
                                    }
                                }
                            }

                            WorkflowSyncStatus.Syncing -> {
                                Text(
                                    text = "SYNCING...",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = ElectricCyan
                                )
                            }

                            is WorkflowSyncStatus.PendingChanges -> {
                                Surface(
                                    modifier = Modifier
                                        .clip(RoundedCornerShape(50))
                                        .clickable(onClick = onSyncPendingWorkflow)
                                        .testTag("dashboard_sync_now_chip"),
                                    color = DeepAmberContainer,
                                    border = BorderStroke(1.dp, SolarAmber)
                                ) {
                                    Row(
                                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp),
                                        verticalAlignment = Alignment.CenterVertically
                                    ) {
                                        Icon(
                                            imageVector = Icons.Rounded.Sync,
                                            contentDescription = null,
                                            tint = SolarAmber,
                                            modifier = Modifier.size(12.dp)
                                        )
                                        Spacer(modifier = Modifier.width(4.dp))
                                        Text(
                                            text = "SYNC ${workflowSyncStatus.stagedIds.size} DRAFT",
                                            style = MaterialTheme.typography.labelSmall,
                                            color = SolarAmber
                                        )
                                    }
                                }
                            }
                        }
                    }

                    Spacer(modifier = Modifier.height(10.dp))

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        integratedWorkflow.stages.forEach { snap ->
                            val primarySkill = snap.activeSkills.firstOrNull()
                            val accent = primarySkill?.let { Color(it.accentHex) } ?: MaterialTheme.colorScheme.onSurfaceVariant
                            Surface(
                                modifier = Modifier
                                    .weight(1f)
                                    .clip(RoundedCornerShape(10.dp))
                                    .clickable(onClick = onOpenSkillMixer),
                                color = if (snap.isCovered) SlateCardElevated else ObsidianVoid,
                                border = BorderStroke(
                                    1.dp,
                                    if (snap.isCovered) accent.copy(alpha = 0.5f) else SlateBorder
                                )
                            ) {
                                Column(modifier = Modifier.padding(8.dp)) {
                                    Text(
                                        text = "${snap.stage.stepNumber}. ${snap.stage.shortLabel}",
                                        style = MaterialTheme.typography.labelSmall,
                                        color = if (snap.isCovered) ElectricCyan else MaterialTheme.colorScheme.onSurfaceVariant,
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis
                                    )
                                    Spacer(modifier = Modifier.height(3.dp))
                                    Text(
                                        text = primarySkill?.provider ?: "Unassigned",
                                        style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                                        color = accent,
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis
                                    )
                                    Text(
                                        text = if (snap.activeSkills.size > 1) "+${snap.activeSkills.size - 1} more" else if (snap.isCovered) "Ready" else "Add skill",
                                        style = MaterialTheme.typography.labelSmall,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                                        maxLines = 1
                                    )
                                }
                            }
                        }
                    }

                    Spacer(modifier = Modifier.height(10.dp))

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = "Readiness ${integratedWorkflow.readinessPct}% • ${AgentSkillCatalog.buildComboSummary(account.activeSkillIds)}",
                            style = MaterialTheme.typography.labelSmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                            modifier = Modifier.weight(1f)
                        )
                        Spacer(modifier = Modifier.width(8.dp))
                        Text(
                            text = "Browse Skills →",
                            style = MaterialTheme.typography.labelMedium,
                            color = ElectricCyan,
                            modifier = Modifier
                                .clip(RoundedCornerShape(6.dp))
                                .clickable(onClick = onOpenSkillMixer)
                                .padding(horizontal = 6.dp, vertical = 4.dp)
                                .testTag("dashboard_browse_skills_link")
                        )
                    }
                }
            }
        }

        // 3. Live Market Feed Header + Strip
        item {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column {
                    Text(
                        text = "LIVE MARKET TELEMETRY",
                        style = MaterialTheme.typography.labelMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                    val source = (marketState as? MarketFeedState.Ready)?.sourceLabel ?: "Connecting..."
                    Text(
                        text = source,
                        style = MaterialTheme.typography.bodySmall,
                        color = SupersonicMint
                    )
                }
                IconButton(
                    onClick = onRefreshMarkets,
                    modifier = Modifier
                        .minimumInteractiveComponentSize()
                        .testTag("refresh_markets_button")
                ) {
                    Icon(
                        imageVector = Icons.Rounded.Refresh,
                        contentDescription = "Refresh live market prices",
                        tint = ElectricCyan
                    )
                }
            }
        }

        if (connectorStatuses.isNotEmpty()) {
            item {
                LazyRow(
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    modifier = Modifier.testTag("backend_connectors_strip")
                ) {
                    items(connectorStatuses, key = { it.id }) { conn ->
                        val statusColor = when (conn.health) {
                            ConnectorHealth.CONNECTED -> SupersonicMint
                            ConnectorHealth.CONNECTING -> ElectricCyan
                            ConnectorHealth.DEGRADED -> SolarAmber
                        }
                        Surface(
                            color = SlateSurface,
                            shape = RoundedCornerShape(10.dp),
                            border = BorderStroke(1.dp, statusColor.copy(alpha = 0.45f))
                        ) {
                            Row(
                                modifier = Modifier.padding(horizontal = 10.dp, vertical = 7.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Box(
                                    modifier = Modifier
                                        .size(7.dp)
                                        .clip(CircleShape)
                                        .background(statusColor)
                                )
                                Spacer(modifier = Modifier.width(6.dp))
                                Column {
                                    Text(
                                        text = conn.name,
                                        style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                                        color = MaterialTheme.colorScheme.onSurface
                                    )
                                    Text(
                                        text = conn.detail,
                                        style = MaterialTheme.typography.labelSmall,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant
                                    )
                                }
                            }
                        }
                    }
                }
            }
        }

        when (marketState) {
            MarketFeedState.Loading -> {
                item {
                    Card(
                        colors = CardDefaults.cardColors(containerColor = SlateSurface),
                        border = BorderStroke(1.dp, SlateBorder),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(24.dp),
                            horizontalArrangement = Arrangement.Center,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            CircularProgressIndicator(
                                modifier = Modifier.size(24.dp),
                                color = ElectricCyan,
                                strokeWidth = 2.5.dp
                            )
                            Spacer(modifier = Modifier.width(12.dp))
                            Text(
                                text = "Streaming live exchange tickers...",
                                style = MaterialTheme.typography.bodyMedium,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                    }
                }
            }

            is MarketFeedState.Error -> {
                item {
                    Card(
                        colors = CardDefaults.cardColors(containerColor = DeepCrimsonContainer),
                        border = BorderStroke(1.dp, CrimsonCoral),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Column(modifier = Modifier.padding(16.dp)) {
                            Text(
                                text = "Live Feed Interrupted",
                                style = MaterialTheme.typography.titleMedium,
                                color = CrimsonCoral
                            )
                            Spacer(modifier = Modifier.height(4.dp))
                            Text(
                                text = marketState.message,
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurface
                            )
                            Spacer(modifier = Modifier.height(10.dp))
                            FilledTonalButton(onClick = onRefreshMarkets) {
                                Text("Retry Feed")
                            }
                        }
                    }
                }
            }

            is MarketFeedState.Ready -> {
                item {
                    LazyRow(
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        items(marketState.tickers, key = { it.symbol }) { ticker ->
                            val isSelected = ticker.symbol == selectedTicker?.symbol
                            val isPositive = ticker.change24hPct >= 0.0
                            Surface(
                                modifier = Modifier
                                    .clip(MaterialTheme.shapes.medium)
                                    .clickable { onSelectTicker(ticker.symbol) }
                                    .testTag("ticker_pill_${ticker.symbol}"),
                                color = if (isSelected) SlateCardElevated else SlateSurface,
                                border = BorderStroke(
                                    1.dp,
                                    if (isSelected) ElectricCyan else SlateBorder
                                )
                            ) {
                                Column(
                                    modifier = Modifier.padding(horizontal = 14.dp, vertical = 10.dp)
                                ) {
                                    Text(
                                        text = ticker.symbol,
                                        style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold),
                                        color = if (isSelected) ElectricCyan else MaterialTheme.colorScheme.onSurface
                                    )
                                    Text(
                                        text = formatUsd(ticker.priceUsd),
                                        style = MaterialTheme.typography.labelLarge,
                                        color = MaterialTheme.colorScheme.onSurface
                                    )
                                    Text(
                                        text = formatPct(ticker.change24hPct),
                                        style = MaterialTheme.typography.labelSmall,
                                        color = if (isPositive) SupersonicMint else CrimsonCoral
                                    )
                                }
                            }
                        }
                    }
                }

                // 4. Selected Asset Chart + Paper Order Ticket
                if (selectedTicker != null) {
                    item {
                        val isPositive = selectedTicker.change24hPct >= 0.0
                        val chartColor = if (isPositive) SupersonicMint else CrimsonCoral
                        Card(
                            shape = MaterialTheme.shapes.large,
                            colors = CardDefaults.cardColors(containerColor = SlateSurface),
                            border = BorderStroke(1.dp, SlateBorder)
                        ) {
                            Column(modifier = Modifier.padding(16.dp)) {
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.Top
                                ) {
                                    Column {
                                        Text(
                                            text = "${selectedTicker.name} (${selectedTicker.symbol}/USD)",
                                            style = MaterialTheme.typography.titleMedium,
                                            color = MaterialTheme.colorScheme.onSurface
                                        )
                                        Text(
                                            text = formatUsd(selectedTicker.priceUsd),
                                            style = MaterialTheme.typography.headlineMedium,
                                            color = chartColor
                                        )
                                    }
                                    Column(horizontalAlignment = Alignment.End) {
                                        Row(verticalAlignment = Alignment.CenterVertically) {
                                            Icon(
                                                imageVector = if (isPositive) {
                                                    Icons.AutoMirrored.Rounded.TrendingUp
                                                } else {
                                                    Icons.AutoMirrored.Rounded.TrendingDown
                                                },
                                                contentDescription = null,
                                                tint = chartColor,
                                                modifier = Modifier.size(18.dp)
                                            )
                                            Spacer(modifier = Modifier.width(4.dp))
                                            Text(
                                                text = formatPct(selectedTicker.change24hPct),
                                                style = MaterialTheme.typography.labelLarge,
                                                color = chartColor
                                            )
                                        }
                                        Text(
                                            text = "Vol ${formatCompactUsd(selectedTicker.volume24hUsd)}",
                                            style = MaterialTheme.typography.labelSmall,
                                            color = MaterialTheme.colorScheme.onSurfaceVariant
                                        )
                                    }
                                }

                                Spacer(modifier = Modifier.height(12.dp))

                                Box(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .height(140.dp)
                                ) {
                                    SparklineChart(
                                        points = selectedTicker.sparkline7d,
                                        lineColor = chartColor
                                    )
                                }

                                Spacer(modifier = Modifier.height(10.dp))

                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.SpaceBetween
                                ) {
                                    Text(
                                        text = "24H LOW ${formatUsd(selectedTicker.low24h)}",
                                        style = MaterialTheme.typography.labelSmall,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant
                                    )
                                    Text(
                                        text = "24H HIGH ${formatUsd(selectedTicker.high24h)}",
                                        style = MaterialTheme.typography.labelSmall,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant
                                    )
                                }

                                val perp = hyperliquidPerps[selectedTicker.symbol]
                                if (perp != null) {
                                    Spacer(modifier = Modifier.height(8.dp))
                                    Surface(
                                        color = ObsidianVoid,
                                        shape = RoundedCornerShape(8.dp),
                                        border = BorderStroke(1.dp, ElectricCyan.copy(alpha = 0.35f)),
                                        modifier = Modifier.fillMaxWidth()
                                    ) {
                                        Row(
                                            modifier = Modifier
                                                .fillMaxWidth()
                                                .padding(horizontal = 10.dp, vertical = 6.dp),
                                            horizontalArrangement = Arrangement.SpaceBetween
                                        ) {
                                            Text(
                                                text = "HL Perp ${formatUsd(perp.markPrice)}",
                                                style = MaterialTheme.typography.labelSmall,
                                                color = ElectricCyan
                                            )
                                            Text(
                                                text = "Funding ${String.format(Locale.US, "%+.4f%%", perp.fundingRateHourly * 100.0)}/hr",
                                                style = MaterialTheme.typography.labelSmall,
                                                color = if (perp.fundingRateHourly >= 0.0) SupersonicMint else CrimsonCoral
                                            )
                                        }
                                    }
                                }

                                Spacer(modifier = Modifier.height(14.dp))

                                Text(
                                    text = "INSTANT PAPER ORDER • ${AgentSkillCatalog.buildComboSummary(account.activeSkillIds)}",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = ElectricCyan
                                )
                                Spacer(modifier = Modifier.height(8.dp))

                                Row(
                                    modifier = Modifier.horizontalScroll(rememberScrollState()),
                                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                                ) {
                                    listOf(500.0, 2500.0, 10000.0).forEach { preset ->
                                        Surface(
                                            modifier = Modifier
                                                .clip(RoundedCornerShape(8.dp))
                                                .clickable { orderAmountInput = preset.toInt().toString() },
                                            color = SlateCardElevated,
                                            border = BorderStroke(1.dp, SlateBorder)
                                        ) {
                                            Text(
                                                text = "$${preset.toInt()}",
                                                style = MaterialTheme.typography.labelMedium,
                                                color = MaterialTheme.colorScheme.onSurface,
                                                modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp)
                                            )
                                        }
                                    }
                                    Surface(
                                        modifier = Modifier
                                            .clip(RoundedCornerShape(8.dp))
                                            .clickable {
                                                val maxAlloc = (account.cashBalanceUsd * currentRisk.maxPositionPct)
                                                    .coerceAtLeast(100.0)
                                                orderAmountInput = maxAlloc.toInt().toString()
                                            },
                                        color = DeepCyanContainer,
                                        border = BorderStroke(1.dp, ElectricCyan.copy(alpha = 0.4f))
                                    ) {
                                        Text(
                                            text = "Risk ${(currentRisk.maxPositionPct * 100).toInt()}%",
                                            style = MaterialTheme.typography.labelMedium,
                                            color = ElectricCyan,
                                            modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp)
                                        )
                                    }
                                }

                                Spacer(modifier = Modifier.height(10.dp))

                                OutlinedTextField(
                                    value = orderAmountInput,
                                    onValueChange = { raw ->
                                        orderAmountInput = raw.filter { it.isDigit() || it == '.' }
                                    },
                                    label = { Text("Order Notional (USD)") },
                                    singleLine = true,
                                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                                    colors = OutlinedTextFieldDefaults.colors(
                                        focusedBorderColor = ElectricCyan,
                                        unfocusedBorderColor = SlateBorder
                                    ),
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .testTag("order_amount_input")
                                )

                                Spacer(modifier = Modifier.height(12.dp))

                                val parsedAmount = orderAmountInput.toDoubleOrNull() ?: 0.0
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                                ) {
                                    Button(
                                        onClick = {
                                            if (parsedAmount > 0.0) {
                                                onExecuteOrder(selectedTicker, TradeSide.BUY, parsedAmount)
                                            }
                                        },
                                        enabled = !isMutating && parsedAmount > 0.0,
                                        colors = ButtonDefaults.buttonColors(
                                            containerColor = SupersonicMint,
                                            contentColor = ObsidianVoid
                                        ),
                                        modifier = Modifier
                                            .weight(1f)
                                            .height(48.dp)
                                            .testTag("buy_order_button")
                                    ) {
                                        Text(
                                            text = "BUY ${selectedTicker.symbol}",
                                            style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold)
                                        )
                                    }

                                    Button(
                                        onClick = {
                                            if (parsedAmount > 0.0) {
                                                onExecuteOrder(selectedTicker, TradeSide.SELL, parsedAmount)
                                            }
                                        },
                                        enabled = !isMutating && parsedAmount > 0.0,
                                        colors = ButtonDefaults.buttonColors(
                                            containerColor = CrimsonCoral,
                                            contentColor = ObsidianVoid
                                        ),
                                        modifier = Modifier
                                            .weight(1f)
                                            .height(48.dp)
                                            .testTag("sell_order_button")
                                    ) {
                                        Text(
                                            text = "SHORT ${selectedTicker.symbol}",
                                            style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold)
                                        )
                                    }
                                }

                                Spacer(modifier = Modifier.height(10.dp))

                                FilledTonalButton(
                                    onClick = onOpenBossAi,
                                    colors = ButtonDefaults.filledTonalButtonColors(
                                        containerColor = DeepCyanContainer,
                                        contentColor = ElectricCyan
                                    ),
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .height(48.dp)
                                        .testTag("launch_boss_ai_shortcut")
                                ) {
                                    Icon(
                                        imageVector = Icons.Rounded.AutoAwesome,
                                        contentDescription = null,
                                        modifier = Modifier.size(18.dp)
                                    )
                                    Spacer(modifier = Modifier.width(8.dp))
                                    Text(
                                        text = "Synthesize ${selectedTicker.symbol} Signal with Boss AI",
                                        style = MaterialTheme.typography.titleSmall
                                    )
                                }
                            }
                        }
                    }

                    // 4b. Hypersonic EVT & GPD Tail-Risk Engine
                    item {
                        com.example.ui.components.EvtTailRiskCard(
                            ticker = selectedTicker,
                            onSendEvtToBoss = onSendEvtToBoss,
                            polymarketContracts = polymarketContracts,
                            savedScans = evtScans,
                            isMutating = isMutating,
                            onSaveEvtScan = onSaveEvtScan
                        )
                    }
                }

                if (blockworksAssets.isNotEmpty() || blockworksBriefs.isNotEmpty()) {
                    item {
                        TerminalBlockworksStrip(
                            assets = blockworksAssets,
                            briefs = blockworksBriefs,
                            onOpenBlockworks = onOpenBlockworks
                        )
                    }
                }

                // 5. Full Market Watchlist
                item {
                    Text(
                        text = "MARKET WATCHLIST",
                        style = MaterialTheme.typography.labelMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        modifier = Modifier.padding(top = 4.dp)
                    )
                }

                items(marketState.tickers, key = { "watch_${it.id}" }) { ticker ->
                    val isPositive = ticker.change24hPct >= 0.0
                    val trendColor = if (isPositive) SupersonicMint else CrimsonCoral
                    Card(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clickable { onSelectTicker(ticker.symbol) },
                        colors = CardDefaults.cardColors(
                            containerColor = if (ticker.symbol == selectedTicker?.symbol) {
                                SlateCardElevated
                            } else {
                                SlateSurface
                            }
                        ),
                        border = BorderStroke(
                            1.dp,
                            if (ticker.symbol == selectedTicker?.symbol) ElectricCyan.copy(alpha = 0.6f)
                            else SlateBorder
                        )
                    ) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(horizontal = 14.dp, vertical = 12.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                modifier = Modifier.weight(1.1f)
                            ) {
                                Box(
                                    modifier = Modifier
                                        .size(38.dp)
                                        .clip(CircleShape)
                                        .background(SlateCardElevated),
                                    contentAlignment = Alignment.Center
                                ) {
                                    Text(
                                        text = ticker.symbol.take(3),
                                        style = MaterialTheme.typography.labelMedium,
                                        color = ElectricCyan
                                    )
                                }
                                Spacer(modifier = Modifier.width(10.dp))
                                Column {
                                    Text(
                                        text = ticker.symbol,
                                        style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold)
                                    )
                                    Text(
                                        text = ticker.name,
                                        style = MaterialTheme.typography.bodySmall,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant
                                    )
                                }
                            }

                            Box(
                                modifier = Modifier
                                    .width(74.dp)
                                    .height(34.dp)
                            ) {
                                SparklineChart(
                                    points = ticker.sparkline7d,
                                    lineColor = trendColor,
                                    showGrid = false
                                )
                            }

                            Column(
                                horizontalAlignment = Alignment.End,
                                modifier = Modifier.weight(1f)
                            ) {
                                Text(
                                    text = formatUsd(ticker.priceUsd),
                                    style = MaterialTheme.typography.labelLarge
                                )
                                Text(
                                    text = formatPct(ticker.change24hPct),
                                    style = MaterialTheme.typography.labelSmall,
                                    color = trendColor
                                )
                            }
                        }
                    }
                }
            }
        }
    }
}
