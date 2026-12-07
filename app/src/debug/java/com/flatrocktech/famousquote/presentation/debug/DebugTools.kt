package com.flatrocktech.famousquote.presentation.debug

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.selection.toggleable
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedCard
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.flatrocktech.famousquote.R
import com.flatrocktech.famousquote.data.remote.mock.ExpireSessionSwitch
import com.flatrocktech.famousquote.data.remote.mock.NoConnectionSwitch
import com.flatrocktech.famousquote.domain.repository.ProfileRepository
import kotlinx.coroutines.launch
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

// Arms a one shot expiry, then makes one authorized call so the real refresh path runs now:
// the call gets 401, the refresh gets 401, tokens are cleared and SessionExpired sends the user to Login.
// With no connection on, the call fails first and the expiry waits for the next call
@Composable
fun ExpireSessionButton(
    modifier: Modifier = Modifier,
    switch: ExpireSessionSwitch = koinInject(),
    profileRepo: ProfileRepository = koinInject(),
) {
    val scope = rememberCoroutineScope()
    var tapped by rememberSaveable { mutableStateOf(false) }

    Column(modifier = modifier, verticalArrangement = Arrangement.spacedBy(4.dp)) {
        OutlinedButton(
            onClick = {
                tapped = true
                switch.arm()
                scope.launch { profileRepo.getProfile() }
            },
        ) {
            Text(stringResource(R.string.debug_expire_session))
        }
        if (tapped) {
            Text(
                text = stringResource(R.string.debug_expire_session_hint),
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
        }
    }
}

// Small "Debug" section for Settings
@Composable
fun DebugCard(modifier: Modifier = Modifier) {
    OutlinedCard(modifier = modifier) {
        Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(4.dp)) {
            Text(text = stringResource(R.string.debug_section), style = MaterialTheme.typography.titleMedium)
            NoConnectionToggle(modifier = Modifier.fillMaxWidth())
            ExpireSessionButton(modifier = Modifier.fillMaxWidth())
        }
    }
}
