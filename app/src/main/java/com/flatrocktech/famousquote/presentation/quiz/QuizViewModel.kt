package com.flatrocktech.famousquote.presentation.quiz

import android.util.Log
import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.flatrocktech.famousquote.R
import com.flatrocktech.famousquote.domain.event.AppEvent
import com.flatrocktech.famousquote.domain.event.AppEventBus
import com.flatrocktech.famousquote.domain.model.DomainError
import com.flatrocktech.famousquote.domain.model.Question
import com.flatrocktech.famousquote.domain.model.QuizSession
import com.flatrocktech.famousquote.domain.quiz.QuizEngine
import com.flatrocktech.famousquote.domain.repository.QuoteRepository
import com.flatrocktech.famousquote.domain.repository.SettingsRepository
import com.flatrocktech.famousquote.domain.repository.StatsRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import kotlinx.serialization.json.Json
import java.io.IOException

class QuizViewModel(
    private val quoteRepo: QuoteRepository,
    private val quizEngine: QuizEngine,
    private val statsRepo: StatsRepository,
    private val settingsRepo: SettingsRepository,
    private val eventBus: AppEventBus,
    private val savedState: SavedStateHandle,
) : ViewModel() {

    private val _state = MutableStateFlow(QuizState())
    val state: StateFlow<QuizState> = _state.asStateFlow()

    // A quiz saved before process death comes back as it was; otherwise sync and start a new one
    init {
        val saved = savedQuiz()
        if (saved != null) restore(saved) else syncQuotes()
        observeAppEvents()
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

    // Every new quiz uses the mode saved in Settings
    private suspend fun startSession() {
        val mode = settingsRepo.quizMode().first()
        val session = quizEngine.startSession(mode)
        _state.update { it.copy(isSyncing = false) }
        showQuiz(session, lastAnswerCorrect = null)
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
        val session = _state.value.session ?: return
        showQuiz(session, lastAnswerCorrect = isCorrect)
    }

    // OK in the dialog: saves the answer and shows the next question or the results
    private fun nextQuestion() {
        val state = _state.value
        val session = state.session ?: return
        val isCorrect = state.lastAnswerCorrect ?: return

        val next = quizEngine.recordAnswer(session, isCorrect)
        showQuiz(next, lastAnswerCorrect = null)
        if (next.isFinished) onQuizFinished(next.score)
    }

    // Runs once per quiz: saves stats, then sends QuizCompleted even if saving fails
    private fun onQuizFinished(score: Int) {
        viewModelScope.launch {
            try {
                statsRepo.recordSession(score)
            } catch (e: IOException) {
                Log.w(TAG, "Could not save quiz stats", e)
            } finally {
                eventBus.emit(AppEvent.QuizCompleted)
            }
        }
    }

    // Shows the quiz and saves it, so progress and an open dialog survive process death
    private fun showQuiz(session: QuizSession, lastAnswerCorrect: Boolean?) {
        _state.update { it.copy(session = session, lastAnswerCorrect = lastAnswerCorrect) }
        savedState[KEY_QUIZ] = Json.encodeToString(session.toSaved(lastAnswerCorrect))
    }

    // Logout or a failed refresh drops the quiz so the next login starts clean;
    // QuizRestarted (mode changed in Settings) starts a new quiz
    private fun observeAppEvents() {
        viewModelScope.launch {
            eventBus.events.collect { event ->
                when (event) {
                    AppEvent.Logout, AppEvent.SessionExpired -> discardProgress()
                    AppEvent.QuizRestarted -> restart()
                    AppEvent.QuizCompleted -> Unit
                }
            }
        }
    }

    private fun discardProgress() {
        savedState.remove<String>(KEY_QUIZ)
        _state.value = QuizState()
    }

    // Only once quotes are ready: a running or failed sync starts a fresh quiz on its own
    private suspend fun restart() {
        if (_state.value.session == null) return
        startSession()
    }

    private fun restore(saved: SavedQuiz) {
        _state.update { it.copy(session = saved.toSession(), lastAnswerCorrect = saved.lastAnswerCorrect) }
    }

    private fun savedQuiz(): SavedQuiz? {
        val json = savedState.get<String>(KEY_QUIZ) ?: return null
        return Json.decodeFromString<SavedQuiz>(json)
    }

    private fun Throwable.toMessage(): Int = when (this) {
        DomainError.NoConnection -> R.string.quiz_error_no_connection
        DomainError.ServerError -> R.string.quiz_error_server
        else -> R.string.quiz_error_unknown
    }

    private companion object {
        const val KEY_QUIZ = "quiz"
        const val TAG = "QuizViewModel"
    }
}
