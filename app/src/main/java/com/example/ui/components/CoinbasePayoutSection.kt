package com.example.ui.components

import android.content.ActivityNotFoundException
import android.content.Intent
import android.net.Uri
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.OpenInNew
import androidx.compose.material.icons.rounded.AccountBalanceWallet
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.ContentCopy
import androidx.compose.material.icons.rounded.ContentPaste
import androidx.compose.material.icons.rounded.CurrencyExchange
import androidx.compose.material.icons.rounded.VerifiedUser
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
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
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalClipboardManager
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.data.model.PayoutNetwork
import com.example.data.model.PayoutStatus
import com.example.data.model.TradingAccount
import com.example.data.model.WalletPayout
import com.example.data.payout.CoinbasePayoutValidator
import com.example.data.payout.PayoutValidationResult
import com.example.ui.theme.CrimsonCoral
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

private val CoinbaseBlue = Color(0xFF0052FF)
private val DeepCoinbaseContainer = Color(0xFF071D4D)

@Composable
fun CoinbasePayoutCard(
    account: TradingAccount,
    realizedPnlUsd: Double,
    recentPayouts: List<WalletPayout>,
    isMutating: Boolean,
    onSubmitPayout: (walletAddress: String, network: PayoutNetwork, amountUsd: Double) -> Unit,
    onShowMessage: (String) -> Unit,
    modifier: Modifier = Modifier
) {
    val context = LocalContext.current
    val clipboard = LocalClipboardManager.current

    var selectedNetworkName by rememberSaveable { mutableStateOf(PayoutNetwork.BASE_USDC.name) }
    val selectedNetwork = remember(selectedNetworkName) { PayoutNetwork.fromRaw(selectedNetworkName) }

    var walletAddressInput by rememberSaveable { mutableStateOf("") }
    var amountInput by rememberSaveable { mutableStateOf("500") }

    // Pre-fill last used destination address once when history arrives and input is empty
    LaunchedEffect(recentPayouts) {
        if (walletAddressInput.isBlank() && recentPayouts.isNotEmpty()) {
            val last = recentPayouts.first()
            walletAddressInput = last.walletAddress
            selectedNetworkName = last.network
        }
    }

    val parsedAmount = amountInput.replace(",", "").trim().toDoubleOrNull()
    val validation = remember(walletAddressInput, parsedAmount, account.cashBalanceUsd, selectedNetwork) {
        CoinbasePayoutValidator.validatePayoutRequest(
            amountUsd = parsedAmount,
            availableCashUsd = account.cashBalanceUsd,
            address = walletAddressInput,
            network = selectedNetwork
        )
    }
    val addressValid = remember(walletAddressInput, selectedNetwork) {
        CoinbasePayoutValidator.isValidAddress(walletAddressInput, selectedNetwork)
    }
    val totalSettledUsd = remember(recentPayouts) {
        recentPayouts.sumOf { it.netPayoutUsd }
    }

    Card(
        modifier = modifier.fillMaxWidth(),
        colors = CardDefaults.cardColors(containerColor = SlateSurface),
        border = BorderStroke(1.dp, CoinbaseBlue.copy(alpha = 0.65f)),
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
                        color = DeepCoinbaseContainer,
                        shape = RoundedCornerShape(10.dp),
                        border = BorderStroke(1.dp, CoinbaseBlue.copy(alpha = 0.8f))
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.AccountBalanceWallet,
                            contentDescription = "Coinbase Wallet",
                            tint = ElectricCyan,
                            modifier = Modifier
                                .padding(8.dp)
                                .size(22.dp)
                        )
                    }
                    Column {
                        Text(
                            text = "COINBASE WALLET PAYOUT",
                            style = MaterialTheme.typography.labelMedium,
                            color = ElectricCyan
                        )
                        Text(
                            text = "USDC Treasury Settlement",
                            style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold)
                        )
                    }
                }

                Surface(
                    color = DeepMintContainer,
                    shape = RoundedCornerShape(8.dp),
                    border = BorderStroke(1.dp, SupersonicMint.copy(alpha = 0.45f))
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.VerifiedUser,
                            contentDescription = null,
                            tint = SupersonicMint,
                            modifier = Modifier.size(12.dp)
                        )
                        Spacer(modifier = Modifier.width(4.dp))
                        Text(
                            text = "NON-CUSTODIAL",
                            style = MaterialTheme.typography.labelSmall,
                            color = SupersonicMint
                        )
                    }
                }
            }

            Spacer(modifier = Modifier.height(6.dp))
            Text(
                text = "Simulated paper treasury payout • Links only public wallet addresses or .cb.id names (no seed phrases or keys).",
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )

            Spacer(modifier = Modifier.height(12.dp))

            Text(
                text = "SETTLEMENT RAIL",
                style = MaterialTheme.typography.labelSmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
            Spacer(modifier = Modifier.height(6.dp))

            LazyRow(
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                contentPadding = PaddingValues(end = 4.dp)
            ) {
                items(PayoutNetwork.entries, key = { it.name }) { network ->
                    val selected = network == selectedNetwork
                    FilterChip(
                        selected = selected,
                        onClick = { selectedNetworkName = network.name },
                        label = {
                            Text(
                                text = "${network.label} ($${String.format(Locale.US, "%.2f", network.feeUsd)})",
                                style = MaterialTheme.typography.labelSmall
                            )
                        },
                        colors = FilterChipDefaults.filterChipColors(
                            selectedContainerColor = DeepCoinbaseContainer,
                            selectedLabelColor = ElectricCyan
                        ),
                        border = FilterChipDefaults.filterChipBorder(
                            enabled = true,
                            selected = selected,
                            borderColor = SlateBorder,
                            selectedBorderColor = CoinbaseBlue
                        ),
                        modifier = Modifier.testTag("payout_network_${network.name}")
                    )
                }
            }

            Spacer(modifier = Modifier.height(10.dp))

            OutlinedTextField(
                value = walletAddressInput,
                onValueChange = { walletAddressInput = it },
                label = { Text("Coinbase Wallet Address / .cb.id") },
                placeholder = {
                    Text(
                        if (selectedNetwork.isSolana) "Solana Base58 or name.cb.id"
                        else "0x... or name.cb.id / name.base.eth"
                    )
                },
                singleLine = true,
                isError = walletAddressInput.isNotBlank() && !addressValid,
                trailingIcon = {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        if (walletAddressInput.isNotBlank()) {
                            IconButton(
                                onClick = {
                                    clipboard.setText(AnnotatedString(walletAddressInput.trim()))
                                    onShowMessage("Copied wallet address")
                                },
                                modifier = Modifier.size(48.dp)
                            ) {
                                Icon(
                                    imageVector = Icons.Rounded.ContentCopy,
                                    contentDescription = "Copy wallet address",
                                    tint = ElectricCyan,
                                    modifier = Modifier.size(18.dp)
                                )
                            }
                        }
                        IconButton(
                            onClick = {
                                val pasted = clipboard.getText()?.text?.trim().orEmpty()
                                if (pasted.isNotEmpty()) {
                                    walletAddressInput = pasted
                                } else {
                                    onShowMessage("Clipboard is empty")
                                }
                            },
                            modifier = Modifier
                                .size(48.dp)
                                .testTag("paste_wallet_address_button")
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.ContentPaste,
                                contentDescription = "Paste wallet address",
                                tint = MaterialTheme.colorScheme.onSurfaceVariant,
                                modifier = Modifier.size(18.dp)
                            )
                        }
                    }
                },
                supportingText = {
                    when {
                        walletAddressInput.isBlank() -> Text(
                            text = "Supports Coinbase Wallet EVM (0x...), Solana, .cb.id, and .base.eth",
                            style = MaterialTheme.typography.labelSmall
                        )
                        addressValid -> Text(
                            text = "Verified ${selectedNetwork.chainName} destination format",
                            style = MaterialTheme.typography.labelSmall,
                            color = SupersonicMint
                        )
                        else -> Text(
                            text = if (selectedNetwork.isSolana) {
                                "Requires valid Solana Base58 address or .cb.id name"
                            } else {
                                "Requires 0x + 40 hex chars, .cb.id, or .base.eth"
                            },
                            style = MaterialTheme.typography.labelSmall,
                            color = CrimsonCoral
                        )
                    }
                },
                colors = OutlinedTextFieldDefaults.colors(
                    focusedBorderColor = CoinbaseBlue,
                    unfocusedBorderColor = SlateBorder,
                    errorBorderColor = CrimsonCoral
                ),
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("coinbase_wallet_address_input")
            )

            Spacer(modifier = Modifier.height(10.dp))

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                val presets = buildList {
                    add("100" to "$100")
                    add("500" to "$500")
                    add("2500" to "$2.5K")
                    if (realizedPnlUsd >= 10.0) {
                        add(
                            String.format(Locale.US, "%.2f", minOf(realizedPnlUsd, account.cashBalanceUsd)) to "Profit"
                        )
                    } else {
                        add(String.format(Locale.US, "%.2f", account.cashBalanceUsd.coerceAtLeast(0.0)) to "Max")
                    }
                }
                presets.forEach { (presetValue, presetLabel) ->
                    val isSelected = amountInput.trim() == presetValue
                    FilterChip(
                        selected = isSelected,
                        onClick = { amountInput = presetValue },
                        label = {
                            Text(
                                text = presetLabel,
                                style = MaterialTheme.typography.labelSmall
                            )
                        },
                        colors = FilterChipDefaults.filterChipColors(
                            selectedContainerColor = DeepCyanContainer,
                            selectedLabelColor = ElectricCyan
                        ),
                        border = FilterChipDefaults.filterChipBorder(
                            enabled = true,
                            selected = isSelected,
                            borderColor = SlateBorder,
                            selectedBorderColor = ElectricCyan
                        ),
                        modifier = Modifier.weight(1f)
                    )
                }
            }

            Spacer(modifier = Modifier.height(8.dp))

            OutlinedTextField(
                value = amountInput,
                onValueChange = { amountInput = it },
                label = { Text("Payout Amount (USD -> USDC)") },
                prefix = { Text("$") },
                singleLine = true,
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                colors = OutlinedTextFieldDefaults.colors(
                    focusedBorderColor = ElectricCyan,
                    unfocusedBorderColor = SlateBorder
                ),
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("coinbase_payout_amount_input")
            )

            Spacer(modifier = Modifier.height(10.dp))

            Surface(
                color = SlateCardElevated,
                shape = RoundedCornerShape(12.dp),
                border = BorderStroke(1.dp, SlateBorder),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(
                    modifier = Modifier.padding(12.dp),
                    verticalArrangement = Arrangement.spacedBy(4.dp)
                ) {
                    val netEstimate = if (validation is PayoutValidationResult.Valid) {
                        "${String.format(Locale.US, "%,.2f", validation.netPayoutUsd)} USDC"
                    } else {
                        "--"
                    }
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Text(
                            text = "Network Fee (${selectedNetwork.chainName})",
                            style = MaterialTheme.typography.labelSmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                        Text(
                            text = "$${String.format(Locale.US, "%.2f", selectedNetwork.feeUsd)} USDC",
                            style = MaterialTheme.typography.labelSmall,
                            color = SolarAmber
                        )
                    }
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Text(
                            text = "Net Settlement",
                            style = MaterialTheme.typography.titleSmall,
                            color = MaterialTheme.colorScheme.onSurface
                        )
                        Text(
                            text = netEstimate,
                            style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold),
                            color = SupersonicMint
                        )
                    }
                    if (recentPayouts.isNotEmpty()) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Text(
                                text = "Cumulative Paper Payouts (${recentPayouts.size})",
                                style = MaterialTheme.typography.labelSmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                            Text(
                                text = "${String.format(Locale.US, "%,.2f", totalSettledUsd)} USDC",
                                style = MaterialTheme.typography.labelSmall,
                                color = ElectricCyan
                            )
                        }
                    }
                }
            }

            if (validation is PayoutValidationResult.Invalid && walletAddressInput.isNotBlank()) {
                Spacer(modifier = Modifier.height(6.dp))
                Text(
                    text = validation.reason,
                    style = MaterialTheme.typography.labelSmall,
                    color = CrimsonCoral
                )
            }

            Spacer(modifier = Modifier.height(12.dp))

            Button(
                onClick = {
                    val valid = validation as? PayoutValidationResult.Valid
                    if (valid != null) {
                        onSubmitPayout(valid.normalizedAddress, selectedNetwork, valid.amountUsd)
                    }
                },
                enabled = !isMutating && validation is PayoutValidationResult.Valid,
                colors = ButtonDefaults.buttonColors(
                    containerColor = CoinbaseBlue,
                    contentColor = Color.White,
                    disabledContainerColor = SlateCardElevated,
                    disabledContentColor = MaterialTheme.colorScheme.onSurfaceVariant
                ),
                modifier = Modifier
                    .fillMaxWidth()
                    .height(48.dp)
                    .testTag("submit_coinbase_payout_button")
            ) {
                Icon(
                    imageVector = Icons.Rounded.CurrencyExchange,
                    contentDescription = null,
                    modifier = Modifier.size(18.dp)
                )
                Spacer(modifier = Modifier.width(8.dp))
                Text(
                    text = if (isMutating) "Settling Payout..." else "Request Coinbase Wallet Payout",
                    style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold)
                )
            }

            Spacer(modifier = Modifier.height(8.dp))

            OutlinedButton(
                onClick = {
                    try {
                        context.startActivity(
                            Intent(Intent.ACTION_VIEW, Uri.parse(CoinbasePayoutValidator.COINBASE_WALLET_APP_URI))
                        )
                    } catch (_: ActivityNotFoundException) {
                        try {
                            context.startActivity(
                                Intent(Intent.ACTION_VIEW, Uri.parse(CoinbasePayoutValidator.COINBASE_WALLET_WEB_URI))
                            )
                        } catch (_: ActivityNotFoundException) {
                            onShowMessage("Install Coinbase Wallet or open coinbase.com/wallet")
                        }
                    }
                },
                border = BorderStroke(1.dp, ElectricCyan.copy(alpha = 0.55f)),
                modifier = Modifier
                    .fillMaxWidth()
                    .height(48.dp)
                    .testTag("open_coinbase_wallet_button")
            ) {
                Icon(
                    imageVector = Icons.AutoMirrored.Rounded.OpenInNew,
                    contentDescription = null,
                    tint = ElectricCyan,
                    modifier = Modifier.size(18.dp)
                )
                Spacer(modifier = Modifier.width(8.dp))
                Text(
                    text = "Open Coinbase Wallet App",
                    color = ElectricCyan,
                    style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.SemiBold)
                )
            }
        }
    }
}

