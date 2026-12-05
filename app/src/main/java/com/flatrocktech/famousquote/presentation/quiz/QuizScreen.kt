package com.flatrocktech.famousquote.presentation.quiz

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.tooling.preview.Preview
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.flatrocktech.famousquote.R
import com.flatrocktech.famousquote.presentation.components.EmptyTabScreen
import com.flatrocktech.famousquote.presentation.theme.FamousQuoteTheme
import org.koin.compose.viewmodel.koinViewModel

@Composable
fun QuizScreen(modifier: Modifier = Modifier, quizVm: QuizViewModel = koinViewModel()) {
    val state by quizVm.state.collectAsStateWithLifecycle()
    QuizContent(state = state, modifier = modifier)
}

@Composable
private fun QuizContent(state: QuizState, modifier: Modifier = Modifier) {
    if (state.isSyncing) {
        Box(modifier = modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
            CircularProgressIndicator()
        }
    } else {
        EmptyTabScreen(
            title = stringResource(R.string.tab_quiz),
            containerColor = MaterialTheme.colorScheme.primaryContainer,
            contentColor = MaterialTheme.colorScheme.onPrimaryContainer,
            modifier = modifier,
        )
    }
}

@Preview(showBackground = true)
@Composable
private fun QuizContentPreview() {
    FamousQuoteTheme {
        QuizContent(state = QuizState())
    }
}

@Preview(showBackground = true)
@Composable
private fun QuizContentSyncingPreview() {
    FamousQuoteTheme {
        QuizContent(state = QuizState(isSyncing = true))
    }
}
