package com.flatrocktech.famousquote.domain.model

import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class QuestionTest {

    private val question = Question(
        quote = Quote(id = 1, text = "Knowledge is power.", author = "Francis Bacon"),
        authors = listOf("Socrates", "Francis Bacon", "Virgil"),
    )

    @Test
    fun `quote author is the real author`() {
        // Arrange
        val author = "Francis Bacon"

        // Act
        val isReal = question.isRealAuthor(author)

        // Assert
        assertTrue(isReal)
    }

    @Test
    fun `other author is not the real author`() {
        // Arrange
        val author = "Socrates"

        // Act
        val isReal = question.isRealAuthor(author)

        // Assert
        assertFalse(isReal)
    }
}
