package com.example.ui.components

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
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
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.AutoAwesome
import androidx.compose.material.icons.rounded.BookmarkAdd
import androidx.compose.material.icons.rounded.Insights
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.FilledTonalButton
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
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
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.data.model.EvtEdgeScan
import com.example.data.model.MarketTicker
import com.example.data.model.PolymarketContract
import com.example.data.quant.EdgeVerdict
import com.example.data.quant.EvtContractEvaluation
import com.example.data.quant.EvtGpdEngine
import com.example.data.quant.TailSide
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
import java.util.Locale

@Composable
fun EvtTailRiskCard(
    ticker: MarketTicker,
    onSendEvtToBoss: (String) -> Unit,
    polymarketContracts: List<PolymarketContract> = emptyList(),
    savedScans: List<EvtEdgeScan> = emptyList(),
    isMutating: Boolean = false,
    onSaveEvtScan: (EvtContractEvaluation, String) -> Unit = { _, _ -> },
    modifier: Modifier = Modifier
) {
    val defaultTarget = remember(ticker.symbol, ticker.priceUsd) {
        val bumped = ticker.priceUsd * 1.035
        if (bumped >= 100.0) String.format(Locale.US, "%.0f", bumped) else String.format(Locale.US, "%.2f", bumped)
    }

    var targetPriceInput by remember(ticker.symbol) { mutableStateOf(defaultTarget) }
    var marketOddsInput by remember(ticker.symbol) { mutableStateOf("22") }
    var selectedContractLabel by remember(ticker.symbol) { mutableStateOf("Custom Target") }

    LaunchedEffect(ticker.symbol) {
        targetPriceInput = defaultTarget
        selectedContractLabel = "Custom Target"
    }

    val upperFit = remember(ticker.symbol, ticker.sparkline7d) {
        EvtGpdEngine.fitTailPot(ticker.sparkline7d, TailSide.UPPER)
    }
    val lowerFit = remember(ticker.symbol, ticker.sparkline7d) {
        EvtGpdEngine.fitTailPot(ticker.sparkline7d, TailSide.LOWER)
    }

    val targetPrice = targetPriceInput.toDoubleOrNull()?.takeIf { it > 0.0 } ?: (ticker.priceUsd * 1.035)
    val impliedProb = marketOddsInput.toDoubleOrNull()?.coerceIn(1.0, 99.0) ?: 22.0

    val evaluation = remember(ticker.symbol, ticker.priceUsd, targetPrice, impliedProb, ticker.sparkline7d) {
        EvtGpdEngine.evaluateContractEdge(
            symbol = ticker.symbol,
            currentPrice = ticker.priceUsd,
            targetPrice = targetPrice,
            marketImpliedProbPct = impliedProb,
            feePct = 2.0,
            prices = ticker.sparkline7d
        )
    }

    val verdictColor = when (evaluation.verdict) {
        EdgeVerdict.POSITIVE_EDGE -> SupersonicMint
        EdgeVerdict.FAIR_VALUE -> SolarAmber
        EdgeVerdict.NEGATIVE_EDGE -> CrimsonCoral
    }
    val verdictContainer = when (evaluation.verdict) {
        EdgeVerdict.POSITIVE_EDGE -> DeepMintContainer
        EdgeVerdict.FAIR_VALUE -> DeepAmberContainer
        EdgeVerdict.NEGATIVE_EDGE -> DeepCrimsonContainer
    }

    Card(
        shape = MaterialTheme.shapes.large,
        colors = CardDefaults.cardColors(containerColor = SlateSurface),
        border = BorderStroke(1.dp, SlateBorder),
        modifier = modifier
            .fillMaxWidth()
            .testTag("evt_gpd_card")
    ) {
        Column {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(78.dp)
            ) {
                Image(
                    painter = painterResource(id = R.drawable.img_evt_tail_diagram),
                    contentDescription = "EVT Generalized Pareto fat-tail curve diagram",
                    contentScale = ContentScale.Crop,
                    modifier = Modifier
                        .matchParentSize()
                        .alpha(0.42f)
                )
                Box(
                    modifier = Modifier
                        .matchParentSize()
                        .background(
                            Brush.verticalGradient(
                                colors = listOf(
                                    ObsidianVoid.copy(alpha = 0.25f),
                                    SlateSurface
                                )
                            )
                        )
                )
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 16.dp, vertical = 12.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(
                            imageVector = Icons.Rounded.Insights,
                            contentDescription = null,
                            tint = ElectricCyan,
                            modifier = Modifier.size(18.dp)
                        )
                        Spacer(modifier = Modifier.width(6.dp))
                        Column {
                            Text(
                                text = "EVT / GPD FAT-TAIL ENGINE",
                                style = MaterialTheme.typography.labelMedium,
                                color = ElectricCyan
                            )
                            Text(
                                text = "P(M > x) = p_u · [1 + ξ(x - u)/β]^(-1/ξ)",
                                style = MaterialTheme.typography.labelSmall.copy(fontFamily = JetBrainsMonoFontFamily),
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                    }
                    Surface(
                        color = verdictContainer,
                        shape = RoundedCornerShape(50),
                        border = BorderStroke(1.dp, verdictColor.copy(alpha = 0.65f))
                    ) {
                        Text(
                            text = evaluation.verdict.label,
                            style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                            color = verdictColor,
                            modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp)
                        )
                    }
                }
            }

            Column(modifier = Modifier.padding(horizontal = 16.dp, vertical = 12.dp)) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    TailStatBox(
                        title = "UPPER TAIL (ξ / β)",
                        value = "${String.format(Locale.US, "%.2f", upperFit.shapeXi)} / ${String.format(Locale.US, "%.2f%%", upperFit.scaleBeta * 100)}",
                        sub = "u=${String.format(Locale.US, "%.2f%%", upperFit.thresholdU * 100)} • p_u=${String.format(Locale.US, "%.0f%%", upperFit.exceedanceRatePu * 100)}",
                        accent = SupersonicMint,
                        modifier = Modifier.weight(1f)
                    )
                    TailStatBox(
                        title = "LOWER CRASH (ξ / β)",
                        value = "${String.format(Locale.US, "%.2f", lowerFit.shapeXi)} / ${String.format(Locale.US, "%.2f%%", lowerFit.scaleBeta * 100)}",
                        sub = "u=${String.format(Locale.US, "%.2f%%", lowerFit.thresholdU * 100)} • p_u=${String.format(Locale.US, "%.0f%%", lowerFit.exceedanceRatePu * 100)}",
                        accent = CrimsonCoral,
                        modifier = Modifier.weight(1f)
                    )
                }

                if (polymarketContracts.isNotEmpty()) {
                    Spacer(modifier = Modifier.height(10.dp))
                    Text(
                        text = "POLYMARKET GAMMA LIVE CONTRACTS",
                        style = MaterialTheme.typography.labelSmall,
                        color = ElectricCyan
                    )
                    Spacer(modifier = Modifier.height(6.dp))
                    Row(
                        modifier = Modifier.horizontalScroll(rememberScrollState()),
                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        polymarketContracts.take(6).forEach { contract ->
                            val isSelected = selectedContractLabel == contract.question
                            Surface(
                                modifier = Modifier
                                    .clip(RoundedCornerShape(8.dp))
                                    .clickable {
                                        marketOddsInput = String.format(Locale.US, "%.0f", contract.impliedYesOddsPct)
                                        selectedContractLabel = contract.question
                                    },
                                color = if (isSelected) DeepCyanContainer else SlateCardElevated,
                                border = BorderStroke(
                                    1.dp,
                                    if (isSelected) ElectricCyan else SlateBorder
                                )
                            ) {
                                Text(
                                    text = "${contract.question.take(28)}… (${String.format(Locale.US, "%.0f%%", contract.impliedYesOddsPct)})",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = if (isSelected) ElectricCyan else MaterialTheme.colorScheme.onSurface,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis,
                                    modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp)
                                )
                            }
                        }
                    }
                }

                Spacer(modifier = Modifier.height(10.dp))

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    OutlinedTextField(
                        value = targetPriceInput,
                        onValueChange = { raw -> targetPriceInput = raw.filter { it.isDigit() || it == '.' } },
                        label = { Text("Target ${ticker.symbol} ($)") },
                        singleLine = true,
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                        colors = OutlinedTextFieldDefaults.colors(
                            focusedBorderColor = ElectricCyan,
                            unfocusedBorderColor = SlateBorder
                        ),
                        modifier = Modifier
                            .weight(1.2f)
                            .testTag("evt_target_price_input")
                    )
                    OutlinedTextField(
                        value = marketOddsInput,
                        onValueChange = { raw ->
                            marketOddsInput = raw.filter { it.isDigit() || it == '.' }
                            selectedContractLabel = "Custom Target"
                        },
                        label = { Text("Mkt Odds %") },
                        singleLine = true,
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                        colors = OutlinedTextFieldDefaults.colors(
                            focusedBorderColor = ElectricCyan,
                            unfocusedBorderColor = SlateBorder
                        ),
                        modifier = Modifier
                            .weight(0.9f)
                            .testTag("evt_market_odds_input")
                    )
                }

                Spacer(modifier = Modifier.height(8.dp))

                Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    listOf("-4%" to 0.96, "+3.5%" to 1.035, "+8%" to 1.08).forEach { (label, mult) ->
                        Surface(
                            modifier = Modifier
                                .clip(RoundedCornerShape(8.dp))
                                .clickable {
                                    val p = ticker.priceUsd * mult
                                    targetPriceInput = if (p >= 100.0) String.format(Locale.US, "%.0f", p) else String.format(Locale.US, "%.2f", p)
                                },
                            color = SlateCardElevated,
                            border = BorderStroke(1.dp, SlateBorder)
                        ) {
                            Text(
                                text = label,
                                style = MaterialTheme.typography.labelSmall,
                                color = ElectricCyan,
                                modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp)
                            )
                        }
                    }
                }

                Spacer(modifier = Modifier.height(10.dp))

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    TailStatBox(
                        title = "LOG RETURN r",
                        value = String.format(Locale.US, "%+.2f%%", evaluation.requiredMovePct),
                        sub = "ln=${String.format(Locale.US, "%+.4f", evaluation.requiredLogReturn)}",
                        accent = ElectricCyan,
                        modifier = Modifier.weight(1f)
                    )
                    TailStatBox(
                        title = "GPD P(M > x)",
                        value = String.format(Locale.US, "%.1f%%", evaluation.modelTailProbabilityPct),
                        sub = "Mkt ${String.format(Locale.US, "%.0f%%", evaluation.marketImpliedProbabilityPct)}",
                        accent = verdictColor,
                        modifier = Modifier.weight(1f)
                    )
                    TailStatBox(
                        title = "NET EDGE",
                        value = String.format(Locale.US, "%+.1f%%", evaluation.feeAdjustedEdgePct),
                        sub = "Kelly ${String.format(Locale.US, "%.1f%%", evaluation.kellyFractionPct)}",
                        accent = verdictColor,
                        modifier = Modifier.weight(1f)
                    )
                }

                Spacer(modifier = Modifier.height(10.dp))

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    FilledTonalButton(
                        onClick = {
                            val directive = "Evaluate EVT/GPD tail setup on ${ticker.symbol} targeting ${formatUsd(targetPrice)} " +
                                "(log-return r=${String.format(Locale.US, "%+.4f", evaluation.requiredLogReturn)}, " +
                                "GPD P(M>x)=${String.format(Locale.US, "%.1f", evaluation.modelTailProbabilityPct)}% vs market " +
                                "${String.format(Locale.US, "%.0f", evaluation.marketImpliedProbabilityPct)}%, net edge " +
                                "${String.format(Locale.US, "%+.1f", evaluation.feeAdjustedEdgePct)}%). Apply 3-strike & R:R >= 2.0 guardrails."
                            onSendEvtToBoss(directive)
                        },
                        colors = ButtonDefaults.filledTonalButtonColors(
                            containerColor = DeepCyanContainer,
                            contentColor = ElectricCyan
                        ),
                        modifier = Modifier
                            .weight(1.4f)
                            .height(48.dp)
                            .testTag("evt_send_to_boss_button")
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.AutoAwesome,
                            contentDescription = null,
                            modifier = Modifier.size(16.dp)
                        )
                        Spacer(modifier = Modifier.width(6.dp))
                        Text(
                            text = "Boss AI",
                            style = MaterialTheme.typography.labelLarge
                        )
                    }

                    OutlinedButton(
                        onClick = { onSaveEvtScan(evaluation, selectedContractLabel) },
                        enabled = !isMutating,
                        border = BorderStroke(1.dp, SupersonicMint),
                        modifier = Modifier
                            .weight(1f)
                            .height(48.dp)
                            .testTag("evt_save_scan_button")
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.BookmarkAdd,
                            contentDescription = null,
                            tint = SupersonicMint,
                            modifier = Modifier.size(16.dp)
                        )
                        Spacer(modifier = Modifier.width(5.dp))
                        Text(
                            text = "Save Scan",
                            style = MaterialTheme.typography.labelLarge,
                            color = SupersonicMint
                        )
                    }
                }

                if (savedScans.isNotEmpty()) {
                    Spacer(modifier = Modifier.height(10.dp))
                    Text(
                        text = "RECENT CLOUD EVT SCANS (${savedScans.size})",
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                    Spacer(modifier = Modifier.height(4.dp))
                    savedScans.take(3).forEach { scan ->
                        val edgeColor = if (scan.netEdgePct >= 3.0) SupersonicMint else if (scan.netEdgePct <= -2.0) CrimsonCoral else SolarAmber
                        Surface(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(vertical = 2.dp),
                            color = ObsidianVoid,
                            shape = RoundedCornerShape(8.dp),
                            border = BorderStroke(1.dp, SlateBorder)
                        ) {
                            Row(
                                modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Text(
                                    text = "${scan.symbol} → ${formatUsd(scan.targetPrice)} (${scan.sourceContract.take(22)})",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = MaterialTheme.colorScheme.onSurface,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis,
                                    modifier = Modifier.weight(1f)
                                )
                                Spacer(modifier = Modifier.width(8.dp))
                                Text(
                                    text = String.format(Locale.US, "%+.1f%% edge", scan.netEdgePct),
                                    style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                                    color = edgeColor
                                )
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun TailStatBox(
    title: String,
    value: String,
    sub: String,
    accent: androidx.compose.ui.graphics.Color,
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
                text = title,
                style = MaterialTheme.typography.labelSmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                maxLines = 1
            )
            Spacer(modifier = Modifier.height(2.dp))
            Text(
                text = value,
                style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.Bold),
                color = accent,
                maxLines = 1
            )
            Text(
                text = sub,
                style = MaterialTheme.typography.labelSmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                maxLines = 1
            )
        }
    }
}
