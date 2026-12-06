package com.flatrocktech.famousquote.presentation.quiz

import android.util.Log
import androidx.lifecycle.SavedStateHandle
import com.flatrocktech.famousquote.R
import com.flatrocktech.famousquote.domain.event.AppEvent
import com.flatrocktech.famousquote.domain.event.AppEventBus
import com.flatrocktech.famousquote.domain.model.DomainError
import com.flatrocktech.famousquote.domain.model.QuizMode
import com.flatrocktech.famousquote.domain.model.Quote
import com.flatrocktech.famousquote.domain.quiz.QUIZ_SIZE
import com.flatrocktech.famousquote.domain.quiz.QuizEngine
import com.flatrocktech.famousquote.domain.repository.InMemorySettingsRepository
import com.flatrocktech.famousquote.domain.repository.QuoteRepository
import com.flatrocktech.famousquote.domain.repository.StatsRepository
import io.mockk.coEvery
import io.mockk.coVerify
import io.mockk.every
import io.mockk.mockk
import io.mockk.mockkStatic
import io.mockk.unmockkStatic
import kotlinx.coroutines.CompletableDeferred
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.test.StandardTestDispatcher
import kotlinx.coroutines.test.TestScope
import kotlinx.coroutines.test.UnconfinedTestDispatcher
import kotlinx.coroutines.test.resetMain
import kotlinx.coroutines.launch
import kotlinx.coroutines.test.runTest
import kotlinx.coroutines.test.setMain
import kotlinx.serialization.json.Json
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Test
import java.io.IOException
import kotlin.random.Random

@OptIn(ExperimentalCoroutinesApi::class)
class QuizViewModelTest {

    private val dispatcher = StandardTestDispatcher()
    private val quoteRepo = mockk<QuoteRepository>()
    private val random = mockk<Random>()
    private val statsRepo = mockk<StatsRepository>()
    private val settingsRepo = InMemorySettingsRepository()
    private val eventBus = AppEventBus()
    private val quotes = (1..QUIZ_SIZE).map { Quote(id = it, text = "Quote $it", author = "Author $it") }

    // Real quiz rules; Random always shows the real author in Binary mode, so Yes is correct
    private fun viewModel(savedState: SavedStateHandle = SavedStateHandle()) =
        QuizViewModel(quoteRepo, QuizEngine(quoteRepo, random), statsRepo, settingsRepo, eventBus, savedState)

    // Opens the quiz and waits for the first question
    private fun TestScope.openQuiz(savedState: SavedStateHandle = SavedStateHandle()): QuizViewModel {
        val viewModel = viewModel(savedState)
        testScheduler.advanceUntilIdle()
        return viewModel
    }

    @Before
    fun setUp() {
        Dispatchers.setMain(dispatcher)
        coEvery { quoteRepo.syncQuotes() } returns Result.success(Unit)
        coEvery { quoteRepo.randomQuotes(QUIZ_SIZE) } returns quotes
        every { random.nextBoolean() } returns true
        coEvery { statsRepo.recordSession(any()) } returns Unit
    }

    @After
    fun tearDown() {
        Dispatchers.resetMain()
        unmockkStatic(Log::class)
    }

    @Test
    fun `opening the quiz syncs quotes`() = runTest(dispatcher) {
        // Arrange
        val viewModel = viewModel()

        // Act
        testScheduler.advanceUntilIdle()

        // Assert
        coVerify(exactly = 1) { quoteRepo.syncQuotes() }
        assertFalse(viewModel.state.value.isSyncing)
    }

    @Test
    fun `quiz shows syncing while the sync runs`() = runTest(dispatcher) {
        // Arrange
        val sync = CompletableDeferred<Result<Unit>>()
        coEvery { quoteRepo.syncQuotes() } coAnswers { sync.await() }

        // Act
        val viewModel = viewModel()
        testScheduler.runCurrent()

        // Assert
        assertTrue(viewModel.state.value.isSyncing)
    }

    @Test
    fun `failed sync stops syncing`() = runTest(dispatcher) {
        // Arrange
        coEvery { quoteRepo.syncQuotes() } returns Result.failure(DomainError.NoConnection)
        val viewModel = viewModel()

        // Act
        testScheduler.advanceUntilIdle()

        // Assert
        assertFalse(viewModel.state.value.isSyncing)
    }

