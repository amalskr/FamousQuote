package com.flatrocktech.famousquote.domain.quiz

import com.flatrocktech.famousquote.domain.model.Question
import com.flatrocktech.famousquote.domain.model.QuizMode
import com.flatrocktech.famousquote.domain.model.QuizSession
import com.flatrocktech.famousquote.domain.model.Quote
import com.flatrocktech.famousquote.domain.repository.QuoteRepository
import kotlin.random.Random

const val QUIZ_SIZE = 10
private const val WRONG_AUTHORS_IN_MULTIPLE_CHOICE = 2

// Builds quiz sessions from the quotes stored on the device
class QuizEngine(
    private val quoteRepo: QuoteRepository,
    private val random: Random = Random.Default,
) {

    // 10 random quotes without repeats, each turned into a question for the mode
    suspend fun startSession(mode: QuizMode): QuizSession {
        val quotes = quoteRepo.randomQuotes(QUIZ_SIZE)
        val questions = quotes.map { quote -> buildQuestion(quote, mode) }
        return QuizSession(questions = questions, mode = mode)
    }

    // Binary: Yes is correct when the shown author is the real one
    fun isCorrectBinary(question: Question, isYes: Boolean): Boolean {
        val shownAuthor = question.authors.first()
        return isYes == question.isRealAuthor(shownAuthor)
    }

    // Multiple choice: correct when the picked author is the real one
    fun isCorrectMultipleChoice(question: Question, pickedAuthor: String): Boolean {
        return question.isRealAuthor(pickedAuthor)
    }

    // Adds a point if correct and moves to the next question
    fun recordAnswer(session: QuizSession, isCorrect: Boolean): QuizSession {
        if (session.isFinished) return session

        val score = if (isCorrect) session.score + 1 else session.score
        return session.copy(currentIndex = session.currentIndex + 1, score = score)
    }

    private suspend fun buildQuestion(quote: Quote, mode: QuizMode): Question {
        val authors = when (mode) {
            QuizMode.Binary -> binaryAuthors(quote)
            QuizMode.MultipleChoice -> multipleChoiceAuthors(quote)
        }
        return Question(quote = quote, authors = authors)
    }

    // Shows the real author or a wrong one, about half the time each
    private suspend fun binaryAuthors(quote: Quote): List<String> {
        val showRealAuthor = random.nextBoolean()
        if (showRealAuthor) return listOf(quote.author)

        val wrongAuthor = quoteRepo.randomAuthorsExcept(quote.author, 1).firstOrNull()
        if (wrongAuthor == null) return listOf(quote.author)

        return listOf(wrongAuthor)
    }

    // Real author plus 2 wrong ones, in random order
    private suspend fun multipleChoiceAuthors(quote: Quote): List<String> {
        val wrongAuthors =
            quoteRepo.randomAuthorsExcept(quote.author, WRONG_AUTHORS_IN_MULTIPLE_CHOICE)
        val authors = wrongAuthors + quote.author
        return authors.shuffled(random)
    }
}
