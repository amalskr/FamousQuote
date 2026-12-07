package com.flatrocktech.famousquote.presentation.settings

import com.flatrocktech.famousquote.domain.model.QuizMode

data class SettingsState(
    val mode: QuizMode = QuizMode.Binary,
)

sealed interface SettingsIntent {
    data class SelectMode(val mode: QuizMode) : SettingsIntent
}