    @Test
    fun `no connection shows the no connection error`() = runTest(dispatcher) {
        // Arrange
        coEvery { quoteRepo.syncQuotes() } returns Result.failure(DomainError.NoConnection)
        val viewModel = viewModel()

        // Act
        testScheduler.advanceUntilIdle()

        // Assert
        assertEquals(R.string.quiz_error_no_connection, viewModel.state.value.syncError)
    }

    @Test
    fun `server error shows the server error`() = runTest(dispatcher) {
        // Arrange
        coEvery { quoteRepo.syncQuotes() } returns Result.failure(DomainError.ServerError)
        val viewModel = viewModel()

        // Act
        testScheduler.advanceUntilIdle()

        // Assert
        assertEquals(R.string.quiz_error_server, viewModel.state.value.syncError)
    }

    @Test
    fun `other failures show the unknown error`() = runTest(dispatcher) {
        // Arrange
        coEvery { quoteRepo.syncQuotes() } returns Result.failure(DomainError.Unknown())
        val viewModel = viewModel()

        // Act
        testScheduler.advanceUntilIdle()

        // Assert
        assertEquals(R.string.quiz_error_unknown, viewModel.state.value.syncError)
    }

    @Test
    fun `successful sync shows no error`() = runTest(dispatcher) {
        // Arrange
        val viewModel = viewModel()

        // Act
        testScheduler.advanceUntilIdle()

        // Assert
        assertNull(viewModel.state.value.syncError)
    }

    @Test
    fun `retry syncs again`() = runTest(dispatcher) {
        // Arrange
        coEvery { quoteRepo.syncQuotes() } returns Result.failure(DomainError.NoConnection)
        val viewModel = viewModel()
        testScheduler.advanceUntilIdle()

        // Act
        viewModel.onIntent(QuizIntent.Retry)
        testScheduler.advanceUntilIdle()

        // Assert
        coVerify(exactly = 2) { quoteRepo.syncQuotes() }
    }

    @Test
    fun `retry clears the error while syncing`() = runTest(dispatcher) {
        // Arrange
        coEvery { quoteRepo.syncQuotes() } returns Result.failure(DomainError.NoConnection)
        val viewModel = viewModel()
        testScheduler.advanceUntilIdle()
        coEvery { quoteRepo.syncQuotes() } coAnswers { CompletableDeferred<Result<Unit>>().await() }

        // Act
        viewModel.onIntent(QuizIntent.Retry)
        testScheduler.runCurrent()

        // Assert
        assertNull(viewModel.state.value.syncError)
        assertTrue(viewModel.state.value.isSyncing)
    }

    @Test
    fun `retry that succeeds clears the error`() = runTest(dispatcher) {
        // Arrange
        coEvery { quoteRepo.syncQuotes() } returns Result.failure(DomainError.NoConnection)
        val viewModel = viewModel()
        testScheduler.advanceUntilIdle()
        coEvery { quoteRepo.syncQuotes() } returns Result.success(Unit)

        // Act
        viewModel.onIntent(QuizIntent.Retry)
        testScheduler.advanceUntilIdle()

        // Assert
        assertNull(viewModel.state.value.syncError)
        assertFalse(viewModel.state.value.isSyncing)
    }

    @Test
    fun `repeated retry taps while syncing start one sync`() = runTest(dispatcher) {
        // Arrange
        coEvery { quoteRepo.syncQuotes() } coAnswers { CompletableDeferred<Result<Unit>>().await() }
        val viewModel = viewModel()
        testScheduler.runCurrent()

        // Act
        viewModel.onIntent(QuizIntent.Retry)
        viewModel.onIntent(QuizIntent.Retry)
        testScheduler.runCurrent()

        // Assert
        coVerify(exactly = 1) { quoteRepo.syncQuotes() }
    }

    @Test
    fun `successful sync starts a session at the first question`() = runTest(dispatcher) {
        // Arrange
        val viewModel = viewModel()

        // Act
        testScheduler.advanceUntilIdle()

        // Assert
        val session = viewModel.state.value.session
        assertEquals(quotes, session?.questions?.map { it.quote })
        assertEquals(0, session?.currentIndex)
    }

    @Test
    fun `failed sync starts no session`() = runTest(dispatcher) {
        // Arrange
        coEvery { quoteRepo.syncQuotes() } returns Result.failure(DomainError.NoConnection)
        val viewModel = viewModel()

        // Act
        testScheduler.advanceUntilIdle()

        // Assert
        assertNull(viewModel.state.value.session)
    }

    @Test
    fun `correct binary answer opens the correct dialog`() = runTest(dispatcher) {
        // Arrange
        val viewModel = openQuiz()

        // Act
        viewModel.onIntent(QuizIntent.AnswerBinary(isYes = true))

        // Assert
        assertEquals(true, viewModel.state.value.lastAnswerCorrect)
    }

