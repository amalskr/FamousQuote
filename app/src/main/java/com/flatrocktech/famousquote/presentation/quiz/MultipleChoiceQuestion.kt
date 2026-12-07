package com.flatrocktech.famousquote.presentation.quiz

import android.content.res.Configuration
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.flatrocktech.famousquote.R
import com.flatrocktech.famousquote.domain.model.Question
import com.flatrocktech.famousquote.domain.model.Quote
import com.flatrocktech.famousquote.presentation.theme.FamousQuoteTheme

// Quote with one button per author; scrolls in landscape
@Composable
fun MultipleChoiceQuestion(
    question: Question,
    number: Int,
    total: Int,
    onAnswer: (String) -> Unit,
    modifier: Modifier = Modifier,
) {
    Column(
        modifier = modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(24.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
    ) {
        Column(modifier = Modifier.widthIn(max = 600.dp)) {
            QuestionHeader(quote = question.quote, number = number, total = total)
            Spacer(Modifier.height(32.dp))
            Text(
                text = stringResource(R.string.quiz_multiple_choice_question),
                style = MaterialTheme.typography.titleMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
            Spacer(Modifier.height(12.dp))
            Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                question.authors.forEachIndexed { index, author ->
                    AnswerOption(letter = 'A' + index, author = author, onClick = { onAnswer(author) })
                }
            }
        }
    }
}

@Composable
private fun AnswerOption(letter: Char, author: String, onClick: () -> Unit) {
    Surface(
        onClick = onClick,
        shape = MaterialTheme.shapes.large,
        color = MaterialTheme.colorScheme.surfaceContainerLow,
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
        modifier = Modifier.fillMaxWidth(),
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 16.dp, vertical = 12.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Box(
                modifier = Modifier
                    .size(40.dp)
                    .background(MaterialTheme.colorScheme.primaryContainer, MaterialTheme.shapes.medium),
                contentAlignment = Alignment.Center,
            ) {
                Text(
                    text = letter.toString(),
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.onPrimaryContainer,
                )
            }
            Spacer(Modifier.size(16.dp))
            Text(
                text = author,
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.SemiBold,
            )
        }
    }
}

private val previewQuestion = Question(
    quote = Quote(id = 1, text = "Not all those who wander are lost.", author = "J.R.R. Tolkien"),
    authors = listOf("Socrates", "J.R.R. Tolkien", "Virgil"),
)

@Preview(showBackground = true)
@Composable
private fun MultipleChoiceQuestionPreview() {
    FamousQuoteTheme {
        MultipleChoiceQuestion(question = previewQuestion, number = 3, total = 10, onAnswer = {})
    }
}

@Preview(showBackground = true, uiMode = Configuration.UI_MODE_NIGHT_YES)
@Composable
private fun MultipleChoiceQuestionDarkPreview() {
    FamousQuoteTheme {
        MultipleChoiceQuestion(question = previewQuestion, number = 3, total = 10, onAnswer = {})
    }
}

@Preview(showBackground = true, widthDp = 800, heightDp = 360)
@Composable
private fun MultipleChoiceQuestionLandscapePreview() {
    FamousQuoteTheme {
        MultipleChoiceQuestion(question = previewQuestion, number = 3, total = 10, onAnswer = {})
    }
}
