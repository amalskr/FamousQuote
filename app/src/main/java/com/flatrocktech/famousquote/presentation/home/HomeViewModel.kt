package com.flatrocktech.famousquote.presentation.home

import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.ViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update

class HomeViewModel(private val savedStateHandle: SavedStateHandle) : ViewModel() {

    private val _state = MutableStateFlow(
        HomeState(selectedTab = savedStateHandle[KEY_SELECTED_TAB] ?: HomeTab.Quiz),
    )
    val state: StateFlow<HomeState> = _state.asStateFlow()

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
