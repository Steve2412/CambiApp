package com.cambivez.domain.usecase

import com.cambivez.domain.model.ExchangeRates
import com.cambivez.domain.repository.RatesRepository
import kotlinx.coroutines.flow.Flow
import javax.inject.Inject

class GetRatesUseCase @Inject constructor(
    private val repository: RatesRepository
) {
    operator fun invoke(): Flow<Result<ExchangeRates>> = repository.getRates()
}

class RefreshRatesUseCase @Inject constructor(
    private val repository: RatesRepository
) {
    suspend operator fun invoke(): Result<ExchangeRates> = repository.refreshRates()
}