@Composable
fun WalletPayoutRowCard(
    payout: WalletPayout,
    onCopyReceipt: (String) -> Unit,
    modifier: Modifier = Modifier
) {
    val network = PayoutNetwork.fromRaw(payout.network)
    val status = PayoutStatus.fromRaw(payout.status)
    val masked = CoinbasePayoutValidator.maskAddress(payout.walletAddress)

    Card(
        modifier = modifier
            .fillMaxWidth()
            .clickable { onCopyReceipt("${payout.txReference} -> ${payout.walletAddress}") },
        colors = CardDefaults.cardColors(containerColor = SlateCardElevated),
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
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    Surface(
                        color = DeepCoinbaseContainer,
                        shape = RoundedCornerShape(6.dp)
                    ) {
                        Text(
                            text = network.label,
                            style = MaterialTheme.typography.labelSmall,
                            color = ElectricCyan,
                            modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp)
                        )
                    }
                    Text(
                        text = masked,
                        style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.SemiBold),
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }
                Spacer(modifier = Modifier.height(4.dp))
                Text(
                    text = "Ref ${payout.txReference} • Fee $${String.format(Locale.US, "%.2f", payout.feeUsd)}",
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }

            Column(horizontalAlignment = Alignment.End) {
                Text(
                    text = "+${String.format(Locale.US, "%,.2f", payout.netPayoutUsd)} ${payout.tokenSymbol}",
                    style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.Bold),
                    color = SupersonicMint
                )
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(3.dp)
                ) {
                    Icon(
                        imageVector = Icons.Rounded.CheckCircle,
                        contentDescription = null,
                        tint = SupersonicMint,
                        modifier = Modifier.size(12.dp)
                    )
                    Text(
                        text = status.name,
                        style = MaterialTheme.typography.labelSmall,
                        color = SupersonicMint
                    )
                }
            }
        }
    }
}
