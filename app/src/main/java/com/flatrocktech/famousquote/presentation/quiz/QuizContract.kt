package com.flatrocktech.famousquote.presentation.quiz

import androidx.annotation.StringRes

data class QuizState(
    val isSyncing: Boolean = false,
    @StringRes val syncError: Int? = null,
)

sealed interface QuizIntent {
    data object Retry : QuizIntent
}
