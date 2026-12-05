package com.flatrocktech.famousquote.presentation.quiz

import com.flatrocktech.famousquote.R
import com.flatrocktech.famousquote.domain.model.DomainError
import com.flatrocktech.famousquote.domain.repository.QuoteRepository
import io.mockk.coEvery
import io.mockk.coVerify
import io.mockk.mockk
import kotlinx.coroutines.CompletableDeferred
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.test.StandardTestDispatcher
import kotlinx.coroutines.test.resetMain
import kotlinx.coroutines.test.runTest
import kotlinx.coroutines.test.setMain
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Test

@OptIn(ExperimentalCoroutinesApi::class)
class QuizViewModelTest {

    private val dispatcher = StandardTestDispatcher()
    private val quoteRepo = mockk<QuoteRepository>()

    @Before
    fun setUp() {
        Dispatchers.setMain(dispatcher)
        coEvery { quoteRepo.syncQuotes() } returns Result.success(Unit)
        coEvery { quoteRepo.randomQuotes(any()) } returns emptyList()
    }

    @After
    fun tearDown() {
        Dispatchers.resetMain()
    }

    @Test
    fun `opening the quiz syncs quotes`() = runTest(dispatcher) {
        // Arrange
        val viewModel = QuizViewModel(quoteRepo)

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
        val viewModel = QuizViewModel(quoteRepo)
        testScheduler.runCurrent()

        // Assert
        assertTrue(viewModel.state.value.isSyncing)
    }

    @Test
    fun `failed sync stops syncing`() = runTest(dispatcher) {
        // Arrange
        coEvery { quoteRepo.syncQuotes() } returns Result.failure(DomainError.NoConnection)
        val viewModel = QuizViewModel(quoteRepo)

        // Act
        testScheduler.advanceUntilIdle()

        // Assert
        assertFalse(viewModel.state.value.isSyncing)
    }

    @Test
    fun `no connection shows the no connection error`() = runTest(dispatcher) {
        // Arrange
        coEvery { quoteRepo.syncQuotes() } returns Result.failure(DomainError.NoConnection)
        val viewModel = QuizViewModel(quoteRepo)

        // Act
        testScheduler.advanceUntilIdle()

        // Assert
        assertEquals(R.string.quiz_error_no_connection, viewModel.state.value.syncError)
    }

    @Test
    fun `server error shows the server error`() = runTest(dispatcher) {
        // Arrange
        coEvery { quoteRepo.syncQuotes() } returns Result.failure(DomainError.ServerError)
        val viewModel = QuizViewModel(quoteRepo)

        // Act
        testScheduler.advanceUntilIdle()

        // Assert
        assertEquals(R.string.quiz_error_server, viewModel.state.value.syncError)
    }

    @Test
    fun `other failures show the unknown error`() = runTest(dispatcher) {
        // Arrange
        coEvery { quoteRepo.syncQuotes() } returns Result.failure(DomainError.Unknown())
        val viewModel = QuizViewModel(quoteRepo)

        // Act
        testScheduler.advanceUntilIdle()

        // Assert
        assertEquals(R.string.quiz_error_unknown, viewModel.state.value.syncError)
    }

    @Test
    fun `successful sync shows no error`() = runTest(dispatcher) {
        // Arrange
        val viewModel = QuizViewModel(quoteRepo)

        // Act
        testScheduler.advanceUntilIdle()

        // Assert
        assertNull(viewModel.state.value.syncError)
    }

    @Test
    fun `retry syncs again`() = runTest(dispatcher) {
        // Arrange
        coEvery { quoteRepo.syncQuotes() } returns Result.failure(DomainError.NoConnection)
        val viewModel = QuizViewModel(quoteRepo)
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
        val viewModel = QuizViewModel(quoteRepo)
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
        val viewModel = QuizViewModel(quoteRepo)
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
        val viewModel = QuizViewModel(quoteRepo)
        testScheduler.runCurrent()

        // Act
        viewModel.onIntent(QuizIntent.Retry)
        viewModel.onIntent(QuizIntent.Retry)
        testScheduler.runCurrent()

        // Assert
        coVerify(exactly = 1) { quoteRepo.syncQuotes() }
    }
}
