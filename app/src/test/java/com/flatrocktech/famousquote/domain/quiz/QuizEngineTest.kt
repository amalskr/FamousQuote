package com.flatrocktech.famousquote.domain.quiz

import com.flatrocktech.famousquote.domain.model.Question
import com.flatrocktech.famousquote.domain.model.QuizMode
import com.flatrocktech.famousquote.domain.model.QuizSession
import com.flatrocktech.famousquote.domain.model.Quote
import com.flatrocktech.famousquote.domain.repository.QuoteRepository
import io.mockk.coEvery
import io.mockk.coVerify
import io.mockk.every
import io.mockk.mockk
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Test
import kotlin.random.Random

class QuizEngineTest {

    private val quotes = (1..QUIZ_SIZE).map { Quote(id = it, text = "Quote $it", author = "Author $it") }
    private val quote = quotes.first()

    private val quoteRepo = mockk<QuoteRepository>()
    private val random = mockk<Random>()

    private val realAuthorShown = Question(quote, authors = listOf(quote.author))
    private val wrongAuthorShown = Question(quote, authors = listOf("Wrong Author"))
    private val session = QuizSession(quotes.map { Question(it, authors = listOf(it.author)) }, QuizMode.Binary)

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
    fun `session keeps the mode it was started with`() = runTest {
        // Arrange
        val engine = QuizEngine(quoteRepo, Random(seed = 1))

        // Act
        val session = engine.startSession(QuizMode.MultipleChoice)

        // Assert
        assertEquals(QuizMode.MultipleChoice, session.mode)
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

    @Test
    fun `binary Yes is correct when the real author is shown`() {
        // Arrange
        val engine = QuizEngine(quoteRepo, random)

        // Act
        val correct = engine.isCorrectBinary(realAuthorShown, isYes = true)

        // Assert
        assertTrue(correct)
    }

    @Test
    fun `binary No is wrong when the real author is shown`() {
        // Arrange
        val engine = QuizEngine(quoteRepo, random)

        // Act
        val correct = engine.isCorrectBinary(realAuthorShown, isYes = false)

        // Assert
        assertFalse(correct)
    }

    @Test
    fun `binary No is correct when a wrong author is shown`() {
        // Arrange
        val engine = QuizEngine(quoteRepo, random)

        // Act
        val correct = engine.isCorrectBinary(wrongAuthorShown, isYes = false)

        // Assert
        assertTrue(correct)
    }

    @Test
    fun `binary Yes is wrong when a wrong author is shown`() {
        // Arrange
        val engine = QuizEngine(quoteRepo, random)

        // Act
        val correct = engine.isCorrectBinary(wrongAuthorShown, isYes = true)

        // Assert
        assertFalse(correct)
    }

    @Test
    fun `multiple choice is correct for the real author`() {
        // Arrange
        val engine = QuizEngine(quoteRepo, random)

        // Act
        val correct = engine.isCorrectMultipleChoice(realAuthorShown, pickedAuthor = quote.author)

        // Assert
        assertTrue(correct)
    }

    @Test
    fun `multiple choice is wrong for another author`() {
        // Arrange
        val engine = QuizEngine(quoteRepo, random)

        // Act
        val correct = engine.isCorrectMultipleChoice(realAuthorShown, pickedAuthor = "Wrong Author")

        // Assert
        assertFalse(correct)
    }

    @Test
    fun `correct answer adds a point and moves to the next question`() {
        // Arrange
        val engine = QuizEngine(quoteRepo, random)

        // Act
        val next = engine.recordAnswer(session, isCorrect = true)

        // Assert
        assertEquals(1, next.currentIndex)
        assertEquals(1, next.score)
    }

    @Test
    fun `wrong answer moves on without a point`() {
        // Arrange
        val engine = QuizEngine(quoteRepo, random)

        // Act
        val next = engine.recordAnswer(session, isCorrect = false)

        // Assert
        assertEquals(1, next.currentIndex)
        assertEquals(0, next.score)
    }

    @Test
    fun `session finishes after 10 answers`() {
        // Arrange
        val engine = QuizEngine(quoteRepo, random)
        val ninthAnswered = session.copy(currentIndex = QUIZ_SIZE - 1, score = 5)

        // Act
        val finished = engine.recordAnswer(ninthAnswered, isCorrect = true)

        // Assert
        assertTrue(finished.isFinished)
        assertEquals(6, finished.score)
    }

    @Test
    fun `answer after the session finished changes nothing`() {
        // Arrange
        val engine = QuizEngine(quoteRepo, random)
        val finished = session.copy(currentIndex = QUIZ_SIZE, score = 7)

        // Act
        val after = engine.recordAnswer(finished, isCorrect = true)

        // Assert
        assertEquals(finished, after)
    }
}
