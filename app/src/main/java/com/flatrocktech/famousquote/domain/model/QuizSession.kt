package com.flatrocktech.famousquote.domain.model

// One quiz game of 10 questions
data class QuizSession(
    val questions: List<Question>,
    val currentIndex: Int = 0, // which question is on screen
    val score: Int = 0, // correct answers so far
)
