package com.klaudjoshkurta.tipper.feature.onboarding

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.klaudjoshkurta.tipper.domain.usecase.CompleteOnboardingUseCase
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class OnboardingViewModel @Inject constructor(
    private val completeOnboardingUseCase: CompleteOnboardingUseCase
) : ViewModel() {

    private val _uiState = MutableStateFlow(OnboardingUiState())
    val uiState: StateFlow<OnboardingUiState> = _uiState.asStateFlow()

    fun onSelectDefaultTipPercent(percent: Int) {
        _uiState.update { it.copy(selectedDefaultTipPercent = percent) }
    }

    fun onGetStartedClicked() {
        val current = _uiState.value
        if (current.isSaving || current.isCompleted) return

        _uiState.update { it.copy(isSaving = true) }
        viewModelScope.launch {
            completeOnboardingUseCase(current.selectedDefaultTipPercent)
            _uiState.update { it.copy(isSaving = false, isCompleted = true) }
        }
    }
}
