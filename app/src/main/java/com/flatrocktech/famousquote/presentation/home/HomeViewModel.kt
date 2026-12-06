package com.flatrocktech.famousquote.presentation.home

import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.flatrocktech.famousquote.domain.event.AppEvent
import com.flatrocktech.famousquote.domain.event.AppEventBus
import kotlinx.coroutines.channels.Channel
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.receiveAsFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

class HomeViewModel(
    private val savedStateHandle: SavedStateHandle,
    private val eventBus: AppEventBus,
) : ViewModel() {

    private val _state = MutableStateFlow(
        HomeState(selectedTab = savedStateHandle[KEY_SELECTED_TAB] ?: HomeTab.Quiz),
    )
    val state: StateFlow<HomeState> = _state.asStateFlow()

    private val _effect = Channel<HomeEffect>(Channel.BUFFERED)
    val effect: Flow<HomeEffect> = _effect.receiveAsFlow()

    // Home holds every tab, so the snackbar shows on whichever tab is open.
    // Each restart is delivered once: not again after rotation or a tab change
    init {
        viewModelScope.launch {
            eventBus.events.collect { event ->
                if (event == AppEvent.QuizRestarted) _effect.send(HomeEffect.ShowQuizRestarted)
            }
        }
    }

    fun onIntent(intent: HomeIntent) {
        when (intent) {
            is HomeIntent.SelectTab -> selectTab(intent.tab)
        }
    }

    // Selected tab is kept in SavedStateHandle so it survives process death
    private fun selectTab(tab: HomeTab) {
        savedStateHandle[KEY_SELECTED_TAB] = tab
        _state.update { it.copy(selectedTab = tab) }
    }

    private companion object {
        const val KEY_SELECTED_TAB = "selected_tab"
    }
}
