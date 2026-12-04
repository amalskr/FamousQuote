package com.flatrocktech.famousquote.presentation.login

import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class LoginViewModelTest {

    private val viewModel = LoginViewModel()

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
}
