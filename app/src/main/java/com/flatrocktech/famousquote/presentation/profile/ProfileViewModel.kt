package com.flatrocktech.famousquote.presentation.profile

import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.flatrocktech.famousquote.R
import com.flatrocktech.famousquote.domain.event.AppEvent
import com.flatrocktech.famousquote.domain.event.AppEventBus
import com.flatrocktech.famousquote.domain.model.DomainError
import com.flatrocktech.famousquote.domain.repository.AuthRepository
import com.flatrocktech.famousquote.domain.repository.ProfileRepository
import com.flatrocktech.famousquote.domain.repository.StatsRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

class ProfileViewModel(
    private val authRepo: AuthRepository,
    private val profileRepo: ProfileRepository,
    private val statsRepo: StatsRepository,
    private val eventBus: AppEventBus,
    private val savedState: SavedStateHandle,
) : ViewModel() {

    // An open logout dialog survives process death
    private val _state = MutableStateFlow(
        ProfileState(showLogoutDialog = savedState[KEY_LOGOUT_DIALOG] ?: false),
    )
    val state: StateFlow<ProfileState> = _state.asStateFlow()

    init {
        loadProfile()
        observeStats()
    }

    fun onIntent(intent: ProfileIntent) {
        when (intent) {
            is ProfileIntent.Retry -> loadProfile()
            is ProfileIntent.LogoutClicked -> setLogoutDialog(true)
            is ProfileIntent.LogoutDismissed -> setLogoutDialog(false)
            is ProfileIntent.LogoutConfirmed -> logout()
        }
    }

    // Fetches the user once at a time; a failure shows an error and keeps any user already shown
    private fun loadProfile() {
        if (_state.value.isLoading) return

        _state.update { it.copy(isLoading = true, error = null) }

        viewModelScope.launch {
            profileRepo.getProfile()
                .onSuccess { user -> _state.update { it.copy(user = user, isLoading = false) } }
                .onFailure { error -> _state.update { it.copy(error = error.toMessage(), isLoading = false) } }
        }
    }

    // Stats are local, so they show even when the profile can't load; a finished quiz updates them live
    private fun observeStats() {
        viewModelScope.launch {
            statsRepo.stats().collect { stats -> _state.update { it.copy(stats = stats) } }
        }
    }

    private fun Throwable.toMessage(): Int = when (this) {
        DomainError.NoConnection -> R.string.profile_error_no_connection
        DomainError.ServerError -> R.string.profile_error_server
        else -> R.string.profile_error_unknown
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
