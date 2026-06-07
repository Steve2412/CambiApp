package com.cambivez.data.local.entity

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "exchange_rates")
data class ExchangeRateEntity(
    @PrimaryKey val id: Int = 1, // single-row cache
    val usdBcv: Double,
    val eurBcv: Double,
    val usdtP2p: Double,
    val updatedAtEpoch: Long // Unix timestamp millis
)
