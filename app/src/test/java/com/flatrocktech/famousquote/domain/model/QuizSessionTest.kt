package com.flatrocktech.famousquote.domain.model

import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

class QuizSessionTest {

    private val questions = (1..3).map {
        Question(Quote(id = it, text = "Quote $it", author = "Author $it"), authors = listOf("Author $it"))
    }

    @Test
    fun `new session shows the first question`() {
        // Arrange
        val session = QuizSession(questions, QuizMode.Binary)

        // Act
        val current = session.currentQuestion

        // Assert
        assertEquals(questions.first(), current)
    }

    @Test
    fun `session before the last answer is not finished`() {
        // Arrange
        val session = QuizSession(questions, QuizMode.Binary, currentIndex = 2)

        // Act
        val finished = session.isFinished

        // Assert
        assertFalse(finished)
    }

    @Test
    fun `session after the last answer is finished`() {
        // Arrange
        val session = QuizSession(questions, QuizMode.Binary, currentIndex = 3)

        // Act
        val finished = session.isFinished

        // Assert
        assertTrue(finished)
    }

    @Test
    fun `finished session has no current question`() {
        // Arrange
        val session = QuizSession(questions, QuizMode.Binary, currentIndex = 3)

        // Act
        val current = session.currentQuestion

        // Assert
        assertNull(current)
    }
}