    @Test
    fun `wrong binary answer opens the wrong dialog`() = runTest(dispatcher) {
        // Arrange
        val viewModel = openQuiz()

        // Act
        viewModel.onIntent(QuizIntent.AnswerBinary(isYes = false))

        // Assert
        assertEquals(false, viewModel.state.value.lastAnswerCorrect)
    }

    @Test
    fun `multiple choice answer with the real author opens the correct dialog`() = runTest(dispatcher) {
        // Arrange
        val viewModel = openQuiz()

        // Act
        viewModel.onIntent(QuizIntent.AnswerMultipleChoice(author = "Author 1"))

        // Assert
        assertEquals(true, viewModel.state.value.lastAnswerCorrect)
    }

    @Test
    fun `second tap while the dialog is open is ignored`() = runTest(dispatcher) {
        // Arrange
        val viewModel = openQuiz()
        viewModel.onIntent(QuizIntent.AnswerBinary(isYes = true))

        // Act
        viewModel.onIntent(QuizIntent.AnswerBinary(isYes = false))

        // Assert
        assertEquals(true, viewModel.state.value.lastAnswerCorrect)
    }

    @Test
    fun `second multiple choice tap is ignored while dialog is open`() = runTest(dispatcher) {
        // Arrange
        val viewModel = openQuiz()
        viewModel.onIntent(QuizIntent.AnswerMultipleChoice(author = "Author 1"))

        // Act
        viewModel.onIntent(QuizIntent.AnswerMultipleChoice(author = "Author 2"))

        // Assert
        assertEquals(true, viewModel.state.value.lastAnswerCorrect)
    }

    @Test
    fun `double OK tap does not skip a question`() = runTest(dispatcher) {
        // Arrange
        val viewModel = openQuiz()
        viewModel.onIntent(QuizIntent.AnswerBinary(isYes = true))
        viewModel.onIntent(QuizIntent.NextQuestion)

        // Act
        viewModel.onIntent(QuizIntent.NextQuestion)

        // Assert
        val session = viewModel.state.value.session
        assertEquals(1, session?.currentIndex)
        assertEquals(1, session?.score)
    }

    @Test
    fun `OK after a correct answer adds a point and shows the next question`() = runTest(dispatcher) {
        // Arrange
        val viewModel = openQuiz()
        viewModel.onIntent(QuizIntent.AnswerBinary(isYes = true))

        // Act
        viewModel.onIntent(QuizIntent.NextQuestion)

        // Assert
        val state = viewModel.state.value
        assertEquals(1, state.session?.currentIndex)
        assertEquals(1, state.session?.score)
        assertNull(state.lastAnswerCorrect)
    }

    @Test
    fun `OK without an answer does nothing`() = runTest(dispatcher) {
        // Arrange
        val viewModel = openQuiz()

        // Act
        viewModel.onIntent(QuizIntent.NextQuestion)

        // Assert
        assertEquals(0, viewModel.state.value.session?.currentIndex)
    }

    @Test
    fun `session finishes after 10 answers`() = runTest(dispatcher) {
        // Arrange
        val viewModel = openQuiz()
        val answerAndOk = {
            viewModel.onIntent(QuizIntent.AnswerBinary(isYes = true))
            viewModel.onIntent(QuizIntent.NextQuestion)
        }
        repeat(QUIZ_SIZE - 1) { answerAndOk() }

        // Act
        answerAndOk()

        // Assert
        val session = viewModel.state.value.session
        assertEquals(true, session?.isFinished)
        assertEquals(QUIZ_SIZE, session?.score)
    }

    @Test
    fun `start again begins a new session`() = runTest(dispatcher) {
        // Arrange
        val viewModel = openQuiz()
        viewModel.onIntent(QuizIntent.AnswerBinary(isYes = true))
        viewModel.onIntent(QuizIntent.NextQuestion)

        // Act
        viewModel.onIntent(QuizIntent.StartAgain)
        testScheduler.advanceUntilIdle()

        // Assert
        val session = viewModel.state.value.session
        assertEquals(0, session?.currentIndex)
        assertEquals(0, session?.score)
        coVerify(exactly = 2) { quoteRepo.randomQuotes(QUIZ_SIZE) }
    }

