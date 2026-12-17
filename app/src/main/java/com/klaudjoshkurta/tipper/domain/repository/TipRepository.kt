package com.klaudjoshkurta.tipper.domain.repository

import com.klaudjoshkurta.tipper.domain.model.TipRecord
import kotlinx.coroutines.flow.Flow

interface TipRepository {
    fun observeRecentTips(limit: Int = 20): Flow<List<TipRecord>>
    suspend fun saveTip(record: TipRecord): Long
    suspend fun deleteTip(id: Long)
    suspend fun clearAllTips()
}
