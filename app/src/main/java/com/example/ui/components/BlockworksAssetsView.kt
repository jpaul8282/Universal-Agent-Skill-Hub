package com.example.ui.components

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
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
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.GridItemSpan
import androidx.compose.foundation.lazy.grid.LazyGridScope
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.MenuBook
import androidx.compose.material.icons.rounded.AutoAwesome
import androidx.compose.material.icons.rounded.BarChart
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.Newspaper
import androidx.compose.material.icons.rounded.Refresh
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.material3.rememberModalBottomSheetState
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
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.data.model.BlockworksAssetSummary
import com.example.data.model.BlockworksDataSource
import com.example.data.model.BlockworksResearchBrief
import com.example.ui.theme.CrimsonCoral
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
import java.util.Locale

@OptIn(ExperimentalMaterial3Api::class, ExperimentalLayoutApi::class)
@Composable
fun BlockworksAssetsLazyGrid(
    assets: List<BlockworksAssetSummary>,
    researchBriefs: List<BlockworksResearchBrief>,
    isFetching: Boolean,
    searchQuery: String,
    bottomPaddingDp: Int,
    onRefreshBlockworks: () -> Unit,
    onSendToBossAi: (String) -> Unit,
    onIngestBriefToWiki: (String, String) -> Unit,
    headerContent: LazyGridScope.() -> Unit,
    modifier: Modifier = Modifier
) {
    var selectedSector by remember { mutableStateOf<String?>(null) }
    var inspectedAsset by remember { mutableStateOf<BlockworksAssetSummary?>(null) }

    val sectors = remember(assets) {
        assets.map { it.sector }.distinct().sorted().take(10)
    }

    val filteredAssets = remember(assets, selectedSector, searchQuery) {
        val q = searchQuery.trim().lowercase(Locale.US)
        assets.filter { asset ->
            val matchesSector = selectedSector == null || asset.sector == selectedSector
            val matchesQuery = q.isEmpty() ||
                asset.symbol.lowercase(Locale.US).contains(q) ||
                asset.name.lowercase(Locale.US).contains(q) ||
                asset.sector.lowercase(Locale.US).contains(q) ||
                asset.chains.any { it.lowercase(Locale.US).contains(q) }
            matchesSector && matchesQuery
        }
    }

    LazyVerticalGrid(
        columns = GridCells.Adaptive(minSize = 168.dp),
        modifier = modifier
            .fillMaxSize()
            .testTag("blockworks_assets_grid"),
        contentPadding = PaddingValues(
            start = 16.dp,
            end = 16.dp,
            top = 12.dp,
            bottom = bottomPaddingDp.dp
        ),
        horizontalArrangement = Arrangement.spacedBy(10.dp),
        verticalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        headerContent()

        item(span = { GridItemSpan(maxLineSpan) }, key = "blockworks_hero") {
            BlockworksHeroCard(
                assetCount = assets.size,
                briefCount = researchBriefs.size,
                source = assets.firstOrNull()?.source ?: BlockworksDataSource.DEFILLAMA_PUBLIC,
                isFetching = isFetching,
                sectors = sectors,
                selectedSector = selectedSector,
                onSelectSector = { selectedSector = if (selectedSector == it) null else it },
                onRefresh = onRefreshBlockworks
            )
        }

        if (researchBriefs.isNotEmpty()) {
            item(span = { GridItemSpan(maxLineSpan) }, key = "blockworks_research_header") {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(
                            imageVector = Icons.Rounded.Newspaper,
                            contentDescription = null,
                            tint = SolarAmber,
                            modifier = Modifier.size(16.dp)
                        )
                        Spacer(modifier = Modifier.width(6.dp))
                        Text(
                            text = "BLOCKWORKS LIVE RESEARCH & MARKETS",
                            style = MaterialTheme.typography.labelMedium,
                            color = SolarAmber
                        )
                    }
                    Text(
                        text = "blockworks.com/feed",
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }

            item(span = { GridItemSpan(maxLineSpan) }, key = "blockworks_research_strip") {
                LazyRow(
                    horizontalArrangement = Arrangement.spacedBy(10.dp),
                    modifier = Modifier.testTag("blockworks_research_strip")
                ) {
                    items(researchBriefs, key = { it.id }) { brief ->
                        Card(
                            modifier = Modifier.width(276.dp),
                            colors = CardDefaults.cardColors(containerColor = SlateSurface),
                            border = BorderStroke(1.dp, SolarAmber.copy(alpha = 0.35f)),
                            shape = MaterialTheme.shapes.medium
                        ) {
                            Column(modifier = Modifier.padding(12.dp)) {
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Surface(
                                        color = DeepAmberContainer,
                                        shape = RoundedCornerShape(6.dp)
                                    ) {
                                        Text(
                                            text = brief.category.uppercase(Locale.US),
                                            style = MaterialTheme.typography.labelSmall,
                                            color = SolarAmber,
                                            modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp)
                                        )
                                    }
                                    Text(
                                        text = brief.publishedAt,
                                        style = MaterialTheme.typography.labelSmall,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                                        maxLines = 1
                                    )
                                }
                                Spacer(modifier = Modifier.height(6.dp))
                                Text(
                                    text = brief.title,
                                    style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold),
                                    maxLines = 2,
                                    minLines = 2,
                                    overflow = TextOverflow.Ellipsis
                                )
                                if (brief.summary.isNotBlank()) {
                                    Spacer(modifier = Modifier.height(4.dp))
                                    Text(
                                        text = brief.summary,
                                        style = MaterialTheme.typography.bodySmall,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                                        maxLines = 2,
                                        overflow = TextOverflow.Ellipsis
                                    )
                                }
                                Spacer(modifier = Modifier.height(8.dp))
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                                ) {
                                    TextButton(
                                        onClick = {
                                            val safeSlug = brief.title
                                                .lowercase(Locale.US)
                                                .replace(Regex("[^a-z0-9]+"), "-")
                                                .trim('-')
                                                .take(36)
                                                .ifBlank { "blockworks-brief" }
                                            onIngestBriefToWiki(
                                                "raw/blockworks-$safeSlug.md",
                                                "${brief.title}\n\n${brief.summary}\nSource: ${brief.link}"
                                            )
                                        },
                                        modifier = Modifier.weight(1f)
                                    ) {
                                        Icon(
                                            imageVector = Icons.AutoMirrored.Rounded.MenuBook,
                                            contentDescription = null,
                                            tint = ElectricCyan,
                                            modifier = Modifier.size(14.dp)
                                        )
                                        Spacer(modifier = Modifier.width(4.dp))
                                        Text(
                                            text = "Wiki",
                                            style = MaterialTheme.typography.labelSmall,
                                            color = ElectricCyan
                                        )
                                    }
                                    TextButton(
                                        onClick = {
                                            onSendToBossAi(
                                                "Analyze Blockworks catalyst '${brief.title}' (${brief.category}) and synthesize trade positioning with clear invalidation."
                                            )
                                        },
                                        modifier = Modifier.weight(1f)
                                    ) {
                                        Icon(
                                            imageVector = Icons.Rounded.AutoAwesome,
                                            contentDescription = null,
                                            tint = SupersonicMint,
                                            modifier = Modifier.size(14.dp)
                                        )
                                        Spacer(modifier = Modifier.width(4.dp))
                                        Text(
                                            text = "Boss AI",
                                            style = MaterialTheme.typography.labelSmall,
                                            color = SupersonicMint
                                        )
                                    }
                                }
                            }
                        }
                    }
                }
            }
        }

        if (filteredAssets.isEmpty()) {
            item(span = { GridItemSpan(maxLineSpan) }, key = "blockworks_empty") {
                Card(
                    colors = CardDefaults.cardColors(containerColor = SlateSurface),
                    border = BorderStroke(1.dp, SlateBorder)
                ) {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(20.dp),
                        horizontalAlignment = Alignment.CenterHorizontally
                    ) {
                        if (isFetching) {
                            CircularProgressIndicator(color = SolarAmber, modifier = Modifier.size(28.dp))
                            Spacer(modifier = Modifier.height(10.dp))
                            Text(
                                text = "Syncing Blockworks asset telemetry...",
                                style = MaterialTheme.typography.bodyMedium,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        } else {
                            Text(
                                text = "No Blockworks assets match your filter.",
                                style = MaterialTheme.typography.titleSmall
                            )
                            Spacer(modifier = Modifier.height(6.dp))
                            TextButton(onClick = {
                                selectedSector = null
                                onRefreshBlockworks()
                            }) {
                                Text("Refresh Blockworks Assets", color = SolarAmber)
                            }
                        }
                    }
                }
            }
        } else {
            items(filteredAssets, key = { "bw_asset_${it.id}" }) { asset ->
                BlockworksAssetGridCard(
                    asset = asset,
                    onClick = { inspectedAsset = asset }
                )
            }
        }
    }

    val selected = inspectedAsset
    if (selected != null) {
        val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
        ModalBottomSheet(
            onDismissRequest = { inspectedAsset = null },
            sheetState = sheetState,
            containerColor = SlateSurface
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .verticalScroll(rememberScrollState())
                    .padding(horizontal = 20.dp, vertical = 12.dp)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Surface(
                        color = DeepAmberContainer,
                        shape = RoundedCornerShape(6.dp)
                    ) {
                        Text(
                            text = "${selected.sector.uppercase(Locale.US)} • ${selected.source.label}",
                            style = MaterialTheme.typography.labelSmall,
                            color = SolarAmber,
                            modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
                        )
                    }
                    IconButton(
                        onClick = { inspectedAsset = null },
                        modifier = Modifier.minimumInteractiveComponentSize()
                    ) {
                        Icon(imageVector = Icons.Rounded.Close, contentDescription = "Close asset detail")
                    }
                }

                Spacer(modifier = Modifier.height(6.dp))
                Text(
                    text = "${selected.name} (${selected.symbol})",
                    style = MaterialTheme.typography.headlineSmall.copy(fontWeight = FontWeight.Bold)
                )
                Spacer(modifier = Modifier.height(10.dp))

                Surface(
                    color = ObsidianVoid,
                    shape = MaterialTheme.shapes.medium,
                    border = BorderStroke(1.dp, SlateBorder),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            MetricColumn("Total Value Locked", formatCompactUsd(selected.tvlUsd), SupersonicMint)
                            MetricColumn(
                                "Market Cap",
                                selected.marketCapUsd?.let { formatCompactUsd(it) } ?: "Private / N/A",
                                ElectricCyan
                            )
                            MetricColumn(
                                "MCap / TVL",
                                selected.mcapToTvlRatio?.let { String.format(Locale.US, "%.2fx", it) } ?: "—",
                                SolarAmber
                            )
                        }
                        HorizontalDivider(color = SlateBorder)
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            MetricColumn(
                                "24h TVL Δ",
                                formatPct(selected.change1dPct),
                                if (selected.change1dPct >= 0.0) SupersonicMint else CrimsonCoral
                            )
                            MetricColumn(
                                "7d TVL Δ",
                                formatPct(selected.change7dPct),
                                if (selected.change7dPct >= 0.0) SupersonicMint else CrimsonCoral
                            )
                        }
                    }
                }

                if (selected.chains.isNotEmpty()) {
                    Spacer(modifier = Modifier.height(12.dp))
                    Text(
                        text = "DEPLOYED CHAINS",
                        style = MaterialTheme.typography.labelMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                    Spacer(modifier = Modifier.height(6.dp))
                    FlowRow(
                        horizontalArrangement = Arrangement.spacedBy(6.dp),
                        verticalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        selected.chains.forEach { chain ->
                            Surface(
                                color = SlateCardElevated,
                                shape = RoundedCornerShape(6.dp),
                                border = BorderStroke(1.dp, SlateBorder)
                            ) {
                                Text(
                                    text = chain,
                                    style = MaterialTheme.typography.labelSmall,
                                    color = ElectricCyan,
                                    modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
                                )
                            }
                        }
                    }
                }

                Spacer(modifier = Modifier.height(16.dp))

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    OutlinedButton(
                        onClick = {
                            val slug = selected.symbol.lowercase(Locale.US)
                            val mcapTxt = selected.marketCapUsd?.let { formatCompactUsd(it) } ?: "N/A"
                            val ratioTxt = selected.mcapToTvlRatio?.let { String.format(Locale.US, "%.2fx", it) } ?: "N/A"
                            onIngestBriefToWiki(
                                "raw/blockworks-asset-$slug.md",
                                "${selected.name} (${selected.symbol}) | Sector: ${selected.sector} | TVL: ${formatCompactUsd(selected.tvlUsd)} | MCap: $mcapTxt | MCap/TVL: $ratioTxt | 7d Δ: ${formatPct(selected.change7dPct)} | Chains: ${selected.chains.joinToString()}"
                            )
                            inspectedAsset = null
                        },
                        modifier = Modifier
                            .weight(1f)
                            .height(48.dp)
                    ) {
                        Text("Save to Wiki", color = ElectricCyan)
                    }

                    Button(
                        onClick = {
                            val ratioTxt = selected.mcapToTvlRatio?.let { String.format(Locale.US, "%.2fx", it) } ?: "N/A"
                            onSendToBossAi(
                                "Evaluate ${selected.name} (${selected.symbol}, Sector: ${selected.sector}) with TVL ${formatCompactUsd(selected.tvlUsd)}, 7d flow ${formatPct(selected.change7dPct)}, MCap/TVL $ratioTxt using Blockworks Assets MCP and EVT risk."
                            )
                            inspectedAsset = null
                        },
                        colors = ButtonDefaults.buttonColors(
                            containerColor = SolarAmber,
                            contentColor = ObsidianVoid
                        ),
                        modifier = Modifier
                            .weight(1f)
                            .height(48.dp)
                    ) {
                        Text(
                            text = "Analyze in Boss AI",
                            style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.Bold)
                        )
                    }
                }
                Spacer(modifier = Modifier.height(24.dp))
            }
        }
    }
}

