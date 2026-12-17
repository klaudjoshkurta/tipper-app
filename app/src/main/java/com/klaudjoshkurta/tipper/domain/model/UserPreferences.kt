package com.klaudjoshkurta.tipper.domain.model

data class UserPreferences(
    val hasCompletedOnboarding: Boolean = false,
    val defaultTipPercent: Int = TipConstants.DefaultTipPercent
)
