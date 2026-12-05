package com.flatrocktech.famousquote.presentation.quiz

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Button
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.flatrocktech.famousquote.R
import com.flatrocktech.famousquote.domain.model.Question
import com.flatrocktech.famousquote.domain.model.QuizMode
import com.flatrocktech.famousquote.presentation.components.EmptyTabScreen
import com.flatrocktech.famousquote.presentation.theme.FamousQuoteTheme
import org.koin.compose.viewmodel.koinViewModel

@Composable
fun QuizScreen(modifier: Modifier = Modifier, quizVm: QuizViewModel = koinViewModel()) {
    val state by quizVm.state.collectAsStateWithLifecycle()
    QuizContent(state = state, onIntent = quizVm::onIntent, modifier = modifier)
}

@Composable
private fun QuizContent(state: QuizState, onIntent: (QuizIntent) -> Unit, modifier: Modifier = Modifier) {
    val session = state.session
    val question = session?.currentQuestion
    val lastAnswerCorrect = state.lastAnswerCorrect

    when {
        state.isSyncing -> Box(modifier = modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
            CircularProgressIndicator()
        }
        state.syncError != null -> SyncError(
            message = state.syncError,
            onRetry = { onIntent(QuizIntent.Retry) },
            modifier = modifier,
        )
        session != null && session.isFinished -> QuizResults(
            score = session.score,
            total = session.questions.size,
            onStartAgain = { onIntent(QuizIntent.StartAgain) },
            modifier = modifier,
        )
        session != null && question != null -> QuestionForMode(
            mode = session.mode,
            question = question,
            number = session.currentIndex + 1,
            total = session.questions.size,
            onIntent = onIntent,
            modifier = modifier,
        )
        else -> EmptyTabScreen(
            title = stringResource(R.string.tab_quiz),
            containerColor = MaterialTheme.colorScheme.primaryContainer,
            contentColor = MaterialTheme.colorScheme.onPrimaryContainer,
            modifier = modifier,
        )
    }

    if (lastAnswerCorrect != null && question != null) {
        AnswerDialog(
            isCorrect = lastAnswerCorrect,
            realAuthor = question.quote.author,
            onOk = { onIntent(QuizIntent.NextQuestion) },
        )
    }
}

// Picks the screen by the session's mode, not the Settings mode
@Composable
private fun QuestionForMode(
    mode: QuizMode,
    question: Question,
    number: Int,
    total: Int,
    onIntent: (QuizIntent) -> Unit,
    modifier: Modifier = Modifier,
) {
    when (mode) {
        QuizMode.Binary -> BinaryQuestion(
            question = question,
            number = number,
            total = total,
            onAnswer = { isYes -> onIntent(QuizIntent.AnswerBinary(isYes)) },
            modifier = modifier,
        )
        QuizMode.MultipleChoice -> MultipleChoiceQuestion(
            question = question,
            number = number,
            total = total,
            onAnswer = { author -> onIntent(QuizIntent.AnswerMultipleChoice(author)) },
            modifier = modifier,
        )
    }
}

// Scrolls so the message and Retry stay reachable in landscape
@Composable
private fun SyncError(message: Int, onRetry: () -> Unit, modifier: Modifier = Modifier) {
    Column(
        modifier = modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(24.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(16.dp, Alignment.CenterVertically),
    ) {
        Text(
            text = stringResource(message),
            color = MaterialTheme.colorScheme.error,
            textAlign = TextAlign.Center,
            modifier = Modifier.widthIn(max = 480.dp),
        )
        Button(onClick = onRetry) {
            Text(stringResource(R.string.quiz_retry))
        }
    }
}

@Preview(showBackground = true)
@Composable
private fun QuizContentPreview() {
    FamousQuoteTheme {
        QuizContent(state = QuizState(), onIntent = {})
    }
}

@Preview(showBackground = true)
@Composable
private fun QuizContentSyncingPreview() {
    FamousQuoteTheme {
        QuizContent(state = QuizState(isSyncing = true), onIntent = {})
    }
}

@Preview(showBackground = true)
@Composable
private fun QuizContentErrorPreview() {
    FamousQuoteTheme {
        QuizContent(state = QuizState(syncError = R.string.quiz_error_no_connection), onIntent = {})
    }
}
