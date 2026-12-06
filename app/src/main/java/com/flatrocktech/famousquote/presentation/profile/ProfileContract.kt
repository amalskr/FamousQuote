package com.flatrocktech.famousquote.presentation.profile

import androidx.annotation.StringRes
import com.flatrocktech.famousquote.domain.model.QuizStats
import com.flatrocktech.famousquote.domain.model.User

data class ProfileState(
    val user: User? = null,
    val isLoading: Boolean = false,
    @StringRes val error: Int? = null,
    val showLogoutDialog: Boolean = false,
    val isLoggingOut: Boolean = false,
    val stats: QuizStats = QuizStats(sessionsPlayed = 0, bestScore = 0),
)

sealed interface ProfileIntent {
    data object Retry : ProfileIntent
    data object LogoutClicked : ProfileIntent
    data object LogoutConfirmed : ProfileIntent
    data object LogoutDismissed : ProfileIntent
}