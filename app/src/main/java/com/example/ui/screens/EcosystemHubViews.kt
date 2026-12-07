package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyListScope
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.AutoAwesome
import androidx.compose.material.icons.rounded.BugReport
import androidx.compose.material.icons.rounded.ContentCopy
import androidx.compose.material.icons.rounded.Lock
import androidx.compose.material.icons.rounded.Memory
import androidx.compose.material.icons.rounded.Psychology
import androidx.compose.material.icons.rounded.Search
import androidx.compose.material.icons.rounded.Shield
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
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
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import android.content.ClipData
import android.content.ClipboardManager
import android.content.Context
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.data.skills.EcosystemExtensions
import com.example.data.skills.HfModelCategory
import com.example.data.skills.HfModelPackEntry
import com.example.data.wiki.KarpathyWikiEngine
import com.example.data.wiki.WikiLintIssue
import com.example.data.wiki.WikiLogEntry
import com.example.data.wiki.WikiPage
import com.example.data.wiki.WikiQueryResult
import com.example.data.wiki.WikiRawSource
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

fun LazyListScope.hfModelAndBrainItems(
    selectedHfCategory: HfModelCategory?,
    onSelectHfCategory: (HfModelCategory?) -> Unit,
    onShowMessage: (String) -> Unit
) {
    item {
        Card(
            colors = CardDefaults.cardColors(containerColor = SlateSurface),
            border = BorderStroke(1.dp, SlateBorder),
            shape = MaterialTheme.shapes.large
        ) {
            Column(modifier = Modifier.padding(16.dp)) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(
                        imageVector = Icons.Rounded.Memory,
                        contentDescription = null,
                        tint = ElectricCyan
                    )
                    Spacer(modifier = Modifier.width(8.dp))
                    Text(
                        text = "HUGGING FACE LOCAL MODEL PACK",
                        style = MaterialTheme.typography.labelMedium,
                        color = ElectricCyan
                    )
                }
                Spacer(modifier = Modifier.height(6.dp))
                Text(
                    text = "3-Variant LLMs (Original / GGUF / Abliterated), Image, Video, Voice, Music & Whisper STT pull commands.",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
                Spacer(modifier = Modifier.height(10.dp))
                Row(
                    modifier = Modifier.horizontalScroll(rememberScrollState()),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    FilterChip(
                        selected = selectedHfCategory == null,
                        onClick = { onSelectHfCategory(null) },
                        label = { Text("All Models", style = MaterialTheme.typography.labelSmall) },
                        colors = FilterChipDefaults.filterChipColors(
                            selectedContainerColor = DeepCyanContainer,
                            selectedLabelColor = ElectricCyan
                        )
                    )
                    HfModelCategory.entries.forEach { cat ->
                        FilterChip(
                            selected = selectedHfCategory == cat,
                            onClick = { onSelectHfCategory(if (selectedHfCategory == cat) null else cat) },
                            label = { Text(cat.label, style = MaterialTheme.typography.labelSmall) },
                            colors = FilterChipDefaults.filterChipColors(
                                selectedContainerColor = DeepCyanContainer,
                                selectedLabelColor = ElectricCyan
                            )
                        )
                    }
                }
            }
        }
    }

    val filteredModels = EcosystemExtensions.hfModelPack.filter {
        selectedHfCategory == null || it.category == selectedHfCategory
    }

    items(filteredModels, key = { "hf_${it.id}" }) { entry ->
        HfModelCard(entry = entry, onCopied = onShowMessage)
    }

    item {
        Text(
            text = "9 CONCEPTS BEHIND EVERY SECOND BRAIN (430K+ ★)",
            style = MaterialTheme.typography.labelMedium,
            color = SupersonicMint,
            modifier = Modifier.padding(top = 6.dp)
        )
    }

    items(EcosystemExtensions.secondBrainLayers, key = { "sb_${it.repoName}" }) { layer ->
        val accent = Color(layer.accentHex)
        Card(
            colors = CardDefaults.cardColors(containerColor = SlateSurface),
            border = BorderStroke(1.dp, accent.copy(alpha = 0.45f)),
            shape = MaterialTheme.shapes.medium
        ) {
            Column(modifier = Modifier.padding(14.dp)) {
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
                            text = "${layer.layerTitle.uppercase()} • ${layer.concept.uppercase()}",
                            style = MaterialTheme.typography.labelSmall,
                            color = accent,
                            modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp)
                        )
                    }
                    Text(
                        text = "★ ${layer.starsLabel}",
                        style = MaterialTheme.typography.labelSmall,
                        color = SolarAmber
                    )
                }
                Spacer(modifier = Modifier.height(6.dp))
                Text(
                    text = layer.repoName,
                    style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold)
                )
                Text(
                    text = layer.repoPath,
                    style = MaterialTheme.typography.labelSmall,
                    color = ElectricCyan
                )
                Spacer(modifier = Modifier.height(4.dp))
                Text(
                    text = layer.roleSummary,
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
        }
    }

    item {
        Text(
            text = "QUANT DESK PLAYBOOKS & SAFETY RAILS",
            style = MaterialTheme.typography.labelMedium,
            color = SolarAmber,
            modifier = Modifier.padding(top = 6.dp)
        )
    }

    items(EcosystemExtensions.quantPlaybooks, key = { "qp_${it.id}" }) { pb ->
        Card(
            colors = CardDefaults.cardColors(containerColor = SlateSurface),
            border = BorderStroke(1.dp, SlateBorder),
            shape = MaterialTheme.shapes.medium
        ) {
            Column(modifier = Modifier.padding(14.dp)) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Text(
                        text = "${pb.repoName} • ${pb.title}",
                        style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold),
                        modifier = Modifier.weight(1f)
                    )
                    Text(
                        text = "★ ${pb.starsLabel}",
                        style = MaterialTheme.typography.labelSmall,
                        color = SolarAmber
                    )
                }
                Text(
                    text = pb.repoPath,
                    style = MaterialTheme.typography.labelSmall,
                    color = ElectricCyan
                )
                Spacer(modifier = Modifier.height(4.dp))
                Text(
                    text = pb.summary,
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
                Spacer(modifier = Modifier.height(6.dp))
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(
                        imageVector = Icons.Rounded.Shield,
                        contentDescription = null,
                        tint = SupersonicMint,
                        modifier = Modifier.size(14.dp)
                    )
                    Spacer(modifier = Modifier.width(5.dp))
                    Text(
                        text = pb.safetyRule,
                        style = MaterialTheme.typography.labelSmall,
                        color = SupersonicMint
                    )
                }
            }
        }
    }
}

