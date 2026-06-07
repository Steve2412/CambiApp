package com.cambivez.data.local

import androidx.room.Database
import androidx.room.RoomDatabase
import com.cambivez.data.local.dao.ExchangeRateDao
import com.cambivez.data.local.entity.ExchangeRateEntity

@Database(
    entities = [ExchangeRateEntity::class],
    version = 1,
    exportSchema = false
)
abstract class CambiAppDatabase : RoomDatabase() {
    abstract fun exchangeRateDao(): ExchangeRateDao
}
