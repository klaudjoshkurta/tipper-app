package com.klaudjoshkurta.tipper.feature.home

import com.klaudjoshkurta.tipper.domain.model.UserPreferences
import com.klaudjoshkurta.tipper.domain.usecase.CalculateTipUseCase
import com.klaudjoshkurta.tipper.domain.usecase.DeleteTipRecordUseCase
import com.klaudjoshkurta.tipper.domain.usecase.ObserveRecentTipsUseCase
import com.klaudjoshkurta.tipper.domain.usecase.ObserveUserPreferencesUseCase
import com.klaudjoshkurta.tipper.domain.usecase.SaveTipRecordUseCase
import com.klaudjoshkurta.tipper.fakes.FakeTipRepository
import com.klaudjoshkurta.tipper.fakes.FakeUserPreferencesRepository
import com.klaudjoshkurta.tipper.fakes.MainDispatcherRule
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.test.advanceUntilIdle
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test

@OptIn(ExperimentalCoroutinesApi::class)
class HomeViewModelTest {

    @get:Rule
    val mainDispatcherRule = MainDispatcherRule()

    @Test
    fun init_loadsDefaultTipPercentFromPreferences() = runTest {
        val tipRepo = FakeTipRepository()
        val prefsRepo = FakeUserPreferencesRepository(
            UserPreferences(hasCompletedOnboarding = true, defaultTipPercent = 20)
        )
        val viewModel = createViewModel(tipRepo, prefsRepo)

        advanceUntilIdle()

        assertEquals(20, viewModel.uiState.value.selectedPresetPercent)
        assertEquals(20, viewModel.uiState.value.defaultTipPercent)
    }

    @Test
    fun onBillAndTipChange_recalculatesAndSavesToRepository() = runTest {
        val tipRepo = FakeTipRepository()
        val prefsRepo = FakeUserPreferencesRepository(
            UserPreferences(hasCompletedOnboarding = true, defaultTipPercent = 15)
        )
        val viewModel = createViewModel(tipRepo, prefsRepo)
        advanceUntilIdle()

        viewModel.onBillInputChange("100")
        viewModel.onSelectPresetTip(18)
        viewModel.onIncrementSplit()
        viewModel.onSaveCalculation()
        advanceUntilIdle()

        val state = viewModel.uiState.value
        assertEquals(18.0, state.calculation.tipAmount, 0.001)
        assertEquals(118.0, state.calculation.totalAmount, 0.001)
        assertEquals(59.0, state.calculation.totalPerPerson, 0.001)
        assertTrue(state.justSaved)
        assertEquals(1, state.recentTips.size)

        val savedId = state.recentTips.first().id
        viewModel.onDeleteTipRecord(savedId)
        advanceUntilIdle()

        assertTrue(viewModel.uiState.value.recentTips.isEmpty())
    }

    private fun createViewModel(
        tipRepo: FakeTipRepository,
        prefsRepo: FakeUserPreferencesRepository
    ): HomeViewModel {
        return HomeViewModel(
            calculateTipUseCase = CalculateTipUseCase(),
            observeRecentTipsUseCase = ObserveRecentTipsUseCase(tipRepo),
            saveTipRecordUseCase = SaveTipRecordUseCase(tipRepo),
            deleteTipRecordUseCase = DeleteTipRecordUseCase(tipRepo),
            observeUserPreferencesUseCase = ObserveUserPreferencesUseCase(prefsRepo)
        )
    }
}