    @Test
    fun `quiz restored after process death shows the same question and score`() = runTest(dispatcher) {
        // Arrange
        val savedState = SavedStateHandle()
        val before = openQuiz(savedState)
        before.onIntent(QuizIntent.AnswerBinary(isYes = true))
        before.onIntent(QuizIntent.NextQuestion)

        // Act
        val restored = openQuiz(savedState)

        // Assert
        assertEquals(before.state.value.session, restored.state.value.session)
    }

    @Test
    fun `quiz restored after process death reopens the answer dialog`() = runTest(dispatcher) {
        // Arrange
        val savedState = SavedStateHandle()
        val before = openQuiz(savedState)
        before.onIntent(QuizIntent.AnswerBinary(isYes = false))

        // Act
        val restored = openQuiz(savedState)

        // Assert
        assertEquals(false, restored.state.value.lastAnswerCorrect)
    }

    @Test
    fun `quiz restored after process death does not start a new session`() = runTest(dispatcher) {
        // Arrange
        val savedState = SavedStateHandle()
        openQuiz(savedState)

        // Act
        openQuiz(savedState)

        // Assert
        coVerify(exactly = 1) { quoteRepo.syncQuotes() }
        coVerify(exactly = 1) { quoteRepo.randomQuotes(QUIZ_SIZE) }
    }

    @Test
    fun `quiz restored after process death on the results screen stays finished`() = runTest(dispatcher) {
        // Arrange
        val savedState = SavedStateHandle()
        val before = openQuiz(savedState)
        repeat(QUIZ_SIZE) {
            before.onIntent(QuizIntent.AnswerBinary(isYes = true))
            before.onIntent(QuizIntent.NextQuestion)
        }

        // Act
        val restored = openQuiz(savedState)

        // Assert
        val session = restored.state.value.session
        assertEquals(true, session?.isFinished)
        assertEquals(QUIZ_SIZE, session?.score)
    }

    @Test
    fun `OK on the restored dialog shows the next question`() = runTest(dispatcher) {
        // Arrange
        val savedState = SavedStateHandle()
        openQuiz(savedState).onIntent(QuizIntent.AnswerBinary(isYes = true))
        val restored = openQuiz(savedState)

        // Act
        restored.onIntent(QuizIntent.NextQuestion)

        // Assert
        val state = restored.state.value
        assertEquals(1, state.session?.currentIndex)
        assertEquals(1, state.session?.score)
        assertNull(state.lastAnswerCorrect)
    }

    // Answers every question with Yes and taps OK, so all 10 are correct
    private fun TestScope.playWholeQuiz(viewModel: QuizViewModel) {
        repeat(QUIZ_SIZE) {
            viewModel.onIntent(QuizIntent.AnswerBinary(isYes = true))
            viewModel.onIntent(QuizIntent.NextQuestion)
        }
        testScheduler.advanceUntilIdle()
    }

    @Test
    fun `finishing the quiz saves the session with its score`() = runTest(dispatcher) {
        // Arrange
        val viewModel = openQuiz()

        // Act
        playWholeQuiz(viewModel)

        // Assert
        coVerify(exactly = 1) { statsRepo.recordSession(QUIZ_SIZE) }
    }

    @Test
    fun `stats are not saved before OK on the last question`() = runTest(dispatcher) {
        // Arrange
        val viewModel = openQuiz()
        repeat(QUIZ_SIZE - 1) {
            viewModel.onIntent(QuizIntent.AnswerBinary(isYes = true))
            viewModel.onIntent(QuizIntent.NextQuestion)
        }

        // Act
        viewModel.onIntent(QuizIntent.AnswerBinary(isYes = true))
        testScheduler.advanceUntilIdle()

        // Assert
        coVerify(exactly = 0) { statsRepo.recordSession(any()) }
    }

    @Test
    fun `double OK on the last question saves the session once`() = runTest(dispatcher) {
        // Arrange
        val viewModel = openQuiz()
        repeat(QUIZ_SIZE - 1) {
            viewModel.onIntent(QuizIntent.AnswerBinary(isYes = true))
            viewModel.onIntent(QuizIntent.NextQuestion)
        }
        viewModel.onIntent(QuizIntent.AnswerBinary(isYes = true))

        // Act
        viewModel.onIntent(QuizIntent.NextQuestion)
        viewModel.onIntent(QuizIntent.NextQuestion)
        testScheduler.advanceUntilIdle()

        // Assert
        coVerify(exactly = 1) { statsRepo.recordSession(any()) }
    }

