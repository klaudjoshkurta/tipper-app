package com.klaudjoshkurta.tipper.core.navigation

import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.lifecycle.viewmodel.navigation3.rememberViewModelStoreNavEntryDecorator
import androidx.navigation3.runtime.entryProvider
import androidx.navigation3.runtime.rememberSaveableStateHolderNavEntryDecorator
import androidx.navigation3.ui.NavDisplay
import com.klaudjoshkurta.tipper.feature.home.homeEntry
import com.klaudjoshkurta.tipper.feature.onboarding.onboardingEntry

@Composable
fun TipperNavHost(
    startDestination: TipperRoute,
    modifier: Modifier = Modifier
) {
    val navigator = rememberTipperNavigator(startDestination = startDestination)

    NavDisplay(
        backStack = navigator.backStack,
        onBack = navigator::goBack,
        modifier = modifier,
        entryDecorators = listOf(
            rememberSaveableStateHolderNavEntryDecorator(),
            rememberViewModelStoreNavEntryDecorator()
        ),
        entryProvider = entryProvider {
            onboardingEntry(navigator = navigator)
            homeEntry()
        }
    )
}
