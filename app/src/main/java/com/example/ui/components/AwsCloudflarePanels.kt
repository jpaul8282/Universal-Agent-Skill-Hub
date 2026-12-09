package com.example.ui.components

import android.content.ClipData
import android.content.ClipboardManager
import android.content.Context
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
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.CloudUpload
import androidx.compose.material.icons.rounded.ContentCopy
import androidx.compose.material.icons.rounded.ExpandLess
import androidx.compose.material.icons.rounded.ExpandMore
import androidx.compose.material.icons.rounded.Hub
import androidx.compose.material.icons.rounded.Security
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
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
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.data.ai.AwsCliAgentOrchestrator
import com.example.data.ai.CloudflareDeployConfigGenerator
import com.example.data.model.AgentRiskSeverity
import com.example.data.model.AgentSkill
import com.example.data.model.BotSignalSynthesis
import com.example.data.model.MultiAgentConsensusResult
import com.example.data.model.RiskProfile
import com.example.data.model.SignalAction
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

@Composable
fun AwsCliSwarmLanesStrip(
    activeSkills: List<AgentSkill>,
    consensusResult: MultiAgentConsensusResult?,
    isRunning: Boolean,
    modifier: Modifier = Modifier
) {
    val desks = remember(activeSkills) {
        AwsCliAgentOrchestrator.buildWorkerDesks(activeSkills)
    }

    Surface(
        modifier = modifier
            .fillMaxWidth()
            .testTag("aws_cli_swarm_lanes"),
        color = ObsidianVoid,
        shape = MaterialTheme.shapes.medium,
        border = BorderStroke(1.dp, if (isRunning) ElectricCyan else SlateBorder)
    ) {
        Column(modifier = Modifier.padding(12.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(
                        imageVector = Icons.Rounded.Hub,
                        contentDescription = null,
                        tint = SolarAmber,
                        modifier = Modifier.size(16.dp)
                    )
                    Spacer(modifier = Modifier.width(6.dp))
                    Text(
                        text = "AWS CLI PARALLEL SWARM",
                        style = MaterialTheme.typography.labelMedium,
                        color = SolarAmber
                    )
                }
                Text(
                    text = if (isRunning) {
                        "FAN-OUT ACTIVE"
                    } else if (consensusResult != null) {
                        "${consensusResult.consensusScorePct}% QUORUM • ${consensusResult.orchestrationLatencyMs}ms"
                    } else {
                        "3 SIMULTANEOUS DESKS"
                    },
                    style = MaterialTheme.typography.labelSmall,
                    color = if (isRunning) ElectricCyan else SupersonicMint
                )
            }

            Spacer(modifier = Modifier.height(8.dp))

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                desks.forEach { desk ->
                    val verdict = consensusResult?.workerVerdicts?.firstOrNull { it.agentId == desk.agentId }
                    val accent = Color(desk.accentHex)
                    Surface(
                        modifier = Modifier.weight(1f),
                        color = SlateSurface,
                        shape = RoundedCornerShape(8.dp),
                        border = BorderStroke(1.dp, accent.copy(alpha = 0.45f))
                    ) {
                        Column(modifier = Modifier.padding(8.dp)) {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Box(
                                    modifier = Modifier
                                        .size(6.dp)
                                        .clip(CircleShape)
                                        .background(accent)
                                )
                                Spacer(modifier = Modifier.width(4.dp))
                                Text(
                                    text = desk.agentName.substringBefore(" "),
                                    style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                                    color = accent,
                                    maxLines = 1
                                )
                            }
                            Spacer(modifier = Modifier.height(3.dp))
                            Text(
                                text = when {
                                    isRunning -> "Analyzing..."
                                    verdict != null -> "${verdict.proposedAction.name} ${verdict.confidence}%"
                                    else -> "${desk.assignedSkills.size} skills"
                                },
                                style = MaterialTheme.typography.labelSmall,
                                color = MaterialTheme.colorScheme.onSurface,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                            Text(
                                text = verdict?.riskSeverity?.label ?: desk.providerRole.substringBefore(" "),
                                style = MaterialTheme.typography.labelSmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                        }
                    }
                }
            }
        }
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun MultiAgentVerdictsSection(
    consensusResult: MultiAgentConsensusResult,
    modifier: Modifier = Modifier
) {
    Column(
        modifier = modifier
            .fillMaxWidth()
            .testTag("multi_agent_verdicts_section"),
        verticalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        Surface(
            color = DeepCyanContainer.copy(alpha = 0.4f),
            shape = RoundedCornerShape(8.dp),
            border = BorderStroke(1.dp, ElectricCyan.copy(alpha = 0.4f)),
            modifier = Modifier.fillMaxWidth()
        ) {
            Row(
                modifier = Modifier.padding(horizontal = 10.dp, vertical = 8.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    modifier = Modifier.weight(1f)
                ) {
                    Icon(
                        imageVector = Icons.Rounded.Security,
                        contentDescription = null,
                        tint = ElectricCyan,
                        modifier = Modifier.size(16.dp)
                    )
                    Spacer(modifier = Modifier.width(6.dp))
                    Text(
                        text = consensusResult.supervisorNotes,
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.onSurface
                    )
                }
                Spacer(modifier = Modifier.width(8.dp))
                Text(
                    text = "${consensusResult.orchestrationLatencyMs}ms",
                    style = MaterialTheme.typography.labelSmall,
                    color = ElectricCyan
                )
            }
        }

        consensusResult.workerVerdicts.forEach { verdict ->
            val accent = Color(verdict.accentHex)
            val voteColor = when (verdict.proposedAction) {
                SignalAction.BUY -> SupersonicMint
                SignalAction.SELL -> CrimsonCoral
                SignalAction.HOLD -> SolarAmber
            }
            val riskColor = when (verdict.riskSeverity) {
                AgentRiskSeverity.LOW -> SupersonicMint
                AgentRiskSeverity.MODERATE -> ElectricCyan
                AgentRiskSeverity.ELEVATED -> SolarAmber
                AgentRiskSeverity.CRITICAL -> CrimsonCoral
            }

            Surface(
                color = ObsidianVoid,
                shape = RoundedCornerShape(10.dp),
                border = BorderStroke(1.dp, SlateBorder),
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("worker_verdict_${verdict.agentId}")
            ) {
                Column(modifier = Modifier.padding(10.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = verdict.agentName,
                                style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.Bold),
                                color = accent
                            )
                            Text(
                                text = "${verdict.providerRole} • ${verdict.latencyMs}ms",
                                style = MaterialTheme.typography.labelSmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                        Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                            Surface(
                                color = SlateCardElevated,
                                shape = RoundedCornerShape(6.dp),
                                border = BorderStroke(1.dp, riskColor.copy(alpha = 0.5f))
                            ) {
                                Text(
                                    text = verdict.riskSeverity.label,
                                    style = MaterialTheme.typography.labelSmall,
                                    color = riskColor,
                                    modifier = Modifier.padding(horizontal = 6.dp, vertical = 3.dp)
                                )
                            }
                            Surface(
                                color = voteColor.copy(alpha = 0.16f),
                                shape = RoundedCornerShape(6.dp),
                                border = BorderStroke(1.dp, voteColor)
                            ) {
                                Text(
                                    text = "${verdict.proposedAction.name} ${verdict.confidence}%",
                                    style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                                    color = voteColor,
                                    modifier = Modifier.padding(horizontal = 7.dp, vertical = 3.dp)
                                )
                            }
                        }
                    }

                    Spacer(modifier = Modifier.height(6.dp))
                    Text(
                        text = verdict.rationale,
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurface
                    )

                    if (verdict.citedSkillSlugs.isNotEmpty()) {
                        Spacer(modifier = Modifier.height(6.dp))
                        FlowRow(
                            horizontalArrangement = Arrangement.spacedBy(4.dp),
                            verticalArrangement = Arrangement.spacedBy(4.dp)
                        ) {
                            verdict.citedSkillSlugs.take(4).forEach { slug ->
                                Surface(
                                    color = SlateSurface,
                                    shape = RoundedCornerShape(4.dp)
                                ) {
                                    Text(
                                        text = slug,
                                        style = MaterialTheme.typography.labelSmall,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                                        modifier = Modifier.padding(horizontal = 5.dp, vertical = 2.dp)
                                    )
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}

private enum class CloudflarePreviewTab(val label: String) {
    DEPLOY_SH("deploy.sh"),
    WRANGLER("wrangler.toml"),
    DISPATCH("Edge Dispatch JSON")
}

@Composable
fun CloudflareEdgeDeployCard(
    activeBotName: String,
    riskProfile: RiskProfile,
    activeSkills: List<AgentSkill>,
    latestSynthesis: BotSignalSynthesis?,
    consensusScorePct: Int,
    onShowMessage: (String) -> Unit,
    modifier: Modifier = Modifier
) {
    val context = LocalContext.current
    var expanded by remember { mutableStateOf(false) }
    var selectedTab by remember { mutableStateOf(CloudflarePreviewTab.DEPLOY_SH) }

    val configSpec = remember(activeBotName, riskProfile, activeSkills, latestSynthesis, consensusScorePct) {
        CloudflareDeployConfigGenerator.buildConfig(
            botName = activeBotName,
            riskProfile = riskProfile,
            activeSkills = activeSkills,
            latestSynthesis = latestSynthesis,
            consensusScorePct = consensusScorePct
        )
    }

    val previewContent = when (selectedTab) {
        CloudflarePreviewTab.DEPLOY_SH -> configSpec.deployCommand + "\n\n# Dry-run compile only:\n# cd cloudflare-worker && ./deploy.sh --dry-run"
        CloudflarePreviewTab.WRANGLER -> configSpec.wranglerToml
        CloudflarePreviewTab.DISPATCH -> configSpec.edgeDispatchJson
    }

    Card(
        modifier = modifier
            .fillMaxWidth()
            .testTag("cloudflare_edge_deploy_card"),
        colors = CardDefaults.cardColors(containerColor = SlateSurface),
        border = BorderStroke(1.dp, Color(0xFFF38020).copy(alpha = 0.5f)),
        shape = MaterialTheme.shapes.large
    ) {
        Column(modifier = Modifier.padding(16.dp)) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(8.dp))
                    .clickable { expanded = !expanded },
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    modifier = Modifier.weight(1f)
                ) {
                    Icon(
                        imageVector = Icons.Rounded.CloudUpload,
                        contentDescription = null,
                        tint = Color(0xFFF38020)
                    )
                    Spacer(modifier = Modifier.width(8.dp))
                    Column {
                        Text(
                            text = "CLOUDFLARE WORKERS HFT DEPLOY",
                            style = MaterialTheme.typography.labelMedium,
                            color = Color(0xFFF38020)
                        )
                        Text(
                            text = "${configSpec.workerName} • Smart Placement • <=${configSpec.maxSpreadBps} bps",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    }
                }
                Icon(
                    imageVector = if (expanded) Icons.Rounded.ExpandLess else Icons.Rounded.ExpandMore,
                    contentDescription = if (expanded) "Collapse Cloudflare panel" else "Expand Cloudflare panel",
                    tint = Color(0xFFF38020),
                    modifier = Modifier.minimumInteractiveComponentSize()
                )
            }

            AnimatedVisibility(visible = expanded) {
                Column(modifier = Modifier.padding(top = 12.dp)) {
                    Row(
                        modifier = Modifier.horizontalScroll(rememberScrollState()),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        CloudflarePreviewTab.entries.forEach { tab ->
                            val selected = selectedTab == tab
                            FilterChip(
                                selected = selected,
                                onClick = { selectedTab = tab },
                                label = { Text(tab.label, style = MaterialTheme.typography.labelSmall) },
                                colors = FilterChipDefaults.filterChipColors(
                                    selectedContainerColor = DeepAmberContainer,
                                    selectedLabelColor = Color(0xFFF38020)
                                )
                            )
                        }
                    }

                    Spacer(modifier = Modifier.height(8.dp))

                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(10.dp))
                            .background(ObsidianVoid)
                            .padding(12.dp)
                    ) {
                        Text(
                            text = previewContent,
                            style = MaterialTheme.typography.bodySmall.copy(
                                fontFamily = JetBrainsMonoFontFamily
                            ),
                            color = SupersonicMint
                        )
                    }

                    Spacer(modifier = Modifier.height(10.dp))

                    Button(
                        onClick = {
                            val clipboard = context.getSystemService(Context.CLIPBOARD_SERVICE) as ClipboardManager
                            clipboard.setPrimaryClip(ClipData.newPlainText(selectedTab.label, previewContent))
                            onShowMessage("Copied ${selectedTab.label} to clipboard")
                        },
                        colors = ButtonDefaults.buttonColors(
                            containerColor = Color(0xFFF38020),
                            contentColor = ObsidianVoid
                        ),
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(48.dp)
                            .testTag("copy_cloudflare_config_button")
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.ContentCopy,
                            contentDescription = null,
                            modifier = Modifier.size(18.dp)
                        )
                        Spacer(modifier = Modifier.width(6.dp))
                        Text(
                            text = "Copy ${selectedTab.label} for Instant Deploy",
                            style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold)
                        )
                    }
                }
            }
        }
    }
}