@Composable
private fun HfModelCard(
    entry: HfModelPackEntry,
    onCopied: (String) -> Unit
) {
    val context = LocalContext.current
    val copyToClipboard: (String) -> Unit = { cmd ->
        val manager = context.getSystemService(Context.CLIPBOARD_SERVICE) as? ClipboardManager
        manager?.setPrimaryClip(ClipData.newPlainText("hf_cli", cmd))
        onCopied("Copied: $cmd")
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
                Text(
                    text = entry.name,
                    style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                    modifier = Modifier.weight(1f)
                )
                Surface(
                    color = DeepCyanContainer,
                    shape = RoundedCornerShape(6.dp)
                ) {
                    Text(
                        text = entry.category.label,
                        style = MaterialTheme.typography.labelSmall,
                        color = ElectricCyan,
                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp)
                    )
                }
            }
            Text(
                text = entry.licenseOrNote,
                style = MaterialTheme.typography.labelSmall,
                color = SolarAmber
            )
            Spacer(modifier = Modifier.height(4.dp))
            Text(
                text = entry.summary,
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
            Spacer(modifier = Modifier.height(10.dp))
            entry.variants.forEach { variant ->
                Surface(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(vertical = 3.dp)
                        .clip(RoundedCornerShape(8.dp))
                        .clickable {
                            copyToClipboard(variant.cliCommand)
                        },
                    color = ObsidianVoid,
                    border = BorderStroke(1.dp, SlateBorder)
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 8.dp),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = variant.formatLabel,
                                style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                                color = SupersonicMint
                            )
                            Text(
                                text = variant.cliCommand,
                                style = MaterialTheme.typography.labelSmall.copy(fontFamily = JetBrainsMonoFontFamily),
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                        IconButton(
                            onClick = {
                                copyToClipboard(variant.cliCommand)
                            }
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.ContentCopy,
                                contentDescription = "Copy hf download command",
                                tint = ElectricCyan,
                                modifier = Modifier.size(16.dp)
                            )
                        }
                    }
                }
            }
        }
    }
}

