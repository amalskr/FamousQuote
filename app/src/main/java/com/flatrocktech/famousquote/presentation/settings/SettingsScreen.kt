package com.flatrocktech.famousquote.presentation.settings

import androidx.annotation.StringRes
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedCard
import androidx.compose.material3.SegmentedButton
import androidx.compose.material3.SegmentedButtonDefaults
import androidx.compose.material3.SingleChoiceSegmentedButtonRow
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.flatrocktech.famousquote.R
import com.flatrocktech.famousquote.domain.model.QuizMode
import com.flatrocktech.famousquote.presentation.debug.DebugCard
import com.flatrocktech.famousquote.presentation.theme.FamousQuoteTheme
import org.koin.compose.viewmodel.koinViewModel

@Composable
fun SettingsScreen(modifier: Modifier = Modifier, settingsVm: SettingsViewModel = koinViewModel()) {
    val state by settingsVm.state.collectAsStateWithLifecycle()
    SettingsContent(state = state, onIntent = settingsVm::onIntent, modifier = modifier)
}

@Composable
private fun SettingsContent(state: SettingsState, onIntent: (SettingsIntent) -> Unit, modifier: Modifier = Modifier) {
    Column(
        modifier = modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(24.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(24.dp, Alignment.CenterVertically),
    ) {
        Text(
            text = stringResource(R.string.tab_settings),
            style = MaterialTheme.typography.headlineMedium,
        )
        QuizModeCard(mode = state.mode, onSelect = { onIntent(SettingsIntent.SelectMode(it)) })
        DebugCard(modifier = Modifier.widthIn(max = 480.dp).fillMaxWidth()) // debug builds only
    }
}

// Binary / Multiple choice switch with a short hint for the selected mode
@Composable
private fun QuizModeCard(mode: QuizMode, onSelect: (QuizMode) -> Unit) {
    OutlinedCard(modifier = Modifier.widthIn(max = 480.dp).fillMaxWidth()) {
        Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
            Text(text = stringResource(R.string.settings_quiz_mode), style = MaterialTheme.typography.titleMedium)
            SingleChoiceSegmentedButtonRow(modifier = Modifier.fillMaxWidth()) {
                QuizMode.entries.forEachIndexed { index, option ->
                    SegmentedButton(
                        selected = option == mode,
                        onClick = { onSelect(option) },
                        shape = SegmentedButtonDefaults.itemShape(index = index, count = QuizMode.entries.size),
                    ) {
                        Text(stringResource(option.label))
                    }
                }
            }
            Text(
                text = stringResource(mode.hint),
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
        }
    }
}

@get:StringRes
private val QuizMode.label: Int
    get() = when (this) {
        QuizMode.Binary -> R.string.settings_mode_binary
        QuizMode.MultipleChoice -> R.string.settings_mode_multiple_choice
    }

@get:StringRes
private val QuizMode.hint: Int
    get() = when (this) {
        QuizMode.Binary -> R.string.settings_mode_binary_hint
        QuizMode.MultipleChoice -> R.string.settings_mode_multiple_choice_hint
    }

@Preview(showBackground = true)
@Composable
private fun SettingsContentPreview() {
    FamousQuoteTheme {
        SettingsContent(state = SettingsState(), onIntent = {})
    }
}
