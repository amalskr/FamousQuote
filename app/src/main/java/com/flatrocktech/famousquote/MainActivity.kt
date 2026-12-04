package com.flatrocktech.famousquote

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.tooling.preview.Preview
import androidx.core.splashscreen.SplashScreen.Companion.installSplashScreen
import com.flatrocktech.famousquote.presentation.splash.SplashState
import com.flatrocktech.famousquote.presentation.splash.SplashViewModel
import com.flatrocktech.famousquote.presentation.theme.FamousQuoteTheme
import org.koin.androidx.viewmodel.ext.android.viewModel

class MainActivity : ComponentActivity() {

    private val splashViewModel: SplashViewModel by viewModel()

    override fun onCreate(savedInstanceState: Bundle?) {

        // Keep the splash on screen until the session check finishes
        installSplashScreen().setKeepOnScreenCondition {
            splashViewModel.state.value is SplashState.Checking
        }

        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            FamousQuoteTheme {
                Scaffold(modifier = Modifier.fillMaxSize()) { innerPadding ->
                    Greeting(
                        name = "Android",
                        modifier = Modifier.padding(innerPadding)
                    )
                }
            }
        }
    }
}

@Composable
fun Greeting(name: String, modifier: Modifier = Modifier) {
    Text(
        text = "Hello $name!",
        modifier = modifier
    )
}

@Preview(showBackground = true)
@Composable
fun GreetingPreview() {
    FamousQuoteTheme {
        Greeting("Android")
    }
}