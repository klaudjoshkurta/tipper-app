package com.klaudjoshkurta.tipper.feature.onboarding

import androidx.navigation3.runtime.EntryProviderScope
import androidx.navigation3.runtime.NavKey
import com.klaudjoshkurta.tipper.core.navigation.TipperNavigator
import com.klaudjoshkurta.tipper.core.navigation.TipperRoute

fun EntryProviderScope<NavKey>.onboardingEntry(
    navigator: TipperNavigator
) {
    entry<TipperRoute.Onboarding> {
        OnboardingRoute(
            onOnboardingCompleted = {
                navigator.replaceRoot(TipperRoute.Home)
            }
        )
    }
}
