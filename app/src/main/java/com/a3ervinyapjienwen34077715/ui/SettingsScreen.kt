package com.a3ervinyapjienwen34077715.ui

import android.content.Context
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AdminPanelSettings
import androidx.compose.material.icons.filled.Logout
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavController
import com.a3ervinyapjienwen34077715.viewmodel.PatientViewModel
import com.a3ervinyapjienwen34077715.utility.BottomNavBar
import androidx.compose.runtime.livedata.observeAsState

@Composable
fun SettingsScreen(navController: NavController, userId: String) {
    val context = LocalContext.current
    val viewModel: PatientViewModel = viewModel()

    var showAdminDialog by remember { mutableStateOf(false) } // toggles admin popup
    var adminPassword by remember { mutableStateOf("") }      // stores password input
    var errorMessage by remember { mutableStateOf("") }       // error msg if wrong pass

    val patient by viewModel.patient.observeAsState() // observe patient data reactively

    // fetch patient info based on ID when screen loads
    LaunchedEffect(userId) {
        viewModel.validateUser(userId)
    }

    Scaffold(
        bottomBar = {
            BottomNavBar(navController, userId) // bottom nav, same as other screens
        }
    ) { padding ->
        Column(
            Modifier
                .padding(padding)
                .padding(24.dp)
                .fillMaxSize(),
            verticalArrangement = Arrangement.spacedBy(20.dp)
        ) {
            Text(
                "Settings",
                style = MaterialTheme.typography.titleLarge,
                modifier = Modifier.align(Alignment.CenterHorizontally)
            )

            // card that shows patient info
            Card(
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.secondaryContainer),
                shape = RoundedCornerShape(12.dp),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Text("Logged in as:", style = MaterialTheme.typography.bodyLarge)
                    Text("• ID: ${patient?.userId ?: "N/A"}")
                    Text("• Name: ${patient?.name ?: "N/A"}")
                    Text("• Phone: ${patient?.phoneNumber ?: "N/A"}")
                }
            }

            // logout button - clears shared prefs and navigates to login
            Button(
                onClick = {
                    context.getSharedPreferences("app_prefs", Context.MODE_PRIVATE).edit().clear().apply()
                    context.getSharedPreferences("food_intake", Context.MODE_PRIVATE).edit().clear().apply()
                    navController.navigate("login") { popUpTo("home/$userId") { inclusive = true } }
                },
                colors = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.error),
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(12.dp)
            ) {
                Icon(Icons.Default.Logout, contentDescription = null)
                Spacer(modifier = Modifier.width(8.dp))
                Text("Logout")
            }

            // admin access button
            Button(
                onClick = { showAdminDialog = true },
                colors = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.primary),
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(12.dp)
            ) {
                Icon(Icons.Default.AdminPanelSettings, contentDescription = null)
                Spacer(modifier = Modifier.width(8.dp))
                Text("I'm a clinician")
            }
        }
    }

    // admin pop-up dialog
    if (showAdminDialog) {
        AlertDialog(
            onDismissRequest = { showAdminDialog = false },
            confirmButton = {
                TextButton(onClick = {
                    if (adminPassword.trim() == "dollar-entry-apples") {
                        navController.navigate("admin")
                        showAdminDialog = false
                        errorMessage = ""
                    } else {
                        errorMessage = "Incorrect passphrase"
                    }
                }) {
                    Text("Enter")
                }
            },
            dismissButton = {
                TextButton(onClick = { showAdminDialog = false }) {
                    Text("Cancel")
                }
            },
            title = { Text("Clinician Access") },
            text = {
                Column {
                    OutlinedTextField(
                        value = adminPassword,
                        onValueChange = { adminPassword = it },
                        label = { Text("Enter passphrase") },
                        modifier = Modifier.fillMaxWidth()
                    )
                    if (errorMessage.isNotBlank()) {
                        Spacer(Modifier.height(8.dp))
                        Text(errorMessage, color = MaterialTheme.colorScheme.error)
                    }
                }
            }
        )
    }
}
