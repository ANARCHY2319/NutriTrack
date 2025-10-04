package com.a3ervinyapjienwen34077715.utility

import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.navigation.NavController
import androidx.navigation.compose.currentBackStackEntryAsState

@Composable
fun BottomNavBar(navController: NavController, userId: String) {
    val currentDestination = navController.currentBackStackEntryAsState().value?.destination?.route

    NavigationBar(containerColor = MaterialTheme.colorScheme.secondary) {
        NavigationBarItem(
            selected = currentDestination == "home/$userId",
            onClick = { navController.navigate("home/$userId") },
            icon = { Icon(Icons.Default.Home, contentDescription = "Home") },
            label = { Text("Home") }
        )
        NavigationBarItem(
            selected = currentDestination == "insights/$userId",
            onClick = { navController.navigate("insights/$userId") },
            icon = { Icon(Icons.Default.BarChart, contentDescription = "Insights") },
            label = { Text("Insights") }
        )
        NavigationBarItem(
            selected = currentDestination == "nutricoach/$userId",
            onClick = { navController.navigate("nutricoach/$userId") },
            icon = { Icon(Icons.Default.Person, contentDescription = "NutriCoach") },
            label = { Text("NutriCoach") }
        )
        NavigationBarItem(
            selected = currentDestination == "settings/$userId",
            onClick = { navController.navigate("settings/$userId") },
            icon = { Icon(Icons.Default.Settings, contentDescription = "Settings") },
            label = { Text("Settings") }
        )
    }
}
