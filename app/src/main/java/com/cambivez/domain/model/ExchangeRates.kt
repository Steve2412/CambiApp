package com.cambivez.domain.model

import java.time.LocalDateTime

/**
 * Supported currencies in CambiApp.
 */
enum class Currency(
    val code: String,
    val displayName: String,
    val flagEmoji: String,
    val symbol: String
) {
    VES("VES", "Bolívar", "🇻🇪", "Bs."),
    USD("USD", "Dólar", "🇺🇸", "$"),
    EUR("EUR", "Euro", "🇪🇺", "€"),
    USDT("USDT", "Tether", "₮", "₮");

    companion object {
        fun fromCode(code: String): Currency =
            entries.firstOrNull { it.code == code } ?: VES
    }
}

/**
 * Holds the latest fetched exchange rates.
 * All rates are expressed as VES per 1 unit of foreign currency.
 */
data class ExchangeRates(
    val usdBcv: Double,
    val eurBcv: Double,
    val usdtP2p: Double,
    val updatedAt: LocalDateTime,
    val isFromCache: Boolean = false
) {
    /** Returns the VES value for a given amount of [currency]. */
    fun toVes(amount: Double, currency: Currency): Double = when (currency) {
        Currency.VES -> amount
        Currency.USD -> amount * usdBcv
        Currency.EUR -> amount * eurBcv
        Currency.USDT -> amount * usdtP2p
    }

    /** Returns the foreign currency value from a VES [amount]. */
    fun fromVes(vesAmount: Double, currency: Currency): Double = when (currency) {
        Currency.VES -> vesAmount
        Currency.USD -> if (usdBcv != 0.0) vesAmount / usdBcv else 0.0
        Currency.EUR -> if (eurBcv != 0.0) vesAmount / eurBcv else 0.0
        Currency.USDT -> if (usdtP2p != 0.0) vesAmount / usdtP2p else 0.0
    }

    /** Cross-rate conversion: [amount] of [from] → [to]. */
    fun convert(amount: Double, from: Currency, to: Currency): Double {
        if (from == to) return amount
        val inVes = toVes(amount, from)
        return fromVes(inVes, to)
    }
}
