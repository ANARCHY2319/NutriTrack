package com.a3ervinyapjienwen34077715.ui

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ArrowBack
import androidx.compose.material.icons.filled.ArrowDropDown
import androidx.compose.material.icons.filled.Visibility
import androidx.compose.material.icons.filled.VisibilityOff
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.input.*
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavController
import com.a3ervinyapjienwen34077715.viewmodel.PatientViewModel
import com.a3ervinyapjienwen34077715.utility.PasswordStrength
import com.a3ervinyapjienwen34077715.utility.evaluatePasswordStrength
import androidx.compose.runtime.livedata.observeAsState
import androidx.compose.ui.Alignment

@Composable
fun ClaimAccountScreen(navController: NavController) {
    val viewModel: PatientViewModel = viewModel()

    // local state for form fields
    var selectedUserId by remember { mutableStateOf("") }
    var phoneNumber by remember { mutableStateOf("") }
    var name by remember { mutableStateOf("") }
    var password by remember { mutableStateOf("") }
    var confirmPassword by remember { mutableStateOf("") }
    var passwordVisible by remember { mutableStateOf(false) }
    val passwordStrength = remember(password) { evaluatePasswordStrength(password) }
    var confirmPasswordVisible by remember { mutableStateOf(false) }
    var errorMessage by remember { mutableStateOf("") }
    var expanded by remember { mutableStateOf(false) }

    // observe LiveData from ViewModel (automatically updates on change)
    val patient by viewModel.patient.observeAsState()
    val userIds by viewModel.allUserIds.observeAsState(emptyList())

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(24.dp),
        verticalArrangement = Arrangement.Center,
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        // back button
        TextButton(
            onClick = { navController.popBackStack() },
            modifier = Modifier.align(Alignment.Start)
        ) {
            Icon(Icons.Default.ArrowBack, contentDescription = "Back")
            Spacer(Modifier.width(4.dp))
            Text("Back")
        }

        // title
        Text("Claim Your Account", style = MaterialTheme.typography.titleLarge)
        Spacer(Modifier.height(16.dp))

        // user ID dropdown
        Box(Modifier.fillMaxWidth()) {
            OutlinedTextField(
                value = selectedUserId,
                onValueChange = {}, // not editable, only selectable
                label = { Text("Your ID") },
                readOnly = true,
                trailingIcon = {
                    IconButton(onClick = { expanded = !expanded }) {
                        Icon(Icons.Default.ArrowDropDown, contentDescription = null)
                    }
                },
                modifier = Modifier.fillMaxWidth()
            )
            DropdownMenu(expanded, { expanded = false }) {
                userIds.forEach { id ->
                    DropdownMenuItem(
                        text = { Text(id) },
                        onClick = {
                            selectedUserId = id
                            expanded = false
                            viewModel.validateUser(id) // fetch patient
                        }
                    )
                }
            }
        }

        Spacer(Modifier.height(8.dp))

        // phone number input
        OutlinedTextField(
            value = phoneNumber,
            onValueChange = { phoneNumber = it },
            label = { Text("Phone Number") },
            keyboardOptions = KeyboardOptions.Default.copy(keyboardType = KeyboardType.Phone),
            singleLine = true,
            modifier = Modifier.fillMaxWidth()
        )

        Spacer(Modifier.height(8.dp))

        // name input
        OutlinedTextField(
            value = name,
            onValueChange = { name = it },
            label = { Text("Name") },
            singleLine = true,
            modifier = Modifier.fillMaxWidth()
        )

        Spacer(Modifier.height(8.dp))

        // password input + toggle visibility
        OutlinedTextField(
            value = password,
            onValueChange = { password = it },
            label = { Text("Password") },
            visualTransformation = if (passwordVisible) VisualTransformation.None else PasswordVisualTransformation(),
            trailingIcon = {
                IconButton(onClick = { passwordVisible = !passwordVisible }) {
                    val icon = if (passwordVisible) Icons.Default.Visibility else Icons.Default.VisibilityOff
                    Icon(icon, contentDescription = null)
                }
            },
            singleLine = true,
            modifier = Modifier.fillMaxWidth()
        )

        // password strength indicator
        if (passwordStrength != PasswordStrength.EMPTY) {
            Column(modifier = Modifier.fillMaxWidth()) {
                LinearProgressIndicator(
                    progress = { passwordStrength.progress },
                    color = passwordStrength.color,
                    trackColor = MaterialTheme.colorScheme.surfaceVariant,
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(6.dp)
                )
                Text(
                    passwordStrength.label,
                    color = passwordStrength.color,
                    fontSize = 12.sp,
                    modifier = Modifier.align(Alignment.End).padding(top = 4.dp)
                )
            }
            Spacer(Modifier.height(8.dp))
        }

        Spacer(Modifier.height(8.dp))

        // confirm password input + toggle visibility
        OutlinedTextField(
            value = confirmPassword,
            onValueChange = { confirmPassword = it },
            label = { Text("Confirm Password") },
            visualTransformation = if (confirmPasswordVisible) VisualTransformation.None else PasswordVisualTransformation(),
            trailingIcon = {
                IconButton(onClick = { confirmPasswordVisible = !confirmPasswordVisible }) {
                    val icon = if (confirmPasswordVisible) Icons.Default.Visibility else Icons.Default.VisibilityOff
                    Icon(icon, contentDescription = null)
                }
            },
            singleLine = true,
            modifier = Modifier.fillMaxWidth()
        )

        Spacer(Modifier.height(16.dp))

        // confirm and save new account info
        Button(
            onClick = {
                when {
                    selectedUserId.isBlank() || phoneNumber.isBlank() || name.isBlank() || password.isBlank() || confirmPassword.isBlank() ->
                        errorMessage = "Please fill in all fields"
                    patient == null || patient?.phoneNumber != phoneNumber.trim() ->
                        errorMessage = "Invalid ID or Phone Number"
                    patient?.password != null ->
                        errorMessage = "This account has already been claimed."
                    password != confirmPassword ->
                        errorMessage = "Passwords do not match"
                    else -> {
                        val updatedPatient = patient!!.copy(name = name, password = password)
                        viewModel.updatePatient(updatedPatient)
                        navController.navigate("login") {
                            popUpTo("login") { inclusive = true }
                        }
                    }
                }
            },
            modifier = Modifier.fillMaxWidth()
        ) {
            Text("Confirm")
        }

        // show error message if any
        if (errorMessage.isNotEmpty()) {
            Spacer(Modifier.height(12.dp))
            Text(errorMessage, color = MaterialTheme.colorScheme.error)
        }
    }
}
