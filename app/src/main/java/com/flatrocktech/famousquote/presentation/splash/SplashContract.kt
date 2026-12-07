package com.flatrocktech.famousquote.presentation.splash

data class SplashState(
    val isChecking: Boolean = true,
    val isLoggedIn: Boolean = false,
)

sealed interface SplashIntent {
    data object CheckSession : SplashIntent
}
