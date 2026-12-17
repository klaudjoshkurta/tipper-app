package com.klaudjoshkurta.tipper.data.local

import androidx.room.Database
import androidx.room.RoomDatabase
import com.klaudjoshkurta.tipper.data.local.dao.TipRecordDao
import com.klaudjoshkurta.tipper.data.local.dao.UserPreferencesDao
import com.klaudjoshkurta.tipper.data.local.entity.TipRecordEntity
import com.klaudjoshkurta.tipper.data.local.entity.UserPreferencesEntity

@Database(
    entities = [
        TipRecordEntity::class,
        UserPreferencesEntity::class
    ],
    version = 1,
    exportSchema = false
)
abstract class TipperDatabase : RoomDatabase() {
    abstract fun tipRecordDao(): TipRecordDao
    abstract fun userPreferencesDao(): UserPreferencesDao

    companion object {
        const val DATABASE_NAME: String = "tipper_database"
    }
}
