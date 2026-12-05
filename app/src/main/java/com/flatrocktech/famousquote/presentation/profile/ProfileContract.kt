package com.flatrocktech.famousquote.presentation.profile

data class ProfileState(
    val showLogoutDialog: Boolean = false,
    val isLoggingOut: Boolean = false,
)

sealed interface ProfileIntent {
    data object LogoutClicked : ProfileIntent
    data object LogoutConfirmed : ProfileIntent
    data object LogoutDismissed : ProfileIntent
}
