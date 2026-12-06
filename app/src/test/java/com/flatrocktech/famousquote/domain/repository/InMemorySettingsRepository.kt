package com.flatrocktech.famousquote.domain.repository

import com.flatrocktech.famousquote.domain.model.QuizMode
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow

// Keeps the mode in memory like DataStore keeps it on disk, and counts saves
class InMemorySettingsRepository(mode: QuizMode = QuizMode.Binary) : SettingsRepository {

    private val mode = MutableStateFlow(mode)
    var saveCount = 0
        private set

    override fun quizMode(): Flow<QuizMode> = mode

    override suspend fun setQuizMode(mode: QuizMode) {
        saveCount++
        this.mode.value = mode
    }
}
