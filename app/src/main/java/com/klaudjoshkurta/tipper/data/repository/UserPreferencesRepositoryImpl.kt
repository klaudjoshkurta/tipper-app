package com.klaudjoshkurta.tipper.data.repository

import com.klaudjoshkurta.tipper.data.local.dao.UserPreferencesDao
import com.klaudjoshkurta.tipper.data.local.entity.UserPreferencesEntity
import com.klaudjoshkurta.tipper.data.mapper.toDomain
import com.klaudjoshkurta.tipper.domain.model.UserPreferences
import com.klaudjoshkurta.tipper.domain.repository.UserPreferencesRepository
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class UserPreferencesRepositoryImpl @Inject constructor(
    private val userPreferencesDao: UserPreferencesDao
) : UserPreferencesRepository {

    override fun observePreferences(): Flow<UserPreferences> {
        return userPreferencesDao.observe().map { entity ->
            entity?.toDomain() ?: UserPreferences()
        }
    }

    override suspend fun completeOnboarding(defaultTipPercent: Int) {
        userPreferencesDao.upsert(
            UserPreferencesEntity(
                id = UserPreferencesEntity.SINGLETON_ID,
                hasCompletedOnboarding = true,
                defaultTipPercent = defaultTipPercent
            )
        )
    }

    override suspend fun updateDefaultTipPercent(defaultTipPercent: Int) {
        val current = userPreferencesDao.get()
        userPreferencesDao.upsert(
            UserPreferencesEntity(
                id = UserPreferencesEntity.SINGLETON_ID,
                hasCompletedOnboarding = current?.hasCompletedOnboarding ?: false,
                defaultTipPercent = defaultTipPercent
            )
        )
    }
}
