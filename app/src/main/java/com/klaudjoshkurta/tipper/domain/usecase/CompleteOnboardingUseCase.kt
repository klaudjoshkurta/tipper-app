package com.klaudjoshkurta.tipper.domain.usecase

import com.klaudjoshkurta.tipper.domain.repository.UserPreferencesRepository
import javax.inject.Inject

class CompleteOnboardingUseCase @Inject constructor(
    private val userPreferencesRepository: UserPreferencesRepository
) {
    suspend operator fun invoke(defaultTipPercent: Int) {
        val clamped = defaultTipPercent.coerceIn(0, 100)
        userPreferencesRepository.completeOnboarding(clamped)
    }
}
