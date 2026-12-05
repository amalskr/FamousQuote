package com.flatrocktech.famousquote.presentation.quiz

import com.flatrocktech.famousquote.domain.model.Question
import com.flatrocktech.famousquote.domain.model.QuizMode
import com.flatrocktech.famousquote.domain.model.QuizSession
import com.flatrocktech.famousquote.domain.model.Quote
import kotlinx.serialization.json.Json
import org.junit.Assert.assertEquals
import org.junit.Test

class SavedQuizTest {

    private val session = QuizSession(
        questions = listOf(
            Question(Quote(id = 1, text = "Knowledge is power.", author = "Francis Bacon"), listOf("Socrates", "Francis Bacon", "Virgil")),
            Question(Quote(id = 2, text = "The die is cast.", author = "Julius Caesar"), listOf("Cicero", "Julius Caesar", "Horace")),
        ),
        mode = QuizMode.MultipleChoice,
        currentIndex = 1,
        score = 1,
    )

    @Test
    fun `saved quiz turns back into the same session`() {
        // Arrange
        val saved = session.toSaved(lastAnswerCorrect = true)

        // Act
        val restored = saved.toSession()

        // Assert
        assertEquals(session, restored)
    }

    @Test
    fun `saved quiz survives a JSON round trip with the open dialog`() {
        // Arrange
        val json = Json.encodeToString(session.toSaved(lastAnswerCorrect = false))

        // Act
        val decoded = Json.decodeFromString<SavedQuiz>(json)

        // Assert
        assertEquals(session, decoded.toSession())
        assertEquals(false, decoded.lastAnswerCorrect)
    }
}
