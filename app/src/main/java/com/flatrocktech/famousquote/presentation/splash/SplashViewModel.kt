package com.flatrocktech.famousquote.presentation.splash

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.flatrocktech.famousquote.domain.repository.AuthRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

class SplashViewModel(private val authRepo: AuthRepository) : ViewModel() {

    private val _state = MutableStateFlow(SplashState())
    val state: StateFlow<SplashState> = _state.asStateFlow()

    init {
        onIntent(SplashIntent.CheckSession)
    }

    fun onIntent(intent: SplashIntent) {
        when (intent) {
            SplashIntent.CheckSession -> checkSession()
        }
    }

    // The splash stays on screen while isChecking is true
    private fun checkSession() {
        viewModelScope.launch {
            val loggedIn = authRepo.isLoggedIn()
            _state.update { it.copy(isChecking = false, isLoggedIn = loggedIn) }
        }
    }
}
