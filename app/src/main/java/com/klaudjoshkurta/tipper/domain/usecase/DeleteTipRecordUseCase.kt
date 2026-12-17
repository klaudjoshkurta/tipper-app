package com.klaudjoshkurta.tipper.domain.usecase

import com.klaudjoshkurta.tipper.domain.repository.TipRepository
import javax.inject.Inject

class DeleteTipRecordUseCase @Inject constructor(
    private val tipRepository: TipRepository
) {
    suspend operator fun invoke(recordId: Long) {
        tipRepository.deleteTip(recordId)
    }
}
