package com.flatrocktech.famousquote.presentation.quiz

import com.flatrocktech.famousquote.domain.model.Question
import com.flatrocktech.famousquote.domain.model.QuizMode
import com.flatrocktech.famousquote.domain.model.QuizSession
import com.flatrocktech.famousquote.domain.model.Quote
import kotlinx.serialization.Serializable

// Quiz progress and open dialog, saved as JSON so they survive process death
@Serializable
data class SavedQuiz(
    val questions: List<SavedQuestion>,
    val mode: QuizMode,
    val currentIndex: Int,
    val score: Int,
    val lastAnswerCorrect: Boolean?,
)

@Serializable
data class SavedQuestion(
    val quoteId: Int,
    val text: String,
    val author: String,
    val authors: List<String>,
)

fun QuizSession.toSaved(lastAnswerCorrect: Boolean?): SavedQuiz = SavedQuiz(
    questions = questions.map { it.toSaved() },
    mode = mode,
    currentIndex = currentIndex,
    score = score,
    lastAnswerCorrect = lastAnswerCorrect,
)

fun SavedQuiz.toSession(): QuizSession = QuizSession(
    questions = questions.map { it.toQuestion() },
    mode = mode,
    currentIndex = currentIndex,
    score = score,
)

private fun Question.toSaved(): SavedQuestion = SavedQuestion(
    quoteId = quote.id,
    text = quote.text,
    author = quote.author,
    authors = authors,
)

private fun SavedQuestion.toQuestion(): Question = Question(
    quote = Quote(id = quoteId, text = text, author = author),
    authors = authors,
)
