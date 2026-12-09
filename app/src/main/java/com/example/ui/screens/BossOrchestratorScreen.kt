package com.example.ui.screens

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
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
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.AutoAwesome
import androidx.compose.material.icons.rounded.BookmarkAdd
import androidx.compose.material.icons.rounded.Code
import androidx.compose.material.icons.rounded.ExpandLess
import androidx.compose.material.icons.rounded.ExpandMore
import androidx.compose.material.icons.rounded.PlayArrow
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.FilledTonalButton
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.data.model.BotSignalSynthesis
import com.example.data.model.BotStrategy
import com.example.data.model.MarketTicker
import com.example.data.model.MultiAgentConsensusResult
import com.example.data.model.RiskProfile
import com.example.data.model.SignalAction
import com.example.data.model.StrategyStatus
import com.example.data.model.TradingAccount
import com.example.data.security.AegisAuditEvent
import com.example.data.security.AegisSecurityGrid
import com.example.data.skills.AgentSkillCatalog
import com.example.ui.components.AegisBossShieldBanner
import com.example.ui.components.AwsCliSwarmLanesStrip
import com.example.ui.components.CloudflareEdgeDeployCard
import com.example.ui.components.MultiAgentVerdictsSection
import com.example.ui.components.formatPct
import com.example.ui.components.formatUsd
import com.example.ui.theme.CrimsonCoral
import com.example.ui.theme.DeepAmberContainer
import com.example.ui.theme.DeepCrimsonContainer
import com.example.ui.theme.DeepCyanContainer
import com.example.ui.theme.DeepMintContainer
import com.example.ui.theme.ElectricCyan
import com.example.ui.theme.JetBrainsMonoFontFamily
import com.example.ui.theme.ObsidianVoid
import com.example.ui.theme.SlateBorder
import com.example.ui.theme.SlateCardElevated
import com.example.ui.theme.SlateSurface
import com.example.ui.theme.SolarAmber
import com.example.ui.theme.SupersonicMint
import com.example.ui.viewmodel.AiOrchestrationState
import com.example.ui.viewmodel.MarketFeedState
import com.example.ui.viewmodel.StreamUiState
import java.util.Locale

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun BossOrchestratorScreen(
    account: TradingAccount,
    marketState: MarketFeedState,
    selectedSymbol: String,
    aiState: AiOrchestrationState,
    strategiesState: StreamUiState<List<BotStrategy>>,
    isMutating: Boolean,
    onSelectTicker: (String) -> Unit,
    onRunOrchestrator: (MarketTicker, String) -> Unit,
    onExecuteSynthesis: (BotSignalSynthesis, MarketTicker) -> Unit,
    onSaveSynthesis: (BotSignalSynthesis) -> Unit,
    onUpdateStrategyStatus: (String, StrategyStatus) -> Unit,
    onOpenSkillMixer: () -> Unit,
    consensusResult: MultiAgentConsensusResult? = null,
    aegisStrictMode: Boolean = true,
    aegisAuditEvents: List<AegisAuditEvent> = emptyList(),
    onShowMessage: (String) -> Unit = {},
    pendingDirective: String? = null,
    onConsumePendingDirective: () -> Unit = {},
    modifier: Modifier = Modifier
) {
    val tickers = (marketState as? MarketFeedState.Ready)?.tickers.orEmpty()
    val selectedTicker = tickers.firstOrNull { it.symbol == selectedSymbol } ?: tickers.firstOrNull()
    val activeSkills = remember(account.activeSkillIds) {
        AgentSkillCatalog.skillsByIds(account.activeSkillIds)
    }
    var directiveText by remember {
        mutableStateOf("Hunt momentum breakouts with 2:1+ reward-to-risk and tight ATR stop-loss.")
    }
    androidx.compose.runtime.LaunchedEffect(pendingDirective) {
        if (!pendingDirective.isNullOrBlank()) {
            directiveText = pendingDirective
            onConsumePendingDirective()
        }
    }
    var showAgentsMd by remember { mutableStateOf(false) }

    LazyColumn(
        modifier = modifier.fillMaxSize(),
        contentPadding = PaddingValues(horizontal = 16.dp, vertical = 12.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp)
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
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Icon(
                                imageVector = Icons.Rounded.AutoAwesome,
                                contentDescription = null,
                                tint = ElectricCyan
                            )
                            Spacer(modifier = Modifier.width(8.dp))
                            Text(
                                text = "CLI BOSS ORCHESTRATOR",
                                style = MaterialTheme.typography.labelMedium,
                                color = ElectricCyan
                            )
                        }
                        Surface(
                            modifier = Modifier
                                .clip(RoundedCornerShape(50))
                                .clickable(onClick = onOpenSkillMixer),
                            color = SlateCardElevated,
                            border = BorderStroke(1.dp, ElectricCyan.copy(alpha = 0.35f))
                        ) {
                            Text(
                                text = "Edit Mix (${activeSkills.size})",
                                style = MaterialTheme.typography.labelSmall,
                                color = ElectricCyan,
                                modifier = Modifier.padding(horizontal = 10.dp, vertical = 5.dp)
                            )
                        }
                    }

                    Spacer(modifier = Modifier.height(10.dp))

                    FlowRow(
                        horizontalArrangement = Arrangement.spacedBy(6.dp),
                        verticalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        activeSkills.forEach { skill ->
                            val accent = Color(skill.accentHex)
                            Surface(
                                color = accent.copy(alpha = 0.14f),
                                shape = RoundedCornerShape(6.dp),
                                border = BorderStroke(1.dp, accent.copy(alpha = 0.4f))
                            ) {
                                Text(
                                    text = "${skill.workflowStage.stepNumber}. ${skill.provider} • ${skill.name}",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = accent,
                                    modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
                                )
                            }
                        }
                    }

                    Spacer(modifier = Modifier.height(12.dp))

                    AwsCliSwarmLanesStrip(
                        activeSkills = activeSkills,
                        consensusResult = consensusResult,
                        isRunning = aiState is AiOrchestrationState.Streaming
                    )

                    Spacer(modifier = Modifier.height(10.dp))

                    AegisBossShieldBanner(
                        identityDigest = AegisSecurityGrid.computeIdentityDigest(
                            account.userId,
                            account.activeBotName
                        ),
                        strictMode = aegisStrictMode,
                        lastEvent = aegisAuditEvents.firstOrNull()
                    )

                    Spacer(modifier = Modifier.height(14.dp))

                    if (tickers.isNotEmpty()) {
                        Text(
                            text = "TARGET ASSET",
                            style = MaterialTheme.typography.labelSmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                        Spacer(modifier = Modifier.height(6.dp))
                        Row(
                            modifier = Modifier.horizontalScroll(rememberScrollState()),
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            tickers.forEach { ticker ->
                                val isSel = ticker.symbol == selectedTicker?.symbol
                                Surface(
                                    modifier = Modifier
                                        .clip(RoundedCornerShape(8.dp))
                                        .clickable { onSelectTicker(ticker.symbol) },
                                    color = if (isSel) DeepCyanContainer else SlateCardElevated,
                                    border = BorderStroke(
                                        1.dp,
                                        if (isSel) ElectricCyan else SlateBorder
                                    )
                                ) {
                                    Text(
                                        text = "${ticker.symbol} ${formatUsd(ticker.priceUsd)}",
                                        style = MaterialTheme.typography.labelMedium,
                                        color = if (isSel) ElectricCyan else MaterialTheme.colorScheme.onSurface,
                                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 7.dp)
                                    )
                                }
                            }
                        }
                        Spacer(modifier = Modifier.height(12.dp))
                    }

                    Row(
                        modifier = Modifier.horizontalScroll(rememberScrollState()),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        listOf(
                            "Momentum Breakout" to "Detect supersonic momentum breakout with volume confirmation and 2.5:1 R:R.",
                            "Mean Reversion" to "Identify oversold mean-reversion bounce near 24h low with strict stop.",
                            "Volatility Hedge" to "Assess downside tail risk using NVIDIA Monte Carlo bands and conservative sizing."
                        ).forEach { (chipLabel, promptBody) ->
                            Surface(
                                modifier = Modifier
                                    .clip(RoundedCornerShape(50))
                                    .clickable { directiveText = promptBody },
                                color = SlateCardElevated,
                                border = BorderStroke(1.dp, SlateBorder)
                            ) {
                                Text(
                                    text = chipLabel,
                                    style = MaterialTheme.typography.labelSmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                                    modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp)
                                )
                            }
                        }
                    }

                    Spacer(modifier = Modifier.height(10.dp))

                    OutlinedTextField(
                        value = directiveText,
                        onValueChange = { directiveText = it },
                        label = { Text("Boss Agent Trading Directive") },
                        minLines = 2,
                        maxLines = 4,
                        colors = OutlinedTextFieldDefaults.colors(
                            focusedBorderColor = ElectricCyan,
                            unfocusedBorderColor = SlateBorder
                        ),
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("boss_directive_input")
                    )

                    Spacer(modifier = Modifier.height(12.dp))

                    val streamingState = aiState as? AiOrchestrationState.Streaming
                    Button(
                        onClick = {
                            if (selectedTicker != null) {
                                onRunOrchestrator(selectedTicker, directiveText)
                            }
                        },
                        enabled = streamingState == null && selectedTicker != null,
                        colors = ButtonDefaults.buttonColors(
                            containerColor = ElectricCyan,
                            contentColor = ObsidianVoid
                        ),
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(52.dp)
                            .testTag("run_orchestrator_button")
                    ) {
                        if (streamingState != null) {
                            CircularProgressIndicator(
                                modifier = Modifier.size(20.dp),
                                color = ObsidianVoid,
                                strokeWidth = 2.5.dp
                            )
                            Spacer(modifier = Modifier.width(10.dp))
                            Text(
                                text = "Orchestrating (${streamingState.charsReceived} chars)...",
                                style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold)
                            )
                        } else {
                            Icon(
                                imageVector = Icons.Rounded.PlayArrow,
                                contentDescription = null
                            )
                            Spacer(modifier = Modifier.width(6.dp))
                            Text(
                                text = if (selectedTicker != null) {
                                    "Run Boss Agent on ${selectedTicker.symbol}"
                                } else {
                                    "Waiting for Live Market Feed..."
                                },
                                style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold)
                            )
                        }
                    }
                }
            }
        }

        when (aiState) {
            AiOrchestrationState.Idle -> {
                item {
                    Card(
                        colors = CardDefaults.cardColors(containerColor = SlateSurface),
                        border = BorderStroke(1.dp, SlateBorder),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Column(
                            modifier = Modifier.padding(20.dp),
                            horizontalAlignment = Alignment.CenterHorizontally
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.AutoAwesome,
                                contentDescription = null,
                                tint = ElectricCyan,
                                modifier = Modifier.size(32.dp)
                            )
                            Spacer(modifier = Modifier.height(8.dp))
                            Text(
                                text = "Ready to Dispatch Multi-Repo Skills",
                                style = MaterialTheme.typography.titleMedium
                            )
                            Spacer(modifier = Modifier.height(4.dp))
                            Text(
                                text = "Tap 'Run Boss Agent' to combine live exchange telemetry with your mixed SKILL.md stack and generate an actionable AGENTS.md trade plan.",
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                    }
                }
            }

            is AiOrchestrationState.Streaming -> {
                item {
                    Card(
                        colors = CardDefaults.cardColors(containerColor = SlateCardElevated),
                        border = BorderStroke(1.dp, ElectricCyan.copy(alpha = 0.5f)),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Row(
                            modifier = Modifier.padding(16.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            CircularProgressIndicator(
                                modifier = Modifier.size(22.dp),
                                color = ElectricCyan,
                                strokeWidth = 2.5.dp
                            )
                            Spacer(modifier = Modifier.width(12.dp))
                            Column {
                                Text(
                                    text = aiState.stageLabel,
                                    style = MaterialTheme.typography.titleSmall,
                                    color = ElectricCyan
                                )
                                Text(
                                    text = "Risk profile: ${RiskProfile.fromRaw(account.riskProfile).label}",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }
                        }
                    }
                }
            }

            is AiOrchestrationState.Error -> {
                item {
                    Card(
                        colors = CardDefaults.cardColors(containerColor = DeepCrimsonContainer),
                        border = BorderStroke(1.dp, CrimsonCoral),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Column(modifier = Modifier.padding(16.dp)) {
                            Text(
                                text = "Orchestrator Error",
                                style = MaterialTheme.typography.titleMedium,
                                color = CrimsonCoral
                            )
                            Spacer(modifier = Modifier.height(4.dp))
                            Text(
                                text = aiState.message,
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurface
                            )
                        }
                    }
                }
            }

            is AiOrchestrationState.Ready -> {
                item {
                    val syn = aiState.synthesis
                    val signalColor = when (syn.signalAction) {
                        SignalAction.BUY -> SupersonicMint
                        SignalAction.SELL -> CrimsonCoral
                        SignalAction.HOLD -> SolarAmber
                    }
                    val signalContainer = when (syn.signalAction) {
                        SignalAction.BUY -> DeepMintContainer
                        SignalAction.SELL -> DeepCrimsonContainer
                        SignalAction.HOLD -> DeepAmberContainer
                    }
                    Card(
                        colors = CardDefaults.cardColors(containerColor = SlateCardElevated),
                        border = BorderStroke(1.dp, signalColor.copy(alpha = 0.65f)),
                        shape = MaterialTheme.shapes.large
                    ) {
                        Column(modifier = Modifier.padding(16.dp)) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Column(modifier = Modifier.weight(1f)) {
                                    Text(
                                        text = syn.strategyName,
                                        style = MaterialTheme.typography.titleLarge,
                                        color = MaterialTheme.colorScheme.onSurface
                                    )
                                    Text(
                                        text = "${syn.symbol} • Confidence ${syn.confidence}% • Size ${String.format(Locale.US, "%.1f", syn.positionSizePct)}%",
                                        style = MaterialTheme.typography.labelMedium,
                                        color = ElectricCyan
                                    )
                                }
                                Surface(
                                    color = signalContainer,
                                    shape = RoundedCornerShape(10.dp),
                                    border = BorderStroke(1.dp, signalColor)
                                ) {
                                    Text(
                                        text = syn.signalAction.name,
                                        style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold),
                                        color = signalColor,
                                        modifier = Modifier.padding(horizontal = 14.dp, vertical = 7.dp)
                                    )
                                }
                            }

                            Spacer(modifier = Modifier.height(14.dp))

                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                LevelMetricBox("ENTRY", formatUsd(syn.entryPrice), ElectricCyan, Modifier.weight(1f))
                                LevelMetricBox("TARGET", formatUsd(syn.targetPrice), SupersonicMint, Modifier.weight(1f))
                                LevelMetricBox("STOP LOSS", formatUsd(syn.stopLoss), CrimsonCoral, Modifier.weight(1f))
                            }

                            Spacer(modifier = Modifier.height(12.dp))

                            Text(
                                text = syn.rationale,
                                style = MaterialTheme.typography.bodyMedium,
                                color = MaterialTheme.colorScheme.onSurface
                            )

                            if (consensusResult != null) {
                                Spacer(modifier = Modifier.height(12.dp))
                                MultiAgentVerdictsSection(consensusResult = consensusResult)
                            }

                            Spacer(modifier = Modifier.height(10.dp))

                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .clip(RoundedCornerShape(8.dp))
                                    .clickable { showAgentsMd = !showAgentsMd }
                                    .padding(vertical = 6.dp),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Row(verticalAlignment = Alignment.CenterVertically) {
                                    Icon(
                                        imageVector = Icons.Rounded.Code,
                                        contentDescription = null,
                                        tint = ElectricCyan,
                                        modifier = Modifier.size(16.dp)
                                    )
                                    Spacer(modifier = Modifier.width(6.dp))
                                    Text(
                                        text = if (showAgentsMd) "Hide generated AGENTS.md" else "Inspect generated AGENTS.md",
                                        style = MaterialTheme.typography.labelMedium,
                                        color = ElectricCyan
                                    )
                                }
                                Icon(
                                    imageVector = if (showAgentsMd) Icons.Rounded.ExpandLess else Icons.Rounded.ExpandMore,
                                    contentDescription = null,
                                    tint = ElectricCyan
                                )
                            }

                            AnimatedVisibility(visible = showAgentsMd) {
                                Box(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .clip(RoundedCornerShape(10.dp))
                                        .background(ObsidianVoid)
                                        .padding(12.dp)
                                ) {
                                    Text(
                                        text = syn.agentsMd,
                                        style = MaterialTheme.typography.bodySmall.copy(
                                            fontFamily = JetBrainsMonoFontFamily
                                        ),
                                        color = SupersonicMint
                                    )
                                }
                            }

                            Spacer(modifier = Modifier.height(14.dp))

                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.spacedBy(10.dp)
                            ) {
                                val matchingTicker = tickers.firstOrNull { it.symbol == syn.symbol } ?: selectedTicker
                                Button(
                                    onClick = {
                                        if (matchingTicker != null) {
                                            onExecuteSynthesis(syn, matchingTicker)
                                        }
                                    },
                                    enabled = !isMutating && matchingTicker != null,
                                    colors = ButtonDefaults.buttonColors(
                                        containerColor = signalColor,
                                        contentColor = ObsidianVoid
                                    ),
                                    modifier = Modifier
                                        .weight(1.2f)
                                        .height(48.dp)
                                        .testTag("execute_ai_trade_button")
                                ) {
                                    Text(
                                        text = "Execute Paper Order",
                                        style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold)
                                    )
                                }

                                OutlinedButton(
                                    onClick = { onSaveSynthesis(syn) },
                                    enabled = !isMutating,
                                    border = BorderStroke(1.dp, ElectricCyan),
                                    modifier = Modifier
                                        .weight(1f)
                                        .height(48.dp)
                                        .testTag("save_strategy_button")
                                ) {
                                    Icon(
                                        imageVector = Icons.Rounded.BookmarkAdd,
                                        contentDescription = null,
                                        tint = ElectricCyan,
                                        modifier = Modifier.size(18.dp)
                                    )
                                    Spacer(modifier = Modifier.width(6.dp))
                                    Text("Save", color = ElectricCyan)
                                }
                            }
                        }
                    }
                }
            }
        }

        // Cloudflare Workers Instant HFT Deploy Configuration
        item {
            CloudflareEdgeDeployCard(
                activeBotName = account.activeBotName,
                riskProfile = RiskProfile.fromRaw(account.riskProfile),
                activeSkills = activeSkills,
                latestSynthesis = (aiState as? AiOrchestrationState.Ready)?.synthesis,
                consensusScorePct = consensusResult?.consensusScorePct ?: 75,
                onShowMessage = onShowMessage
            )
        }

        // Saved Cloud Strategies
        item {
            Text(
                text = "SAVED CLOUD STRATEGIES",
                style = MaterialTheme.typography.labelMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                modifier = Modifier.padding(top = 4.dp)
            )
        }

        when (strategiesState) {
            StreamUiState.Loading -> {
                item {
                    CircularProgressIndicator(
                        modifier = Modifier.size(24.dp),
                        color = ElectricCyan
                    )
                }
            }
            is StreamUiState.Error -> {
                item {
                    Text(
                        text = strategiesState.message,
                        style = MaterialTheme.typography.bodySmall,
                        color = CrimsonCoral
                    )
                }
            }
            is StreamUiState.Success -> {
                val visibleStrategies = strategiesState.data.filter {
                    StrategyStatus.fromRaw(it.status) != StrategyStatus.ARCHIVED
                }
                if (visibleStrategies.isEmpty()) {
                    item {
                        Card(
                            colors = CardDefaults.cardColors(containerColor = SlateSurface),
                            border = BorderStroke(1.dp, SlateBorder),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Text(
                                text = "No saved strategies yet. Run Boss AI and tap Save to persist your AGENTS.md playbook.",
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                                modifier = Modifier.padding(16.dp)
                            )
                        }
                    }
                } else {
                    items(visibleStrategies, key = { it.id }) { strat ->
                        SavedStrategyCard(
                            strategy = strat,
                            onStatusChange = { newStatus ->
                                onUpdateStrategyStatus(strat.id, newStatus)
                            }
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun LevelMetricBox(
    label: String,
    value: String,
    accent: Color,
    modifier: Modifier = Modifier
) {
    Surface(
        modifier = modifier,
        color = ObsidianVoid,
        shape = RoundedCornerShape(10.dp),
        border = BorderStroke(1.dp, SlateBorder)
    ) {
        Column(modifier = Modifier.padding(10.dp)) {
            Text(
                text = label,
                style = MaterialTheme.typography.labelSmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
            Spacer(modifier = Modifier.height(2.dp))
            Text(
                text = value,
                style = MaterialTheme.typography.labelLarge,
                color = accent
            )
        }
    }
}

@Composable
private fun SavedStrategyCard(
    strategy: BotStrategy,
    onStatusChange: (StrategyStatus) -> Unit
) {
    val action = SignalAction.fromRaw(strategy.signalAction)
    val status = StrategyStatus.fromRaw(strategy.status)
    val badgeColor = when (action) {
        SignalAction.BUY -> SupersonicMint
        SignalAction.SELL -> CrimsonCoral
        SignalAction.HOLD -> SolarAmber
    }
    Card(
        colors = CardDefaults.cardColors(containerColor = SlateSurface),
        border = BorderStroke(1.dp, SlateBorder),
        shape = MaterialTheme.shapes.medium
    ) {
        Column(modifier = Modifier.padding(14.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = "${strategy.name} (${strategy.symbol})",
                        style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold)
                    )
                    Text(
                        text = "${action.name} • ${strategy.confidence}% conf • Entry ${formatUsd(strategy.entryPrice)}",
                        style = MaterialTheme.typography.labelSmall,
                        color = badgeColor
                    )
                }
                Surface(
                    color = SlateCardElevated,
                    shape = RoundedCornerShape(50)
                ) {
                    Text(
                        text = status.name,
                        style = MaterialTheme.typography.labelSmall,
                        color = if (status == StrategyStatus.ACTIVE) SupersonicMint else SolarAmber,
                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp)
                    )
                }
            }
            Spacer(modifier = Modifier.height(6.dp))
            Text(
                text = strategy.rationale,
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
            Spacer(modifier = Modifier.height(10.dp))
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                val nextStatus = if (status == StrategyStatus.ACTIVE) StrategyStatus.PAUSED else StrategyStatus.ACTIVE
                FilledTonalButton(
                    onClick = { onStatusChange(nextStatus) },
                    contentPadding = PaddingValues(horizontal = 12.dp, vertical = 6.dp)
                ) {
                    Text(
                        text = if (status == StrategyStatus.ACTIVE) "Pause" else "Activate",
                        style = MaterialTheme.typography.labelMedium
                    )
                }
                OutlinedButton(
                    onClick = { onStatusChange(StrategyStatus.ARCHIVED) },
                    contentPadding = PaddingValues(horizontal = 12.dp, vertical = 6.dp)
                ) {
                    Text(
                        text = "Archive",
                        style = MaterialTheme.typography.labelMedium,
                        color = CrimsonCoral
                    )
                }
            }
        }
    }
}
