package com.klaudjoshkurta.tipper

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.klaudjoshkurta.tipper.core.navigation.TipperRoute
import com.klaudjoshkurta.tipper.domain.usecase.ObserveUserPreferencesUseCase
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.flow.take
import javax.inject.Inject

sealed interface MainUiState {
    data object Loading : MainUiState
    data class Ready(val startDestination: TipperRoute) : MainUiState
}

@HiltViewModel
class MainViewModel @Inject constructor(
    observeUserPreferencesUseCase: ObserveUserPreferencesUseCase
) : ViewModel() {

    val uiState: StateFlow<MainUiState> = observeUserPreferencesUseCase()
        .take(1)
        .map { preferences ->
            val startRoute = if (preferences.hasCompletedOnboarding) {
                TipperRoute.Home
            } else {
                TipperRoute.Onboarding
            }
            MainUiState.Ready(startDestination = startRoute)
        }
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5_000),
            initialValue = MainUiState.Loading
        )
}
