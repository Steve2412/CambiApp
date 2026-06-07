package com.cambivez.data.remote.dto

import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable

/**
 * Response from dolarapi.com for BCV rates.
 * GET https://ve.dolarapi.com/v1/dolares/oficial  → USD BCV
 * GET https://ve.dolarapi.com/v1/euros/oficial    → EUR BCV
 */
@Serializable
data class DolarApiResponseDto(
    @SerialName("promedio") val promedio: Double? = null,
    @SerialName("price") val price: Double? = null, // Fallback field name
    @SerialName("fechaActualizacion") val fechaActualizacion: String? = null
) {
    val effectiveRate: Double? get() = promedio ?: price
}

/**
 * Binance P2P API request body.
 */
@Serializable
data class BinanceP2PRequest(
    val fiat: String = "VES",
    val page: Int = 1,
    val rows: Int = 10,
    val tradeType: String = "BUY",
    val asset: String = "USDT",
    val countries: List<String> = emptyList(),
    val proMerchantAds: Boolean = false,
    val shieldMerchantAds: Boolean = false,
    val filterType: String = "all",
    val periods: List<String> = emptyList(),
    val additionalKycVerifyFilter: Int = 0,
    val publisherType: String? = null,
    val payTypes: List<String> = emptyList(),
    val classifies: List<String> = listOf("mass", "profession")
)

@Serializable
data class BinanceP2PResponseDto(
    val code: String? = null,
    val data: List<BinanceAdDto>? = null
)

@Serializable
data class BinanceAdDto(
    val adv: BinanceAdDetailDto? = null
)

@Serializable
data class BinanceAdDetailDto(
    val price: String? = null
)