    @Test
    fun `restored finished quiz does not save the session again`() = runTest(dispatcher) {
        // Arrange
        val savedState = SavedStateHandle()
        playWholeQuiz(openQuiz(savedState))

        // Act
        openQuiz(savedState)

        // Assert
        coVerify(exactly = 1) { statsRepo.recordSession(any()) }
    }

    // Collects every app event sent while the test runs
    private fun TestScope.collectEvents(): List<AppEvent> {
        val events = mutableListOf<AppEvent>()
        backgroundScope.launch(UnconfinedTestDispatcher(testScheduler)) { eventBus.events.collect { events += it } }
        return events
    }

    @Test
    fun `finishing the quiz emits QuizCompleted once`() = runTest(dispatcher) {
        // Arrange
        val viewModel = openQuiz()
        val events = collectEvents()

        // Act
        playWholeQuiz(viewModel)

        // Assert
        assertEquals(listOf(AppEvent.QuizCompleted), events)
    }

    @Test
    fun `QuizCompleted is not emitted before OK on the last question`() = runTest(dispatcher) {
        // Arrange
        val viewModel = openQuiz()
        val events = collectEvents()
        repeat(QUIZ_SIZE - 1) {
            viewModel.onIntent(QuizIntent.AnswerBinary(isYes = true))
            viewModel.onIntent(QuizIntent.NextQuestion)
        }

        // Act
        viewModel.onIntent(QuizIntent.AnswerBinary(isYes = true))
        testScheduler.advanceUntilIdle()

        // Assert
        assertTrue(events.isEmpty())
    }

    @Test
    fun `double OK on the last question emits QuizCompleted once`() = runTest(dispatcher) {
        // Arrange
        val viewModel = openQuiz()
        val events = collectEvents()
        repeat(QUIZ_SIZE - 1) {
            viewModel.onIntent(QuizIntent.AnswerBinary(isYes = true))
            viewModel.onIntent(QuizIntent.NextQuestion)
        }
        viewModel.onIntent(QuizIntent.AnswerBinary(isYes = true))

        // Act
        viewModel.onIntent(QuizIntent.NextQuestion)
        viewModel.onIntent(QuizIntent.NextQuestion)
        testScheduler.advanceUntilIdle()

        // Assert
        assertEquals(listOf(AppEvent.QuizCompleted), events)
    }

    @Test
    fun `restored finished quiz does not emit QuizCompleted again`() = runTest(dispatcher) {
        // Arrange
        val savedState = SavedStateHandle()
        playWholeQuiz(openQuiz(savedState))
        val events = collectEvents()

        // Act
        openQuiz(savedState)

        // Assert
        assertTrue(events.isEmpty())
    }

    @Test
    fun `QuizCompleted is emitted even when saving stats fails`() = runTest(dispatcher) {
        // Arrange
        coEvery { statsRepo.recordSession(any()) } throws IOException("disk full")
        mockkStatic(Log::class)
        every { Log.w(any(), any<String>(), any()) } returns 0
        val viewModel = openQuiz()
        val events = collectEvents()

        // Act
        playWholeQuiz(viewModel)

        // Assert
        assertEquals(listOf(AppEvent.QuizCompleted), events)
        assertEquals(true, viewModel.state.value.session?.isFinished)
    }

    // Quiz with one answered question and the answer dialog open
    private fun TestScope.quizInProgress(savedState: SavedStateHandle = SavedStateHandle()): QuizViewModel {
        val viewModel = openQuiz(savedState)
        viewModel.onIntent(QuizIntent.AnswerBinary(isYes = true))
        viewModel.onIntent(QuizIntent.NextQuestion)
        viewModel.onIntent(QuizIntent.AnswerBinary(isYes = true))
        return viewModel
    }

    @Test
    fun `logout discards quiz progress`() = runTest(dispatcher) {
        // Arrange
        val viewModel = quizInProgress()

        // Act
        eventBus.emit(AppEvent.Logout)
        testScheduler.advanceUntilIdle()

        // Assert
        assertEquals(QuizState(), viewModel.state.value)
    }

    @Test
    fun `logout removes the saved quiz`() = runTest(dispatcher) {
        // Arrange
        val savedState = SavedStateHandle()
        quizInProgress(savedState)

        // Act
        eventBus.emit(AppEvent.Logout)
        testScheduler.advanceUntilIdle()

        // Assert
        assertFalse(savedState.contains("quiz"))
    }

    @Test
    fun `session expired discards quiz progress`() = runTest(dispatcher) {
        // Arrange
        val viewModel = quizInProgress()

        // Act
        eventBus.emit(AppEvent.SessionExpired)
        testScheduler.advanceUntilIdle()

        // Assert
        assertEquals(QuizState(), viewModel.state.value)
    }

