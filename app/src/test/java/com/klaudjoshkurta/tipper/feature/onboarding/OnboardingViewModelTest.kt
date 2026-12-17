package com.klaudjoshkurta.tipper.feature.onboarding

import com.klaudjoshkurta.tipper.domain.usecase.CompleteOnboardingUseCase
import com.klaudjoshkurta.tipper.fakes.FakeUserPreferencesRepository
import com.klaudjoshkurta.tipper.fakes.MainDispatcherRule
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.test.advanceUntilIdle
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test

@OptIn(ExperimentalCoroutinesApi::class)
class OnboardingViewModelTest {

    @get:Rule
    val mainDispatcherRule = MainDispatcherRule()

    @Test
    fun onGetStartedClicked_persistsSelectedDefaultTipAndMarksCompleted() = runTest {
        val prefsRepo = FakeUserPreferencesRepository()
        val viewModel = OnboardingViewModel(
            completeOnboardingUseCase = CompleteOnboardingUseCase(prefsRepo)
        )

        viewModel.onSelectDefaultTipPercent(20)
        viewModel.onGetStartedClicked()
        advanceUntilIdle()

        assertTrue(viewModel.uiState.value.isCompleted)
        val saved = prefsRepo.observePreferences().first()
        assertTrue(saved.hasCompletedOnboarding)
        assertEquals(20, saved.defaultTipPercent)
    }
}
