package com.klaudjoshkurta.tipper.feature.home

import androidx.navigation3.runtime.EntryProviderScope
import androidx.navigation3.runtime.NavKey
import com.klaudjoshkurta.tipper.core.navigation.TipperRoute

fun EntryProviderScope<NavKey>.homeEntry() {
    entry<TipperRoute.Home> {
        HomeRoute()
    }
}
