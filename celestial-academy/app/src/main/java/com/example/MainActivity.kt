package com.example

import android.os.Bundle
import android.widget.Toast
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.animation.Crossfade
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.Surface
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.ui.screens.AuthScreen
import com.example.ui.screens.AdminDashboardScreen
import com.example.ui.screens.StudentDashboardScreen
import com.example.ui.screens.CbtExamScreen
import com.example.ui.screens.ScorecardScreen
import com.example.ui.theme.MyApplicationTheme
import com.example.viewmodel.AcademyViewModel
import com.example.viewmodel.Screen
import kotlinx.coroutines.flow.collectLatest

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            val viewModel: AcademyViewModel = viewModel()

            val currentScreen by viewModel.currentScreen.collectAsState()

            LaunchedEffect(viewModel.toastEvent) {
                viewModel.toastEvent.collectLatest { msg ->
                    Toast.makeText(this@MainActivity, msg, Toast.LENGTH_SHORT).show()
                }
            }

            MyApplicationTheme(darkTheme = true) {
                Surface(
                    modifier = Modifier.fillMaxSize()
                ) {
                    Crossfade(
                        targetState = currentScreen,
                        label = "app_navigation_crossfade"
                    ) { screen ->
                        when (screen) {
                            is Screen.Auth -> AuthScreen(viewModel)
                            is Screen.StudentDashboard -> StudentDashboardScreen(viewModel)
                            is Screen.AdminDashboard -> AdminDashboardScreen(viewModel)
                            is Screen.CbtExam -> CbtExamScreen(viewModel)
                            is Screen.Scorecard -> ScorecardScreen(viewModel, screen.attemptId)
                        }
                    }
                }
            }
        }
    }
}
