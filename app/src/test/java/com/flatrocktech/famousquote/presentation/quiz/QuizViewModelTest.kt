package com.flatrocktech.famousquote.presentation.quiz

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
import org.junit.Assert.assertFalse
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
}
