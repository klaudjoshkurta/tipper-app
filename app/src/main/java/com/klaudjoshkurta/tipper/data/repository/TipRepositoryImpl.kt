package com.klaudjoshkurta.tipper.data.repository

import com.klaudjoshkurta.tipper.data.local.dao.TipRecordDao
import com.klaudjoshkurta.tipper.data.mapper.toDomain
import com.klaudjoshkurta.tipper.data.mapper.toEntity
import com.klaudjoshkurta.tipper.domain.model.TipRecord
import com.klaudjoshkurta.tipper.domain.repository.TipRepository
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class TipRepositoryImpl @Inject constructor(
    private val tipRecordDao: TipRecordDao
) : TipRepository {

    override fun observeRecentTips(limit: Int): Flow<List<TipRecord>> {
        return tipRecordDao.observeRecent(limit).map { entities ->
            entities.map { it.toDomain() }
        }
    }

    override suspend fun saveTip(record: TipRecord): Long {
        return tipRecordDao.insert(record.toEntity())
    }

    override suspend fun deleteTip(id: Long) {
        tipRecordDao.deleteById(id)
    }

    override suspend fun clearAllTips() {
        tipRecordDao.clearAll()
    }
}
