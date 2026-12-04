package com.flatrocktech.famousquote.domain.usecase

import com.flatrocktech.famousquote.domain.model.DomainError
import com.flatrocktech.famousquote.domain.model.User
import com.flatrocktech.famousquote.domain.repository.AuthRepository
import io.mockk.coEvery
import io.mockk.coVerify
import io.mockk.mockk
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Test

class LoginUseCaseTest {

    private val authRepository = mockk<AuthRepository>()
    private val loginUseCase = LoginUseCase(authRepository)
    private val user = User(
        1, "candidate", "candidate@famousquote.app",
        "Quiz", "Candidate"
    )

    @Test
    fun `success returns the user`() = runTest {
        // Arrange
        coEvery {
            authRepository.login("candidate", "quiz2026")
        } returns Result.success(user)

        // Act
        val result = loginUseCase("candidate", "quiz2026")

        // Assert
        assertEquals(user, result.getOrNull())
    }

    @Test
    fun `failure returns the domain error`() = runTest {
        // Arrange
        coEvery {
            authRepository.login(
                any(),
                any()
            )
        } returns Result.failure(DomainError.WrongCredentials)

        // Act
        val result = loginUseCase("candidate", "wrong")

        // Assert
        assertEquals(DomainError.WrongCredentials, result.exceptionOrNull())
    }

    @Test
    fun `username is trimmed`() = runTest {
        // Arrange
        coEvery { authRepository.login(any(), any()) } returns Result.success(user)

        // Act
        loginUseCase("  candidate  ", "quiz2026")

        // Assert
        coVerify(exactly = 1) { authRepository.login("candidate", "quiz2026") }
    }

    @Test
    fun `password is passed as typed`() = runTest {
        // Arrange
        coEvery { authRepository.login(any(), any()) } returns Result.success(user)

        // Act
        loginUseCase("candidate", " quiz2026 ")

        // Assert
        coVerify(exactly = 1) { authRepository.login("candidate", " quiz2026 ") }
    }
}
