package com.flatrocktech.famousquote.domain.repository

import com.flatrocktech.famousquote.domain.model.QuizMode
import kotlinx.coroutines.flow.Flow

interface SettingsRepository {

    // Saved quiz mode, Binary until a mode is saved
    fun quizMode(): Flow<QuizMode>

    suspend fun setQuizMode(mode: QuizMode)
}
