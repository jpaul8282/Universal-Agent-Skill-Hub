package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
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
import androidx.compose.foundation.lazy.grid.GridItemSpan
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.Hub
import androidx.compose.material.icons.rounded.Search
import androidx.compose.material.icons.rounded.Star
import androidx.compose.material.icons.rounded.Sync
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Checkbox
import androidx.compose.material3.CheckboxDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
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
import com.example.data.model.AgentSkill
import com.example.data.model.AgentSkillRepo
import com.example.data.model.BlockworksAssetSummary
import com.example.data.model.BlockworksResearchBrief
import com.example.data.model.IntegratedWorkflow
import com.example.data.model.RepoBackendDetails
import com.example.data.model.WorkflowStage
import com.example.data.model.WorkflowSyncStatus
import com.example.data.skills.AgentSkillCatalog
import com.example.data.skills.HfModelCategory
import com.example.data.wiki.KarpathyWikiEngine
import com.example.data.wiki.WikiLintIssue
import com.example.data.wiki.WikiLogEntry
import com.example.data.wiki.WikiPage
import com.example.data.wiki.WikiQueryResult
import com.example.data.wiki.WikiRawSource
import com.example.ui.components.AgentSkillsLazyGrid
import com.example.ui.components.BlockworksAssetsLazyGrid
import com.example.ui.components.SkillDetailBottomSheet
import com.example.ui.theme.DeepAmberContainer
import com.example.ui.theme.DeepCyanContainer
import com.example.ui.theme.DeepMintContainer
import com.example.ui.theme.ElectricCyan
import com.example.ui.theme.ObsidianVoid
import com.example.ui.theme.SlateBorder
import com.example.ui.theme.SlateCardElevated
import com.example.ui.theme.SlateSurface
import com.example.ui.theme.SolarAmber
import com.example.ui.theme.SupersonicMint

enum class SkillBrowseMode(val label: String) {
    SKILLS("Skills"),
    BLOCKWORKS("Blockworks"),
    REPOS("Repos"),
    HF_BRAIN("HF + Brain"),
    WIKI("LLM Wiki")
}

