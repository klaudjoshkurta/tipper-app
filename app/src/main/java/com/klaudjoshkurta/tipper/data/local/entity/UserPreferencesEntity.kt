package com.klaudjoshkurta.tipper.data.local.entity

import androidx.room.ColumnInfo
import androidx.room.Entity
import androidx.room.PrimaryKey
import com.klaudjoshkurta.tipper.domain.model.TipConstants

@Entity(tableName = "user_preferences")
data class UserPreferencesEntity(
    @PrimaryKey
    val id: Int = SINGLETON_ID,
    @ColumnInfo(name = "has_completed_onboarding")
    val hasCompletedOnboarding: Boolean = false,
    @ColumnInfo(name = "default_tip_percent")
    val defaultTipPercent: Int = TipConstants.DefaultTipPercent
) {
    companion object {
        const val SINGLETON_ID: Int = 1
    }
}
