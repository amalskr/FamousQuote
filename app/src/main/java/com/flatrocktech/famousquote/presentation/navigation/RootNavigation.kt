package com.flatrocktech.famousquote.presentation.navigation

import androidx.compose.runtime.Composable
import androidx.lifecycle.viewmodel.navigation3.rememberViewModelStoreNavEntryDecorator
import androidx.navigation3.runtime.NavKey
import androidx.navigation3.runtime.entryProvider
import androidx.navigation3.runtime.rememberNavBackStack
import androidx.navigation3.runtime.rememberSaveableStateHolderNavEntryDecorator
import androidx.navigation3.ui.NavDisplay
import com.flatrocktech.famousquote.presentation.home.HomeScreen
import com.flatrocktech.famousquote.presentation.login.LoginScreen

// Root back stack; saved so it survives rotation and process death
@Composable
fun RootNavigation(startRoute: NavKey) {
    val backStack = rememberNavBackStack(startRoute)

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
