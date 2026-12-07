package com.flatrocktech.famousquote.presentation.quiz

import android.content.res.Configuration
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.BasicAlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.luminance
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.text.buildAnnotatedString
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.withStyle
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.flatrocktech.famousquote.R
import com.flatrocktech.famousquote.presentation.theme.FamousQuoteTheme
import com.flatrocktech.famousquote.presentation.theme.SuccessContainerDark
import com.flatrocktech.famousquote.presentation.theme.SuccessContainerLight
import com.flatrocktech.famousquote.presentation.theme.SuccessDark
import com.flatrocktech.famousquote.presentation.theme.SuccessLight

// Tells the user if the answer was right; only OK closes it
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AnswerDialog(isCorrect: Boolean, realAuthor: String, onOk: () -> Unit) {
    val colors = answerColors(isCorrect)

    BasicAlertDialog(onDismissRequest = {}) {
        Surface(
            shape = MaterialTheme.shapes.extraLarge,
            color = MaterialTheme.colorScheme.surfaceContainerHigh,
        ) {
            Column(
                modifier = Modifier.padding(24.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(8.dp),
            ) {
                Box(
                    modifier = Modifier
                        .size(72.dp)
                        .background(colors.container, CircleShape),
                    contentAlignment = Alignment.Center,
                ) {
                    Icon(
                        painter = painterResource(if (isCorrect) R.drawable.ic_check else R.drawable.ic_close),
                        contentDescription = null,
                        tint = colors.accent,
                        modifier = Modifier.size(40.dp),
                    )
                }
                Spacer(Modifier.height(8.dp))
                Text(
                    text = stringResource(if (isCorrect) R.string.answer_correct else R.string.answer_wrong),
                    style = MaterialTheme.typography.headlineSmall,
                    fontWeight = FontWeight.Bold,
                    color = colors.accent,
                    textAlign = TextAlign.Center,
                )
                Text(
                    text = buildAnnotatedString {
                        append(stringResource(R.string.answer_right_author))
                        append(" ")
                        withStyle(SpanStyle(fontWeight = FontWeight.Bold)) { append(realAuthor) }
                    },
                    style = MaterialTheme.typography.bodyLarge,
                    textAlign = TextAlign.Center,
                )
                Spacer(Modifier.height(16.dp))
                Button(
                    onClick = onOk,
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(56.dp),
                ) {
                    Text(stringResource(R.string.ok), style = MaterialTheme.typography.titleMedium)
                }
            }
        }
    }
}

private class AnswerColors(val accent: Color, val container: Color)

// Green for correct, theme error red for wrong; green has light and dark tones
@Composable
private fun answerColors(isCorrect: Boolean): AnswerColors {
    val scheme = MaterialTheme.colorScheme
    if (!isCorrect) return AnswerColors(accent = scheme.error, container = scheme.errorContainer)

    val isDark = scheme.surface.luminance() < 0.5f
    return if (isDark) {
        AnswerColors(accent = SuccessDark, container = SuccessContainerDark)
    } else {
        AnswerColors(accent = SuccessLight, container = SuccessContainerLight)
    }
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

@Preview(uiMode = Configuration.UI_MODE_NIGHT_YES)
@Composable
private fun AnswerDialogCorrectDarkPreview() {
    FamousQuoteTheme {
        AnswerDialog(isCorrect = true, realAuthor = "J.R.R. Tolkien", onOk = {})
    }
}
