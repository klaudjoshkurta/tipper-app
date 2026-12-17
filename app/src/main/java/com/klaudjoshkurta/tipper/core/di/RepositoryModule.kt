package com.klaudjoshkurta.tipper.core.di

import com.klaudjoshkurta.tipper.data.repository.TipRepositoryImpl
import com.klaudjoshkurta.tipper.data.repository.UserPreferencesRepositoryImpl
import com.klaudjoshkurta.tipper.domain.repository.TipRepository
import com.klaudjoshkurta.tipper.domain.repository.UserPreferencesRepository
import dagger.Binds
import dagger.Module
import dagger.hilt.InstallIn
import dagger.hilt.components.SingletonComponent
import javax.inject.Singleton

@Module
@InstallIn(SingletonComponent::class)
abstract class RepositoryModule {

    @Binds
    @Singleton
    abstract fun bindTipRepository(impl: TipRepositoryImpl): TipRepository

    @Binds
    @Singleton
    abstract fun bindUserPreferencesRepository(
        impl: UserPreferencesRepositoryImpl
    ): UserPreferencesRepository
}
