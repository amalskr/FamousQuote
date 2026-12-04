package com.flatrocktech.famousquote.presentation.settings

import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.tooling.preview.Preview
import com.flatrocktech.famousquote.R
import com.flatrocktech.famousquote.presentation.components.EmptyTabScreen
import com.flatrocktech.famousquote.presentation.theme.FamousQuoteTheme

@Composable
fun SettingsScreen(modifier: Modifier = Modifier) {
    EmptyTabScreen(
        title = stringResource(R.string.tab_settings),
        containerColor = MaterialTheme.colorScheme.secondaryContainer,
        contentColor = MaterialTheme.colorScheme.onSecondaryContainer,
        modifier = modifier,
    )
}

@Preview(showBackground = true)
@Composable
private fun SettingsScreenPreview() {
    FamousQuoteTheme {
        SettingsScreen()
    }
}
