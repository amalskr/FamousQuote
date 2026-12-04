package com.flatrocktech.famousquote

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.runtime.getValue
import androidx.core.splashscreen.SplashScreen.Companion.installSplashScreen
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.flatrocktech.famousquote.presentation.navigation.HomeRoute
import com.flatrocktech.famousquote.presentation.navigation.LoginRoute
import com.flatrocktech.famousquote.presentation.navigation.RootNavigation
import com.flatrocktech.famousquote.presentation.splash.SplashViewModel
import com.flatrocktech.famousquote.presentation.theme.FamousQuoteTheme
import org.koin.androidx.viewmodel.ext.android.viewModel

class MainActivity : ComponentActivity() {

    private val splashViewModel: SplashViewModel by viewModel()

    override fun onCreate(savedInstanceState: Bundle?) {

        // Keep the splash on screen until the session check finishes
        installSplashScreen().setKeepOnScreenCondition {
            splashViewModel.state.value.isChecking
        }

        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            FamousQuoteTheme {
                val state by splashViewModel.state.collectAsStateWithLifecycle()

                // Show navigation only after the session check; the splash covers isChecking
                if (!state.isChecking) {
                    RootNavigation(startRoute = if (state.isLoggedIn) HomeRoute else LoginRoute)
                }
            }
        }
    }
}
