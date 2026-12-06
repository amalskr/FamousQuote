package com.flatrocktech.famousquote.domain.repository

import com.flatrocktech.famousquote.domain.model.QuizStats
import kotlinx.coroutines.flow.Flow

interface StatsRepository {

    // Current stats, 0 and 0 before any quiz is finished
    fun stats(): Flow<QuizStats>

    // Counts one finished quiz and keeps the higher of the old best and this score
    suspend fun recordSession(score: Int)
}
