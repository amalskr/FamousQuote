package com.flatrocktech.famousquote.presentation.quiz

import android.content.res.Configuration
import androidx.annotation.DrawableRes
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.RowScope
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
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
    ) {
        Column(
            modifier = Modifier.widthIn(max = 600.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
        ) {
            QuestionHeader(quote = question.quote, number = number, total = total)
            Spacer(Modifier.height(32.dp))
            Text(
                text = stringResource(R.string.quiz_binary_is_it_by),
                style = MaterialTheme.typography.bodyLarge,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
            Spacer(Modifier.height(8.dp))
            Text(
                text = stringResource(R.string.quiz_binary_author, question.authors.first()),
                style = MaterialTheme.typography.headlineSmall,
                fontWeight = FontWeight.Bold,
                textAlign = TextAlign.Center,
            )
            Spacer(Modifier.height(24.dp))
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(16.dp),
            ) {
                Button(
                    onClick = { onAnswer(true) },
                    contentPadding = ButtonDefaults.ButtonWithIconContentPadding,
                    modifier = Modifier
                        .weight(1f)
                        .height(56.dp),
                ) {
                    AnswerLabel(icon = R.drawable.ic_check, text = stringResource(R.string.quiz_yes))
                }
                OutlinedButton(
                    onClick = { onAnswer(false) },
                    contentPadding = ButtonDefaults.ButtonWithIconContentPadding,
                    modifier = Modifier
                        .weight(1f)
                        .height(56.dp),
                ) {
                    AnswerLabel(icon = R.drawable.ic_close, text = stringResource(R.string.quiz_no))
                }
            }
        }
    }
}

@Composable
private fun RowScope.AnswerLabel(@DrawableRes icon: Int, text: String) {
    Icon(painter = painterResource(icon), contentDescription = null, modifier = Modifier.size(ButtonDefaults.IconSize))
    Spacer(Modifier.size(ButtonDefaults.IconSpacing))
    Text(text, style = MaterialTheme.typography.titleMedium)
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

@Preview(showBackground = true, uiMode = Configuration.UI_MODE_NIGHT_YES)
@Composable
private fun BinaryQuestionDarkPreview() {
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
