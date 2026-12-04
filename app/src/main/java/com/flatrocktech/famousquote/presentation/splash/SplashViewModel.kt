package com.flatrocktech.famousquote.presentation.splash

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

class SplashViewModel : ViewModel() {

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
            val isLoggedIn = false // Replaced by the real token check in Auth
            _state.update { it.copy(isChecking = false, isLoggedIn = isLoggedIn) }
        }
    }
}
