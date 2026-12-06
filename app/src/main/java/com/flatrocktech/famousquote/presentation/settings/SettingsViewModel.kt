package com.flatrocktech.famousquote.presentation.settings

import androidx.lifecycle.ViewModel
import com.flatrocktech.famousquote.domain.model.QuizMode
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update

class SettingsViewModel : ViewModel() {

    private val _state = MutableStateFlow(SettingsState())
    val state: StateFlow<SettingsState> = _state.asStateFlow()

    fun onIntent(intent: SettingsIntent) {
        when (intent) {
            is SettingsIntent.SelectMode -> selectMode(intent.mode)
        }
    }

    private fun selectMode(mode: QuizMode) {
        _state.update { it.copy(mode = mode) }
    }
}
