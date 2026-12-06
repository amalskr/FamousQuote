package com.flatrocktech.famousquote.presentation.login

import android.widget.Toast
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawingPadding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Button
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.flatrocktech.famousquote.R
import com.flatrocktech.famousquote.presentation.debug.NoConnectionToggle
import com.flatrocktech.famousquote.presentation.theme.FamousQuoteTheme
import com.flatrocktech.famousquote.presentation.theme.FieldErrorRed
import org.koin.compose.viewmodel.koinViewModel

@Composable
fun LoginScreen(onLoggedIn: () -> Unit, loginVm: LoginViewModel = koinViewModel()) {

    val state by loginVm.state.collectAsStateWithLifecycle()
    val context = LocalContext.current
    val currentOnLoggedIn by rememberUpdatedState(onLoggedIn)

    // One-time events: navigate on success, toast on failure
    LaunchedEffect(loginVm) {
        loginVm.effect.collect { effect ->
            when (effect) {
                is LoginEffect.LoggedIn -> currentOnLoggedIn()
                is LoginEffect.ShowError ->
                    Toast.makeText(context, effect.message, Toast.LENGTH_SHORT).show()
            }
        }
    }

    LoginContent(state = state, onIntent = loginVm::onIntent)
}

// Scrollable so the form still fits in landscape with the keyboard open
@Composable
private fun LoginContent(state: LoginState, onIntent: (LoginIntent) -> Unit) {
    Surface(modifier = Modifier.fillMaxSize()) {
        Column(
            modifier = Modifier
                .safeDrawingPadding()
                .imePadding()
                .verticalScroll(rememberScrollState())
                .padding(24.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(8.dp),
        ) {
            Text(
                text = stringResource(R.string.login_title),
                style = MaterialTheme.typography.headlineMedium,
                modifier = Modifier.padding(vertical = 24.dp),
            )

            val fieldModifier = Modifier
                .fillMaxWidth()
                .widthIn(max = 480.dp)

            OutlinedTextField(
                value = state.username,
                onValueChange = { onIntent(LoginIntent.UsernameChanged(it)) },
                label = { Text(stringResource(R.string.login_username_hint)) },
                singleLine = true,
                enabled = !state.isLoading,
                keyboardOptions = KeyboardOptions(
                    autoCorrectEnabled = false,
                    keyboardType = KeyboardType.Text,
                    imeAction = ImeAction.Next,
                ),
                modifier = fieldModifier,
            )
            FieldError(visible = state.showUsernameError, text = stringResource(R.string.login_username_error))

            OutlinedTextField(
                value = state.password,
                onValueChange = { onIntent(LoginIntent.PasswordChanged(it)) },
                label = { Text(stringResource(R.string.login_password_hint)) },
                singleLine = true,
                enabled = !state.isLoading,
                visualTransformation = PasswordVisualTransformation(),
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Password, imeAction = ImeAction.Done),
                keyboardActions = KeyboardActions(onDone = { onIntent(LoginIntent.Submit) }),
                modifier = fieldModifier,
            )
            FieldError(visible = state.showPasswordError, text = stringResource(R.string.login_password_error))

            Button(
                onClick = { onIntent(LoginIntent.Submit) },
                enabled = !state.isLoading,
                modifier = fieldModifier.padding(top = 16.dp),
            ) {
                if (state.isLoading) {
                    CircularProgressIndicator(modifier = Modifier.size(20.dp), strokeWidth = 2.dp)
                } else {
                    Text(stringResource(R.string.login_button))
                }
            }

            // Debug builds only: test login and first launch errors before logging in
            NoConnectionToggle(modifier = fieldModifier.padding(top = 16.dp))
        }
    }
}

// Red label under a field, hidden until that field fails validation
@Composable
private fun FieldError(visible: Boolean, text: String) {
    if (visible) {
        Text(
            text = text,
            color = FieldErrorRed,
            style = MaterialTheme.typography.bodySmall,
            modifier = Modifier
                .fillMaxWidth()
                .widthIn(max = 480.dp),
        )
    }
}

@Preview(showBackground = true)
@Composable
private fun LoginContentPreview() {
    FamousQuoteTheme {
        LoginContent(state = LoginState(), onIntent = {})
    }
}

@Preview(showBackground = true)
@Composable
private fun LoginContentLoadingPreview() {
    FamousQuoteTheme {
        LoginContent(state = LoginState(username = "candidate", password = "quiz2026", isLoading = true), onIntent = {})
    }
}

@Preview(showBackground = true)
@Composable
private fun LoginContentErrorsPreview() {
    FamousQuoteTheme {
        LoginContent(
            state = LoginState(showUsernameError = true, showPasswordError = true),
            onIntent = {},
        )
    }
}