@Composable
fun SkillMixerScreen(
    syncedSkillIds: List<String>,
    activeBotName: String,
    workflowSyncStatus: WorkflowSyncStatus,
    onToggleSkill: (String) -> Unit,
    onToggleRepoBundle: (String) -> Unit,
    onApplyPreset: (String, List<String>) -> Unit,
    onSyncWorkflow: () -> Unit,
    onDiscardChanges: () -> Unit,
    repoDetailsMap: Map<String, RepoBackendDetails> = emptyMap(),
    isFetchingRepoDetails: Boolean = false,
    onRefreshRepoDetails: () -> Unit = {},
    onFetchSkillRepoManifest: (String) -> Unit = {},
    blockworksAssets: List<BlockworksAssetSummary> = emptyList(),
    blockworksBriefs: List<BlockworksResearchBrief> = emptyList(),
    isFetchingBlockworks: Boolean = false,
    onRefreshBlockworks: () -> Unit = {},
    onSendDirectiveToBoss: (String) -> Unit = {},
    initialBrowseMode: SkillBrowseMode = SkillBrowseMode.SKILLS,
    onBrowseModeConsumed: () -> Unit = {},
    wikiRawSources: List<WikiRawSource> = KarpathyWikiEngine.seedRawSources,
    wikiPages: List<WikiPage> = KarpathyWikiEngine.seedWikiPages,
    wikiLogs: List<WikiLogEntry> = KarpathyWikiEngine.seedLogs,
    wikiQueryResult: WikiQueryResult? = null,
    wikiLintIssues: List<WikiLintIssue> = emptyList(),
    isWikiIngesting: Boolean = false,
    onIngestWikiNote: (String, String) -> Unit = { _, _ -> },
    onRunWikiQuery: (String) -> Unit = {},
    onPromoteWikiQuery: (WikiQueryResult) -> Unit = {},
    onRunWikiLint: () -> Unit = {},
    onShowMessage: (String) -> Unit = {},
    modifier: Modifier = Modifier
) {
    var browseMode by remember { mutableStateOf(initialBrowseMode) }
    LaunchedEffect(initialBrowseMode) {
        if (initialBrowseMode != SkillBrowseMode.SKILLS) {
            browseMode = initialBrowseMode
            onBrowseModeConsumed()
        }
    }
    var selectedHfCategory by remember { mutableStateOf<HfModelCategory?>(null) }
    var searchQuery by remember { mutableStateOf("") }
    var selectedStage by remember { mutableStateOf<WorkflowStage?>(null) }
    var selectedProvider by remember { mutableStateOf<String?>(null) }
    var inspectedSkill by remember { mutableStateOf<AgentSkill?>(null) }

    val effectiveSkillIds = remember(workflowSyncStatus, syncedSkillIds) {
        when (workflowSyncStatus) {
            is WorkflowSyncStatus.PendingChanges -> workflowSyncStatus.stagedIds
            else -> syncedSkillIds
        }
    }
    val stagedWorkflow = remember(activeBotName, effectiveSkillIds) {
        AgentSkillCatalog.buildIntegratedWorkflow(activeBotName, effectiveSkillIds)
    }
    val providers = remember { AgentSkillCatalog.allSkills.map { it.provider }.distinct() }

    val filteredSkills = remember(searchQuery, selectedStage, selectedProvider) {
        val q = searchQuery.trim().lowercase()
        AgentSkillCatalog.allSkills.filter { skill ->
            val matchesStage = selectedStage == null || skill.workflowStage == selectedStage
            val matchesProvider = selectedProvider == null || skill.provider == selectedProvider
            val matchesQuery = q.isEmpty() ||
                skill.name.lowercase().contains(q) ||
                skill.provider.lowercase().contains(q) ||
                skill.slug.lowercase().contains(q) ||
                skill.summary.lowercase().contains(q) ||
                skill.capabilities.any { it.lowercase().contains(q) }
            matchesStage && matchesProvider && matchesQuery
        }
    }

    val filteredRepos = remember(searchQuery, selectedProvider) {
        val q = searchQuery.trim().lowercase()
        AgentSkillCatalog.allRepos.filter { repo ->
            val matchesProvider = selectedProvider == null || repo.provider == selectedProvider
            val matchesQuery = q.isEmpty() ||
                repo.repoTitle.lowercase().contains(q) ||
                repo.provider.lowercase().contains(q) ||
                repo.tagline.lowercase().contains(q) ||
                repo.repoPath.lowercase().contains(q)
            matchesProvider && matchesQuery
        }
    }

    val bottomPaddingDp = if (workflowSyncStatus is WorkflowSyncStatus.PendingChanges) 96 else 20

    Box(modifier = modifier.fillMaxSize()) {
        if (browseMode == SkillBrowseMode.SKILLS) {
            AgentSkillsLazyGrid(
                skills = filteredSkills,
                effectiveSkillIds = effectiveSkillIds,
                syncedSkillIds = syncedSkillIds,
                repoDetailsMap = repoDetailsMap,
                isFetchingRepoDetails = isFetchingRepoDetails,
                totalRepoCount = AgentSkillCatalog.allRepos.size,
                bottomPaddingDp = bottomPaddingDp,
                onToggleSkill = onToggleSkill,
                onInspectSkill = { inspectedSkill = it },
                onRefreshRepoDetails = onRefreshRepoDetails,
                onResetFilters = {
                    searchQuery = ""
                    selectedStage = null
                    selectedProvider = null
                },
                headerContent = {
                    item(span = { GridItemSpan(maxLineSpan) }, key = "pipeline_header") {
                        WorkflowPipelineHeaderCard(
                            stagedWorkflow = stagedWorkflow,
                            workflowSyncStatus = workflowSyncStatus,
                            onSelectStage = { stage ->
                                selectedStage = if (selectedStage == stage) null else stage
                            },
                            onApplyPreset = onApplyPreset
                        )
                    }
                    item(span = { GridItemSpan(maxLineSpan) }, key = "browse_and_filters") {
                        BrowseModeAndFiltersSection(
                            browseMode = browseMode,
                            onSelectBrowseMode = { browseMode = it },
                            blockworksCount = blockworksAssets.size,
                            wikiPageCount = wikiPages.size,
                            searchQuery = searchQuery,
                            onSearchQueryChange = { searchQuery = it },
                            selectedStage = selectedStage,
                            onSelectStage = { selectedStage = it },
                            selectedProvider = selectedProvider,
                            onSelectProvider = { selectedProvider = it },
                            providers = providers
                        )
                    }
                }
            )
        } else if (browseMode == SkillBrowseMode.BLOCKWORKS) {
            BlockworksAssetsLazyGrid(
                assets = blockworksAssets,
                researchBriefs = blockworksBriefs,
                isFetching = isFetchingBlockworks,
                searchQuery = searchQuery,
                bottomPaddingDp = bottomPaddingDp,
                onRefreshBlockworks = onRefreshBlockworks,
                onSendToBossAi = onSendDirectiveToBoss,
                onIngestBriefToWiki = onIngestWikiNote,
                headerContent = {
                    item(span = { GridItemSpan(maxLineSpan) }, key = "pipeline_header") {
                        WorkflowPipelineHeaderCard(
                            stagedWorkflow = stagedWorkflow,
                            workflowSyncStatus = workflowSyncStatus,
                            onSelectStage = { stage ->
                                browseMode = SkillBrowseMode.SKILLS
                                selectedStage = if (selectedStage == stage) null else stage
                            },
                            onApplyPreset = onApplyPreset
                        )
                    }
                    item(span = { GridItemSpan(maxLineSpan) }, key = "browse_and_filters") {
                        BrowseModeAndFiltersSection(
                            browseMode = browseMode,
                            onSelectBrowseMode = { browseMode = it },
                            blockworksCount = blockworksAssets.size,
                            wikiPageCount = wikiPages.size,
                            searchQuery = searchQuery,
                            onSearchQueryChange = { searchQuery = it },
                            selectedStage = selectedStage,
                            onSelectStage = { selectedStage = it },
                            selectedProvider = selectedProvider,
                            onSelectProvider = { selectedProvider = it },
                            providers = providers
                        )
                    }
                }
            )
        } else {
            LazyColumn(
                modifier = Modifier.fillMaxSize(),
                contentPadding = PaddingValues(
                    start = 16.dp,
                    end = 16.dp,
                    top = 12.dp,
                    bottom = bottomPaddingDp.dp
                ),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                item {
                    WorkflowPipelineHeaderCard(
                        stagedWorkflow = stagedWorkflow,
                        workflowSyncStatus = workflowSyncStatus,
                        onSelectStage = { stage ->
                            browseMode = SkillBrowseMode.SKILLS
                            selectedStage = if (selectedStage == stage) null else stage
                        },
                        onApplyPreset = onApplyPreset
                    )
                }

                item {
                    BrowseModeAndFiltersSection(
                        browseMode = browseMode,
                        onSelectBrowseMode = { browseMode = it },
                        blockworksCount = blockworksAssets.size,
                        wikiPageCount = wikiPages.size,
                        searchQuery = searchQuery,
                        onSearchQueryChange = { searchQuery = it },
                        selectedStage = selectedStage,
                        onSelectStage = { selectedStage = it },
                        selectedProvider = selectedProvider,
                        onSelectProvider = { selectedProvider = it },
                        providers = providers
                    )
                }

                when (browseMode) {
                    SkillBrowseMode.REPOS -> {
                        items(filteredRepos, key = { it.id }) { repo ->
                            val repoSkills = AgentSkillCatalog.skillsForRepo(repo.id)
                            val selectedCount = repoSkills.count { it.id in effectiveSkillIds }
                            RepoBundleCard(
                                repo = repo,
                                skills = repoSkills,
                                selectedCount = selectedCount,
                                effectiveSkillIds = effectiveSkillIds,
                                onToggleRepoBundle = { onToggleRepoBundle(repo.id) },
                                onToggleSkill = onToggleSkill,
                                onInspectSkill = { inspectedSkill = it }
                            )
                        }
                    }

                    SkillBrowseMode.HF_BRAIN -> {
                        hfModelAndBrainItems(
                            selectedHfCategory = selectedHfCategory,
                            onSelectHfCategory = { selectedHfCategory = it },
                            onShowMessage = onShowMessage
                        )
                    }

                    SkillBrowseMode.WIKI -> {
                        karpathyWikiItems(
                            rawSources = wikiRawSources,
                            wikiPages = wikiPages,
                            wikiLogs = wikiLogs,
                            queryResult = wikiQueryResult,
                            lintIssues = wikiLintIssues,
                            isIngesting = isWikiIngesting,
                            onIngestNote = onIngestWikiNote,
                            onRunQuery = onRunWikiQuery,
                            onPromoteQuery = onPromoteWikiQuery,
                            onRunLint = onRunWikiLint
                        )
                    }

                    SkillBrowseMode.SKILLS,
                    SkillBrowseMode.BLOCKWORKS -> Unit
                }
            }
        }

        // Sticky Sync-to-Dashboard Workflow Bar when staged changes exist
        if (workflowSyncStatus is WorkflowSyncStatus.PendingChanges) {
            Surface(
                modifier = Modifier
                    .align(Alignment.BottomCenter)
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp, vertical = 10.dp),
                shape = MaterialTheme.shapes.large,
                color = SlateCardElevated,
                tonalElevation = 8.dp,
                border = BorderStroke(1.5.dp, ElectricCyan)
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 14.dp, vertical = 10.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = "${workflowSyncStatus.stagedIds.size} skills staged",
                            style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold),
                            color = ElectricCyan
                        )
                        Text(
                            text = "Tap Sync to update Terminal & Boss AI",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        TextButton(
                            onClick = onDiscardChanges,
                            modifier = Modifier.testTag("discard_workflow_button")
                        ) {
                            Text("Reset", color = MaterialTheme.colorScheme.onSurfaceVariant)
                        }
                        Button(
                            onClick = onSyncWorkflow,
                            colors = ButtonDefaults.buttonColors(
                                containerColor = ElectricCyan,
                                contentColor = ObsidianVoid
                            ),
                            modifier = Modifier
                                .height(48.dp)
                                .testTag("sync_workflow_button")
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.Sync,
                                contentDescription = null,
                                modifier = Modifier.size(18.dp)
                            )
                            Spacer(modifier = Modifier.width(6.dp))
                            Text(
                                text = "Sync Workflow",
                                style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold)
                            )
                        }
                    }
                }
            }
        }
    }

    val detailSkill = inspectedSkill
    if (detailSkill != null) {
        LaunchedEffect(detailSkill.id) {
            onFetchSkillRepoManifest(detailSkill.repoPath)
        }
        SkillDetailBottomSheet(
            detailSkill = detailSkill,
            repoDetails = repoDetailsMap[detailSkill.repoPath],
            isSelected = detailSkill.id in effectiveSkillIds,
            onDismiss = { inspectedSkill = null },
            onToggleSkill = {
                onToggleSkill(detailSkill.id)
                inspectedSkill = null
            },
            onRefreshRepo = { onFetchSkillRepoManifest(detailSkill.repoPath) }
        )
    }
}

