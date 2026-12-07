package com.flatrocktech.famousquote.presentation.splash

import com.flatrocktech.famousquote.domain.repository.AuthRepository
import io.mockk.coEvery
import io.mockk.mockk
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.test.StandardTestDispatcher
import kotlinx.coroutines.test.advanceUntilIdle
import kotlinx.coroutines.test.resetMain
import kotlinx.coroutines.test.runTest
import kotlinx.coroutines.test.setMain
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Test

@OptIn(ExperimentalCoroutinesApi::class)
class SplashViewModelTest {

    private val dispatcher = StandardTestDispatcher()
    private val authRepo = mockk<AuthRepository>()

    @Before
    fun setUp() {
        Dispatchers.setMain(dispatcher)
    }

    @After
    fun tearDown() {
        Dispatchers.resetMain()
    }

    @Test
    fun `splash keeps checking until the session check ends`() = runTest(dispatcher) {
        // Arrange
        coEvery { authRepo.isLoggedIn() } returns true

        // Act
        val viewModel = SplashViewModel(authRepo)

        // Assert
        assertTrue(viewModel.state.value.isChecking)
    }

    @Test
    fun `saved session routes to Home`() = runTest(dispatcher) {
        // Arrange
        coEvery { authRepo.isLoggedIn() } returns true

        // Act
        val viewModel = SplashViewModel(authRepo)
        advanceUntilIdle()

        // Assert
        assertEquals(SplashState(isChecking = false, isLoggedIn = true), viewModel.state.value)
    }

    @Test
    fun `no saved session routes to Login`() = runTest(dispatcher) {
        // Arrange
        coEvery { authRepo.isLoggedIn() } returns false

        // Act
        val viewModel = SplashViewModel(authRepo)
        advanceUntilIdle()

        // Assert
        assertEquals(SplashState(isChecking = false, isLoggedIn = false), viewModel.state.value)
    }
}
