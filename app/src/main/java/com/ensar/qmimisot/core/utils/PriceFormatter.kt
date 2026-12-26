package com.ensar.qmimisot.core.utils

import java.util.Locale
import kotlin.math.abs

object PriceFormatter {
    fun formatTotalPrice(priceMinorUnits: Long, currencySymbol: String): String {
        val major = priceMinorUnits / 100.0
        return "$currencySymbol${String.format(Locale.getDefault(), "%.2f", major)}"
    }

    /**
     * Uses 2 decimals by default, or 3 decimals when unitPrice < 0.10
     * so small unit prices (e.g., spices/single pieces) don't round to 0.00.
     */
    fun formatUnitPrice(
        unitPrice: Double,
        currencySymbol: String,
        unitSymbol: String,
    ): String {
        val pattern = when {
            abs(unitPrice) < 0.01 -> "%.4f"
            abs(unitPrice) < 0.10 -> "%.3f"
            else -> "%.2f"
        }
        val formattedNumber = String.format(Locale.getDefault(), pattern, unitPrice)
        return "$currencySymbol$formattedNumber / $unitSymbol"
    }

    fun formatPercentChange(percent: Double): String {
        val sign = if(percent > 0.0) "+" else ""
        return "$sign${String.format(Locale.getDefault(), "%.1f", percent)}"
    }
}