package com.example.ui.components

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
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
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.GridItemSpan
import androidx.compose.foundation.lazy.grid.LazyGridScope
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.AccountTree
import androidx.compose.material.icons.rounded.CloudDone
import androidx.compose.material.icons.rounded.Code
import androidx.compose.material.icons.rounded.Refresh
import androidx.compose.material.icons.rounded.Speed
import androidx.compose.material.icons.rounded.Star
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Checkbox
import androidx.compose.material3.CheckboxDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.data.model.AgentSkill
import com.example.data.model.RepoBackendDetails
import com.example.data.model.RepoFetchState
import com.example.data.network.SkillBackendRepository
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
fun AgentSkillsLazyGrid(
    skills: List<AgentSkill>,
    effectiveSkillIds: List<String>,
    syncedSkillIds: List<String>,
    repoDetailsMap: Map<String, RepoBackendDetails>,
    isFetchingRepoDetails: Boolean,
    totalRepoCount: Int,
    bottomPaddingDp: Int,
    onToggleSkill: (String) -> Unit,
    onInspectSkill: (AgentSkill) -> Unit,
    onRefreshRepoDetails: () -> Unit,
    onResetFilters: () -> Unit,
    modifier: Modifier = Modifier,
    headerContent: (LazyGridScope.() -> Unit)? = null
) {
    val liveCount = repoDetailsMap.values.count { it.fetchState == RepoFetchState.LIVE }

    LazyVerticalGrid(
        columns = GridCells.Adaptive(minSize = 168.dp),
        modifier = modifier
            .fillMaxSize()
            .testTag("agent_skills_vertical_grid"),
        contentPadding = PaddingValues(
            start = 16.dp,
            end = 16.dp,
            top = 12.dp,
            bottom = bottomPaddingDp.dp
        ),
        horizontalArrangement = Arrangement.spacedBy(10.dp),
        verticalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        if (headerContent != null) {
            headerContent()
        }

        // Backend Repository Status Strip (full grid width)
        item(span = { GridItemSpan(maxLineSpan) }, key = "repo_backend_status_bar") {
            Surface(
                color = SlateSurface,
                shape = MaterialTheme.shapes.medium,
                border = BorderStroke(
                    1.dp,
                    if (liveCount > 0) SupersonicMint.copy(alpha = 0.45f) else SlateBorder
                ),
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("repo_backend_status_bar")
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 12.dp, vertical = 8.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        modifier = Modifier.weight(1f)
                    ) {
                        if (isFetchingRepoDetails) {
                            CircularProgressIndicator(
                                modifier = Modifier.size(16.dp),
                                color = ElectricCyan,
                                strokeWidth = 2.dp
                            )
                        } else {
                            Icon(
                                imageVector = Icons.Rounded.CloudDone,
                                contentDescription = null,
                                tint = if (liveCount > 0) SupersonicMint else SolarAmber,
                                modifier = Modifier.size(16.dp)
                            )
                        }
                        Spacer(modifier = Modifier.width(8.dp))
                        Column {
                            Text(
                                text = "BACKEND REPOSITORY TELEMETRY",
                                style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                                color = ElectricCyan
                            )
                            Text(
                                text = if (isFetchingRepoDetails) {
                                    "Fetching GitHub metadata & SKILL.md specs..."
                                } else {
                                    "$liveCount/$totalRepoCount repositories live-synced (api.github.com)"
                                },
                                style = MaterialTheme.typography.labelSmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                        }
                    }
                    IconButton(
                        onClick = onRefreshRepoDetails,
                        enabled = !isFetchingRepoDetails,
                        modifier = Modifier
                            .minimumInteractiveComponentSize()
                            .testTag("refresh_skill_repos_button")
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.Refresh,
                            contentDescription = "Refresh backend skill repositories",
                            tint = ElectricCyan
                        )
                    }
                }
            }
        }

        if (skills.isEmpty()) {
            item(span = { GridItemSpan(maxLineSpan) }, key = "empty_skills_grid") {
                Card(
                    colors = CardDefaults.cardColors(containerColor = SlateSurface),
                    border = BorderStroke(1.dp, SlateBorder),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(
                        modifier = Modifier.padding(20.dp),
                        horizontalAlignment = Alignment.CenterHorizontally
                    ) {
                        Text(
                            text = "No matching AI agent skills",
                            style = MaterialTheme.typography.titleMedium
                        )
                        Spacer(modifier = Modifier.height(6.dp))
                        TextButton(onClick = onResetFilters) {
                            Text("Reset Filters", color = ElectricCyan)
                        }
                    }
                }
            }
        } else {
            items(skills, key = { it.id }) { skill ->
                val isSelected = skill.id in effectiveSkillIds
                val isSynced = skill.id in syncedSkillIds
                val repoDetails = repoDetailsMap[skill.repoPath]
                AgentSkillGridCard(
                    skill = skill,
                    repoDetails = repoDetails,
                    isSelected = isSelected,
                    isSynced = isSynced,
                    onToggle = { onToggleSkill(skill.id) },
                    onInspect = { onInspectSkill(skill) }
                )
            }
        }
    }
}