@Composable
private fun BlockworksHeroCard(
    assetCount: Int,
    briefCount: Int,
    source: BlockworksDataSource,
    isFetching: Boolean,
    sectors: List<String>,
    selectedSector: String?,
    onSelectSector: (String) -> Unit,
    onRefresh: () -> Unit
) {
    Card(
        colors = CardDefaults.cardColors(containerColor = SlateSurface),
        border = BorderStroke(1.dp, SolarAmber.copy(alpha = 0.45f)),
        shape = MaterialTheme.shapes.large
    ) {
        Box(modifier = Modifier.fillMaxWidth()) {
            Image(
                painter = painterResource(id = R.drawable.img_blockworks_assets_banner),
                contentDescription = null,
                contentScale = ContentScale.Crop,
                modifier = Modifier
                    .matchParentSize()
                    .alpha(0.28f)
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
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(
                            imageVector = Icons.Rounded.BarChart,
                            contentDescription = null,
                            tint = SolarAmber
                        )
                        Spacer(modifier = Modifier.width(6.dp))
                        Text(
                            text = "BLOCKWORKS ASSETS TERMINAL",
                            style = MaterialTheme.typography.labelMedium,
                            color = SolarAmber
                        )
                    }

                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Surface(
                            color = DeepAmberContainer,
                            shape = RoundedCornerShape(50)
                        ) {
                            Text(
                                text = source.label,
                                style = MaterialTheme.typography.labelSmall,
                                color = SolarAmber,
                                modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp)
                            )
                        }
                        Spacer(modifier = Modifier.width(4.dp))
                        IconButton(
                            onClick = onRefresh,
                            modifier = Modifier
                                .minimumInteractiveComponentSize()
                                .testTag("refresh_blockworks_button")
                        ) {
                            if (isFetching) {
                                CircularProgressIndicator(
                                    modifier = Modifier.size(16.dp),
                                    strokeWidth = 2.dp,
                                    color = SolarAmber
                                )
                            } else {
                                Icon(
                                    imageVector = Icons.Rounded.Refresh,
                                    contentDescription = "Refresh Blockworks Assets",
                                    tint = SolarAmber
                                )
                            }
                        }
                    }
                }

                Text(
                    text = "$assetCount Tracked Protocols • $briefCount Research Briefs",
                    style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                    color = MaterialTheme.colorScheme.onSurface
                )
                Spacer(modifier = Modifier.height(2.dp))
                Text(
                    text = "TVL, MCap/TVL fundamentals, multi-chain footprint & live Blockworks news.",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )

                if (sectors.isNotEmpty()) {
                    Spacer(modifier = Modifier.height(10.dp))
                    Row(
                        modifier = Modifier.horizontalScroll(rememberScrollState()),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        FilterChip(
                            selected = selectedSector == null,
                            onClick = { selectedSector?.let(onSelectSector) },
                            label = { Text("All Sectors", style = MaterialTheme.typography.labelSmall) },
                            colors = FilterChipDefaults.filterChipColors(
                                selectedContainerColor = DeepAmberContainer,
                                selectedLabelColor = SolarAmber
                            )
                        )
                        sectors.forEach { sector ->
                            FilterChip(
                                selected = selectedSector == sector,
                                onClick = { onSelectSector(sector) },
                                label = { Text(sector, style = MaterialTheme.typography.labelSmall) },
                                colors = FilterChipDefaults.filterChipColors(
                                    selectedContainerColor = DeepAmberContainer,
                                    selectedLabelColor = SolarAmber
                                )
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun BlockworksAssetGridCard(
    asset: BlockworksAssetSummary,
    onClick: () -> Unit
) {
    val isPos7d = asset.change7dPct >= 0.0
    val deltaColor = if (isPos7d) SupersonicMint else CrimsonCoral

    Card(
        modifier = Modifier
            .fillMaxWidth()
            .clickable(onClick = onClick)
            .testTag("blockworks_asset_card_${asset.symbol}"),
        colors = CardDefaults.cardColors(containerColor = SlateSurface),
        border = BorderStroke(1.dp, SlateBorder),
        shape = MaterialTheme.shapes.medium
    ) {
        Column(modifier = Modifier.padding(12.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Surface(
                    color = DeepAmberContainer,
                    shape = RoundedCornerShape(6.dp)
                ) {
                    Text(
                        text = asset.symbol.take(8),
                        style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                        color = SolarAmber,
                        modifier = Modifier.padding(horizontal = 6.dp, vertical = 3.dp)
                    )
                }

                Surface(
                    color = if (isPos7d) DeepMintContainer else ObsidianVoid,
                    shape = RoundedCornerShape(50)
                ) {
                    Text(
                        text = "7d ${formatPct(asset.change7dPct)}",
                        style = MaterialTheme.typography.labelSmall,
                        color = deltaColor,
                        modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp)
                    )
                }
            }

            Spacer(modifier = Modifier.height(6.dp))

            Text(
                text = asset.name,
                style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold),
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
            Text(
                text = asset.sector,
                style = MaterialTheme.typography.labelSmall,
                color = ElectricCyan,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )

            Spacer(modifier = Modifier.height(8.dp))

            Surface(
                color = ObsidianVoid,
                shape = RoundedCornerShape(8.dp),
                border = BorderStroke(1.dp, SlateBorder),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(modifier = Modifier.padding(horizontal = 8.dp, vertical = 6.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Text("TVL", style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                        Text(
                            text = formatCompactUsd(asset.tvlUsd),
                            style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                            color = SupersonicMint
                        )
                    }
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Text("MCap/TVL", style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                        Text(
                            text = asset.mcapToTvlRatio?.let { String.format(Locale.US, "%.2fx", it) } ?: "—",
                            style = MaterialTheme.typography.labelSmall,
                            color = SolarAmber
                        )
                    }
                }
            }

            if (asset.chains.isNotEmpty()) {
                Spacer(modifier = Modifier.height(6.dp))
                Text(
                    text = asset.chains.take(3).joinToString(" • "),
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
            }
        }
    }
}

@Composable
fun TerminalBlockworksStrip(
    assets: List<BlockworksAssetSummary>,
    briefs: List<BlockworksResearchBrief>,
    onOpenBlockworks: () -> Unit,
    modifier: Modifier = Modifier
) {
    if (assets.isEmpty() && briefs.isEmpty()) return
    val topAssets = assets.take(3)
    val topBrief = briefs.firstOrNull()

    Card(
        modifier = modifier
            .fillMaxWidth()
            .clickable(onClick = onOpenBlockworks)
            .testTag("terminal_blockworks_card"),
        colors = CardDefaults.cardColors(containerColor = SlateSurface),
        border = BorderStroke(1.dp, SolarAmber.copy(alpha = 0.45f)),
        shape = MaterialTheme.shapes.large
    ) {
        Column(modifier = Modifier.padding(14.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Box(
                        modifier = Modifier
                            .size(7.dp)
                            .clip(CircleShape)
                            .background(SolarAmber)
                    )
                    Spacer(modifier = Modifier.width(6.dp))
                    Text(
                        text = "BLOCKWORKS ASSETS & RESEARCH",
                        style = MaterialTheme.typography.labelMedium,
                        color = SolarAmber
                    )
                }
                Text(
                    text = "Explore ${assets.size} →",
                    style = MaterialTheme.typography.labelMedium,
                    color = ElectricCyan
                )
            }

            if (topAssets.isNotEmpty()) {
                Spacer(modifier = Modifier.height(10.dp))
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    topAssets.forEach { asset ->
                        Surface(
                            modifier = Modifier.weight(1f),
                            color = ObsidianVoid,
                            shape = RoundedCornerShape(8.dp),
                            border = BorderStroke(1.dp, SlateBorder)
                        ) {
                            Column(modifier = Modifier.padding(8.dp)) {
                                Text(
                                    text = asset.symbol,
                                    style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.Bold),
                                    color = SolarAmber,
                                    maxLines = 1
                                )
                                Text(
                                    text = formatCompactUsd(asset.tvlUsd),
                                    style = MaterialTheme.typography.labelSmall,
                                    color = SupersonicMint
                                )
                                Text(
                                    text = asset.sector,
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

            if (topBrief != null) {
                Spacer(modifier = Modifier.height(8.dp))
                Surface(
                    color = DeepCyanContainer.copy(alpha = 0.45f),
                    shape = RoundedCornerShape(8.dp),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Text(
                        text = "BWR Brief: ${topBrief.title}",
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.onSurface,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp)
                    )
                }
            }
        }
    }
}

@Composable
private fun MetricColumn(
    label: String,
    value: String,
    color: androidx.compose.ui.graphics.Color
) {
    Column {
        Text(
            text = label,
            style = MaterialTheme.typography.labelSmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )
        Text(
            text = value,
            style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold),
            color = color
        )
    }
}
