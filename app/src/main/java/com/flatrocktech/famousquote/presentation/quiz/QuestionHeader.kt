package com.flatrocktech.famousquote.presentation.quiz

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.flatrocktech.famousquote.R
import com.flatrocktech.famousquote.domain.model.Quote
import com.flatrocktech.famousquote.presentation.theme.FamousQuoteTheme

// Progress and quote shown at the top of every question
@Composable
fun QuestionHeader(quote: Quote, number: Int, total: Int, modifier: Modifier = Modifier) {
    Column(modifier = modifier, verticalArrangement = Arrangement.spacedBy(24.dp)) {
        Text(
            text = stringResource(R.string.quiz_progress, number, total),
            style = MaterialTheme.typography.labelLarge,
            color = MaterialTheme.colorScheme.primary,
        )
        Text(
            text = stringResource(R.string.quiz_quote, quote.text),
            style = MaterialTheme.typography.headlineSmall,
        )
    }
}

@Preview(showBackground = true)
@Composable
private fun QuestionHeaderPreview() {
    FamousQuoteTheme {
        QuestionHeader(
            quote = Quote(id = 1, text = "Not all those who wander are lost.", author = "J.R.R. Tolkien"),
            number = 3,
            total = 10,
        )
    }
}