@Composable
private fun WorkflowPipelineHeaderCard(
    stagedWorkflow: IntegratedWorkflow,
    workflowSyncStatus: WorkflowSyncStatus,
    onSelectStage: (WorkflowStage) -> Unit,
    onApplyPreset: (String, List<String>) -> Unit
) {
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
                        imageVector = Icons.Rounded.Hub,
                        contentDescription = null,
                        tint = ElectricCyan
                    )
                    Spacer(modifier = Modifier.width(8.dp))
                    Text(
                        text = "AI AGENT SKILL REGISTRY",
                        style = MaterialTheme.typography.labelMedium,
                        color = ElectricCyan
                    )
                }
                SyncStatusPill(syncStatus = workflowSyncStatus)
            }

            Spacer(modifier = Modifier.height(6.dp))

            Text(
                text = "${stagedWorkflow.syncedSkills.size}/12 Skills • ${stagedWorkflow.coveredStageCount}/4 Pipeline Stages • ~${stagedWorkflow.estimatedLatencyMs}ms",
                style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                color = MaterialTheme.colorScheme.onSurface
            )

            Spacer(modifier = Modifier.height(10.dp))

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                stagedWorkflow.stages.forEach { stageSnap ->
                    val covered = stageSnap.isCovered
                    Surface(
                        modifier = Modifier
                            .weight(1f)
                            .clip(RoundedCornerShape(8.dp))
                            .clickable { onSelectStage(stageSnap.stage) },
                        color = if (covered) DeepMintContainer else SlateCardElevated,
                        border = BorderStroke(
                            1.dp,
                            if (covered) SupersonicMint.copy(alpha = 0.55f) else SlateBorder
                        )
                    ) {
                        Column(modifier = Modifier.padding(horizontal = 8.dp, vertical = 7.dp)) {
                            Text(
                                text = "${stageSnap.stage.stepNumber}. ${stageSnap.stage.shortLabel}",
                                style = MaterialTheme.typography.labelSmall,
                                color = if (covered) SupersonicMint else MaterialTheme.colorScheme.onSurfaceVariant,
                                maxLines = 1
                            )
                            Text(
                                text = "${stageSnap.activeSkills.size} active",
                                style = MaterialTheme.typography.labelSmall,
                                color = if (covered) ElectricCyan else MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                    }
                }
            }

            Spacer(modifier = Modifier.height(12.dp))

            Text(
                text = "ONE-TAP DASHBOARD PRESETS",
                style = MaterialTheme.typography.labelSmall,
                color = SupersonicMint
            )
            Spacer(modifier = Modifier.height(6.dp))
            Row(
                modifier = Modifier.horizontalScroll(rememberScrollState()),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                PresetChip(
                    label = "Hypersonic EVT + 3-Strike",
                    onClick = {
                        onApplyPreset(
                            "Hypersonic EVT Quant",
                            listOf("polymarket_evt", "kronos_quant", "nofx_three_strike", "hypergrok_approval", "t3code_harness")
                        )
                    }
                )
                PresetChip(
                    label = "Claude-Mem + Google + T3",
                    onClick = {
                        onApplyPreset(
                            "Memory Grounded Desk",
                            listOf("hf_finbert", "trading_agents_debate", "claude_mem", "google_skills", "t3code_harness")
                        )
                    }
                )
                PresetChip(
                    label = "Mach-3 Edge Quant",
                    onClick = {
                        onApplyPreset(
                            "Mach-3 Alpha Stack",
                            listOf("hf_finbert", "anthropic_finance", "nvidia_cuda_quant", "aws_boss_orch", "cloudflare_edge")
                        )
                    }
                )
                PresetChip(
                    label = "12-Skill Max Stack",
                    onClick = {
                        onApplyPreset(
                            "12-Skill Max Stack",
                            AgentSkillCatalog.allSkills.take(12).map { it.id }
                        )
                    }
                )
            }
        }
    }
}

