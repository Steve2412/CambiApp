package com.cambivez.data

import com.cambivez.data.local.dao.ExchangeRateDao
import com.cambivez.data.local.entity.ExchangeRateEntity
import com.cambivez.data.remote.api.RatesApiService
import com.cambivez.domain.model.ExchangeRates
import com.cambivez.domain.repository.RatesRepository
import kotlinx.coroutines.flow.*
import java.time.Instant
import java.time.LocalDateTime
import java.time.ZoneId
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class RatesRepositoryImpl @Inject constructor(
    private val apiService: RatesApiService,
    private val dao: ExchangeRateDao
) : RatesRepository {

    override fun getRates(): Flow<Result<ExchangeRates>> = flow {
        // 1. Emit loading if cache is empty
        val cached = dao.getRates()
        if (cached == null) {
            emit(Result.failure(Exception("Cargando tasas oficiales...")))
        } else {
            emit(Result.success(cached.toDomain(isFromCache = true)))
        }

        // 2. Trigger refresh
        val refreshResult = refreshRates()
        
        // 3. If refresh failed and we have no cache, emit the specific error
        if (cached == null && refreshResult.isFailure) {
            emit(Result.failure(refreshResult.exceptionOrNull() ?: Exception("Error de conexión")))
        }

        // 4. Continue observing the DB for any updates (including the one from refresh)
        emitAll(dao.observeRates()
            .filterNotNull()
            .map { Result.success(it.toDomain(isFromCache = true)) }
        )
    }

    override suspend fun refreshRates(): Result<ExchangeRates> = runCatching {
        val rates = fetchFromNetwork()
        dao.upsertRates(rates.toEntity())
        rates
    }

    private suspend fun fetchFromNetwork(): ExchangeRates {
        var usd = apiService.fetchUsdBcvFromApi()
        if (usd <= 0.0) usd = apiService.scrapeUsdBcvFromBcv() ?: 0.0
        
        var eur = apiService.fetchEurBcvFromApi()
        if (eur <= 0.0) eur = apiService.scrapeEurBcvFromBcv() ?: 0.0
        
        var usdt = apiService.fetchUsdtP2pRate()

        val cached = dao.getRates()
        if (usd <= 0.0 && cached != null) usd = cached.usdBcv
        if (eur <= 0.0 && cached != null) eur = cached.eurBcv
        if (usdt <= 0.0 && cached != null) usdt = cached.usdtP2p

        if (usd <= 0.0 && eur <= 0.0 && usdt <= 0.0) {
            error("No se pudo obtener información de tasas. Verifica tu conexión a internet.")
        }

        return ExchangeRates(
            usdBcv = if (usd > 0.0) usd else (cached?.usdBcv ?: 0.0),
            eurBcv = if (eur > 0.0) eur else (cached?.eurBcv ?: 0.0),
            usdtP2p = if (usdt > 0.0) usdt else (cached?.usdtP2p ?: 0.0),
            updatedAt = LocalDateTime.now()
        )
    }

    private fun ExchangeRateEntity.toDomain(isFromCache: Boolean): ExchangeRates =
        ExchangeRates(
            usdBcv = usdBcv,
            eurBcv = eurBcv,
            usdtP2p = usdtP2p,
            updatedAt = LocalDateTime.ofInstant(
                Instant.ofEpochMilli(updatedAtEpoch),
                ZoneId.systemDefault()
            ),
            isFromCache = isFromCache
        )

    private fun ExchangeRates.toEntity(): ExchangeRateEntity =
        ExchangeRateEntity(
            usdBcv = usdBcv,
            eurBcv = eurBcv,
            usdtP2p = usdtP2p,
            updatedAtEpoch = updatedAt
                .atZone(ZoneId.systemDefault())
                .toInstant()
                .toEpochMilli()
        )
}
