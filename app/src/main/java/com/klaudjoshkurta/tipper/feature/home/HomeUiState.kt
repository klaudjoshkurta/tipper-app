package com.klaudjoshkurta.tipper.feature.home

import androidx.compose.runtime.Immutable
import com.klaudjoshkurta.tipper.domain.model.TipCalculation
import com.klaudjoshkurta.tipper.domain.model.TipConstants
import com.klaudjoshkurta.tipper.domain.model.TipRecord

@Immutable
data class HomeUiState(
    val billInput: String = "",
    val defaultTipPercent: Int = TipConstants.DefaultTipPercent,
    val selectedPresetPercent: Int = TipConstants.DefaultTipPercent,
    val isCustomTipSelected: Boolean = false,
    val customTipInput: String = "",
    val splitCount: Int = TipConstants.MinSplitCount,
    val roundUpTip: Boolean = false,
    val calculation: TipCalculation = TipCalculation(
        billAmount = 0.0,
        tipPercent = TipConstants.DefaultTipPercent.toDouble(),
        tipAmount = 0.0,
        totalAmount = 0.0,
        splitCount = TipConstants.MinSplitCount,
        tipPerPerson = 0.0,
        totalPerPerson = 0.0,
        wasRoundedUp = false
    ),
    val recentTips: List<TipRecord> = emptyList(),
    val justSaved: Boolean = false
) {
    val activeTipPercent: Double
        get() = if (isCustomTipSelected) {
            customTipInput.toDoubleOrNull()?.coerceIn(0.0, 100.0) ?: 0.0
        } else {
            selectedPresetPercent.toDouble()
        }

    val canSave: Boolean
        get() = calculation.billAmount > 0.0

    val canReset: Boolean
        get() = billInput.isNotEmpty() ||
            selectedPresetPercent != defaultTipPercent ||
            isCustomTipSelected ||
            customTipInput.isNotEmpty() ||
            splitCount != TipConstants.MinSplitCount ||
            roundUpTip
}
