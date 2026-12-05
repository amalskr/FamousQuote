package com.flatrocktech.famousquote.presentation.quiz

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.flatrocktech.famousquote.R
import com.flatrocktech.famousquote.domain.model.DomainError
import com.flatrocktech.famousquote.domain.repository.QuoteRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

class QuizViewModel(
    private val quoteRepo: QuoteRepository,
) : ViewModel() {

    private val _state = MutableStateFlow(QuizState())
    val state: StateFlow<QuizState> = _state.asStateFlow()

    init {
        syncQuotes()
    }

    fun onIntent(intent: QuizIntent) {
        when (intent) {
            is QuizIntent.Retry -> syncQuotes()
        }
    }

    // Quiz is the first screen after login: downloads the quotes unless a sync already completed.
    // One sync at a time; a failure shows an error with Retry
    private fun syncQuotes() {
        if (_state.value.isSyncing) return

        _state.update { it.copy(isSyncing = true, syncError = null) }

        viewModelScope.launch {
            quoteRepo.syncQuotes()
                .onSuccess {
                    // TEMP: shows a few stored quotes to check offline reads
                    val quotes = quoteRepo.randomQuotes(10)
                    _state.update { it.copy(isSyncing = false, previewQuotes = quotes) }
                }
                .onFailure { error -> _state.update { it.copy(isSyncing = false, syncError = error.toMessage()) } }
        }
    }

    private fun Throwable.toMessage(): Int = when (this) {
        DomainError.NoConnection -> R.string.quiz_error_no_connection
        DomainError.ServerError -> R.string.quiz_error_server
        else -> R.string.quiz_error_unknown
    }
}
