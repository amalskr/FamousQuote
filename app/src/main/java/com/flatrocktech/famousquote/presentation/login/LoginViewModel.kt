package com.flatrocktech.famousquote.presentation.login

import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.flatrocktech.famousquote.R
import com.flatrocktech.famousquote.domain.model.DomainError
import com.flatrocktech.famousquote.domain.repository.AuthRepository
import kotlinx.coroutines.channels.Channel
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.receiveAsFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.flow.updateAndGet
import kotlinx.coroutines.launch

class LoginViewModel(
    private val authRepo: AuthRepository,
    private val savedState: SavedStateHandle,
) : ViewModel() {

    // Username survives process death; password is never written to saved state
    private val _state = MutableStateFlow(
        LoginState(username = savedState[KEY_USERNAME] ?: ""),
    )
    val state: StateFlow<LoginState> = _state.asStateFlow()

    private val _effect = Channel<LoginEffect>(Channel.BUFFERED)
    val effect: Flow<LoginEffect> = _effect.receiveAsFlow()

    fun onIntent(intent: LoginIntent) {
        when (intent) {
            is LoginIntent.UsernameChanged -> {
                savedState[KEY_USERNAME] = intent.value
                _state.update { it.copy(username = intent.value, showUsernameError = false) }
            }

            is LoginIntent.PasswordChanged ->
                _state.update { it.copy(password = intent.value, showPasswordError = false) }

            is LoginIntent.Submit -> submit()
        }
    }

    // Both fields must be filled; each empty field shows its own error, then login runs once
    private fun submit() {
        if (_state.value.isLoading) return

        val current = _state.updateAndGet {
            it.copy(
                showUsernameError = it.username.isBlank(),
                showPasswordError = it.password.isEmpty(),
            )
        }
        if (current.showUsernameError || current.showPasswordError) return

        _state.update { it.copy(isLoading = true) }

        viewModelScope.launch {
            authRepo.login(current.username.trim(), current.password)
                .onSuccess { _effect.send(LoginEffect.LoggedIn) }
                .onFailure { _effect.send(LoginEffect.ShowError(it.toMessage())) }

            _state.update { it.copy(isLoading = false) }
        }
    }

    private fun Throwable.toMessage(): Int = when (this) {
        DomainError.NoConnection -> R.string.login_error_no_connection
        DomainError.WrongCredentials -> R.string.login_error_wrong_credentials
        DomainError.ServerError -> R.string.login_error_server
        else -> R.string.login_error_unknown
    }

    private companion object {
        const val KEY_USERNAME = "username"
    }
}
