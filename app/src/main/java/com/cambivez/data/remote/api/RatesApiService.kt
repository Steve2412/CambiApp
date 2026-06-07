package com.cambivez.data.remote.api

import com.cambivez.data.remote.dto.BinanceP2PRequest
import com.cambivez.data.remote.dto.BinanceP2PResponseDto
import com.cambivez.data.remote.dto.DolarApiResponseDto
import io.ktor.client.HttpClient
import io.ktor.client.call.body
import io.ktor.client.request.*
import io.ktor.http.ContentType
import io.ktor.http.contentType
import org.jsoup.Jsoup
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class RatesApiService @Inject constructor(
    private val client: HttpClient
) {
    private val userAgent = "Mozilla/5.0 (Windows NT 10.0; Win64; x64) AppleWebKit/537.36 (KHTML, like Gecko) Chrome/120.0.0.0 Safari/537.36"

    suspend fun fetchUsdBcvFromApi(): Double = runCatching {
        val response = client.get("https://ve.dolarapi.com/v1/dolares/oficial") {
            header("User-Agent", userAgent)
        }
        if (response.status.value in 200..299) {
            val dto: DolarApiResponseDto = response.body()
            dto.effectiveRate ?: 0.0
        } else 0.0
    }.getOrElse { 0.0 }

    suspend fun fetchEurBcvFromApi(): Double = runCatching {
        val response = client.get("https://ve.dolarapi.com/v1/euros/oficial") {
            header("User-Agent", userAgent)
        }
        if (response.status.value in 200..299) {
            val dto: DolarApiResponseDto = response.body()
            dto.effectiveRate ?: 0.0
        } else 0.0
    }.getOrElse { 0.0 }

    suspend fun scrapeUsdBcvFromBcv(): Double? = runCatching {
        val html = client.get("https://www.bcv.org.ve/") {
            header("User-Agent", userAgent)
        }.body<String>()
        val doc = Jsoup.parse(html)
        val rateText = doc.select("#dolar strong").firstOrNull()?.text()
            ?: doc.select(".dolar .centrado strong").firstOrNull()?.text()
            ?: return@runCatching null
        rateText.replace(",", ".").trim().toDoubleOrNull()
    }.getOrNull()

    suspend fun scrapeEurBcvFromBcv(): Double? = runCatching {
        val html = client.get("https://www.bcv.org.ve/") {
            header("User-Agent", userAgent)
        }.body<String>()
        val doc = Jsoup.parse(html)
        val rateText = doc.select("#euro strong").firstOrNull()?.text()
            ?: doc.select(".euro .centrado strong").firstOrNull()?.text()
            ?: return@runCatching null
        rateText.replace(",", ".").trim().toDoubleOrNull()
    }.getOrNull()

    /**
     * Tries multiple sources for USDT/Parallel rate to ensure it works.
     */
    suspend fun fetchUsdtP2pRate(): Double {
        // Source 1: DolarApi Parallel (Usually matches USDT closely)
        val parallelApi = runCatching {
            val response = client.get("https://ve.dolarapi.com/v1/dolares/paralelo") {
                header("User-Agent", userAgent)
            }
            if (response.status.value in 200..299) {
                response.body<DolarApiResponseDto>().effectiveRate ?: 0.0
            } else 0.0
        }.getOrElse { 0.0 }

        if (parallelApi > 0.0) return parallelApi

        // Source 2: Alternative API for USDT
        val alternativeUsdt = runCatching {
            val html = client.get("https://monitor-dolar-venezuela.com/monitor-dolar-hoy") {
                header("User-Agent", userAgent)
            }.body<String>()
            val doc = Jsoup.parse(html)
            val text = doc.text()
            val regex = "Binance:? Bs\\. ([0-9]+,[0-9]+)".toRegex()
            val match = regex.find(text)
            match?.groupValues?.get(1)?.replace(",", ".")?.toDoubleOrNull() ?: 0.0
        }.getOrElse { 0.0 }

        if (alternativeUsdt > 0.0) return alternativeUsdt

        // Source 3: Direct Binance
        return runCatching {
            val response: BinanceP2PResponseDto = client.post(
                "https://p2p.binance.com/bapi/c2c/v2/friendly/c2c/adv/search"
            ) {
                header("User-Agent", userAgent)
                header("Accept", "*/*")
                header("Origin", "https://p2p.binance.com")
                header("Referer", "https://p2p.binance.com/en/trade/all-payments/USDT?fiat=VES")
                contentType(ContentType.Application.Json)
                setBody(BinanceP2PRequest())
            }.body()

            val prices = response.data
                ?.mapNotNull { it.adv?.price?.toDoubleOrNull() }
                ?.filter { it > 0 }
                ?: emptyList()

            if (prices.isEmpty()) 0.0 else prices.average()
        }.getOrElse { 0.0 }
    }
}
