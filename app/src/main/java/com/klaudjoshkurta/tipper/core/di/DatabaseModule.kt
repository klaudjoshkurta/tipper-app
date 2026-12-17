package com.klaudjoshkurta.tipper.core.di

import android.content.Context
import androidx.room.Room
import com.klaudjoshkurta.tipper.data.local.TipperDatabase
import com.klaudjoshkurta.tipper.data.local.dao.TipRecordDao
import com.klaudjoshkurta.tipper.data.local.dao.UserPreferencesDao
import dagger.Module
import dagger.Provides
import dagger.hilt.InstallIn
import dagger.hilt.android.qualifiers.ApplicationContext
import dagger.hilt.components.SingletonComponent
import javax.inject.Singleton

@Module
@InstallIn(SingletonComponent::class)
object DatabaseModule {

    @Provides
    @Singleton
    fun provideTipperDatabase(
        @ApplicationContext context: Context
    ): TipperDatabase {
        return Room.databaseBuilder(
            context,
            TipperDatabase::class.java,
            TipperDatabase.DATABASE_NAME
        ).build()
    }

    @Provides
    fun provideTipRecordDao(database: TipperDatabase): TipRecordDao {
        return database.tipRecordDao()
    }

    @Provides
    fun provideUserPreferencesDao(database: TipperDatabase): UserPreferencesDao {
        return database.userPreferencesDao()
    }
}
