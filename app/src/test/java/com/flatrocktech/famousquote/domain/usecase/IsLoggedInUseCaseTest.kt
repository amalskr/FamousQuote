package com.flatrocktech.famousquote.domain.usecase

import com.flatrocktech.famousquote.domain.repository.AuthRepository
import io.mockk.coEvery
import io.mockk.mockk
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class IsLoggedInUseCaseTest {

    private val authRepository = mockk<AuthRepository>()
    private val isLoggedIn = IsLoggedInUseCase(authRepository)

    @Test
    fun `saved session means logged in`() = runTest {
        // Arrange
        coEvery { authRepository.isLoggedIn() } returns true

        // Act
        val loggedIn = isLoggedIn()

        // Assert
        assertTrue(loggedIn)
    }

    @Test
    fun `no saved session means logged out`() = runTest {
        // Arrange
        coEvery { authRepository.isLoggedIn() } returns false

        // Act
        val loggedIn = isLoggedIn()

        // Assert
        assertFalse(loggedIn)
    }
}
