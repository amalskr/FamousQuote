package com.flatrocktech.famousquote.presentation.login

import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.tooling.preview.Preview
import com.flatrocktech.famousquote.R
import com.flatrocktech.famousquote.presentation.components.EmptyTabScreen
import com.flatrocktech.famousquote.presentation.theme.FamousQuoteTheme

// Placeholder until the login form is built
@Composable
fun LoginScreen(modifier: Modifier = Modifier) {
    EmptyTabScreen(
        title = stringResource(R.string.login_title),
        containerColor = MaterialTheme.colorScheme.surface,
        contentColor = MaterialTheme.colorScheme.onSurface,
        modifier = modifier,
    )
}

@Preview(showBackground = true)
@Composable
private fun LoginScreenPreview() {
    FamousQuoteTheme {
        LoginScreen()
    }
}