fun LazyListScope.karpathyWikiItems(
    rawSources: List<WikiRawSource>,
    wikiPages: List<WikiPage>,
    wikiLogs: List<WikiLogEntry>,
    queryResult: WikiQueryResult?,
    lintIssues: List<WikiLintIssue>,
    isIngesting: Boolean,
    onIngestNote: (String, String) -> Unit,
    onRunQuery: (String) -> Unit,
    onPromoteQuery: (WikiQueryResult) -> Unit,
    onRunLint: () -> Unit
) {
    item {
        var rawDropFilename by remember { mutableStateOf("raw/alpha-note.md") }
        var rawDropBody by remember { mutableStateOf("") }
        var wikiQueryInput by remember { mutableStateOf("") }
        var showClaudeRules by remember { mutableStateOf(false) }

        Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
            Card(
                colors = CardDefaults.cardColors(containerColor = SlateSurface),
                border = BorderStroke(1.dp, ElectricCyan.copy(alpha = 0.45f)),
                shape = MaterialTheme.shapes.large,
                modifier = Modifier.testTag("karpathy_wiki_header_card")
            ) {
                Column(modifier = Modifier.padding(16.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Icon(
                                imageVector = Icons.Rounded.Psychology,
                                contentDescription = null,
                                tint = ElectricCyan
                            )
                            Spacer(modifier = Modifier.width(8.dp))
                            Text(
                                text = "KARPATHY LLM WIKI (SECOND BRAIN)",
                                style = MaterialTheme.typography.labelMedium,
                                color = ElectricCyan
                            )
                        }
                        Surface(
                            modifier = Modifier
                                .clip(RoundedCornerShape(50))
                                .clickable { showClaudeRules = !showClaudeRules },
                            color = DeepCyanContainer
                        ) {
                            Text(
                                text = if (showClaudeRules) "Hide CLAUDE.md" else "CLAUDE.md (<40L)",
                                style = MaterialTheme.typography.labelSmall,
                                color = ElectricCyan,
                                modifier = Modifier.padding(horizontal = 9.dp, vertical = 4.dp)
                            )
                        }
                    }
                    Spacer(modifier = Modifier.height(6.dp))
                    Text(
                        text = "${rawSources.size} read-only raw/ sources • ${wikiPages.size} compiled wiki/ pages • ${wikiLogs.size} audit log lines",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )

                    if (showClaudeRules) {
                        Spacer(modifier = Modifier.height(10.dp))
                        Box(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clip(RoundedCornerShape(10.dp))
                                .background(ObsidianVoid)
                                .padding(12.dp)
                        ) {
                            Text(
                                text = KarpathyWikiEngine.CLAUDE_MD_RULES,
                                style = MaterialTheme.typography.labelSmall.copy(fontFamily = JetBrainsMonoFontFamily),
                                color = SupersonicMint
                            )
                        }
                    }

                    Spacer(modifier = Modifier.height(12.dp))

                    // Query + Lint Bar
                    OutlinedTextField(
                        value = wikiQueryInput,
                        onValueChange = { wikiQueryInput = it },
                        label = { Text("Query wiki/ first (honest search)") },
                        placeholder = { Text("e.g. GPD tail probability or NOFX 3-strike") },
                        singleLine = true,
                        colors = OutlinedTextFieldDefaults.colors(
                            focusedBorderColor = ElectricCyan,
                            unfocusedBorderColor = SlateBorder
                        ),
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("wiki_query_input")
                    )

                    Spacer(modifier = Modifier.height(8.dp))

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Button(
                            onClick = { onRunQuery(wikiQueryInput) },
                            colors = ButtonDefaults.buttonColors(
                                containerColor = ElectricCyan,
                                contentColor = ObsidianVoid
                            ),
                            modifier = Modifier
                                .weight(1f)
                                .height(44.dp)
                                .testTag("wiki_query_button")
                        ) {
                            Icon(Icons.Rounded.Search, contentDescription = null, modifier = Modifier.size(16.dp))
                            Spacer(modifier = Modifier.width(5.dp))
                            Text("Query Wiki")
                        }
                        OutlinedButton(
                            onClick = onRunLint,
                            border = BorderStroke(1.dp, SolarAmber),
                            modifier = Modifier
                                .weight(1f)
                                .height(44.dp)
                                .testTag("wiki_lint_button")
                        ) {
                            Icon(Icons.Rounded.BugReport, contentDescription = null, tint = SolarAmber, modifier = Modifier.size(16.dp))
                            Spacer(modifier = Modifier.width(5.dp))
                            Text("Lint (Read-Only)", color = SolarAmber)
                        }
                    }

                    if (queryResult != null) {
                        Spacer(modifier = Modifier.height(10.dp))
                        Surface(
                            color = SlateCardElevated,
                            shape = RoundedCornerShape(10.dp),
                            border = BorderStroke(1.dp, ElectricCyan.copy(alpha = 0.45f))
                        ) {
                            Column(modifier = Modifier.padding(12.dp)) {
                                Text(
                                    text = queryResult.answer,
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.onSurface
                                )
                                if (queryResult.canPromoteToPage) {
                                    Spacer(modifier = Modifier.height(8.dp))
                                    OutlinedButton(
                                        onClick = { onPromoteQuery(queryResult) },
                                        border = BorderStroke(1.dp, SupersonicMint)
                                    ) {
                                        Text("Save Good Answer as [[${queryResult.suggestedSlug}]]", color = SupersonicMint)
                                    }
                                }
                            }
                        }
                    }

                    if (lintIssues.isNotEmpty()) {
                        Spacer(modifier = Modifier.height(10.dp))
                        Surface(
                            color = DeepAmberContainer,
                            shape = RoundedCornerShape(10.dp),
                            border = BorderStroke(1.dp, SolarAmber)
                        ) {
                            Column(modifier = Modifier.padding(12.dp)) {
                                Text(
                                    text = "LINT REPORT (REPORT ONLY — ZERO MUTATIONS)",
                                    style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                                    color = SolarAmber
                                )
                                Spacer(modifier = Modifier.height(4.dp))
                                lintIssues.forEach { issue ->
                                    Text(
                                        text = "[${issue.severity}] [[${issue.pageSlug}]]: ${issue.description}",
                                        style = MaterialTheme.typography.bodySmall,
                                        color = MaterialTheme.colorScheme.onSurface
                                    )
                                }
                            }
                        }
                    }
                }
            }

            // Ingest new note into read-only raw/ -> Gemini compiles 3 takeaways + [[wikilink]] page
            Card(
                colors = CardDefaults.cardColors(containerColor = SlateSurface),
                border = BorderStroke(1.dp, SlateBorder),
                shape = MaterialTheme.shapes.large
            ) {
                Column(modifier = Modifier.padding(16.dp)) {
                    Text(
                        text = "INGEST SOURCE INTO READ-ONLY raw/",
                        style = MaterialTheme.typography.labelMedium,
                        color = SupersonicMint
                    )
                    Spacer(modifier = Modifier.height(8.dp))
                    OutlinedTextField(
                        value = rawDropFilename,
                        onValueChange = { rawDropFilename = it },
                        label = { Text("raw/ Filename") },
                        singleLine = true,
                        colors = OutlinedTextFieldDefaults.colors(
                            focusedBorderColor = SupersonicMint,
                            unfocusedBorderColor = SlateBorder
                        ),
                        modifier = Modifier.fillMaxWidth()
                    )
                    Spacer(modifier = Modifier.height(8.dp))
                    OutlinedTextField(
                        value = rawDropBody,
                        onValueChange = { rawDropBody = it },
                        label = { Text("Paste trading thesis, research note, or market brief") },
                        minLines = 2,
                        maxLines = 4,
                        colors = OutlinedTextFieldDefaults.colors(
                            focusedBorderColor = SupersonicMint,
                            unfocusedBorderColor = SlateBorder
                        ),
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("wiki_ingest_input")
                    )
                    Spacer(modifier = Modifier.height(10.dp))
                    Button(
                        onClick = {
                            if (rawDropBody.isNotBlank()) {
                                onIngestNote(rawDropFilename, rawDropBody)
                                rawDropBody = ""
                            }
                        },
                        enabled = !isIngesting && rawDropBody.isNotBlank(),
                        colors = ButtonDefaults.buttonColors(
                            containerColor = SupersonicMint,
                            contentColor = ObsidianVoid
                        ),
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(46.dp)
                            .testTag("wiki_ingest_button")
                    ) {
                        if (isIngesting) {
                            CircularProgressIndicator(
                                modifier = Modifier.size(18.dp),
                                color = ObsidianVoid,
                                strokeWidth = 2.dp
                            )
                            Spacer(modifier = Modifier.width(8.dp))
                            Text("Compiling 3 Takeaways & [[wikilinks]]...")
                        } else {
                            Icon(Icons.Rounded.AutoAwesome, contentDescription = null, modifier = Modifier.size(16.dp))
                            Spacer(modifier = Modifier.width(6.dp))
                            Text("Ingest into raw/ & Update wiki/index.md")
                        }
                    }
                }
            }
        }
    }

    item {
        Text(
            text = "wiki/index.md (${wikiPages.size} PAGES)",
            style = MaterialTheme.typography.labelMedium,
            color = ElectricCyan,
            modifier = Modifier.padding(top = 4.dp)
        )
    }

    items(wikiPages, key = { "wp_${it.slug}" }) { page ->
        Card(
            colors = CardDefaults.cardColors(containerColor = SlateSurface),
            border = BorderStroke(1.dp, SlateBorder),
            shape = MaterialTheme.shapes.medium
        ) {
            Column(modifier = Modifier.padding(14.dp)) {
                Text(
                    text = "[[${page.slug}]] • ${page.title}",
                    style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold),
                    color = ElectricCyan
                )
                Text(
                    text = page.oneLineSummary,
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurface
                )
                Spacer(modifier = Modifier.height(6.dp))
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(8.dp))
                        .background(ObsidianVoid)
                        .padding(10.dp)
                ) {
                    Text(
                        text = page.bodyMarkdown,
                        style = MaterialTheme.typography.labelSmall.copy(fontFamily = JetBrainsMonoFontFamily),
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
                Spacer(modifier = Modifier.height(6.dp))
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(Icons.Rounded.Lock, contentDescription = null, tint = SolarAmber, modifier = Modifier.size(12.dp))
                    Spacer(modifier = Modifier.width(4.dp))
                    Text(
                        text = "Cites: ${page.citedRawFiles.joinToString()}",
                        style = MaterialTheme.typography.labelSmall,
                        color = SolarAmber
                    )
                }
            }
        }
    }

    item {
        Card(
            colors = CardDefaults.cardColors(containerColor = SlateSurface),
            border = BorderStroke(1.dp, SlateBorder),
            shape = MaterialTheme.shapes.medium
        ) {
            Column(modifier = Modifier.padding(14.dp)) {
                Text(
                    text = "wiki/log.md (${wikiLogs.size} ENTRIES)",
                    style = MaterialTheme.typography.labelMedium,
                    color = SupersonicMint
                )
                Spacer(modifier = Modifier.height(6.dp))
                wikiLogs.take(8).forEach { log ->
                    Text(
                        text = "${log.timestamp} [${log.action}] ${log.target} -> ${log.detail}",
                        style = MaterialTheme.typography.labelSmall.copy(fontFamily = JetBrainsMonoFontFamily),
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        modifier = Modifier.padding(vertical = 2.dp)
                    )
                }
            }
        }
    }
}
