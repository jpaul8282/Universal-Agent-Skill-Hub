package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.Arrangement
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
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.Logout
import androidx.compose.material.icons.rounded.AccountBalanceWallet
import androidx.compose.material.icons.rounded.RestartAlt
import androidx.compose.material.icons.rounded.Speed
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalClipboardManager
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.data.model.MarketTicker
import com.example.data.model.PaperTrade
import com.example.data.model.PayoutNetwork
import com.example.data.model.RepoBackendDetails
import com.example.data.model.RiskProfile
import com.example.data.model.TradeSide
import com.example.data.model.TradeStatus
import com.example.data.model.TradingAccount
import com.example.data.model.WalletPayout
import com.example.data.security.AegisAuditEvent
import com.example.ui.components.AegisSecurityGridCard
import com.example.ui.components.CoinbasePayoutCard
import com.example.ui.components.UserProfileSettingsCard
import com.example.ui.components.WalletPayoutRowCard
import com.example.ui.components.formatPct
import com.example.ui.components.formatQty
import com.example.ui.components.formatUsd
import com.example.ui.theme.CrimsonCoral
import com.example.ui.theme.DeepCrimsonContainer
import com.example.ui.theme.DeepCyanContainer
import com.example.ui.theme.DeepMintContainer
import com.example.ui.theme.ElectricCyan
import com.example.ui.theme.ObsidianVoid
import com.example.ui.theme.SlateBorder
import com.example.ui.theme.SlateCardElevated
import com.example.ui.theme.SlateSurface
import com.example.ui.theme.SupersonicMint
import com.example.ui.viewmodel.MarketFeedState
import com.example.ui.viewmodel.StreamUiState

