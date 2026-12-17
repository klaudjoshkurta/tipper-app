package com.klaudjoshkurta.tipper.domain.model

data class TipRecord(
    val id: Long = 0L,
    val billAmount: Double,
    val tipPercent: Double,
    val tipAmount: Double,
    val totalAmount: Double,
    val splitCount: Int,
    val roundUpTip: Boolean,
    val createdAtMillis: Long
) {
    val totalPerPerson: Double
        get() = if (splitCount > 1) totalAmount / splitCount else totalAmount
}
