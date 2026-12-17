package com.klaudjoshkurta.tipper.feature.onboarding

import androidx.compose.runtime.Immutable
import com.klaudjoshkurta.tipper.domain.model.TipConstants

@Immutable
data class OnboardingUiState(
    val selectedDefaultTipPercent: Int = TipConstants.DefaultTipPercent,
    val isSaving: Boolean = false,
    val isCompleted: Boolean = false
)
