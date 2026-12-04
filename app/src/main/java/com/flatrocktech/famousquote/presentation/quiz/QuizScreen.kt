package com.flatrocktech.famousquote.presentation.quiz

import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.tooling.preview.Preview
import com.flatrocktech.famousquote.R
import com.flatrocktech.famousquote.presentation.components.EmptyTabScreen
import com.flatrocktech.famousquote.presentation.theme.FamousQuoteTheme

@Composable
fun QuizScreen(modifier: Modifier = Modifier) {
    EmptyTabScreen(
        title = stringResource(R.string.tab_quiz),
        containerColor = MaterialTheme.colorScheme.primaryContainer,
        contentColor = MaterialTheme.colorScheme.onPrimaryContainer,
        modifier = modifier,
    )
}

@Preview(showBackground = true)
@Composable
private fun QuizScreenPreview() {
    FamousQuoteTheme {
        QuizScreen()
    }
}
