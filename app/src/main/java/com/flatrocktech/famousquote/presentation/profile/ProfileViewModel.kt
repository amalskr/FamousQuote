package com.flatrocktech.famousquote.presentation.profile

import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.flatrocktech.famousquote.domain.event.AppEvent
import com.flatrocktech.famousquote.domain.event.AppEventBus
import com.flatrocktech.famousquote.domain.repository.AuthRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

class ProfileViewModel(
    private val authRepo: AuthRepository,
    private val eventBus: AppEventBus,
    private val savedState: SavedStateHandle,
) : ViewModel() {

    // An open logout dialog survives process death
    private val _state = MutableStateFlow(
        ProfileState(showLogoutDialog = savedState[KEY_LOGOUT_DIALOG] ?: false),
    )
    val state: StateFlow<ProfileState> = _state.asStateFlow()

    fun onIntent(intent: ProfileIntent) {
        when (intent) {
            is ProfileIntent.LogoutClicked -> setLogoutDialog(true)
            is ProfileIntent.LogoutDismissed -> setLogoutDialog(false)
            is ProfileIntent.LogoutConfirmed -> logout()
        }
    }

    private fun setLogoutDialog(isShow: Boolean) {
        savedState[KEY_LOGOUT_DIALOG] = isShow
        _state.update { it.copy(showLogoutDialog = isShow) }
    }

    // Ends the session once, then tells the app; navigation back to Login listens for Logout
    private fun logout() {
        if (_state.value.isLoggingOut) return

        setLogoutDialog(false)
        _state.update { it.copy(isLoggingOut = true) }

        viewModelScope.launch {
            authRepo.logout()
            eventBus.emit(AppEvent.Logout)
        }
    }

    private companion object {
        const val KEY_LOGOUT_DIALOG = "logout_dialog"
    }
}
