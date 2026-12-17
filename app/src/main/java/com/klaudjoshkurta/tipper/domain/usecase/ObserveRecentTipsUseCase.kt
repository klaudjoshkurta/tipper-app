package com.klaudjoshkurta.tipper.domain.usecase

import com.klaudjoshkurta.tipper.domain.model.TipRecord
import com.klaudjoshkurta.tipper.domain.repository.TipRepository
import kotlinx.coroutines.flow.Flow
import javax.inject.Inject

class ObserveRecentTipsUseCase @Inject constructor(
    private val tipRepository: TipRepository
) {
    operator fun invoke(limit: Int = 20): Flow<List<TipRecord>> {
        return tipRepository.observeRecentTips(limit)
    }
}
