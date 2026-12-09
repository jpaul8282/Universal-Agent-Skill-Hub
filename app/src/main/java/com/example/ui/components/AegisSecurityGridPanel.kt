package com.example.ui.components

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.GppGood
import androidx.compose.material.icons.rounded.Lock
import androidx.compose.material.icons.rounded.Security
import androidx.compose.material.icons.rounded.Shield
import androidx.compose.material.icons.rounded.WarningAmber
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.FilledTonalButton
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.SwitchDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.data.model.PaperTrade
import com.example.data.model.RepoBackendDetails
import com.example.data.model.RepoFetchState
import com.example.data.model.TradingAccount
import com.example.data.security.AegisAuditEvent
import com.example.data.security.AegisGridNode
import com.example.data.security.AegisGridNodeStatus
import com.example.data.security.AegisSecurityGrid
import com.example.data.security.AegisVerdict
import com.example.ui.theme.CrimsonCoral
import com.example.ui.theme.DeepAmberContainer
import com.example.ui.theme.DeepCrimsonContainer
import com.example.ui.theme.DeepCyanContainer
import com.example.ui.theme.DeepMintContainer
import com.example.ui.theme.ElectricCyan
import com.example.ui.theme.JetBrainsMonoFontFamily
import com.example.ui.theme.SlateBorder
import com.example.ui.theme.SlateCardElevated
import com.example.ui.theme.SlateSurface
import com.example.ui.theme.SolarAmber
import com.example.ui.theme.SupersonicMint

@Composable
fun AegisSecurityGridCard(
    userId: String,
    account: TradingAccount,
    recentTrades: List<PaperTrade>,
    strictMode: Boolean,
    auditEvents: List<AegisAuditEvent>,
    repoDetails: RepoBackendDetails?,
    onToggleStrictMode: (Boolean) -> Unit,
    onRunAudit: () -> Unit,
    modifier: Modifier = Modifier
) {
    val snapshot = remember(userId, account, recentTrades, strictMode, auditEvents) {
        AegisSecurityGrid.buildGridSnapshot(
            userId = userId,
            account = account,
            recentTrades = recentTrades,
            strictMode = strictMode,
            auditEvents = auditEvents
        )
    }
    val postureColor = when {
        snapshot.postureScore >= 85 -> SupersonicMint
        snapshot.postureScore >= 65 -> SolarAmber
        else -> CrimsonCoral
    }

    Card(
        modifier = modifier.fillMaxWidth(),
        colors = CardDefaults.cardColors(containerColor = SlateSurface),
        border = BorderStroke(1.dp, postureColor.copy(alpha = 0.55f)),
        shape = MaterialTheme.shapes.large
    ) {
        Column(modifier = Modifier.padding(16.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(10.dp),
                    modifier = Modifier.weight(1f)
                ) {
                    Surface(
                        color = DeepMintContainer,
                        shape = RoundedCornerShape(10.dp),
                        border = BorderStroke(1.dp, SupersonicMint.copy(alpha = 0.5f))
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.Security,
                            contentDescription = "Aegis Security Grid",
                            tint = SupersonicMint,
                            modifier = Modifier
                                .padding(8.dp)
                                .size(22.dp)
                        )
                    }
                    Column {
                        Text(
                            text = "AEGIS SUPERVISION GRID",
                            style = MaterialTheme.typography.labelMedium,
                            color = SupersonicMint
                        )
                        Text(
                            text = "Identity, Firewall & Risk Layer",
                            style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold)
                        )
                    }
                }

                Surface(
                    color = if (snapshot.postureScore >= 85) DeepMintContainer else DeepAmberContainer,
                    shape = RoundedCornerShape(8.dp),
                    border = BorderStroke(1.dp, postureColor.copy(alpha = 0.5f))
                ) {
                    Text(
                        text = "${snapshot.postureScore}/100",
                        style = MaterialTheme.typography.labelLarge.copy(
                            fontWeight = FontWeight.Bold,
                            fontFamily = JetBrainsMonoFontFamily
                        ),
                        color = postureColor,
                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 5.dp)
                    )
                }
            }

            Spacer(modifier = Modifier.height(6.dp))

            val repoStatusLabel = when (repoDetails?.fetchState) {
                RepoFetchState.LIVE -> "LIVE (${repoDetails.starsCount}★)"
                RepoFetchState.RATE_LIMITED -> "RATE LIMITED"
                RepoFetchState.LOADING -> "SYNCING"
                else -> "ENFORCED LOCAL"
            }
            Text(
                text = "Repo: ${AegisSecurityGrid.AEGIS_REPO_PATH} • $repoStatusLabel",
                style = MaterialTheme.typography.labelSmall.copy(fontFamily = JetBrainsMonoFontFamily),
                color = ElectricCyan,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )

            Spacer(modifier = Modifier.height(10.dp))

            Surface(
                color = SlateCardElevated,
                shape = RoundedCornerShape(10.dp),
                border = BorderStroke(1.dp, SlateBorder),
                modifier = Modifier.fillMaxWidth()
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 12.dp, vertical = 8.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = "Strict Supervision Mode",
                            style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.SemiBold)
                        )
                        Text(
                            text = "Blocks prompt injections, secret leaks & 3-strike breaches",
                            style = MaterialTheme.typography.labelSmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                    Switch(
                        checked = strictMode,
                        onCheckedChange = onToggleStrictMode,
                        colors = SwitchDefaults.colors(
                            checkedThumbColor = SupersonicMint,
                            checkedTrackColor = DeepMintContainer
                        ),
                        modifier = Modifier.testTag("aegis_strict_mode_switch")
                    )
                }
            }

            Spacer(modifier = Modifier.height(10.dp))

            snapshot.nodes.chunked(2).forEach { pair ->
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    pair.forEach { node ->
                        AegisGridNodeTile(
                            node = node,
                            modifier = Modifier.weight(1f)
                        )
                    }
                }
                Spacer(modifier = Modifier.height(8.dp))
            }

            FilledTonalButton(
                onClick = onRunAudit,
                colors = ButtonDefaults.filledTonalButtonColors(
                    containerColor = DeepCyanContainer,
                    contentColor = ElectricCyan
                ),
                modifier = Modifier
                    .fillMaxWidth()
                    .height(48.dp)
                    .testTag("aegis_run_audit_button")
            ) {
                Icon(
                    imageVector = Icons.Rounded.GppGood,
                    contentDescription = null,
                    modifier = Modifier.size(18.dp)
                )
                Spacer(modifier = Modifier.width(8.dp))
                Text(
                    text = "Run Aegis Identity & Grid Sweep",
                    style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.SemiBold)
                )
            }

            if (auditEvents.isNotEmpty()) {
                Spacer(modifier = Modifier.height(12.dp))
                Text(
                    text = "RECENT SUPERVISION EVENTS (${auditEvents.size})",
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
                Spacer(modifier = Modifier.height(6.dp))
                Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                    auditEvents.take(4).forEach { event ->
                        AegisAuditEventRow(event = event)
                    }
                }
            }
        }
    }
}

