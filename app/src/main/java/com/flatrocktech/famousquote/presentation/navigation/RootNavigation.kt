package com.flatrocktech.famousquote.presentation.navigation

import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.lifecycle.viewmodel.navigation3.rememberViewModelStoreNavEntryDecorator
import androidx.navigation3.runtime.NavKey
import androidx.navigation3.runtime.entryProvider
import androidx.navigation3.runtime.rememberNavBackStack
import androidx.navigation3.runtime.rememberSaveableStateHolderNavEntryDecorator
import androidx.navigation3.ui.NavDisplay
import com.flatrocktech.famousquote.domain.event.AppEvent
import com.flatrocktech.famousquote.domain.event.AppEventBus
import com.flatrocktech.famousquote.presentation.home.HomeScreen
import com.flatrocktech.famousquote.presentation.login.LoginScreen
import org.koin.compose.koinInject

// Root back stack; saved so it survives rotation and process death
@Composable
fun RootNavigation(startRoute: NavKey, eventBus: AppEventBus = koinInject()) {
    val backStack = rememberNavBackStack(startRoute)

    // Logout and a failed refresh both end the session: back to Login with an empty back stack
    // Clearing the back stack is a second safety net; the quiz discards its own progress on the event
    LaunchedEffect(eventBus) {
        eventBus.events.collect { event ->
            val sessionEnded = event == AppEvent.Logout || event == AppEvent.SessionExpired

            if (sessionEnded && backStack.toList() != listOf(LoginRoute)) {
                backStack.clear()
                backStack.add(LoginRoute)
            }
        }
    }

    NavDisplay(
        backStack = backStack,
        onBack = { backStack.removeLastOrNull() },
        entryDecorators = listOf(
            rememberSaveableStateHolderNavEntryDecorator(),
            rememberViewModelStoreNavEntryDecorator(),
        ),
        entryProvider = entryProvider {
            entry<LoginRoute> {
                LoginScreen(onLoggedIn = {
                    backStack.clear()
                    backStack.add(HomeRoute)
                })
            }
            entry<HomeRoute> { HomeScreen() }
        },
    )
}
