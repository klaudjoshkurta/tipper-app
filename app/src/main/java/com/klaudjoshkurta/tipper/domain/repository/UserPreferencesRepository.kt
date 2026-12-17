package com.klaudjoshkurta.tipper.domain.repository

import com.klaudjoshkurta.tipper.domain.model.UserPreferences
import kotlinx.coroutines.flow.Flow

interface UserPreferencesRepository {
    fun observePreferences(): Flow<UserPreferences>
    suspend fun completeOnboarding(defaultTipPercent: Int)
    suspend fun updateDefaultTipPercent(defaultTipPercent: Int)
}
