package com.cambivez.domain.repository

import com.cambivez.domain.model.ExchangeRates
import kotlinx.coroutines.flow.Flow

interface RatesRepository {
    /**
     * Emits the latest [ExchangeRates].
     * First emits cached data (if available), then fetches fresh data from network.
     */
    fun getRates(): Flow<Result<ExchangeRates>>

    /**
     * Forces a network refresh and persists the result.
     */
    suspend fun refreshRates(): Result<ExchangeRates>
}
