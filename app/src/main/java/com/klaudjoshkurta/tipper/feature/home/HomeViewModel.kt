package com.klaudjoshkurta.tipper.feature.home

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.klaudjoshkurta.tipper.domain.model.TipConstants
import com.klaudjoshkurta.tipper.domain.usecase.CalculateTipUseCase
import com.klaudjoshkurta.tipper.domain.usecase.DeleteTipRecordUseCase
import com.klaudjoshkurta.tipper.domain.usecase.ObserveRecentTipsUseCase
import com.klaudjoshkurta.tipper.domain.usecase.ObserveUserPreferencesUseCase
import com.klaudjoshkurta.tipper.domain.usecase.SaveTipRecordUseCase
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class HomeViewModel @Inject constructor(
    private val calculateTipUseCase: CalculateTipUseCase,
    private val observeRecentTipsUseCase: ObserveRecentTipsUseCase,
    private val saveTipRecordUseCase: SaveTipRecordUseCase,
    private val deleteTipRecordUseCase: DeleteTipRecordUseCase,
    private val observeUserPreferencesUseCase: ObserveUserPreferencesUseCase
) : ViewModel() {

    private val _uiState = MutableStateFlow(HomeUiState())
    val uiState: StateFlow<HomeUiState> = _uiState.asStateFlow()

    init {
        loadDefaultTipPreference()
        observeRecentTips()
    }

    private fun loadDefaultTipPreference() {
        viewModelScope.launch {
            val prefs = observeUserPreferencesUseCase().first()
            updateAndRecalculate { current ->
                val isPreset = prefs.defaultTipPercent in TipConstants.PresetPercentages
                current.copy(
                    defaultTipPercent = prefs.defaultTipPercent,
                    selectedPresetPercent = if (isPreset) prefs.defaultTipPercent else current.selectedPresetPercent,
                    isCustomTipSelected = !isPreset,
                    customTipInput = if (!isPreset) prefs.defaultTipPercent.toString() else ""
                )
            }
        }
    }

    private fun observeRecentTips() {
        viewModelScope.launch {
            observeRecentTipsUseCase().collect { tips ->
                _uiState.update { it.copy(recentTips = tips) }
            }
        }
    }

    fun onBillInputChange(raw: String) {
        val sanitized = calculateTipUseCase.sanitizeBillInput(raw)
        updateAndRecalculate { it.copy(billInput = sanitized, justSaved = false) }
    }

    fun onClearBillInput() {
        updateAndRecalculate { it.copy(billInput = "", justSaved = false) }
    }

    fun onSelectPresetTip(percent: Int) {
        updateAndRecalculate {
            it.copy(
                selectedPresetPercent = percent,
                isCustomTipSelected = false,
                justSaved = false
            )
        }
    }

    fun onSelectCustomTip() {
        updateAndRecalculate { it.copy(isCustomTipSelected = true, justSaved = false) }
    }

    fun onCustomTipInputChange(raw: String) {
        val sanitized = calculateTipUseCase.sanitizeTipPercentInput(raw)
        updateAndRecalculate {
            it.copy(
                isCustomTipSelected = true,
                customTipInput = sanitized,
                justSaved = false
            )
        }
    }

    fun onDecrementSplit() {
        updateAndRecalculate { current ->
            current.copy(
                splitCount = (current.splitCount - 1).coerceAtLeast(TipConstants.MinSplitCount),
                justSaved = false
            )
        }
    }

    fun onIncrementSplit() {
        updateAndRecalculate { current ->
            current.copy(
                splitCount = (current.splitCount + 1).coerceAtMost(TipConstants.MaxSplitCount),
                justSaved = false
            )
        }
    }

    fun onRoundUpChange(roundUp: Boolean) {
        updateAndRecalculate { it.copy(roundUpTip = roundUp, justSaved = false) }
    }

    fun onSaveCalculation() {
        val snapshot = _uiState.value
        if (!snapshot.canSave) return

        viewModelScope.launch {
            val savedId = saveTipRecordUseCase(
                calculation = snapshot.calculation,
                roundUpTip = snapshot.roundUpTip
            )
            if (savedId != null) {
                _uiState.update { it.copy(justSaved = true) }
            }
        }
    }

    fun onDeleteTipRecord(recordId: Long) {
        viewModelScope.launch {
            deleteTipRecordUseCase(recordId)
        }
    }

    fun onReset() {
        updateAndRecalculate { current ->
            val defaultPercent = current.defaultTipPercent
            val isPreset = defaultPercent in TipConstants.PresetPercentages
            current.copy(
                billInput = "",
                selectedPresetPercent = if (isPreset) defaultPercent else TipConstants.DefaultTipPercent,
                isCustomTipSelected = !isPreset,
                customTipInput = if (!isPreset) defaultPercent.toString() else "",
                splitCount = TipConstants.MinSplitCount,
                roundUpTip = false,
                justSaved = false
            )
        }
    }

    private fun updateAndRecalculate(transform: (HomeUiState) -> HomeUiState) {
        _uiState.update { current ->
            val updated = transform(current)
            val calculation = calculateTipUseCase(
                billAmount = updated.billInput.toDoubleOrNull() ?: 0.0,
                tipPercent = updated.activeTipPercent,
                splitCount = updated.splitCount,
                roundUpTip = updated.roundUpTip
            )
            updated.copy(calculation = calculation)
        }
    }
}
