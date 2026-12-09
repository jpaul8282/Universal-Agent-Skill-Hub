package com.example.data.payout

import com.example.data.model.PayoutNetwork
import java.util.Locale
import kotlin.random.Random

sealed interface PayoutValidationResult {
    data class Valid(
        val normalizedAddress: String,
        val amountUsd: Double,
        val feeUsd: Double,
        val netPayoutUsd: Double
    ) : PayoutValidationResult

    data class Invalid(val reason: String) : PayoutValidationResult
}

object CoinbasePayoutValidator {

    private val EVM_HEX_REGEX = Regex("^0x[a-fA-F0-9]{40}$")
    private val EVM_BASENAME_REGEX = Regex("^[a-z0-9][a-z0-9\\-]{1,39}\\.(cb\\.id|base\\.eth|eth)$")
    private val SOLANA_BASE58_REGEX = Regex("^[1-9A-HJ-NP-Za-km-z]{32,44}$")
    private val SOLANA_NAME_REGEX = Regex("^[a-z0-9][a-z0-9\\-]{1,39}\\.(cb\\.id|sol)$")

    const val COINBASE_WALLET_APP_URI = "cbwallet://"
    const val COINBASE_WALLET_WEB_URI = "https://www.coinbase.com/wallet"

    fun normalizeAddress(address: String): String = address.trim()

    fun isValidAddress(address: String, network: PayoutNetwork): Boolean {
        val trimmed = normalizeAddress(address)
        if (trimmed.isEmpty() || trimmed.length > 100) return false
        if (trimmed.contains("://") || trimmed.contains('/') || trimmed.any { it.isWhitespace() }) {
            return false
        }
        val lower = trimmed.lowercase(Locale.US)
        return if (network.isSolana) {
            SOLANA_BASE58_REGEX.matches(trimmed) || SOLANA_NAME_REGEX.matches(lower)
        } else {
            EVM_HEX_REGEX.matches(trimmed) || EVM_BASENAME_REGEX.matches(lower)
        }
    }

    fun minimumAmountFor(network: PayoutNetwork): Double =
        maxOf(5.0, network.feeUsd + 1.0)

    fun validatePayoutRequest(
        amountUsd: Double?,
        availableCashUsd: Double,
        address: String,
        network: PayoutNetwork
    ): PayoutValidationResult {
        val normalized = normalizeAddress(address)
        if (!isValidAddress(normalized, network)) {
            val expectedHint = if (network.isSolana) {
                "a Solana address or .cb.id basename"
            } else {
                "a 0x EVM address (42 chars) or .cb.id / .base.eth name"
            }
            return PayoutValidationResult.Invalid("Enter $expectedHint for ${network.chainName}.")
        }
        if (amountUsd == null || !amountUsd.isFinite()) {
            return PayoutValidationResult.Invalid("Enter a valid payout amount in USD.")
        }
        val minUsd = minimumAmountFor(network)
        if (amountUsd < minUsd) {
            return PayoutValidationResult.Invalid(
                "Minimum ${network.chainName} payout is $${String.format(Locale.US, "%.2f", minUsd)}."
            )
        }
        if (!availableCashUsd.isFinite() || availableCashUsd <= 0.0 || amountUsd > availableCashUsd) {
            return PayoutValidationResult.Invalid(
                "Amount exceeds available cash ($${String.format(Locale.US, "%,.2f", availableCashUsd.coerceAtLeast(0.0))})."
            )
        }
        if (amountUsd > 1_000_000_000.0) {
            return PayoutValidationResult.Invalid("Payout exceeds single-settlement limit.")
        }
        val fee = network.feeUsd
        val net = (amountUsd - fee).coerceAtLeast(0.01)
        return PayoutValidationResult.Valid(
            normalizedAddress = normalized,
            amountUsd = amountUsd,
            feeUsd = fee,
            netPayoutUsd = net
        )
    }

    fun maskAddress(address: String): String {
        val clean = address.trim()
        return when {
            clean.isEmpty() -> "--"
            clean.contains('.') && clean.length <= 26 -> clean
            clean.length <= 14 -> clean
            else -> "${clean.take(6)}...${clean.takeLast(4)}"
        }
    }

    fun generateTxReference(network: PayoutNetwork): String {
        val prefix = network.chainName.take(3).uppercase(Locale.US)
        val suffix = (1..8).joinToString("") {
            Random.nextInt(0, 16).toString(16).uppercase(Locale.US)
        }
        return "CB-$prefix-$suffix"
    }
}
