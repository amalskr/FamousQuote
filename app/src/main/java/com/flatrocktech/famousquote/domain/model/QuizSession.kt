package com.flatrocktech.famousquote.domain.model

// One quiz game of 10 questions
data class QuizSession(
    val questions: List<Question>,
    val mode: QuizMode, // the question type this session was built for
    val currentIndex: Int = 0, // which question is on screen
    val score: Int = 0, // correct answers so far
) {
    // Null after the last question is answered
    val currentQuestion: Question? get() = questions.getOrNull(currentIndex)

    val isFinished: Boolean get() = currentIndex == questions.size
}