@Composable
private fun BrowseModeAndFiltersSection(
    browseMode: SkillBrowseMode,
    onSelectBrowseMode: (SkillBrowseMode) -> Unit,
    blockworksCount: Int,
    wikiPageCount: Int,
    searchQuery: String,
    onSearchQueryChange: (String) -> Unit,
    selectedStage: WorkflowStage?,
    onSelectStage: (WorkflowStage?) -> Unit,
    selectedProvider: String?,
    onSelectProvider: (String?) -> Unit,
    providers: List<String>
) {
    Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
        Row(
            modifier = Modifier.horizontalScroll(rememberScrollState()),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            SkillBrowseMode.entries.forEach { mode ->
                val selected = browseMode == mode
                Surface(
                    modifier = Modifier
                        .clip(MaterialTheme.shapes.medium)
                        .clickable { onSelectBrowseMode(mode) }
                        .testTag("browse_mode_${mode.name.lowercase()}"),
                    color = if (selected) DeepCyanContainer else SlateSurface,
                    border = BorderStroke(1.dp, if (selected) ElectricCyan else SlateBorder)
                ) {
                    Box(
                        modifier = Modifier.padding(horizontal = 14.dp, vertical = 10.dp),
                        contentAlignment = Alignment.Center
                    ) {
                        Text(
                            text = when (mode) {
                                SkillBrowseMode.SKILLS -> "${mode.label} (${AgentSkillCatalog.allSkills.size})"
                                SkillBrowseMode.BLOCKWORKS -> if (blockworksCount > 0) "${mode.label} ($blockworksCount)" else mode.label
                                SkillBrowseMode.REPOS -> "${mode.label} (${AgentSkillCatalog.allRepos.size})"
                                SkillBrowseMode.HF_BRAIN -> mode.label
                                SkillBrowseMode.WIKI -> "${mode.label} ($wikiPageCount)"
                            },
                            style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.SemiBold),
                            color = if (selected) ElectricCyan else MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }
            }
        }

        if (browseMode == SkillBrowseMode.SKILLS || browseMode == SkillBrowseMode.REPOS || browseMode == SkillBrowseMode.BLOCKWORKS) {
            OutlinedTextField(
                value = searchQuery,
                onValueChange = onSearchQueryChange,
                placeholder = {
                    Text(
                        if (browseMode == SkillBrowseMode.BLOCKWORKS) {
                            "Search Blockworks assets, sectors, chains..."
                        } else {
                            "Search skills, providers, SKILL.md capabilities..."
                        }
                    )
                },
                leadingIcon = {
                    Icon(
                        imageVector = Icons.Rounded.Search,
                        contentDescription = null,
                        tint = ElectricCyan
                    )
                },
                trailingIcon = {
                    if (searchQuery.isNotEmpty()) {
                        IconButton(onClick = { onSearchQueryChange("") }) {
                            Icon(
                                imageVector = Icons.Rounded.Close,
                                contentDescription = "Clear search"
                            )
                        }
                    }
                },
                singleLine = true,
                colors = OutlinedTextFieldDefaults.colors(
                    focusedBorderColor = ElectricCyan,
                    unfocusedBorderColor = SlateBorder
                ),
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("skill_search_input")
            )

            if (browseMode == SkillBrowseMode.SKILLS) {
                Row(
                    modifier = Modifier.horizontalScroll(rememberScrollState()),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    FilterChip(
                        selected = selectedStage == null,
                        onClick = { onSelectStage(null) },
                        label = { Text("All Stages", style = MaterialTheme.typography.labelSmall) },
                        colors = FilterChipDefaults.filterChipColors(
                            selectedContainerColor = DeepCyanContainer,
                            selectedLabelColor = ElectricCyan
                        )
                    )
                    WorkflowStage.entries.forEach { stage ->
                        FilterChip(
                            selected = selectedStage == stage,
                            onClick = { onSelectStage(if (selectedStage == stage) null else stage) },
                            label = {
                                Text("${stage.stepNumber}. ${stage.shortLabel}", style = MaterialTheme.typography.labelSmall)
                            },
                            colors = FilterChipDefaults.filterChipColors(
                                selectedContainerColor = DeepCyanContainer,
                                selectedLabelColor = ElectricCyan
                            ),
                            modifier = Modifier.testTag("stage_filter_${stage.name.lowercase()}")
                        )
                    }
                }
            }

            Row(
                modifier = Modifier.horizontalScroll(rememberScrollState()),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                FilterChip(
                    selected = selectedProvider == null,
                    onClick = { onSelectProvider(null) },
                    label = { Text("All Providers", style = MaterialTheme.typography.labelSmall) },
                    colors = FilterChipDefaults.filterChipColors(
                        selectedContainerColor = DeepMintContainer,
                        selectedLabelColor = SupersonicMint
                    )
                )
                providers.forEach { provider ->
                    FilterChip(
                        selected = selectedProvider == provider,
                        onClick = { onSelectProvider(if (selectedProvider == provider) null else provider) },
                        label = { Text(provider, style = MaterialTheme.typography.labelSmall) },
                        colors = FilterChipDefaults.filterChipColors(
                            selectedContainerColor = DeepMintContainer,
                            selectedLabelColor = SupersonicMint
                        )
                    )
                }
            }
        }
    }
}

