package com.a3ervinyapjienwen34077715.ui

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.History
import androidx.compose.material.icons.filled.Lightbulb
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavController
import com.a3ervinyapjienwen34077715.viewmodel.NutriCoachScreenViewModel
import com.a3ervinyapjienwen34077715.utility.BottomNavBar

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun NutriCoachScreen(navController: NavController, userId: String) {
    val viewModel: NutriCoachScreenViewModel = viewModel()

    // observed state from ViewModel
    val fruitScore by viewModel.fruitScore.collectAsState()
    val fruitData by viewModel.fruitData.collectAsState()
    val genaiTip by viewModel.genaiTip.collectAsState()
    val tipHistory by viewModel.tipHistory.collectAsState()
    val allFruits by viewModel.allFruits.collectAsState()

    // UI state
    var fruitInput by remember { mutableStateOf("") }
    var showModal by remember { mutableStateOf(false) }
    var showSuggestions by remember { mutableStateOf(false) }

    // load fruit score and tips once on screen start
    LaunchedEffect(Unit) {
        viewModel.loadFruitScore(userId)
        viewModel.refreshTipHistory(userId)
        viewModel.loadFruitSuggestions()
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("NutriCoach") },
                actions = {
                    // tip history icon
                    IconButton(onClick = { showModal = true }) {
                        Icon(Icons.Default.History, contentDescription = "Tip History")
                    }
                }
            )
        },
        bottomBar = {
            BottomNavBar(navController, userId)
        }
    ) { padding ->
        Column(
            Modifier
                .padding(padding)
                .padding(16.dp)
                .fillMaxSize(),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            Text("Your Fruit HEIFA Score: ${fruitScore?.let { "%.2f".format(it) } ?: "Loading..."}")

            // show fruit search if score is low
            if (fruitScore != null && fruitScore!! < 6f) {
                OutlinedTextField(
                    value = fruitInput,
                    onValueChange = {
                        fruitInput = it
                        showSuggestions = it.isNotBlank()
                    },
                    label = { Text("Enter a fruit name (e.g., apple)") },
                    modifier = Modifier.fillMaxWidth()
                )

                // autocomplete suggestions from API
                if (showSuggestions) {
                    val suggestions = allFruits.filter {
                        it.contains(fruitInput.trim(), ignoreCase = true)
                    }.take(5)

                    Column {
                        suggestions.forEach { suggestion ->
                            TextButton(onClick = {
                                fruitInput = suggestion
                                showSuggestions = false
                            }) {
                                Text(suggestion)
                            }
                        }
                    }
                }

                // fetch nutrition info
                Button(
                    onClick = { viewModel.fetchFruitInfo(fruitInput.lowercase()) },
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Icon(Icons.Default.Refresh, contentDescription = null)
                    Spacer(Modifier.width(8.dp))
                    Text("Get Fruit Info")
                }

                // error or result display
                if (fruitData.startsWith("Failed")) {
                    Text(fruitData, color = MaterialTheme.colorScheme.error)
                } else if (fruitData.isNotBlank()) {
                    Card(
                        modifier = Modifier.fillMaxWidth(),
                        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant)
                    ) {
                        Column(Modifier.padding(12.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                            fruitData.lines().forEach { line ->
                                val parts = line.split(":")
                                if (parts.size == 2) {
                                    Row(Modifier.fillMaxWidth(), Arrangement.SpaceBetween) {
                                        Text(parts[0].trim())
                                        Text(parts[1].trim(), fontWeight = FontWeight.SemiBold)
                                    }
                                } else {
                                    Text(line)
                                }
                            }
                        }
                    }
                }
            }

            // generate motivational tip
            Button(
                onClick = {
                    val contextInfo = "Fruit HEIFA Score: ${fruitScore?.toString() ?: "Unknown"}"
                    viewModel.generateTip(userId, contextInfo)
                },
                modifier = Modifier.fillMaxWidth()
            ) {
                Icon(Icons.Default.Lightbulb, contentDescription = null)
                Spacer(Modifier.width(8.dp))
                Text("Motivate Me")
            }

            // display current tip if available
            if (genaiTip.isNotBlank()) {
                Card(Modifier.fillMaxWidth()) {
                    Text(
                        genaiTip,
                        modifier = Modifier.padding(12.dp),
                        style = MaterialTheme.typography.bodyLarge
                    )
                }
            }
        }
    }

    // motivational tip history modal
    if (showModal) {
        AlertDialog(
            onDismissRequest = { showModal = false },
            confirmButton = {
                TextButton(onClick = { showModal = false }) {
                    Text("Close")
                }
            },
            title = { Text("Past Motivational Tips", style = MaterialTheme.typography.titleMedium) },
            text = {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .heightIn(min = 300.dp, max = 500.dp)
                        .verticalScroll(rememberScrollState())
                ) {
                    if (tipHistory.isEmpty()) {
                        Text("No tips yet!", style = MaterialTheme.typography.bodyMedium)
                    } else {
                        tipHistory.forEach { tip ->
                            Card(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(bottom = 12.dp),
                                colors = CardDefaults.cardColors(
                                    containerColor = MaterialTheme.colorScheme.secondaryContainer,
                                    contentColor = MaterialTheme.colorScheme.onSecondaryContainer
                                ),
                                elevation = CardDefaults.cardElevation(defaultElevation = 4.dp),
                                shape = RoundedCornerShape(12.dp)
                            ) {
                                Column(Modifier.padding(16.dp)) {
                                    Text("💡 Tip", style = MaterialTheme.typography.labelMedium)
                                    Spacer(Modifier.height(6.dp))
                                    Text(tip.tip, style = MaterialTheme.typography.bodyMedium)
                                }
                            }
                        }
                    }
                }
            },
            modifier = Modifier
                .fillMaxWidth(0.95f)
                .wrapContentHeight()
        )
    }
}
