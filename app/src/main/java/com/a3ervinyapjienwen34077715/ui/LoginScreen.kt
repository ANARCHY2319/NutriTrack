package com.a3ervinyapjienwen34077715.ui

import android.content.Context
import android.os.Looper
import android.os.Handler
import android.util.Log
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ArrowDropDown
import androidx.compose.material.icons.filled.Visibility
import androidx.compose.material.icons.filled.VisibilityOff
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.input.*
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavController
import androidx.core.content.edit
import com.a3ervinyapjienwen34077715.data.AppDatabase
import com.a3ervinyapjienwen34077715.data.model.Patient
import com.a3ervinyapjienwen34077715.viewmodel.PatientViewModel
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import java.io.BufferedReader
import java.io.InputStreamReader

@Composable
fun LoginScreen(navController: NavController) {
    val context = LocalContext.current
    val viewModel: PatientViewModel = viewModel()
    val patientState = remember { mutableStateOf<Patient?>(null) }
    val scope = rememberCoroutineScope()

    // observe patient data from viewModel
    LaunchedEffect(Unit) {
        viewModel.patient.observeForever { patient ->
            patientState.value = patient
        }
    }

    // shared prefs: used to store login state
    val prefs = context.getSharedPreferences("app_prefs", Context.MODE_PRIVATE)
    val isLoggedIn = prefs.getString("logged_in_user", null) != null

    // form states
    var selectedUserId by remember { mutableStateOf("") }
    var passwordInput by remember { mutableStateOf("") }
    var passwordVisible by remember { mutableStateOf(false) }
    var errorMessage by remember { mutableStateOf("") }
    var expanded by remember { mutableStateOf(false) }

    // list of all user IDs (fetched from ViewModel)
    val userIdsState = remember { mutableStateListOf<String>() }

    DisposableEffect(Unit) {
        val observer = androidx.lifecycle.Observer<List<String>> { ids ->
            userIdsState.clear()
            userIdsState.addAll(ids)
        }
        viewModel.allUserIds.observeForever(observer)
        onDispose {
            viewModel.allUserIds.removeObserver(observer)
        }
    }

    // when user ID changes, validate the user
    LaunchedEffect(selectedUserId) {
        if (selectedUserId.isNotBlank()) {
            viewModel.validateUser(selectedUserId)
        }
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(24.dp),
        verticalArrangement = Arrangement.Center,
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Text("Log in", fontSize = 24.sp)

        Spacer(Modifier.height(24.dp))

        // dropdown for selecting user ID
        Box(Modifier.fillMaxWidth()) {
            OutlinedTextField(
                value = selectedUserId,
                onValueChange = {},
                label = { Text("My ID (Provided by your Clinician)") },
                readOnly = true,
                trailingIcon = {
                    IconButton(onClick = { expanded = !expanded }) {
                        Icon(Icons.Default.ArrowDropDown, contentDescription = "Dropdown")
                    }
                },
                modifier = Modifier.fillMaxWidth()
            )

            DropdownMenu(expanded, { expanded = false }) {
                userIdsState.forEach { id ->
                    DropdownMenuItem(
                        text = { Text(id) },
                        onClick = {
                            selectedUserId = id
                            expanded = false

                            // validate the selected user
                            viewModel.validateUser(id)

                            // small delay to allow LiveData to update before navigation
                            Handler(Looper.getMainLooper()).postDelayed({
                                val patient = patientState.value
                                if (patient?.password == null) {
                                    navController.navigate("claim_account")
                                }
                            }, 200)
                        }
                    )
                }
            }
        }

        Spacer(Modifier.height(16.dp))

        // password input field
        OutlinedTextField(
            value = passwordInput,
            onValueChange = { passwordInput = it },
            label = { Text("Password") },
            visualTransformation = if (passwordVisible) VisualTransformation.None else PasswordVisualTransformation(),
            trailingIcon = {
                IconButton(onClick = { passwordVisible = !passwordVisible }) {
                    val icon = if (passwordVisible) Icons.Filled.Visibility else Icons.Filled.VisibilityOff
                    Icon(icon, contentDescription = "Toggle password visibility")
                }
            },
            keyboardOptions = KeyboardOptions.Default.copy(keyboardType = KeyboardType.Password),
            modifier = Modifier.fillMaxWidth()
        )

        Spacer(Modifier.height(16.dp))

        // login button
        Button(
            onClick = {
                if (selectedUserId.isBlank() || passwordInput.isBlank()) {
                    errorMessage = "Please enter both ID and password."
                } else {
                    errorMessage = ""
                    viewModel.validateUser(selectedUserId)

                    Handler(Looper.getMainLooper()).postDelayed({
                        val patient = patientState.value
                        if (patient != null) {
                            if (patient.password == null) {
                                navController.navigate("claim_account")
                            } else if (patient.password == passwordInput.trim()) {
                                prefs.edit { putString("logged_in_user", patient.userId) }

                                // check if they've filled in their questionnaire
                                scope.launch(Dispatchers.IO) {
                                    val db = AppDatabase.getInstance(context)
                                    val foodIntake = db.foodIntakeDao().getFoodIntake(patient.userId)

                                    withContext(Dispatchers.Main) {
                                        if (foodIntake?.persona.isNullOrBlank()) {
                                            navController.navigate("questionnaire/${patient.userId}")
                                        } else {
                                            navController.navigate("home/${patient.userId}")
                                        }
                                    }
                                }
                            } else {
                                errorMessage = "Wrong password"
                            }
                        } else {
                            errorMessage = "User not found"
                        }
                    }, 200)
                }
            },
            modifier = Modifier.fillMaxWidth()
        ) {
            Text("Continue")
        }

        // display error if there's any
        if (errorMessage.isNotEmpty()) {
            Spacer(Modifier.height(12.dp))
            Text(errorMessage, color = MaterialTheme.colorScheme.error)
        }
    }
}

@Composable
fun DebugCsvScreen(context: Context = LocalContext.current) {
    LaunchedEffect(Unit) {
        try {
            val inputStream = context.assets.open("patients.csv")
            val reader = BufferedReader(InputStreamReader(inputStream))
            reader.useLines { lines ->
                lines.forEachIndexed { index, line ->
                    Log.d("CSV_DEBUG", "Line $index: \"$line\"")
                }
            }
        } catch (e: Exception) {
            Log.e("CSV_DEBUG", "Error reading CSV: ${e.message}")
        }
    }
}
