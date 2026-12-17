package com.klaudjoshkurta.tipper.core.navigation

import androidx.navigation3.runtime.NavKey
import kotlinx.serialization.Serializable

@Serializable
sealed interface TipperRoute : NavKey {

    @Serializable
    data object Onboarding : TipperRoute

    @Serializable
    data object Home : TipperRoute
}