@Composable
fun PortfolioScreen(
    account: TradingAccount,
    userEmail: String? = null,
    marketState: MarketFeedState,
    tradesState: StreamUiState<List<PaperTrade>>,
    payoutsState: StreamUiState<List<WalletPayout>>,
    aegisStrictMode: Boolean = true,
    aegisAuditEvents: List<AegisAuditEvent> = emptyList(),
    aegisRepoDetails: RepoBackendDetails? = null,
    isMutating: Boolean,
    onCloseTrade: (PaperTrade, Double) -> Unit,
    onSubmitCoinbasePayout: (String, PayoutNetwork, Double) -> Unit,
    onUpdateAccountProfile: (String, String, RiskProfile) -> Unit = { _, _, _ -> },
    onToggleAegisStrictMode: (Boolean) -> Unit = {},
    onRunAegisAudit: () -> Unit = {},
    onShowMessage: (String) -> Unit,
    onResetBalance: () -> Unit,
    onSignOut: () -> Unit,
    modifier: Modifier = Modifier
) {
    val clipboard = LocalClipboardManager.current
    val tickers = (marketState as? MarketFeedState.Ready)?.tickers.orEmpty()
    val priceMap = remember(tickers) { tickers.associateBy { it.symbol } }
    val allTrades = (tradesState as? StreamUiState.Success)?.data.orEmpty()
    val allPayouts = (payoutsState as? StreamUiState.Success)?.data.orEmpty()
    val openTrades = remember(allTrades) {
        allTrades.filter { TradeStatus.fromRaw(it.status) == TradeStatus.FILLED }
    }
    val closedTrades = remember(allTrades) {
        allTrades.filter { TradeStatus.fromRaw(it.status) == TradeStatus.CLOSED }
    }

    val unrealizedPnl = remember(openTrades, priceMap) {
        openTrades.sumOf { trade ->
            val mark = priceMap[trade.symbol]?.priceUsd ?: trade.priceUsd
            when (TradeSide.fromRaw(trade.side)) {
                TradeSide.BUY -> (mark - trade.priceUsd) * trade.quantity
                TradeSide.SELL -> (trade.priceUsd - mark) * trade.quantity
            }
        }
    }
    val realizedPnl = remember(closedTrades) { closedTrades.sumOf { it.realizedPnlUsd } }
    val avgLatency = remember(allTrades) {
        if (allTrades.isEmpty()) 12L else allTrades.map { it.executionLatencyMs }.average().toLong()
    }
    val consecutiveLosses = remember(closedTrades) {
        var streak = 0
        for (trade in closedTrades) {
            if (trade.realizedPnlUsd < 0.0) streak++ else break
        }
        streak
    }

    LazyColumn(
        modifier = modifier.fillMaxSize(),
        contentPadding = PaddingValues(horizontal = 16.dp, vertical = 12.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        item {
            Card(
                colors = CardDefaults.cardColors(containerColor = SlateSurface),
                border = BorderStroke(1.dp, SlateBorder),
                shape = MaterialTheme.shapes.large
            ) {
                Column(modifier = Modifier.padding(16.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column {
                            Text(
                                text = "PAPER PORTFOLIO LEDGER",
                                style = MaterialTheme.typography.labelMedium,
                                color = ElectricCyan
                            )
                            Text(
                                text = account.displayName,
                                style = MaterialTheme.typography.titleLarge
                            )
                        }
                        Icon(
                            imageVector = Icons.Rounded.AccountBalanceWallet,
                            contentDescription = null,
                            tint = ElectricCyan
                        )
                    }

                    Spacer(modifier = Modifier.height(14.dp))

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        SummaryStatTile(
                            label = "AVAILABLE CASH",
                            value = formatUsd(account.cashBalanceUsd),
                            tint = ElectricCyan,
                            modifier = Modifier.weight(1f)
                        )
                        SummaryStatTile(
                            label = "UNREALIZED PNL",
                            value = formatUsd(unrealizedPnl),
                            tint = if (unrealizedPnl >= 0.0) SupersonicMint else CrimsonCoral,
                            modifier = Modifier.weight(1f)
                        )
                    }

                    Spacer(modifier = Modifier.height(8.dp))

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        SummaryStatTile(
                            label = "REALIZED PNL",
                            value = formatUsd(realizedPnl),
                            tint = if (realizedPnl >= 0.0) SupersonicMint else CrimsonCoral,
                            modifier = Modifier.weight(1f)
                        )
                        SummaryStatTile(
                            label = "NOFX 3-STRIKE GUARD",
                            value = if (consecutiveLosses >= 3) "HALT ($consecutiveLosses/3)" else "ARMED ($consecutiveLosses/3)",
                            tint = if (consecutiveLosses >= 3) CrimsonCoral else SupersonicMint,
                            modifier = Modifier.weight(1f)
                        )
                    }

                    Spacer(modifier = Modifier.height(6.dp))
                    Text(
                        text = "Avg Edge Latency: ${avgLatency}ms • HyperGrok human gate active",
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )

                    Spacer(modifier = Modifier.height(14.dp))

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        OutlinedButton(
                            onClick = onResetBalance,
                            enabled = !isMutating,
                            border = BorderStroke(1.dp, SlateBorder),
                            modifier = Modifier
                                .weight(1f)
                                .height(48.dp)
                                .testTag("reset_balance_button")
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.RestartAlt,
                                contentDescription = null,
                                modifier = Modifier.size(18.dp)
                            )
                            Spacer(modifier = Modifier.width(6.dp))
                            Text("Reset $100K")
                        }

                        OutlinedButton(
                            onClick = onSignOut,
                            border = BorderStroke(1.dp, CrimsonCoral.copy(alpha = 0.6f)),
                            modifier = Modifier
                                .weight(1f)
                                .height(48.dp)
                                .testTag("sign_out_button")
                        ) {
                            Icon(
                                imageVector = Icons.AutoMirrored.Rounded.Logout,
                                contentDescription = null,
                                tint = CrimsonCoral,
                                modifier = Modifier.size(18.dp)
                            )
                            Spacer(modifier = Modifier.width(6.dp))
                            Text("Sign Out", color = CrimsonCoral)
                        }
                    }
                }
            }
        }

        item(key = "user_profile_settings_card") {
            UserProfileSettingsCard(
                account = account,
                userEmail = userEmail,
                aegisStrictMode = aegisStrictMode,
                isMutating = isMutating,
                onUpdateAccountProfile = onUpdateAccountProfile,
                onShowMessage = onShowMessage
            )
        }

        item(key = "aegis_security_grid_card") {
            AegisSecurityGridCard(
                userId = account.userId,
                account = account,
                recentTrades = allTrades,
                strictMode = aegisStrictMode,
                auditEvents = aegisAuditEvents,
                repoDetails = aegisRepoDetails,
                onToggleStrictMode = onToggleAegisStrictMode,
                onRunAudit = onRunAegisAudit
            )
        }

        item(key = "coinbase_payout_card") {
            CoinbasePayoutCard(
                account = account,
                realizedPnlUsd = realizedPnl,
                recentPayouts = allPayouts,
                isMutating = isMutating,
                onSubmitPayout = onSubmitCoinbasePayout,
                onShowMessage = onShowMessage
            )
        }

        when (payoutsState) {
            is StreamUiState.Error -> {
                item {
                    Card(
                        colors = CardDefaults.cardColors(containerColor = DeepCrimsonContainer),
                        border = BorderStroke(1.dp, CrimsonCoral)
                    ) {
                        Text(
                            text = payoutsState.message,
                            style = MaterialTheme.typography.bodySmall,
                            color = CrimsonCoral,
                            modifier = Modifier.padding(16.dp)
                        )
                    }
                }
            }
            is StreamUiState.Success -> {
                if (allPayouts.isNotEmpty()) {
                    item {
                        Text(
                            text = "COINBASE WALLET PAYOUT RECEIPTS (${allPayouts.size})",
                            style = MaterialTheme.typography.labelMedium,
                            color = ElectricCyan,
                            modifier = Modifier.padding(top = 4.dp)
                        )
                    }
                    items(allPayouts, key = { "payout_${it.id}" }) { payout ->
                        WalletPayoutRowCard(
                            payout = payout,
                            onCopyReceipt = { copied ->
                                clipboard.setText(AnnotatedString(copied))
                                onShowMessage("Copied receipt to clipboard")
                            }
                        )
                    }
                }
            }
            StreamUiState.Loading -> Unit
        }

        when (tradesState) {
            StreamUiState.Loading -> {
                item {
                    CircularProgressIndicator(
                        modifier = Modifier.size(28.dp),
                        color = ElectricCyan
                    )
                }
            }
            is StreamUiState.Error -> {
                item {
                    Card(
                        colors = CardDefaults.cardColors(containerColor = DeepCrimsonContainer),
                        border = BorderStroke(1.dp, CrimsonCoral)
                    ) {
                        Text(
                            text = tradesState.message,
                            style = MaterialTheme.typography.bodySmall,
                            color = CrimsonCoral,
                            modifier = Modifier.padding(16.dp)
                        )
                    }
                }
            }
            is StreamUiState.Success -> {
                item {
                    Text(
                        text = "OPEN POSITIONS (${openTrades.size})",
                        style = MaterialTheme.typography.labelMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }

                if (openTrades.isEmpty()) {
                    item {
                        Card(
                            colors = CardDefaults.cardColors(containerColor = SlateSurface),
                            border = BorderStroke(1.dp, SlateBorder),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Text(
                                text = "No open positions. Execute a paper trade from the Terminal or Boss AI tab.",
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                                modifier = Modifier.padding(16.dp)
                            )
                        }
                    }
                } else {
                    items(openTrades, key = { "open_${it.id}" }) { trade ->
                        val markPrice = priceMap[trade.symbol]?.priceUsd ?: trade.priceUsd
                        OpenTradeCard(
                            trade = trade,
                            markPrice = markPrice,
                            isMutating = isMutating,
                            onClose = { onCloseTrade(trade, markPrice) }
                        )
                    }
                }

                item {
                    Text(
                        text = "EXECUTION HISTORY (${closedTrades.size})",
                        style = MaterialTheme.typography.labelMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        modifier = Modifier.padding(top = 6.dp)
                    )
                }

                if (closedTrades.isEmpty()) {
                    item {
                        Card(
                            colors = CardDefaults.cardColors(containerColor = SlateSurface),
                            border = BorderStroke(1.dp, SlateBorder),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Text(
                                text = "Closed trades and realized PnL will appear here.",
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                                modifier = Modifier.padding(16.dp)
                            )
                        }
                    }
                } else {
                    items(closedTrades, key = { "closed_${it.id}" }) { trade ->
                        ClosedTradeCard(trade = trade)
                    }
                }
            }
        }
    }
}

