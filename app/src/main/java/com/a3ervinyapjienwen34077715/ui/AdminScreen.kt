package com.a3ervinyapjienwen34077715.ui

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ArrowBack
import androidx.compose.material.icons.filled.Bolt
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavController
import com.a3ervinyapjienwen34077715.viewmodel.AdminViewModel

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AdminScreen(navController: NavController) {
    val viewModel: AdminViewModel = viewModel()

    // Observing live data/state flow values from viemodel
    val maleAvg by viewModel.maleAvg.collectAsState()
    val femaleAvg by viewModel.femaleAvg.collectAsState()
    val insights by viewModel.insights.collectAsState()

    // Trigger data load on first launch
    LaunchedEffect(Unit) {
        viewModel.loadAverages()
        viewModel.loadAllPatients()
    }

    Scaffold(
        topBar = {
            //Back button
            TopAppBar(
                title = { Text("Clinician Dashboard") },
                navigationIcon = {
                    IconButton(onClick = { navController.popBackStack() }) {
                        Icon(Icons.Default.ArrowBack, contentDescription = "Back")
                    }
                }
            )
        }
    ) { padding ->
        LazyColumn(
            modifier = Modifier
                .padding(padding)
                .padding(16.dp)
                .fillMaxSize(),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            // Welcome title
            item {
                Text("Welcome, clinician!", style = MaterialTheme.typography.headlineSmall)
            }

            // Display average HEIFA scores
            item {
                Text("📊 Average HEIFA Scores")
                Text("• Male: ${"%.2f".format(maleAvg)}")
                Text("• Female: ${"%.2f".format(femaleAvg)}")
            }

            // Button to generate insights
            item {
                Button(
                    onClick = { viewModel.generateInsights() },
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Icon(Icons.Default.Bolt, contentDescription = null)
                    Spacer(Modifier.width(8.dp))
                    Text("Generate Insights")
                }
            }

            // Display generated insights if available
            if (insights.isNotEmpty()) {
                item {
                    Text("🧠 Generated Insights", style = MaterialTheme.typography.titleMedium)
                }

                items(insights) { insight ->
                    Card(
                        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Text(
                            insight,
                            modifier = Modifier.padding(12.dp),
                            style = MaterialTheme.typography.bodyMedium
                        )
                    }
                }
            }
        }
    }
}