    @Test
    fun `new quiz starts clean after a logout discard`() = runTest(dispatcher) {
        // Arrange
        val viewModel = quizInProgress()
        eventBus.emit(AppEvent.Logout)
        testScheduler.advanceUntilIdle()

        // Act
        viewModel.onIntent(QuizIntent.Retry)
        testScheduler.advanceUntilIdle()

        // Assert
        val state = viewModel.state.value
        assertEquals(0, state.session?.currentIndex)
        assertEquals(0, state.session?.score)
        assertNull(state.lastAnswerCorrect)
    }

    @Test
    fun `quiz restarted starts a new session at the first question`() = runTest(dispatcher) {
        // Arrange
        val viewModel = quizInProgress()

        // Act
        eventBus.emit(AppEvent.QuizRestarted)
        testScheduler.advanceUntilIdle()

        // Assert
        val session = viewModel.state.value.session
        assertEquals(0, session?.currentIndex)
        assertEquals(0, session?.score)
        coVerify(exactly = 2) { quoteRepo.randomQuotes(QUIZ_SIZE) }
    }

    @Test
    fun `quiz restarted closes the open answer dialog`() = runTest(dispatcher) {
        // Arrange
        val viewModel = quizInProgress()

        // Act
        eventBus.emit(AppEvent.QuizRestarted)
        testScheduler.advanceUntilIdle()

        // Assert
        assertNull(viewModel.state.value.lastAnswerCorrect)
    }

    @Test
    fun `quiz restarted saves the new session`() = runTest(dispatcher) {
        // Arrange
        val savedState = SavedStateHandle()
        quizInProgress(savedState)

        // Act
        eventBus.emit(AppEvent.QuizRestarted)
        testScheduler.advanceUntilIdle()

        // Assert
        val saved = Json.decodeFromString<SavedQuiz>(savedState.get<String>("quiz")!!)
        assertEquals(0, saved.currentIndex)
        assertEquals(0, saved.score)
        assertNull(saved.lastAnswerCorrect)
    }

    @Test
    fun `quiz restarted while syncing starts one session`() = runTest(dispatcher) {
        // Arrange
        val sync = CompletableDeferred<Result<Unit>>()
        coEvery { quoteRepo.syncQuotes() } coAnswers { sync.await() }
        viewModel()
        testScheduler.runCurrent()
        eventBus.emit(AppEvent.QuizRestarted)
        testScheduler.runCurrent()

        // Act
        sync.complete(Result.success(Unit))
        testScheduler.advanceUntilIdle()

        // Assert
        coVerify(exactly = 1) { quoteRepo.randomQuotes(QUIZ_SIZE) }
    }

    @Test
    fun `quiz restarted after a failed sync starts no session`() = runTest(dispatcher) {
        // Arrange
        coEvery { quoteRepo.syncQuotes() } returns Result.failure(DomainError.NoConnection)
        val viewModel = openQuiz()

        // Act
        eventBus.emit(AppEvent.QuizRestarted)
        testScheduler.advanceUntilIdle()

        // Assert
        assertNull(viewModel.state.value.session)
        assertEquals(R.string.quiz_error_no_connection, viewModel.state.value.syncError)
    }

    // Multiple choice questions: two wrong authors, shuffle keeps the order
    private fun allowMultipleChoice() {
        coEvery { quoteRepo.randomAuthorsExcept(any(), 2) } returns listOf("Wrong 1", "Wrong 2")
        every { random.nextInt(any()) } returns 0
    }

    @Test
    fun `new session uses the saved mode`() = runTest(dispatcher) {
        // Arrange
        allowMultipleChoice()
        settingsRepo.setQuizMode(QuizMode.MultipleChoice)
        val viewModel = viewModel()

        // Act
        testScheduler.advanceUntilIdle()

        // Assert
        assertEquals(QuizMode.MultipleChoice, viewModel.state.value.session?.mode)
    }

    @Test
    fun `quiz restarted uses the newly saved mode`() = runTest(dispatcher) {
        // Arrange
        allowMultipleChoice()
        val viewModel = quizInProgress()
        settingsRepo.setQuizMode(QuizMode.MultipleChoice)

        // Act
        eventBus.emit(AppEvent.QuizRestarted)
        testScheduler.advanceUntilIdle()

        // Assert
        assertEquals(QuizMode.MultipleChoice, viewModel.state.value.session?.mode)
    }
}
