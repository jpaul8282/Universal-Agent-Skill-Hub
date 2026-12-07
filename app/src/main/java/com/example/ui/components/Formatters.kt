package com.example.ui.components

import java.text.NumberFormat
import java.util.Locale
import kotlin.math.abs

fun formatUsd(amount: Double): String {
    val absVal = abs(amount)
    val prefix = if (amount < 0) "-$" else "$"
    val formatted = when {
        absVal >= 1000.0 -> NumberFormat.getNumberInstance(Locale.US).apply {
            minimumFractionDigits = 2
            maximumFractionDigits = 2
        }.format(absVal)
        absVal >= 1.0 -> String.format(Locale.US, "%.2f", absVal)
        absVal >= 0.01 -> String.format(Locale.US, "%.4f", absVal)
        else -> String.format(Locale.US, "%.6f", absVal)
    }
    return "$prefix$formatted"
}

fun formatCompactUsd(amount: Double): String {
    val absVal = abs(amount)
    val sign = if (amount < 0) "-" else ""
    return when {
        absVal >= 1_000_000_000_000.0 -> "${sign}$${String.format(Locale.US, "%.2fT", absVal / 1_000_000_000_000.0)}"
        absVal >= 1_000_000_000.0 -> "${sign}$${String.format(Locale.US, "%.2fB", absVal / 1_000_000_000.0)}"
        absVal >= 1_000_000.0 -> "${sign}$${String.format(Locale.US, "%.2fM", absVal / 1_000_000.0)}"
        absVal >= 1_000.0 -> "${sign}$${String.format(Locale.US, "%.1fK", absVal / 1_000.0)}"
        else -> formatUsd(amount)
    }
}

fun formatPct(pct: Double): String {
    val sign = if (pct >= 0.0) "+" else ""
    return "$sign${String.format(Locale.US, "%.2f", pct)}%"
}

fun formatQty(qty: Double): String = when {
    qty >= 100.0 -> String.format(Locale.US, "%.2f", qty)
    qty >= 1.0 -> String.format(Locale.US, "%.4f", qty)
    else -> String.format(Locale.US, "%.6f", qty)
}
