package com.klaudjoshkurta.tipper.core.navigation

import androidx.compose.runtime.Composable
import androidx.compose.runtime.Stable
import androidx.compose.runtime.remember
import androidx.navigation3.runtime.NavBackStack
import androidx.navigation3.runtime.NavKey
import androidx.navigation3.runtime.rememberNavBackStack

@Stable
class TipperNavigator(
    val backStack: NavBackStack<NavKey>
) {
    fun goTo(route: TipperRoute) {
        if (backStack.lastOrNull() != route) {
            backStack.add(route)
        }
    }

    fun replaceRoot(route: TipperRoute) {
        backStack.clear()
        backStack.add(route)
    }

    fun goBack() {
        if (backStack.size > 1) {
            backStack.removeLastOrNull()
        }
    }
}

@Composable
fun rememberTipperNavigator(startDestination: TipperRoute): TipperNavigator {
    val backStack = rememberNavBackStack(startDestination)
    return remember(backStack) {
        TipperNavigator(backStack = backStack)
    }
}
