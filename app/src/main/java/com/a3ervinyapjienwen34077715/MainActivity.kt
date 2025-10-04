package com.a3ervinyapjienwen34077715

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.runtime.Composable
import androidx.navigation.compose.*
import com.a3ervinyapjienwen34077715.ui.*
import com.a3ervinyapjienwen34077715.ui.theme.NutriTrackTheme

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContent {
            NutriTrackTheme {
                NutriTrackApp()
            }
        }
    }
}

@Composable
fun NutriTrackApp() {
    val navController = rememberNavController()

    NavHost(navController = navController, startDestination = "welcome") {

        // Public screens
        composable("welcome") { WelcomeScreen(navController) }
        composable("login") { LoginScreen(navController) }
        composable("claim_account") { ClaimAccountScreen(navController) }

        // User-related screen
        composable("questionnaire/{userId}") { backStackEntry ->
            val userId = backStackEntry.arguments?.getString("userId") ?: return@composable
            QuestionnaireScreen(navController, userId)
        }

        composable("home/{userId}") { backStackEntry ->
            val userId = backStackEntry.arguments?.getString("userId") ?: return@composable
            HomeScreen(navController, userId)
        }

        composable("insights/{userId}") { backStackEntry ->
            val userId = backStackEntry.arguments?.getString("userId") ?: return@composable
            InsightsScreen(navController, userId)
        }

        composable("nutricoach/{userId}") { backStackEntry ->
            val userId = backStackEntry.arguments?.getString("userId") ?: return@composable
            NutriCoachScreen(navController, userId)
        }

        composable("settings/{userId}") { backStackEntry ->
            val userId = backStackEntry.arguments?.getString("userId") ?: return@composable
            SettingsScreen(navController, userId)
        }

        composable("admin") { AdminScreen(navController) }
    }
}
