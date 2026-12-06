package com.flatrocktech.famousquote.presentation.debug

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.selection.toggleable
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedCard
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.flatrocktech.famousquote.R
import com.flatrocktech.famousquote.data.remote.mock.NoConnectionSwitch
import org.koin.compose.koinInject

// Debug builds only. Login and Settings share one in-memory flag; a debug tool,
// so it reads the switch directly instead of going through a ViewModel
@Composable
fun NoConnectionToggle(modifier: Modifier = Modifier, switch: NoConnectionSwitch = koinInject()) {
    val enabled by switch.enabled.collectAsStateWithLifecycle()

    Row(
        modifier = modifier
            .toggleable(value = enabled, role = Role.Switch, onValueChange = switch::set)
            .padding(vertical = 8.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(16.dp),
    ) {
        Text(
            text = stringResource(R.string.debug_simulate_no_connection),
            style = MaterialTheme.typography.bodyLarge,
            modifier = Modifier.weight(1f),
        )
        Switch(checked = enabled, onCheckedChange = null)
    }
}

// Small "Debug" section for Settings
@Composable
fun DebugCard(modifier: Modifier = Modifier) {
    OutlinedCard(modifier = modifier) {
        Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(4.dp)) {
            Text(text = stringResource(R.string.debug_section), style = MaterialTheme.typography.titleMedium)
            NoConnectionToggle(modifier = Modifier.fillMaxWidth())
        }
    }
}
