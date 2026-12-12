package com.example.ariscasino

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.SystemBarStyle
import androidx.activity.compose.BackHandler
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.systemBarsPadding
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color

enum class Screen { Welcome, SignUp, LogIn, Home }

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        // Dark status bar icons on our white background
        enableEdgeToEdge(
            statusBarStyle = SystemBarStyle.light(
                android.graphics.Color.TRANSPARENT, android.graphics.Color.TRANSPARENT
            ),
            navigationBarStyle = SystemBarStyle.light(
                android.graphics.Color.TRANSPARENT, android.graphics.Color.TRANSPARENT
            )
        )
        setContent {
            MaterialTheme(
                colorScheme = lightColorScheme(
                    primary = Color.Black,
                    onPrimary = Color.White,
                    background = Color.White,
                    surface = Color.White
                )
            ) {
                Surface(
                    modifier = Modifier.fillMaxSize().systemBarsPadding(),
                    color = Color.White
                ) {
                    AriCasinoApp()
                }
            }
        }
    }
}

@Composable
fun AriCasinoApp() {
    // If the user already logged in before, skip straight to Home
    var screen by rememberSaveable {
        mutableStateOf(if (FirebaseHelper.isLoggedIn()) Screen.Home else Screen.Welcome)
    }

    // Phone back button on Sign Up / Log In goes back to Welcome
    BackHandler(enabled = screen == Screen.SignUp || screen == Screen.LogIn) {
        screen = Screen.Welcome
    }

    when (screen) {
        Screen.Welcome -> WelcomeScreen(
            onSignUp = { screen = Screen.SignUp },
            onLogIn = { screen = Screen.LogIn }
        )
        Screen.SignUp -> SignUpScreen(
            onSignedUp = { screen = Screen.Home },
            onGoToLogIn = { screen = Screen.LogIn }
        )
        Screen.LogIn -> LogInScreen(
            onLoggedIn = { screen = Screen.Home },
            onGoToSignUp = { screen = Screen.SignUp }
        )
        Screen.Home -> HomeScreen(
            onLogOut = {
                FirebaseHelper.logOut()
                screen = Screen.Welcome
            }
        )
    }
}