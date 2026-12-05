package com.flatrocktech.famousquote.presentation.quiz

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.flatrocktech.famousquote.R
import com.flatrocktech.famousquote.domain.model.DomainError
import com.flatrocktech.famousquote.domain.model.Question
import com.flatrocktech.famousquote.domain.quiz.QuizEngine
import com.flatrocktech.famousquote.domain.repository.QuoteRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

class QuizViewModel(
    private val quoteRepo: QuoteRepository,
    private val quizEngine: QuizEngine,
) : ViewModel() {

    private val _state = MutableStateFlow(QuizState())
    val state: StateFlow<QuizState> = _state.asStateFlow()

    init {
        syncQuotes()
    }

    fun onIntent(intent: QuizIntent) {
        when (intent) {
            is QuizIntent.Retry -> syncQuotes()
            is QuizIntent.AnswerBinary -> answerBinary(intent.isYes)
            is QuizIntent.AnswerMultipleChoice -> answerMultipleChoice(intent.author)
            is QuizIntent.NextQuestion -> nextQuestion()
            is QuizIntent.StartAgain -> startAgain()
        }
    }

    // Quiz is the first screen after login: downloads the quotes unless a sync already completed,
    // then starts a session. One sync at a time; a failure shows an error with Retry
    private fun syncQuotes() {
        if (_state.value.isSyncing) return

        _state.update { it.copy(isSyncing = true, syncError = null) }

        viewModelScope.launch {
            quoteRepo.syncQuotes()
                .onSuccess { startSession() }
                .onFailure { error -> _state.update { it.copy(isSyncing = false, syncError = error.toMessage()) } }
        }
    }

    private fun startAgain() {
        viewModelScope.launch { startSession() }
    }

    private suspend fun startSession() {
        val session = quizEngine.startSession(_state.value.mode)
        _state.update { it.copy(isSyncing = false, session = session, lastAnswerCorrect = null) }
    }

    private fun answerBinary(isYes: Boolean) {
        val question = questionToAnswer() ?: return
        showAnswer(quizEngine.isCorrectBinary(question, isYes))
    }

    private fun answerMultipleChoice(author: String) {
        val question = questionToAnswer() ?: return
        showAnswer(quizEngine.isCorrectMultipleChoice(question, author))
    }

    // The question on screen, or null while the answer dialog is open so a second tap is ignored
    private fun questionToAnswer(): Question? {
        val state = _state.value
        if (state.lastAnswerCorrect != null) return null
        return state.session?.currentQuestion
    }

    private fun showAnswer(isCorrect: Boolean) {
        _state.update { it.copy(lastAnswerCorrect = isCorrect) }
    }

    // OK in the dialog: saves the answer and shows the next question or the results
    private fun nextQuestion() {
        val state = _state.value
        val session = state.session ?: return
        val isCorrect = state.lastAnswerCorrect ?: return

        val next = quizEngine.recordAnswer(session, isCorrect)
        _state.update { it.copy(session = next, lastAnswerCorrect = null) }
    }

    private fun Throwable.toMessage(): Int = when (this) {
        DomainError.NoConnection -> R.string.quiz_error_no_connection
        DomainError.ServerError -> R.string.quiz_error_server
        else -> R.string.quiz_error_unknown
    }
}
