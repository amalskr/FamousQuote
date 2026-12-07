package com.flatrocktech.famousquote.presentation.settings

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.flatrocktech.famousquote.domain.event.AppEvent
import com.flatrocktech.famousquote.domain.event.AppEventBus
import com.flatrocktech.famousquote.domain.model.QuizMode
import com.flatrocktech.famousquote.domain.repository.SettingsRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import kotlinx.coroutines.sync.Mutex
import kotlinx.coroutines.sync.withLock

class SettingsViewModel(
    private val settingsRepo: SettingsRepository,
    private val eventBus: AppEventBus,
) : ViewModel() {

    private val _state = MutableStateFlow(SettingsState())
    val state: StateFlow<SettingsState> = _state.asStateFlow()

    // One save at a time, so fast taps are applied in order and the last tap wins
    private val saveLock = Mutex()

    // The screen always shows the saved mode, so it survives restarts and process death
    init {
        viewModelScope.launch {
            settingsRepo.quizMode().collect { mode -> _state.update { it.copy(mode = mode) } }
        }
    }

    fun onIntent(intent: SettingsIntent) {
        when (intent) {
            is SettingsIntent.SelectMode -> selectMode(intent.mode)
        }
    }

    // Saves a new mode right away and restarts the quiz; the same mode does nothing
    private fun selectMode(mode: QuizMode) {
        viewModelScope.launch {
            saveLock.withLock {
                if (mode == settingsRepo.quizMode().first()) return@withLock
                settingsRepo.setQuizMode(mode)
                eventBus.emit(AppEvent.QuizRestarted)
            }
        }
    }
}
