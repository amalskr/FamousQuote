package com.flatrocktech.famousquote.domain.quiz

import com.flatrocktech.famousquote.domain.model.QuizMode
import com.flatrocktech.famousquote.domain.model.Quote
import com.flatrocktech.famousquote.domain.repository.QuoteRepository
import io.mockk.coEvery
import io.mockk.coVerify
import io.mockk.every
import io.mockk.mockk
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Test
import kotlin.random.Random

class QuizEngineTest {

    private val quotes = (1..QUIZ_SIZE).map { Quote(id = it, text = "Quote $it", author = "Author $it") }
    private val quote = quotes.first()

    private val quoteRepo = mockk<QuoteRepository>()
    private val random = mockk<Random>()

    @Before
    fun setUp() {
        coEvery { quoteRepo.randomQuotes(QUIZ_SIZE) } returns quotes
        coEvery { quoteRepo.randomAuthorsExcept(any(), 1) } returns listOf("Wrong Author")
        coEvery { quoteRepo.randomAuthorsExcept(any(), 2) } returns listOf("Wrong A", "Wrong B")
        every { random.nextBoolean() } returns true
    }

    @Test
    fun `session asks for 10 random quotes`() = runTest {
        // Arrange
        val engine = QuizEngine(quoteRepo, random)

        // Act
        engine.startSession(QuizMode.Binary)

        // Assert
        coVerify(exactly = 1) { quoteRepo.randomQuotes(QUIZ_SIZE) }
    }

    @Test
    fun `session has one question per quote with no repeats`() = runTest {
        // Arrange
        val engine = QuizEngine(quoteRepo, random)

        // Act
        val session = engine.startSession(QuizMode.Binary)

        // Assert
        assertEquals(quotes, session.questions.map { it.quote })
    }

    @Test
    fun `session starts at the first question with no score`() = runTest {
        // Arrange
        val engine = QuizEngine(quoteRepo, random)

        // Act
        val session = engine.startSession(QuizMode.Binary)

        // Assert
        assertEquals(0, session.currentIndex)
        assertEquals(0, session.score)
    }

    @Test
    fun `binary question can show the real author`() = runTest {
        // Arrange
        every { random.nextBoolean() } returns true
        val engine = QuizEngine(quoteRepo, random)

        // Act
        val session = engine.startSession(QuizMode.Binary)

        // Assert
        assertEquals(listOf(quote.author), session.questions.first().authors)
    }

    @Test
    fun `binary question can show a wrong author`() = runTest {
        // Arrange
        every { random.nextBoolean() } returns false
        val engine = QuizEngine(quoteRepo, random)

        // Act
        val session = engine.startSession(QuizMode.Binary)

        // Assert
        assertEquals(listOf("Wrong Author"), session.questions.first().authors)
    }

    @Test
    fun `binary question shows the real author when no other author exists`() = runTest {
        // Arrange
        every { random.nextBoolean() } returns false
        coEvery { quoteRepo.randomAuthorsExcept(any(), 1) } returns emptyList()
        val engine = QuizEngine(quoteRepo, random)

        // Act
        val session = engine.startSession(QuizMode.Binary)

        // Assert
        assertEquals(listOf(quote.author), session.questions.first().authors)
    }

    @Test
    fun `multiple choice question has 3 authors with the real one`() = runTest {
        // Arrange
        val engine = QuizEngine(quoteRepo, Random(seed = 1))

        // Act
        val session = engine.startSession(QuizMode.MultipleChoice)

        // Assert
        val authors = session.questions.first().authors
        assertEquals(setOf(quote.author, "Wrong A", "Wrong B"), authors.toSet())
        assertEquals(3, authors.size)
    }

    @Test
    fun `multiple choice does not always put the real author last`() = runTest {
        // Arrange
        val engine = QuizEngine(quoteRepo, Random(seed = 1))

        // Act
        val session = engine.startSession(QuizMode.MultipleChoice)

        // Assert
        val positions = session.questions.map { it.authors.indexOf(it.quote.author) }
        assertTrue(positions.any { it != 2 })
    }
}
