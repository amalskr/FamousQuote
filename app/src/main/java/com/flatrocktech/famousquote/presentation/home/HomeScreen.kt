package com.flatrocktech.famousquote.presentation.home

import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Icon
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveableStateHolder
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.tooling.preview.Preview
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.flatrocktech.famousquote.R
import com.flatrocktech.famousquote.presentation.profile.ProfileScreen
import com.flatrocktech.famousquote.presentation.quiz.QuizScreen
import com.flatrocktech.famousquote.presentation.settings.SettingsScreen
import com.flatrocktech.famousquote.presentation.theme.FamousQuoteTheme
import org.koin.compose.viewmodel.koinViewModel

@Composable
fun HomeScreen(homeVm: HomeViewModel = koinViewModel()) {
    val state by homeVm.state.collectAsStateWithLifecycle()
    val snackbarHostState = remember { SnackbarHostState() }
    val quizRestartedMessage = stringResource(R.string.home_quiz_restarted)

    LaunchedEffect(homeVm) {
        homeVm.effect.collect { effect ->
            when (effect) {
                HomeEffect.ShowQuizRestarted -> snackbarHostState.showSnackbar(quizRestartedMessage)
            }
        }
    }

    HomeContent(state = state, onIntent = homeVm::onIntent, snackbarHostState = snackbarHostState)
}

// Bottom bar with one screen per tab; each tab keeps its own saved UI state
@Composable
private fun HomeContent(
    state: HomeState,
    onIntent: (HomeIntent) -> Unit,
    snackbarHostState: SnackbarHostState = remember { SnackbarHostState() },
) {
    val tabStateHolder = rememberSaveableStateHolder()

    Scaffold(
        modifier = Modifier.fillMaxSize(),
        snackbarHost = { SnackbarHost(snackbarHostState) },
        bottomBar = {
            NavigationBar {
                HomeTab.entries.forEach { tab ->
                    NavigationBarItem(
                        selected = tab == state.selectedTab,
                        onClick = { onIntent(HomeIntent.SelectTab(tab)) },
                        icon = { Icon(painterResource(tab.icon), contentDescription = null) },
                        label = { Text(stringResource(tab.label)) },
                    )
                }
            }
        },
    ) { innerPadding ->
        val tabModifier = Modifier.padding(innerPadding)
        tabStateHolder.SaveableStateProvider(state.selectedTab.name) {
            when (state.selectedTab) {
                HomeTab.Quiz -> QuizScreen(tabModifier)
                HomeTab.Settings -> SettingsScreen(tabModifier)
                HomeTab.Profile -> ProfileScreen(tabModifier)
            }
        }
    }
}

@Preview(showBackground = true)
@Composable
private fun HomeContentPreview() {
    FamousQuoteTheme {
        HomeContent(state = HomeState(), onIntent = {})
    }
}
