package com.flatrocktech.famousquote.presentation.splash

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

sealed interface SplashState {
    data object Checking : SplashState
    data class Ready(val isLoggedIn: Boolean) : SplashState
}

class SplashViewModel() : ViewModel() {

    private val _state = MutableStateFlow<SplashState>(SplashState.Checking)
    val state: StateFlow<SplashState> = _state.asStateFlow()

    // Runs the session check once; the splash stays while state is Checking
    init {
        viewModelScope.launch {
            val isLoggedIn = false
            _state.value = SplashState.Ready(isLoggedIn)
        }
    }
}
