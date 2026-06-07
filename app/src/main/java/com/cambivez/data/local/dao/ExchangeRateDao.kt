package com.cambivez.data.local.dao

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import com.cambivez.data.local.entity.ExchangeRateEntity
import kotlinx.coroutines.flow.Flow

@Dao
interface ExchangeRateDao {

    @Query("SELECT * FROM exchange_rates WHERE id = 1 LIMIT 1")
    fun observeRates(): Flow<ExchangeRateEntity?>

    @Query("SELECT * FROM exchange_rates WHERE id = 1 LIMIT 1")
    suspend fun getRates(): ExchangeRateEntity?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertRates(entity: ExchangeRateEntity)
}