@Composable
private fun AegisGridNodeTile(
    node: AegisGridNode,
    modifier: Modifier = Modifier
) {
    val tint = when (node.status) {
        AegisGridNodeStatus.VERIFIED -> SupersonicMint
        AegisGridNodeStatus.CAUTION -> SolarAmber
        AegisGridNodeStatus.BLOCKED -> CrimsonCoral
    }
    Surface(
        modifier = modifier,
        color = SlateCardElevated,
        shape = RoundedCornerShape(10.dp),
        border = BorderStroke(1.dp, tint.copy(alpha = 0.4f))
    ) {
        Column(modifier = Modifier.padding(10.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = node.title,
                    style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.Bold),
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                    modifier = Modifier.weight(1f)
                )
                Text(
                    text = node.status.label,
                    style = MaterialTheme.typography.labelSmall,
                    color = tint
                )
            }
            Spacer(modifier = Modifier.height(4.dp))
            Text(
                text = node.subtitle,
                style = MaterialTheme.typography.labelSmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                maxLines = 2,
                overflow = TextOverflow.Ellipsis
            )
        }
    }
}

@Composable
private fun AegisAuditEventRow(event: AegisAuditEvent) {
    val badgeColor: Color
    val containerColor: Color
    when (event.verdict) {
        AegisVerdict.ALLOW -> {
            badgeColor = SupersonicMint
            containerColor = DeepMintContainer
        }
        AegisVerdict.FLAGGED -> {
            badgeColor = SolarAmber
            containerColor = DeepAmberContainer
        }
        AegisVerdict.BLOCKED -> {
            badgeColor = CrimsonCoral
            containerColor = DeepCrimsonContainer
        }
    }

    Surface(
        color = SlateCardElevated,
        shape = RoundedCornerShape(8.dp),
        border = BorderStroke(1.dp, SlateBorder),
        modifier = Modifier.fillMaxWidth()
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 10.dp, vertical = 8.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = "${event.timestamp} • ${event.layer} (${event.ruleId})",
                    style = MaterialTheme.typography.labelSmall.copy(fontFamily = JetBrainsMonoFontFamily),
                    color = ElectricCyan
                )
                Spacer(modifier = Modifier.height(2.dp))
                Text(
                    text = event.detail,
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurface,
                    maxLines = 2,
                    overflow = TextOverflow.Ellipsis
                )
            }
            Spacer(modifier = Modifier.width(8.dp))
            Surface(
                color = containerColor,
                shape = RoundedCornerShape(6.dp)
            ) {
                Text(
                    text = event.verdict.label,
                    style = MaterialTheme.typography.labelSmall,
                    color = badgeColor,
                    modifier = Modifier.padding(horizontal = 6.dp, vertical = 3.dp)
                )
            }
        }
    }
}

@Composable
fun AegisBossShieldBanner(
    identityDigest: String,
    strictMode: Boolean,
    lastEvent: AegisAuditEvent?,
    modifier: Modifier = Modifier
) {
    val icon = when (lastEvent?.verdict) {
        AegisVerdict.BLOCKED -> Icons.Rounded.Lock
        AegisVerdict.FLAGGED -> Icons.Rounded.WarningAmber
        else -> Icons.Rounded.Shield
    }
    val tint = when (lastEvent?.verdict) {
        AegisVerdict.BLOCKED -> CrimsonCoral
        AegisVerdict.FLAGGED -> SolarAmber
        else -> SupersonicMint
    }
    Surface(
        modifier = modifier.fillMaxWidth(),
        color = SlateCardElevated,
        shape = RoundedCornerShape(10.dp),
        border = BorderStroke(1.dp, tint.copy(alpha = 0.45f))
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Icon(
                imageVector = icon,
                contentDescription = "Aegis Directive Firewall",
                tint = tint,
                modifier = Modifier.size(18.dp)
            )
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = "AEGIS FIREWALL (${if (strictMode) "STRICT" else "ADVISORY"}) • $identityDigest",
                    style = MaterialTheme.typography.labelSmall.copy(fontFamily = JetBrainsMonoFontFamily),
                    color = tint,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
                Text(
                    text = lastEvent?.detail ?: "Directives & agent outputs supervised before execution.",
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
            }
        }
    }
}
