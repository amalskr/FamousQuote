package com.flatrocktech.famousquote.presentation.quiz

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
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

    // Quiz is the first screen after login: downloads the quotes unless a sync already completed
    private fun syncQuotes() {
        _state.update { it.copy(isSyncing = true) }

        viewModelScope.launch {
            quoteRepo.syncQuotes()
            _state.update { it.copy(isSyncing = false) }
        }
    }
}
