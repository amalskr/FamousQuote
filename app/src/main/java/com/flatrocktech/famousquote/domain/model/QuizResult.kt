package com.flatrocktech.famousquote.domain.model

// Shown when the quiz ends, for example 7 out of 10
data class QuizResult(
    val score: Int,
    val total: Int,
)
