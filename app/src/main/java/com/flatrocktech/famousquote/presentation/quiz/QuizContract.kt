package com.flatrocktech.famousquote.presentation.quiz

import androidx.annotation.StringRes
import com.flatrocktech.famousquote.domain.model.Quote

data class QuizState(
    val isSyncing: Boolean = false,
    @StringRes val syncError: Int? = null,
    // TEMP: quotes read from Room to check offline reads, removed when the quiz UI lands
    val previewQuotes: List<Quote> = emptyList(),
)

sealed interface QuizIntent {
    data object Retry : QuizIntent
}
