package com.flatrocktech.famousquote.presentation.login

import androidx.lifecycle.ViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update

class LoginViewModel : ViewModel() {

    private val _state = MutableStateFlow(LoginState())
    val state: StateFlow<LoginState> = _state.asStateFlow()

    fun onIntent(intent: LoginIntent) {
        when (intent) {
            is LoginIntent.UsernameChanged ->
                _state.update { it.copy(username = intent.value, showUsernameError = false) }
            is LoginIntent.PasswordChanged ->
                _state.update { it.copy(password = intent.value, showPasswordError = false) }
            is LoginIntent.Submit -> submit()
        }
    }

    // Both fields must be filled; each empty field shows its own error
    private fun submit() {
        _state.update {
            it.copy(
                showUsernameError = it.username.isBlank(),
                showPasswordError = it.password.isEmpty(),
            )
        }
    }
}
