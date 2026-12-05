package com.flatrocktech.famousquote.presentation.login

data class LoginState(
    val username: String = "",
    val password: String = "",
    val showUsernameError: Boolean = false,
    val showPasswordError: Boolean = false,
)

sealed interface LoginIntent {
    data class UsernameChanged(val value: String) : LoginIntent
    data class PasswordChanged(val value: String) : LoginIntent
    data object Submit : LoginIntent
}

sealed interface LoginEffect {
    data object LoggedIn : LoginEffect
}
