package com.flatrocktech.famousquote.presentation.home

import androidx.annotation.DrawableRes
import androidx.annotation.StringRes
import com.flatrocktech.famousquote.R

enum class HomeTab(@StringRes val label: Int, @DrawableRes val icon: Int) {
    Quiz(R.string.tab_quiz, R.drawable.ic_tab_quiz),
    Settings(R.string.tab_settings, R.drawable.ic_tab_settings),
    Profile(R.string.tab_profile, R.drawable.ic_tab_profile),
}

data class HomeState(
    val selectedTab: HomeTab = HomeTab.Quiz,
    val showProfileBadge: Boolean = false,
)

sealed interface HomeIntent {
    data class SelectTab(val tab: HomeTab) : HomeIntent
}

sealed interface HomeEffect {
    data object ShowQuizRestarted : HomeEffect // "New quiz started" snackbar
}
