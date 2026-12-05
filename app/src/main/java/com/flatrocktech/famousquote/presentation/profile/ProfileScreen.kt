package com.flatrocktech.famousquote.presentation.profile

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.flatrocktech.famousquote.R
import com.flatrocktech.famousquote.presentation.theme.FamousQuoteTheme
import org.koin.compose.viewmodel.koinViewModel

@Composable
fun ProfileScreen(modifier: Modifier = Modifier, profileVm: ProfileViewModel = koinViewModel()) {
    val state by profileVm.state.collectAsStateWithLifecycle()
    ProfileContent(state = state, onIntent = profileVm::onIntent, modifier = modifier)
}

@Composable
private fun ProfileContent(state: ProfileState, onIntent: (ProfileIntent) -> Unit, modifier: Modifier = Modifier) {
    Column(
        modifier = modifier
            .fillMaxSize()
            .padding(24.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(24.dp, Alignment.CenterVertically),
    ) {
        Text(
            text = stringResource(R.string.tab_profile),
            style = MaterialTheme.typography.headlineMedium,
        )
        OutlinedButton(
            onClick = { onIntent(ProfileIntent.LogoutClicked) },
            enabled = !state.isLoggingOut,
        ) {
            if (state.isLoggingOut) {
                CircularProgressIndicator(modifier = Modifier.size(20.dp), strokeWidth = 2.dp)
            } else {
                Text(stringResource(R.string.profile_logout))
            }
        }
    }

    if (state.showLogoutDialog) {
        LogoutDialog(onIntent = onIntent)
    }
}

@Composable
private fun LogoutDialog(onIntent: (ProfileIntent) -> Unit) {
    AlertDialog(
        onDismissRequest = { onIntent(ProfileIntent.LogoutDismissed) },
        title = { Text(stringResource(R.string.profile_logout_title)) },
        text = { Text(stringResource(R.string.profile_logout_message)) },
        confirmButton = {
            TextButton(onClick = { onIntent(ProfileIntent.LogoutConfirmed) }) {
                Text(stringResource(R.string.profile_logout))
            }
        },
        dismissButton = {
            TextButton(onClick = { onIntent(ProfileIntent.LogoutDismissed) }) {
                Text(stringResource(R.string.profile_logout_cancel))
            }
        },
    )
}

@Preview(showBackground = true)
@Composable
private fun ProfileContentPreview() {
    FamousQuoteTheme {
        ProfileContent(state = ProfileState(), onIntent = {})
    }
}

@Preview(showBackground = true)
@Composable
private fun ProfileContentDialogPreview() {
    FamousQuoteTheme {
        ProfileContent(state = ProfileState(showLogoutDialog = true), onIntent = {})
    }
}
