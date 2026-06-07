package com.cambivez.ui.state

import com.cambivez.domain.model.Currency
import com.cambivez.domain.model.ExchangeRates
import java.text.DecimalFormat
import java.text.DecimalFormatSymbols
import java.util.Locale

/**
 * Complete UI state for the calculator screen.
 */
data class CalculatorUiState(
    // ─── Rates ────────────────────────────────────────────────────────────
    val rates: ExchangeRates? = null,
    val isLoadingRates: Boolean = true,
    val ratesError: String? = null,

    // ─── Currency selection ───────────────────────────────────────────────
    val fromCurrency: Currency = Currency.USD,
    val toCurrency: Currency = Currency.VES,

    // ─── Input ────────────────────────────────────────────────────────────
    /** Raw string that the user is actively typing (source field). e.g., "1234,56" */
    val inputRaw: String = "1",
    /** Which field is the active "source" of input. */
    val activeField: ActiveField = ActiveField.FROM,

    // ─── Constraints ─────────────────────────────────────────────────────
    val topCurrencies: List<Currency> = listOf(Currency.USD, Currency.EUR, Currency.USDT),
    val bottomCurrencies: List<Currency> = listOf(Currency.VES, Currency.EUR),

    // ─── Calculated results ──────────────────────────────────────────────
    val fromDisplay: String = "1",
    val toDisplay: String = "0",

    // ─── One-shot events ─────────────────────────────────────────────────
    val copyToClipboardEvent: String? = null,
    val shareEvent: String? = null
) {
    val isOffline: Boolean get() = rates?.isFromCache == true
}

enum class ActiveField { FROM, TO }

/**
 * Formats a Double using Spanish style: . for thousands and , for decimals.
 */
fun Double.formatAmount(): String {
    if (this == 0.0) return "0"
    return try {
        val symbols = DecimalFormatSymbols(Locale("es", "VE"))
        symbols.groupingSeparator = '.'
        symbols.decimalSeparator = ','
        
        val pattern = if (this < 1.0) "#,##0.0000" else "#,##0.00"
        val df = DecimalFormat(pattern, symbols)
        df.format(this)
    } catch (e: Exception) {
        "0"
    }
}

/**
 * Formats the raw typing string to include thousands separators while keeping the user's comma.
 */
fun String.formatInput(): String {
    if (this.isEmpty()) return ""
    if (this == "0") return "0"
    
    val parts = this.split(",")
    val integerPart = parts[0].filter { it.isDigit() }.toLongOrNull() ?: 0L
    
    val symbols = DecimalFormatSymbols(Locale("es", "VE"))
    symbols.groupingSeparator = '.'
    val df = DecimalFormat("#,###", symbols)
    val formattedInteger = df.format(integerPart)
    
    return if (parts.size > 1) {
        "$formattedInteger,${parts[1]}"
    } else if (this.endsWith(",")) {
        "$formattedInteger,"
    } else {
        formattedInteger
    }
}
