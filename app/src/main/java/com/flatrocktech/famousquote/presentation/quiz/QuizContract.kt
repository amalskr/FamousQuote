package com.flatrocktech.famousquote.presentation.quiz

import androidx.annotation.StringRes
import com.flatrocktech.famousquote.domain.model.QuizMode
import com.flatrocktech.famousquote.domain.model.QuizSession

data class QuizState(
    val isSyncing: Boolean = false,
    @StringRes val syncError: Int? = null,
    val mode: QuizMode = QuizMode.Binary, // Binary until Settings saves the mode
    val session: QuizSession? = null, // null until quotes are ready
    val lastAnswerCorrect: Boolean? = null, // not null = correct or wrong dialog is open
)

sealed interface QuizIntent {
    data object Retry : QuizIntent
    data class AnswerBinary(val isYes: Boolean) : QuizIntent
    data class AnswerMultipleChoice(val author: String) : QuizIntent
    data object NextQuestion : QuizIntent // OK in the answer dialog
    data object StartAgain : QuizIntent // on the results screen
}
