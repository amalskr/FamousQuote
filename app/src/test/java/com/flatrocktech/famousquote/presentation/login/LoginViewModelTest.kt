package com.flatrocktech.famousquote.presentation.login

import com.flatrocktech.famousquote.domain.model.User
import com.flatrocktech.famousquote.domain.repository.AuthRepository
import io.mockk.coEvery
import io.mockk.coVerify
import io.mockk.mockk
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.test.StandardTestDispatcher
import kotlinx.coroutines.test.advanceUntilIdle
import kotlinx.coroutines.test.resetMain
import kotlinx.coroutines.test.runTest
import kotlinx.coroutines.test.setMain
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Test

@OptIn(ExperimentalCoroutinesApi::class)
class LoginViewModelTest {

    private val dispatcher = StandardTestDispatcher()
    private val authRepo = mockk<AuthRepository>()
    private val viewModel = LoginViewModel(authRepo)
    private val user = User(id = 1, username = "candidate", email = "c@quiz.com", firstName = "Can", lastName = "Didate")

    @Before
    fun setUp() {
        Dispatchers.setMain(dispatcher)
        coEvery { authRepo.login(any(), any()) } returns Result.success(user)
    }

    @After
    fun tearDown() {
        Dispatchers.resetMain()
    }

    @Test
    fun `errors are hidden by default`() {
        // Arrange
        val state = viewModel.state.value

        // Act
        val anyError = state.showUsernameError || state.showPasswordError

        // Assert
        assertFalse(anyError)
    }

    @Test
    fun `typing username updates it`() {
        // Arrange
        val username = "candidate"

        // Act
        viewModel.onIntent(LoginIntent.UsernameChanged(username))

        // Assert
        assertEquals(username, viewModel.state.value.username)
    }

    @Test
    fun `typing password updates it`() {
        // Arrange
        val password = "quiz2026"

        // Act
        viewModel.onIntent(LoginIntent.PasswordChanged(password))

        // Assert
        assertEquals(password, viewModel.state.value.password)
    }

    @Test
    fun `submit with empty fields shows both errors`() {
        // Arrange
        val state = viewModel.state.value

        // Act
        viewModel.onIntent(LoginIntent.Submit)

        // Assert
        assertEquals(state.copy(showUsernameError = true, showPasswordError = true), viewModel.state.value)
    }

    @Test
    fun `submit with only username shows password error`() {
        // Arrange
        viewModel.onIntent(LoginIntent.UsernameChanged("candidate"))

        // Act
        viewModel.onIntent(LoginIntent.Submit)

        // Assert
        assertFalse(viewModel.state.value.showUsernameError)
        assertTrue(viewModel.state.value.showPasswordError)
    }

    @Test
    fun `submit with blank username shows username error`() {
        // Arrange
        viewModel.onIntent(LoginIntent.UsernameChanged("   "))
        viewModel.onIntent(LoginIntent.PasswordChanged("quiz2026"))

        // Act
        viewModel.onIntent(LoginIntent.Submit)

        // Assert
        assertTrue(viewModel.state.value.showUsernameError)
        assertFalse(viewModel.state.value.showPasswordError)
    }

    @Test
    fun `submit with both fields shows no errors`() {
        // Arrange
        viewModel.onIntent(LoginIntent.UsernameChanged("candidate"))
        viewModel.onIntent(LoginIntent.PasswordChanged("quiz2026"))

        // Act
        viewModel.onIntent(LoginIntent.Submit)

        // Assert
        assertFalse(viewModel.state.value.showUsernameError)
        assertFalse(viewModel.state.value.showPasswordError)
    }

    @Test
    fun `editing username hides only its error`() {
        // Arrange
        viewModel.onIntent(LoginIntent.Submit)

        // Act
        viewModel.onIntent(LoginIntent.UsernameChanged("c"))

        // Assert
        assertFalse(viewModel.state.value.showUsernameError)
        assertTrue(viewModel.state.value.showPasswordError)
    }

    @Test
    fun `editing password hides only its error`() {
        // Arrange
        viewModel.onIntent(LoginIntent.Submit)

        // Act
        viewModel.onIntent(LoginIntent.PasswordChanged("q"))

        // Assert
        assertTrue(viewModel.state.value.showUsernameError)
        assertFalse(viewModel.state.value.showPasswordError)
    }

    @Test
    fun `submit with both fields calls login with typed values`() = runTest(dispatcher) {
        // Arrange
        viewModel.onIntent(LoginIntent.UsernameChanged("candidate"))
        viewModel.onIntent(LoginIntent.PasswordChanged("quiz2026"))

        // Act
        viewModel.onIntent(LoginIntent.Submit)
        advanceUntilIdle()

        // Assert
        coVerify(exactly = 1) { authRepo.login("candidate", "quiz2026") }
    }

    @Test
    fun `submit with an empty field does not call login`() = runTest(dispatcher) {
        // Arrange
        viewModel.onIntent(LoginIntent.UsernameChanged("candidate"))

        // Act
        viewModel.onIntent(LoginIntent.Submit)
        advanceUntilIdle()

        // Assert
        coVerify(exactly = 0) { authRepo.login(any(), any()) }
    }

    @Test
    fun `successful login sends LoggedIn effect`() = runTest(dispatcher) {
        // Arrange
        viewModel.onIntent(LoginIntent.UsernameChanged("candidate"))
        viewModel.onIntent(LoginIntent.PasswordChanged("quiz2026"))

        // Act
        viewModel.onIntent(LoginIntent.Submit)
        advanceUntilIdle()

        // Assert
        assertEquals(LoginEffect.LoggedIn, viewModel.effect.first())
    }
}
