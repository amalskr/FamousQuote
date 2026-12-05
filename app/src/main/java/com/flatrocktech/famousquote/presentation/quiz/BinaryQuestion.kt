package com.flatrocktech.famousquote.presentation.quiz

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Button
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.flatrocktech.famousquote.R
import com.flatrocktech.famousquote.domain.model.Question
import com.flatrocktech.famousquote.domain.model.Quote
import com.flatrocktech.famousquote.presentation.theme.FamousQuoteTheme

// Quote with one author and Yes/No; scrolls in landscape
@Composable
fun BinaryQuestion(
    question: Question,
    number: Int,
    total: Int,
    onAnswer: (Boolean) -> Unit,
    modifier: Modifier = Modifier,
) {
    Column(
        modifier = modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(24.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(24.dp, Alignment.CenterVertically),
    ) {
        Column(
            modifier = Modifier.widthIn(max = 600.dp),
            verticalArrangement = Arrangement.spacedBy(24.dp),
        ) {
            Text(
                text = stringResource(R.string.quiz_progress, number, total),
                style = MaterialTheme.typography.labelLarge,
                color = MaterialTheme.colorScheme.primary,
            )
            Text(
                text = stringResource(R.string.quiz_quote, question.quote.text),
                style = MaterialTheme.typography.headlineSmall,
            )
            Text(
                text = stringResource(R.string.quiz_binary_question, question.authors.first()),
                style = MaterialTheme.typography.titleMedium,
            )
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(16.dp),
            ) {
                Button(onClick = { onAnswer(true) }, modifier = Modifier.weight(1f)) {
                    Text(stringResource(R.string.quiz_yes))
                }
                OutlinedButton(onClick = { onAnswer(false) }, modifier = Modifier.weight(1f)) {
                    Text(stringResource(R.string.quiz_no))
                }
            }
        }
    }
}

private val previewQuestion = Question(
    quote = Quote(id = 1, text = "Not all those who wander are lost.", author = "J.R.R. Tolkien"),
    authors = listOf("J.R.R. Tolkien"),
)

@Preview(showBackground = true)
@Composable
private fun BinaryQuestionPreview() {
    FamousQuoteTheme {
        BinaryQuestion(question = previewQuestion, number = 3, total = 10, onAnswer = {})
    }
}

@Preview(showBackground = true, widthDp = 800, heightDp = 360)
@Composable
private fun BinaryQuestionLandscapePreview() {
    FamousQuoteTheme {
        BinaryQuestion(question = previewQuestion, number = 3, total = 10, onAnswer = {})
    }
}