@Composable
private fun SyncStatusPill(syncStatus: WorkflowSyncStatus) {
    when (syncStatus) {
        WorkflowSyncStatus.Synced -> {
            Surface(
                color = DeepMintContainer,
                shape = RoundedCornerShape(50),
                border = BorderStroke(1.dp, SupersonicMint.copy(alpha = 0.45f))
            ) {
                Row(
                    modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Icon(
                        imageVector = Icons.Rounded.CheckCircle,
                        contentDescription = null,
                        tint = SupersonicMint,
                        modifier = Modifier.size(13.dp)
                    )
                    Spacer(modifier = Modifier.width(4.dp))
                    Text(
                        text = "DASHBOARD SYNCED",
                        style = MaterialTheme.typography.labelSmall,
                        color = SupersonicMint
                    )
                }
            }
        }

        WorkflowSyncStatus.Syncing -> {
            Surface(
                color = DeepCyanContainer,
                shape = RoundedCornerShape(50)
            ) {
                Row(
                    modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    CircularProgressIndicator(
                        modifier = Modifier.size(12.dp),
                        color = ElectricCyan,
                        strokeWidth = 2.dp
                    )
                    Spacer(modifier = Modifier.width(6.dp))
                    Text(
                        text = "SYNCING...",
                        style = MaterialTheme.typography.labelSmall,
                        color = ElectricCyan
                    )
                }
            }
        }

        is WorkflowSyncStatus.PendingChanges -> {
            Surface(
                color = DeepAmberContainer,
                shape = RoundedCornerShape(50),
                border = BorderStroke(1.dp, SolarAmber.copy(alpha = 0.55f))
            ) {
                Text(
                    text = "PENDING SYNC",
                    style = MaterialTheme.typography.labelSmall,
                    color = SolarAmber,
                    modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp)
                )
            }
        }
    }
}