@Composable
private fun SummaryStatTile(
    label: String,
    value: String,
    tint: Color,
    modifier: Modifier = Modifier
) {
    Surface(
        modifier = modifier,
        color = SlateCardElevated,
        shape = RoundedCornerShape(12.dp),
        border = BorderStroke(1.dp, SlateBorder)
    ) {
        Column(modifier = Modifier.padding(12.dp)) {
            Text(
                text = label,
                style = MaterialTheme.typography.labelSmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
            Spacer(modifier = Modifier.height(4.dp))
            Text(
                text = value,
                style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                color = tint
            )
        }
    }
}

@Composable
private fun OpenTradeCard(
    trade: PaperTrade,
    markPrice: Double,
    isMutating: Boolean,
    onClose: () -> Unit
) {
    val side = TradeSide.fromRaw(trade.side)
    val unrealizedPnl = when (side) {
        TradeSide.BUY -> (markPrice - trade.priceUsd) * trade.quantity
        TradeSide.SELL -> (trade.priceUsd - markPrice) * trade.quantity
    }
    val pnlPct = if (trade.totalUsd > 0.0) (unrealizedPnl / trade.totalUsd) * 100.0 else 0.0
    val pnlColor = if (unrealizedPnl >= 0.0) SupersonicMint else CrimsonCoral

    Card(
        colors = CardDefaults.cardColors(containerColor = SlateCardElevated),
        border = BorderStroke(1.dp, pnlColor.copy(alpha = 0.45f)),
        shape = MaterialTheme.shapes.medium
    ) {
        Column(modifier = Modifier.padding(14.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Surface(
                        color = if (side == TradeSide.BUY) DeepMintContainer else DeepCrimsonContainer,
                        shape = RoundedCornerShape(6.dp)
                    ) {
                        Text(
                            text = side.name,
                            style = MaterialTheme.typography.labelSmall,
                            color = if (side == TradeSide.BUY) SupersonicMint else CrimsonCoral,
                            modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
                        )
                    }
                    Column {
                        Text(
                            text = "${trade.symbol} • ${formatQty(trade.quantity)}",
                            style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold)
                        )
                        Text(
                            text = trade.strategyName,
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }

                Column(horizontalAlignment = Alignment.End) {
                    Text(
                        text = formatUsd(unrealizedPnl),
                        style = MaterialTheme.typography.labelLarge,
                        color = pnlColor
                    )
                    Text(
                        text = formatPct(pnlPct),
                        style = MaterialTheme.typography.labelSmall,
                        color = pnlColor
                    )
                }
            }

            Spacer(modifier = Modifier.height(8.dp))

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Text(
                    text = "Entry ${formatUsd(trade.priceUsd)} • Mark ${formatUsd(markPrice)}",
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(
                        imageVector = Icons.Rounded.Speed,
                        contentDescription = null,
                        tint = ElectricCyan,
                        modifier = Modifier.size(13.dp)
                    )
                    Spacer(modifier = Modifier.width(3.dp))
                    Text(
                        text = "${trade.executionLatencyMs}ms",
                        style = MaterialTheme.typography.labelSmall,
                        color = ElectricCyan
                    )
                }
            }

            Spacer(modifier = Modifier.height(6.dp))

            Text(
                text = "Skills: ${trade.skillComboSummary}",
                style = MaterialTheme.typography.labelSmall,
                color = ElectricCyan
            )

            Spacer(modifier = Modifier.height(10.dp))

            Button(
                onClick = onClose,
                enabled = !isMutating,
                colors = ButtonDefaults.buttonColors(
                    containerColor = DeepCyanContainer,
                    contentColor = ElectricCyan
                ),
                modifier = Modifier
                    .fillMaxWidth()
                    .height(48.dp)
                    .testTag("close_trade_button")
            ) {
                Text(
                    text = "Close Position at ${formatUsd(markPrice)}",
                    style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.SemiBold)
                )
            }
        }
    }
}

@Composable
private fun ClosedTradeCard(trade: PaperTrade) {
    val pnl = trade.realizedPnlUsd
    val pnlColor = if (pnl >= 0.0) SupersonicMint else CrimsonCoral
    Card(
        colors = CardDefaults.cardColors(containerColor = SlateSurface),
        border = BorderStroke(1.dp, SlateBorder),
        shape = MaterialTheme.shapes.medium
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(14.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = "${trade.side} ${trade.symbol} • ${formatUsd(trade.totalUsd)}",
                    style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.SemiBold)
                )
                Text(
                    text = "${trade.strategyName} (${trade.executionLatencyMs}ms)",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
                Text(
                    text = trade.skillComboSummary,
                    style = MaterialTheme.typography.labelSmall,
                    color = ElectricCyan
                )
            }
            Column(horizontalAlignment = Alignment.End) {
                Text(
                    text = formatUsd(pnl),
                    style = MaterialTheme.typography.labelLarge,
                    color = pnlColor
                )
                Text(
                    text = "CLOSED",
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
        }
    }
}
