package com.flatrocktech.famousquote.presentation.profile

import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.tooling.preview.Preview
import com.flatrocktech.famousquote.R
import com.flatrocktech.famousquote.presentation.components.EmptyTabScreen
import com.flatrocktech.famousquote.presentation.theme.FamousQuoteTheme

@Composable
fun ProfileScreen(modifier: Modifier = Modifier) {
    EmptyTabScreen(
        title = stringResource(R.string.tab_profile),
        containerColor = MaterialTheme.colorScheme.tertiaryContainer,
        contentColor = MaterialTheme.colorScheme.onTertiaryContainer,
        modifier = modifier,
    )
}

@Preview(showBackground = true)
@Composable
private fun ProfileScreenPreview() {
    FamousQuoteTheme {
        ProfileScreen()
    }
}
