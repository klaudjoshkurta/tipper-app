package com.klaudjoshkurta.tipper.data.local.dao

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import com.klaudjoshkurta.tipper.data.local.entity.TipRecordEntity
import kotlinx.coroutines.flow.Flow

@Dao
interface TipRecordDao {

    @Query("SELECT * FROM tip_records ORDER BY created_at_millis DESC LIMIT :limit")
    fun observeRecent(limit: Int): Flow<List<TipRecordEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insert(entity: TipRecordEntity): Long

    @Query("DELETE FROM tip_records WHERE id = :id")
    suspend fun deleteById(id: Long)

    @Query("DELETE FROM tip_records")
    suspend fun clearAll()
}
