package com.klaudjoshkurta.tipper.domain.usecase

import com.klaudjoshkurta.tipper.domain.model.UserPreferences
import com.klaudjoshkurta.tipper.domain.repository.UserPreferencesRepository
import kotlinx.coroutines.flow.Flow
import javax.inject.Inject

class ObserveUserPreferencesUseCase @Inject constructor(
    private val userPreferencesRepository: UserPreferencesRepository
) {
    operator fun invoke(): Flow<UserPreferences> {
        return userPreferencesRepository.observePreferences()
    }
}
