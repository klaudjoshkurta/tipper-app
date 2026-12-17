package com.klaudjoshkurta.tipper.data.mapper

import com.klaudjoshkurta.tipper.data.local.entity.TipRecordEntity
import com.klaudjoshkurta.tipper.domain.model.TipRecord

fun TipRecordEntity.toDomain(): TipRecord = TipRecord(
    id = id,
    billAmount = billAmount,
    tipPercent = tipPercent,
    tipAmount = tipAmount,
    totalAmount = totalAmount,
    splitCount = splitCount,
    roundUpTip = roundUpTip,
    createdAtMillis = createdAtMillis
)

fun TipRecord.toEntity(): TipRecordEntity = TipRecordEntity(
    id = id,
    billAmount = billAmount,
    tipPercent = tipPercent,
    tipAmount = tipAmount,
    totalAmount = totalAmount,
    splitCount = splitCount,
    roundUpTip = roundUpTip,
    createdAtMillis = createdAtMillis
)
