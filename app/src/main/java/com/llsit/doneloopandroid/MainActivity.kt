package com.llsit.doneloopandroid

import android.content.SharedPreferences
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.BackHandler
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.core.splashscreen.SplashScreen.Companion.installSplashScreen
import com.llsit.doneloopandroid.core.UiState
import com.llsit.doneloopandroid.core.navigation.LocalNavigator
import com.llsit.doneloopandroid.core.navigation.RootNavDisplay
import com.llsit.doneloopandroid.core.navigation.rememberAppNavigator
import com.llsit.doneloopandroid.features.main.MainViewModel
import com.llsit.doneloopandroid.ui.theme.DoneLoopAndroidTheme
import org.koin.androidx.compose.koinViewModel

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        installSplashScreen()
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            DoneLoopAndroidTheme {
                val prefs = getSharedPreferences("app_prefs", MODE_PRIVATE)

                MainScreen(prefs)
            }
        }
    }
}

@Composable
fun MainScreen(prefs: SharedPreferences, viewModel: MainViewModel = koinViewModel()) {
    val uiState by viewModel.uiState.collectAsState()
    Scaffold(modifier = Modifier.fillMaxSize()) { innerPadding ->
        Box(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding),
            contentAlignment = Alignment.Center
        ) {
            when (val state = uiState) {
                is UiState.Idle -> {
                    Text(text = "Initializing...")
                }

                is UiState.Loading -> {
                    CircularProgressIndicator()
                }

                is UiState.Success -> {
                    val onboardingDone = prefs.getBoolean("onboarding_done", false)

                    val navigator = rememberAppNavigator(startOnboarding = !onboardingDone)
                    BackHandler(enabled = navigator.activeTabBackStack.size > 1) {
                        navigator.goBack()
                    }
                    CompositionLocalProvider(LocalNavigator provides navigator) {
                        RootNavDisplay(navigator = navigator)
                    }
                }

                is UiState.Error -> {
                    Text(
                        text = "Error: ${state.message}",
                        color = Color.Red
                    )
                }
            }
        }
    }
}