package com.flatrocktech.famousquote.presentation.profile

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedCard
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.flatrocktech.famousquote.R
import com.flatrocktech.famousquote.domain.model.QuizStats
import com.flatrocktech.famousquote.domain.model.User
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
            .verticalScroll(rememberScrollState())
            .padding(24.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(24.dp, Alignment.CenterVertically),
    ) {
        Text(
            text = stringResource(R.string.tab_profile),
            style = MaterialTheme.typography.headlineMedium,
        )
        state.user?.let { UserDetails(user = it) }
        QuizStatsCard(stats = state.stats)
        if (state.isLoading) {
            CircularProgressIndicator()
        }
        state.error?.let { error ->
            ProfileError(message = error, onRetry = { onIntent(ProfileIntent.Retry) })
        }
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
private fun UserDetails(user: User) {
    OutlinedCard(modifier = Modifier.widthIn(max = 480.dp).fillMaxWidth()) {
        Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
            ProfileField(label = stringResource(R.string.profile_username), value = user.username)
            HorizontalDivider()
            ProfileField(label = stringResource(R.string.profile_email), value = user.email)
            HorizontalDivider()
            ProfileField(label = stringResource(R.string.profile_first_name), value = user.firstName)
            HorizontalDivider()
            ProfileField(label = stringResource(R.string.profile_last_name), value = user.lastName)
        }
    }
}

@Composable
private fun QuizStatsCard(stats: QuizStats) {
    OutlinedCard(modifier = Modifier.widthIn(max = 480.dp).fillMaxWidth()) {
        Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
            Text(text = stringResource(R.string.profile_stats_title), style = MaterialTheme.typography.titleMedium)
            ProfileField(label = stringResource(R.string.profile_sessions_played), value = stats.sessionsPlayed.toString())
            HorizontalDivider()
            ProfileField(label = stringResource(R.string.profile_best_score), value = stats.bestScore.toString())
        }
    }
}

@Composable
private fun ProfileField(label: String, value: String) {
    Column {
        Text(
            text = label,
            style = MaterialTheme.typography.labelMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
        )
        Text(text = value, style = MaterialTheme.typography.bodyLarge)
    }
}

@Composable
private fun ProfileError(message: Int, onRetry: () -> Unit) {
    Column(
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(12.dp),
    ) {
        Text(
            text = stringResource(message),
            color = MaterialTheme.colorScheme.error,
            textAlign = TextAlign.Center,
        )
        Button(onClick = onRetry) {
            Text(stringResource(R.string.profile_retry))
        }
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

private val previewUser = User(1, "candidate", "candidate@famousquote.app", "Quiz", "Candidate")

@Preview(showBackground = true)
@Composable
private fun ProfileContentLoadingPreview() {
    FamousQuoteTheme {
        ProfileContent(state = ProfileState(isLoading = true), onIntent = {})
    }
}

@Preview(showBackground = true)
@Composable
private fun ProfileContentLoadedPreview() {
    FamousQuoteTheme {
        ProfileContent(
            state = ProfileState(user = previewUser, stats = QuizStats(sessionsPlayed = 4, bestScore = 9)),
            onIntent = {},
        )
    }
}

@Preview(showBackground = true)
@Composable
private fun ProfileContentErrorPreview() {
    FamousQuoteTheme {
        ProfileContent(state = ProfileState(error = R.string.profile_error_no_connection), onIntent = {})
    }
}

@Preview(showBackground = true)
@Composable
private fun ProfileContentDialogPreview() {
    FamousQuoteTheme {
        ProfileContent(state = ProfileState(showLogoutDialog = true), onIntent = {})
    }
}
