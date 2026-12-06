package com.flatrocktech.famousquote.domain.model

// Totals across all finished quizzes
data class QuizStats(
    val sessionsPlayed: Int,
    val bestScore: Int,
)
