package com.flatrocktech.famousquote.presentation.quiz

import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.tooling.preview.Preview
import com.flatrocktech.famousquote.R
import com.flatrocktech.famousquote.presentation.theme.FamousQuoteTheme

// Tells the user if the answer was right; only OK closes it
@Composable
fun AnswerDialog(isCorrect: Boolean, realAuthor: String, onOk: () -> Unit) {
    val message = if (isCorrect) R.string.answer_correct else R.string.answer_wrong

    AlertDialog(
        onDismissRequest = {},
        text = { Text(stringResource(message, realAuthor)) },
        confirmButton = {
            TextButton(onClick = onOk) {
                Text(stringResource(R.string.ok))
            }
        },
    )
}

@Preview
@Composable
private fun AnswerDialogCorrectPreview() {
    FamousQuoteTheme {
        AnswerDialog(isCorrect = true, realAuthor = "J.R.R. Tolkien", onOk = {})
    }
}

@Preview
@Composable
private fun AnswerDialogWrongPreview() {
    FamousQuoteTheme {
        AnswerDialog(isCorrect = false, realAuthor = "J.R.R. Tolkien", onOk = {})
    }
}
