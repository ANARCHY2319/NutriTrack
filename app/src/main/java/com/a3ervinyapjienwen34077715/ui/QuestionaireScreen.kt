package com.a3ervinyapjienwen34077715.ui

import android.app.TimePickerDialog
import android.content.Context
import android.widget.TimePicker
import androidx.compose.foundation.Image
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.selection.toggleable
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AccessTime
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.navigation.NavController
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.res.painterResource
import androidx.lifecycle.viewmodel.compose.viewModel
import java.util.*
import com.a3ervinyapjienwen34077715.R
import com.a3ervinyapjienwen34077715.viewmodel.QuestionnaireScreenViewModel

data class PersonaInfo(
    val name: String,
    val description: String,
    val imageRes: Int
)

@OptIn(ExperimentalLayoutApi::class, ExperimentalMaterial3Api::class)
@Composable
fun QuestionnaireScreen(
    navController: NavController,
    userId: String,
    viewModel: QuestionnaireScreenViewModel = viewModel()
) {
    val context = LocalContext.current
    var forceUpdate by remember { mutableStateOf(false) } // used to refresh UI after toggling checkboxes

    // food category checkboxes
    val foodOptions = listOf("Fruits", "Vegetables", "Grains", "Red Meat", "Seafood", "Poultry", "Fish", "Eggs", "Nuts/Seeds")
    val selectedFoods = remember { viewModel.selectedFoods }

    // persona chips & dropdown
    val personaOptions = listOf("Health Devotee", "Mindful Eater", "Wellness Striver", "Balance Seeker", "Health Procrastinator", "Food Carefree")
    var selectedPersona by remember { mutableStateOf(viewModel.selectedPersona) }
    var dropdownPersona by remember { mutableStateOf(viewModel.selectedPersona) }

    // modal state for showing persona info
    var showModal by remember { mutableStateOf(false) }
    var currentPersona by remember { mutableStateOf("") }

    // dropdown open/close
    var expanded by remember { mutableStateOf(false) }

    // time values (stored as HH:mm strings)
    var mealTime by remember { mutableStateOf(viewModel.mealTime) }
    var sleepTime by remember { mutableStateOf(viewModel.sleepTime) }
    var wakeTime by remember { mutableStateOf(viewModel.wakeTime) }

    var errorMessage by remember { mutableStateOf("") }

    // persona map (used to display description popup)
    val personaInfoMap = mapOf(
        "Health Devotee" to PersonaInfo("Health Devotee", "...", R.drawable.health_devotee),
        "Mindful Eater" to PersonaInfo("Mindful Eater", "...", R.drawable.mindful_eater),
        "Wellness Striver" to PersonaInfo("Wellness Striver", "...", R.drawable.wellness_striver),
        "Balance Seeker" to PersonaInfo("Balance Seeker", "...", R.drawable.balance_seeker),
        "Health Procrastinator" to PersonaInfo("Health Procrastinator", "...", R.drawable.health_procrastinator),
        "Food Carefree" to PersonaInfo("Food Carefree", "...", R.drawable.food_carefree)
    )

    // fetch existing data from Room
    LaunchedEffect(Unit) {
        viewModel.loadFoodIntake(userId) {
            selectedPersona = viewModel.selectedPersona
            dropdownPersona = viewModel.selectedPersona
            mealTime = viewModel.mealTime
            sleepTime = viewModel.sleepTime
            wakeTime = viewModel.wakeTime
        }
    }

    // time picker factory
    val timePicker = { onTimeSelected: (String) -> Unit ->
        val cal = Calendar.getInstance()
        TimePickerDialog(
            context,
            { _: TimePicker, hour: Int, minute: Int ->
                onTimeSelected(String.format("%02d:%02d", hour, minute))
            },
            cal.get(Calendar.HOUR_OF_DAY), cal.get(Calendar.MINUTE), true
        ).show()
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(top = 64.dp, start = 16.dp, end = 16.dp, bottom = 16.dp)
    ) {
        // Title
        Text("Food Intake Questionnaire", style = MaterialTheme.typography.headlineSmall)
        Spacer(Modifier.height(8.dp))

        // Checkboxes
        Text("Tick all the food categories you can eat", fontSize = 16.sp)
        Spacer(Modifier.height(8.dp))
        foodOptions.chunked(3).forEach { rowItems ->
            Row(Modifier.fillMaxWidth()) {
                rowItems.forEach { food ->
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        modifier = Modifier
                            .weight(1f)
                            .padding(4.dp)
                            .toggleable(
                                value = selectedFoods[food] == true,
                                onValueChange = {
                                    selectedFoods[food] = it
                                    forceUpdate = !forceUpdate
                                }
                            )
                    ) {
                        Checkbox(checked = selectedFoods[food] == true, onCheckedChange = null)
                        Text(food)
                    }
                }
            }
        }

        // Persona Chips
        Spacer(Modifier.height(16.dp))
        Text("Your Persona", fontSize = 16.sp)
        Spacer(Modifier.height(8.dp))
        FlowRow(
            horizontalArrangement = Arrangement.spacedBy(8.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            personaOptions.forEach { persona ->
                val isSelected = selectedPersona == persona
                Button(
                    onClick = {
                        currentPersona = persona
                        showModal = true
                    },
                    colors = ButtonDefaults.buttonColors(
                        containerColor = if (isSelected) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.surface
                    )
                ) {
                    Text(
                        persona,
                        color = if (isSelected) MaterialTheme.colorScheme.onPrimary else MaterialTheme.colorScheme.onSurface
                    )
                }
            }
        }

        // Dropdown
        Spacer(Modifier.height(16.dp))
        ExposedDropdownMenuBox(expanded = expanded, onExpandedChange = { expanded = !expanded }) {
            TextField(
                value = dropdownPersona,
                onValueChange = {},
                readOnly = true,
                label = { Text("Which persona best fits you?") },
                trailingIcon = { ExposedDropdownMenuDefaults.TrailingIcon(expanded) },
                modifier = Modifier.fillMaxWidth().menuAnchor(),
                colors = ExposedDropdownMenuDefaults.textFieldColors()
            )
            ExposedDropdownMenu(expanded, onDismissRequest = { expanded = false }) {
                personaOptions.forEach { persona ->
                    DropdownMenuItem(
                        text = { Text(persona) },
                        onClick = {
                            dropdownPersona = persona
                            selectedPersona = persona
                            expanded = false
                        }
                    )
                }
            }
        }

        // Time pickers
        Spacer(Modifier.height(16.dp))
        Text("Timings", fontSize = 16.sp)
        Spacer(Modifier.height(8.dp))
        TimeInput("What time of day approx. do you normally eat your biggest meal?", mealTime) {
            timePicker { mealTime = it }
        }
        TimeInput("What time do you go to sleep at night?", sleepTime) {
            timePicker { sleepTime = it }
        }
        TimeInput("What time do you wake up in the morning?", wakeTime) {
            timePicker { wakeTime = it }
        }

        // Save button
        Spacer(Modifier.height(12.dp))
        if (errorMessage.isNotEmpty()) {
            Text(errorMessage, color = MaterialTheme.colorScheme.error)
            Spacer(Modifier.height(8.dp))
        }

        Button(
            onClick = {
                viewModel.selectedPersona = selectedPersona
                viewModel.mealTime = mealTime
                viewModel.sleepTime = sleepTime
                viewModel.wakeTime = wakeTime

                if (!viewModel.isValid()) {
                    errorMessage = "Please select at least 1 food, a persona, and ensure times do not conflict."
                    return@Button
                }

                viewModel.saveFoodIntake(userId) {
                    navController.navigate("home/$userId")
                }
            },
            modifier = Modifier.fillMaxWidth()
        ) {
            Text("Save")
        }
    }

    // Persona description popup
    if (showModal) {
        val personaInfo = personaInfoMap[currentPersona]
        if (personaInfo != null) {
            AlertDialog(
                onDismissRequest = { showModal = false },
                title = { Text(personaInfo.name) },
                text = {
                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                        Image(
                            painter = painterResource(id = personaInfo.imageRes),
                            contentDescription = personaInfo.name,
                            modifier = Modifier.size(120.dp)
                        )
                        Spacer(Modifier.height(12.dp))
                        Text(personaInfo.description)
                    }
                },
                confirmButton = {
                    Button(onClick = { showModal = false }) {
                        Text("Dismiss")
                    }
                }
            )
        }
    }
}

// Reusable time input component
@Composable
fun TimeInput(label: String, value: String, onClick: () -> Unit) {
    OutlinedTextField(
        value = value,
        onValueChange = {},
        label = { Text(label) },
        readOnly = true,
        trailingIcon = {
            IconButton(onClick = onClick) {
                Icon(Icons.Default.AccessTime, contentDescription = null)
            }
        },
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 4.dp)
    )
}
