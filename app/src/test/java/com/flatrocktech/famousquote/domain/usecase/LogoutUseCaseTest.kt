package com.flatrocktech.famousquote.domain.usecase

import com.flatrocktech.famousquote.domain.repository.AuthRepository
import io.mockk.coEvery
import io.mockk.coVerify
import io.mockk.mockk
import kotlinx.coroutines.test.runTest
import org.junit.Test

class LogoutUseCaseTest {

    private val authRepository = mockk<AuthRepository>()
    private val logoutUseCase = LogoutUseCase(authRepository)

    @Test
    fun `logout clears the session in the repository`() = runTest {
        // Arrange
        coEvery { authRepository.logout() } returns Unit

        // Act
        logoutUseCase()

        // Assert
        coVerify(exactly = 1) { authRepository.logout() }
    }
}