@Composable
private fun PresetChip(
    label: String,
    onClick: () -> Unit
) {
    Surface(
        modifier = Modifier
            .clip(RoundedCornerShape(50))
            .clickable(onClick = onClick),
        color = SlateCardElevated,
        border = BorderStroke(1.dp, ElectricCyan.copy(alpha = 0.4f))
    ) {
        Text(
            text = label,
            style = MaterialTheme.typography.labelMedium,
            color = ElectricCyan,
            modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp)
        )
    }
}

@Composable
private fun RepoBundleCard(
    repo: AgentSkillRepo,
    skills: List<AgentSkill>,
    selectedCount: Int,
    effectiveSkillIds: List<String>,
    onToggleRepoBundle: () -> Unit,
    onToggleSkill: (String) -> Unit,
    onInspectSkill: (AgentSkill) -> Unit
) {
    val accent = Color(repo.accentHex)
    val allSelected = skills.isNotEmpty() && selectedCount == skills.size
    Card(
        colors = CardDefaults.cardColors(containerColor = SlateSurface),
        border = BorderStroke(
            1.dp,
            if (selectedCount > 0) accent.copy(alpha = 0.55f) else SlateBorder
        ),
        shape = MaterialTheme.shapes.medium
    ) {
        Column(modifier = Modifier.padding(14.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Surface(
                            color = accent.copy(alpha = 0.16f),
                            shape = RoundedCornerShape(6.dp)
                        ) {
                            Text(
                                text = repo.provider.uppercase(),
                                style = MaterialTheme.typography.labelSmall,
                                color = accent,
                                modifier = Modifier.padding(horizontal = 7.dp, vertical = 3.dp)
                            )
                        }
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Icon(
                                imageVector = Icons.Rounded.Star,
                                contentDescription = null,
                                tint = SolarAmber,
                                modifier = Modifier.size(13.dp)
                            )
                            Spacer(modifier = Modifier.width(3.dp))
                            Text(
                                text = repo.starsLabel,
                                style = MaterialTheme.typography.labelSmall,
                                color = SolarAmber
                            )
                        }
                        Text(
                            text = repo.skillCountLabel,
                            style = MaterialTheme.typography.labelSmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                    Spacer(modifier = Modifier.height(5.dp))
                    Text(
                        text = repo.repoTitle,
                        style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold)
                    )
                    Text(
                        text = repo.repoPath,
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }

                OutlinedButton(
                    onClick = onToggleRepoBundle,
                    border = BorderStroke(1.dp, if (allSelected) accent else SlateBorder),
                    contentPadding = PaddingValues(horizontal = 12.dp, vertical = 6.dp),
                    modifier = Modifier.testTag("repo_bundle_${repo.id}")
                ) {
                    Text(
                        text = if (allSelected) "Selected ($selectedCount)" else "Add All (${skills.size})",
                        style = MaterialTheme.typography.labelSmall,
                        color = if (allSelected) accent else ElectricCyan
                    )
                }
            }

            Spacer(modifier = Modifier.height(6.dp))
            Text(
                text = repo.tagline,
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )

            if (skills.isNotEmpty()) {
                Spacer(modifier = Modifier.height(10.dp))
                Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                    skills.forEach { skill ->
                        val active = skill.id in effectiveSkillIds
                        Surface(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clip(RoundedCornerShape(8.dp))
                                .clickable { onInspectSkill(skill) },
                            color = ObsidianVoid,
                            border = BorderStroke(
                                1.dp,
                                if (active) accent.copy(alpha = 0.5f) else SlateBorder
                            )
                        ) {
                            Row(
                                modifier = Modifier.padding(horizontal = 10.dp, vertical = 8.dp),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Column(modifier = Modifier.weight(1f)) {
                                    Text(
                                        text = skill.name,
                                        style = MaterialTheme.typography.bodySmall.copy(fontWeight = FontWeight.SemiBold),
                                        color = MaterialTheme.colorScheme.onSurface
                                    )
                                    Text(
                                        text = "${skill.workflowStage.shortLabel} • ${skill.format.badge}",
                                        style = MaterialTheme.typography.labelSmall,
                                        color = ElectricCyan
                                    )
                                }
                                Checkbox(
                                    checked = active,
                                    onCheckedChange = { onToggleSkill(skill.id) },
                                    colors = CheckboxDefaults.colors(
                                        checkedColor = accent,
                                        checkmarkColor = ObsidianVoid
                                    )
                                )
                            }
                        }
                    }
                }
            }
        }
    }
}
