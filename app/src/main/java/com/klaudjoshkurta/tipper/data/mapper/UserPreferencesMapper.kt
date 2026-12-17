package com.klaudjoshkurta.tipper.data.mapper

import com.klaudjoshkurta.tipper.data.local.entity.UserPreferencesEntity
import com.klaudjoshkurta.tipper.domain.model.UserPreferences

fun UserPreferencesEntity.toDomain(): UserPreferences = UserPreferences(
    hasCompletedOnboarding = hasCompletedOnboarding,
    defaultTipPercent = defaultTipPercent
)