@Composable
private fun AgentSkillGridCard(
    skill: AgentSkill,
    repoDetails: RepoBackendDetails?,
    isSelected: Boolean,
    isSynced: Boolean,
    onToggle: () -> Unit,
    onInspect: () -> Unit
) {
    val accent = Color(skill.accentHex)
    val liveDetails = repoDetails?.takeIf { it.fetchState == RepoFetchState.LIVE }
    val isLive = liveDetails != null
    val starDisplay = if (liveDetails != null && liveDetails.starsCount > 0) {
        SkillBackendRepository.formatCompactCount(liveDetails.starsCount)
    } else {
        skill.starsLabel
    }

    Card(
        modifier = Modifier
            .fillMaxWidth()
            .clickable(onClick = onInspect)
            .testTag("skill_card_${skill.id}"),
        colors = CardDefaults.cardColors(
            containerColor = if (isSelected) SlateCardElevated else SlateSurface
        ),
        border = BorderStroke(
            1.dp,
            if (isSelected) accent.copy(alpha = 0.72f) else SlateBorder
        ),
        shape = MaterialTheme.shapes.medium
    ) {
        Column(modifier = Modifier.padding(12.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Surface(
                    color = accent.copy(alpha = 0.16f),
                    shape = RoundedCornerShape(6.dp)
                ) {
                    Text(
                        text = skill.provider.uppercase(),
                        style = MaterialTheme.typography.labelSmall,
                        color = accent,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                        modifier = Modifier.padding(horizontal = 6.dp, vertical = 3.dp)
                    )
                }

                Checkbox(
                    checked = isSelected,
                    onCheckedChange = { onToggle() },
                    colors = CheckboxDefaults.colors(
                        checkedColor = accent,
                        checkmarkColor = ObsidianVoid
                    ),
                    modifier = Modifier
                        .minimumInteractiveComponentSize()
                        .testTag("skill_toggle_${skill.id}")
                )
            }

            Text(
                text = skill.name,
                style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold),
                color = MaterialTheme.colorScheme.onSurface,
                maxLines = 2,
                minLines = 2,
                overflow = TextOverflow.Ellipsis
            )

            Spacer(modifier = Modifier.height(2.dp))

            Text(
                text = "${skill.workflowStage.shortLabel} • ${skill.format.badge}",
                style = MaterialTheme.typography.labelSmall,
                color = ElectricCyan,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )

            Spacer(modifier = Modifier.height(8.dp))

            // Live Backend Repository Details Badge
            Surface(
                color = ObsidianVoid,
                shape = RoundedCornerShape(8.dp),
                border = BorderStroke(
                    1.dp,
                    if (isLive) SupersonicMint.copy(alpha = 0.35f) else SlateBorder
                ),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(modifier = Modifier.padding(horizontal = 8.dp, vertical = 6.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Box(
                                modifier = Modifier
                                    .size(6.dp)
                                    .clip(CircleShape)
                                    .background(if (isLive) SupersonicMint else SolarAmber)
                            )
                            Spacer(modifier = Modifier.width(4.dp))
                            Text(
                                text = repoDetails?.fetchState?.label ?: "Syncing",
                                style = MaterialTheme.typography.labelSmall,
                                color = if (isLive) SupersonicMint else SolarAmber
                            )
                        }
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Icon(
                                imageVector = Icons.Rounded.Star,
                                contentDescription = null,
                                tint = SolarAmber,
                                modifier = Modifier.size(11.dp)
                            )
                            Spacer(modifier = Modifier.width(2.dp))
                            Text(
                                text = starDisplay,
                                style = MaterialTheme.typography.labelSmall,
                                color = SolarAmber
                            )
                        }
                    }

                    Spacer(modifier = Modifier.height(2.dp))

                    val metaLine = if (liveDetails != null) {
                        val lang = liveDetails.language.ifBlank { "Markdown" }
                        val forks = SkillBackendRepository.formatCompactCount(liveDetails.forksCount)
                        "$lang • $forks forks • ${liveDetails.defaultBranch}"
                    } else {
                        skill.repoPath.removePrefix("github.com/")
                    }
                    Text(
                        text = metaLine,
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }
            }

            Spacer(modifier = Modifier.height(8.dp))

            Text(
                text = repoDetails?.description?.takeIf { it.isNotBlank() } ?: skill.summary,
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                maxLines = 3,
                minLines = 3,
                overflow = TextOverflow.Ellipsis
            )

            Spacer(modifier = Modifier.height(8.dp))

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(
                        imageVector = Icons.Rounded.Speed,
                        contentDescription = null,
                        tint = SupersonicMint,
                        modifier = Modifier.size(12.dp)
                    )
                    Spacer(modifier = Modifier.width(3.dp))
                    Text(
                        text = "+${skill.latencyImpactMs}ms",
                        style = MaterialTheme.typography.labelSmall,
                        color = SupersonicMint
                    )
                }
                if (isSelected) {
                    Text(
                        text = if (isSynced) "SYNCED" else "STAGED",
                        style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                        color = if (isSynced) SupersonicMint else SolarAmber
                    )
                } else {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(
                            imageVector = Icons.Rounded.Code,
                            contentDescription = null,
                            tint = ElectricCyan,
                            modifier = Modifier.size(13.dp)
                        )
                        Spacer(modifier = Modifier.width(3.dp))
                        Text(
                            text = "Details",
                            style = MaterialTheme.typography.labelSmall,
                            color = ElectricCyan
                        )
                    }
                }
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class, ExperimentalLayoutApi::class)
@Composable
fun SkillDetailBottomSheet(
    detailSkill: AgentSkill,
    repoDetails: RepoBackendDetails?,
    isSelected: Boolean,
    onDismiss: () -> Unit,
    onToggleSkill: () -> Unit,
    onRefreshRepo: () -> Unit
) {
    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
    val accent = Color(detailSkill.accentHex)

    ModalBottomSheet(
        onDismissRequest = onDismiss,
        sheetState = sheetState,
        containerColor = SlateSurface
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 20.dp, vertical = 8.dp)
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Surface(
                    color = accent.copy(alpha = 0.16f),
                    shape = RoundedCornerShape(6.dp)
                ) {
                    Text(
                        text = detailSkill.provider.uppercase(),
                        style = MaterialTheme.typography.labelSmall,
                        color = accent,
                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
                    )
                }
                Surface(
                    color = DeepCyanContainer,
                    shape = RoundedCornerShape(6.dp)
                ) {
                    Text(
                        text = detailSkill.format.badge,
                        style = MaterialTheme.typography.labelSmall,
                        color = ElectricCyan,
                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
                    )
                }
                Text(
                    text = detailSkill.version,
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }

            Spacer(modifier = Modifier.height(10.dp))

            Text(
                text = detailSkill.name,
                style = MaterialTheme.typography.headlineSmall,
                color = MaterialTheme.colorScheme.onSurface
            )
            Text(
                text = "${detailSkill.slug} • ${detailSkill.repoPath}",
                style = MaterialTheme.typography.labelSmall,
                color = ElectricCyan
            )

            Spacer(modifier = Modifier.height(12.dp))

            // Live Backend Repository Metadata Card
            Surface(
                color = ObsidianVoid,
                shape = RoundedCornerShape(12.dp),
                border = BorderStroke(
                    1.dp,
                    if (repoDetails?.fetchState == RepoFetchState.LIVE) {
                        SupersonicMint.copy(alpha = 0.5f)
                    } else {
                        SlateBorder
                    }
                ),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(modifier = Modifier.padding(12.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Icon(
                                imageVector = Icons.Rounded.AccountTree,
                                contentDescription = null,
                                tint = SupersonicMint,
                                modifier = Modifier.size(16.dp)
                            )
                            Spacer(modifier = Modifier.width(6.dp))
                            Text(
                                text = "BACKEND REPOSITORY DETAILS",
                                style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                                color = SupersonicMint
                            )
                        }
                        TextButton(onClick = onRefreshRepo) {
                            Text("Refresh", style = MaterialTheme.typography.labelSmall, color = ElectricCyan)
                        }
                    }

                    if (repoDetails?.fetchState == RepoFetchState.LIVE) {
                        Text(
                            text = "${repoDetails.fullName} • branch: ${repoDetails.defaultBranch}" +
                                if (repoDetails.pushedAt.isNotBlank()) " • pushed ${repoDetails.pushedAt}" else "",
                            style = MaterialTheme.typography.labelSmall,
                            color = ElectricCyan
                        )
                        Spacer(modifier = Modifier.height(6.dp))
                        Row(horizontalArrangement = Arrangement.spacedBy(14.dp)) {
                            Text(
                                text = "★ ${SkillBackendRepository.formatCompactCount(repoDetails.starsCount)}",
                                style = MaterialTheme.typography.labelMedium,
                                color = SolarAmber
                            )
                            Text(
                                text = "Forks ${SkillBackendRepository.formatCompactCount(repoDetails.forksCount)}",
                                style = MaterialTheme.typography.labelMedium,
                                color = MaterialTheme.colorScheme.onSurface
                            )
                            Text(
                                text = "Issues ${repoDetails.openIssuesCount}",
                                style = MaterialTheme.typography.labelMedium,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                            if (repoDetails.language.isNotBlank()) {
                                Text(
                                    text = repoDetails.language,
                                    style = MaterialTheme.typography.labelMedium,
                                    color = SupersonicMint
                                )
                            }
                        }
                        if (repoDetails.description.isNotBlank()) {
                            Spacer(modifier = Modifier.height(6.dp))
                            Text(
                                text = repoDetails.description,
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                        if (repoDetails.topics.isNotEmpty()) {
                            Spacer(modifier = Modifier.height(8.dp))
                            FlowRow(
                                horizontalArrangement = Arrangement.spacedBy(6.dp),
                                verticalArrangement = Arrangement.spacedBy(6.dp)
                            ) {
                                repoDetails.topics.forEach { topic ->
                                    Surface(
                                        color = DeepMintContainer,
                                        shape = RoundedCornerShape(6.dp)
                                    ) {
                                        Text(
                                            text = "#$topic",
                                            style = MaterialTheme.typography.labelSmall,
                                            color = SupersonicMint,
                                            modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp)
                                        )
                                    }
                                }
                            }
                        }
                    } else {
                        Text(
                            text = detailSkill.summary,
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }
            }

            Spacer(modifier = Modifier.height(12.dp))

            Text(
                text = "WORKFLOW STAGE: ${detailSkill.workflowStage.fullTitle.uppercase()}",
                style = MaterialTheme.typography.labelSmall,
                color = SupersonicMint
            )
            Spacer(modifier = Modifier.height(8.dp))

            FlowRow(
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                detailSkill.capabilities.forEach { cap ->
                    Surface(
                        color = SlateCardElevated,
                        shape = RoundedCornerShape(8.dp),
                        border = BorderStroke(1.dp, SlateBorder)
                    ) {
                        Text(
                            text = cap,
                            style = MaterialTheme.typography.labelSmall,
                            color = MaterialTheme.colorScheme.onSurface,
                            modifier = Modifier.padding(horizontal = 10.dp, vertical = 5.dp)
                        )
                    }
                }
            }

            Spacer(modifier = Modifier.height(14.dp))

            val liveManifest = repoDetails?.remoteManifestPreview.orEmpty()
            Text(
                text = if (liveManifest.isNotBlank()) {
                    "LIVE REMOTE MANIFEST (raw.githubusercontent.com)"
                } else {
                    "MANIFEST PREVIEW (${detailSkill.format.badge})"
                },
                style = MaterialTheme.typography.labelSmall,
                color = ElectricCyan
            )
            Spacer(modifier = Modifier.height(6.dp))
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(12.dp))
                    .background(ObsidianVoid)
                    .padding(14.dp)
            ) {
                Text(
                    text = liveManifest.ifBlank { detailSkill.skillMarkdown },
                    style = MaterialTheme.typography.bodySmall.copy(
                        fontFamily = JetBrainsMonoFontFamily
                    ),
                    color = SupersonicMint
                )
            }

            Spacer(modifier = Modifier.height(16.dp))

            Button(
                onClick = onToggleSkill,
                colors = ButtonDefaults.buttonColors(
                    containerColor = if (isSelected) SlateCardElevated else ElectricCyan,
                    contentColor = if (isSelected) MaterialTheme.colorScheme.onSurface else ObsidianVoid
                ),
                modifier = Modifier
                    .fillMaxWidth()
                    .height(52.dp)
                    .testTag("sheet_toggle_skill_button")
            ) {
                Text(
                    text = if (isSelected) "Remove from Workflow" else "Select for Workflow Integration",
                    style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold)
                )
            }

            Spacer(modifier = Modifier.height(24.dp))
        }
    }
}
