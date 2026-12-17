package com.klaudjoshkurta.tipper.domain.model

object TipConstants {
    val PresetPercentages: List<Int> = listOf(10, 15, 18, 20, 25)
    const val DefaultTipPercent: Int = 15
    const val MinSplitCount: Int = 1
    const val MaxSplitCount: Int = 99
}

data class TipCalculation(
    val billAmount: Double,
    val tipPercent: Double,
    val tipAmount: Double,
    val totalAmount: Double,
    val splitCount: Int,
    val tipPerPerson: Double,
    val totalPerPerson: Double,
    val wasRoundedUp: Boolean
)
