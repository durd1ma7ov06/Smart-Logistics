package com.example

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.animation.*
import androidx.compose.runtime.*
import androidx.lifecycle.ViewModelProvider
import com.example.ui.screens.*
import com.example.ui.theme.MyApplicationTheme
import com.example.ui.viewmodel.DeliveryViewModel

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            val viewModel = ViewModelProvider(this)[DeliveryViewModel::class.java]

            MyApplicationTheme(darkTheme = viewModel.isDarkMode) {
                AppNavigation(viewModel)
            }
        }
    }
}

@Composable
fun AppNavigation(viewModel: DeliveryViewModel) {
    var currentScreen by remember { mutableStateOf("login") }

    AnimatedContent(
        targetState = currentScreen,
        transitionSpec = { fadeIn() togetherWith fadeOut() },
        label = "NavAnim"
    ) { screen ->
        when (screen) {
            "login" -> LoginScreen(
                viewModel = viewModel,
                onLoginSuccess = { role ->
                    currentScreen = when (role) {
                        "admin" -> "admin_panel"
                        "user" -> "user_panel"
                        else -> "courier_panel" // courier, driver, dronist, moto
                    }
                },
                onGoToRegister = { currentScreen = "register" }
            )
            "register" -> RegisterScreen(
                viewModel = viewModel,
                onRegisterSuccess = { role ->
                    currentScreen = when (role) {
                        "admin" -> "admin_panel"
                        "user" -> "user_panel"
                        else -> "courier_panel"
                    }
                },
                onGoToLogin = { currentScreen = "login" }
            )
            "admin_panel" -> AdminPanelScreen(
                viewModel = viewModel,
                onLogout = { viewModel.logout(); currentScreen = "login" }
            )
            "user_panel" -> MainAppScreen(viewModel = viewModel)
            "courier_panel" -> CourierPanelScreen(
                viewModel = viewModel,
                onLogout = { viewModel.logout(); currentScreen = "login" }
            )
        }
    }
}
