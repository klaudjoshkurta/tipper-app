package com.klaudjoshkurta.tipper.data.local.entity

import androidx.room.ColumnInfo
import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "tip_records")
data class TipRecordEntity(
    @PrimaryKey(autoGenerate = true)
    val id: Long = 0L,
    @ColumnInfo(name = "bill_amount")
    val billAmount: Double,
    @ColumnInfo(name = "tip_percent")
    val tipPercent: Double,
    @ColumnInfo(name = "tip_amount")
    val tipAmount: Double,
    @ColumnInfo(name = "total_amount")
    val totalAmount: Double,
    @ColumnInfo(name = "split_count")
    val splitCount: Int,
    @ColumnInfo(name = "round_up_tip")
    val roundUpTip: Boolean,
    @ColumnInfo(name = "created_at_millis")
    val createdAtMillis: Long
)
