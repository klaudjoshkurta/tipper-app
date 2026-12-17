package com.klaudjoshkurta.tipper.domain.usecase

import com.klaudjoshkurta.tipper.domain.model.TipCalculation
import com.klaudjoshkurta.tipper.domain.model.TipRecord
import com.klaudjoshkurta.tipper.domain.repository.TipRepository
import javax.inject.Inject

class SaveTipRecordUseCase @Inject constructor(
    private val tipRepository: TipRepository
) {
    suspend operator fun invoke(
        calculation: TipCalculation,
        roundUpTip: Boolean,
        timestampMillis: Long = System.currentTimeMillis()
    ): Long? {
        if (calculation.billAmount <= 0.0) return null
        return tipRepository.saveTip(
            TipRecord(
                billAmount = calculation.billAmount,
                tipPercent = calculation.tipPercent,
                tipAmount = calculation.tipAmount,
                totalAmount = calculation.totalAmount,
                splitCount = calculation.splitCount,
                roundUpTip = roundUpTip,
                createdAtMillis = timestampMillis
            )
        )
    }
}
