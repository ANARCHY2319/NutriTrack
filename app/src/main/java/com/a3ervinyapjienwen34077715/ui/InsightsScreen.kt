package com.a3ervinyapjienwen34077715.ui

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.*
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.runtime.livedata.observeAsState
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.*
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavController
import androidx.navigation.compose.currentBackStackEntryAsState
import com.a3ervinyapjienwen34077715.utility.BottomNavBar
import com.a3ervinyapjienwen34077715.viewmodel.InsightsScreenViewModel
import com.a3ervinyapjienwen34077715.viewmodel.SortOption
import java.util.Locale

// holds the score info for each food category
data class FoodCategoryScore(val category: String, val score: Float, val maxScore: Int)

@Composable
fun InsightsScreen(navController: NavController, userId: String) {
    val context = LocalContext.current
    val backStackEntry = navController.currentBackStackEntryAsState().value
    val userId = backStackEntry?.arguments?.getString("userId") ?: "0000"

    val viewModel: InsightsScreenViewModel = viewModel()

    // observe LiveData the Compose way
    val patient by viewModel.patient.observeAsState()
    val categoryScores by viewModel.categoryScores.observeAsState(emptyList())
    val totalScore by viewModel.totalScore.observeAsState(0f)

    // trigger data load on screen enter or userId change
    LaunchedEffect(userId) {
        viewModel.loadPatient(userId)
    }

    Scaffold(
        bottomBar = { BottomNavBar(navController, userId) }
    ) { innerPadding ->
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {

            item {
                Text("Insights: Food Score", fontSize = 20.sp, style = MaterialTheme.typography.titleLarge)
            }

            // sort dropdown
            item {
                var sortExpanded by remember { mutableStateOf(false) }
                val currentSort = viewModel.sortOption

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Text("Sort by:", style = MaterialTheme.typography.labelLarge)
                    Box {
                        Button(onClick = { sortExpanded = true }) {
                            Text(currentSort.name.replace("_", " ").lowercase().replaceFirstChar { it.uppercase() })
                            Icon(Icons.Default.ArrowDropDown, contentDescription = null)
                        }
                        DropdownMenu(expanded = sortExpanded, onDismissRequest = { sortExpanded = false }) {
                            DropdownMenuItem(text = { Text("Default") }, onClick = {
                                viewModel.sortOption = SortOption.DEFAULT
                                viewModel.applySort()
                                sortExpanded = false
                            })
                            DropdownMenuItem(text = { Text("Alphabetical") }, onClick = {
                                viewModel.sortOption = SortOption.ALPHABETICAL
                                viewModel.applySort()
                                sortExpanded = false
                            })
                            DropdownMenuItem(text = { Text("Strongest → Weakest") }, onClick = {
                                viewModel.sortOption = SortOption.STRONGEST_FIRST
                                viewModel.applySort()
                                sortExpanded = false
                            })
                            DropdownMenuItem(text = { Text("Weakest → Strongest") }, onClick = {
                                viewModel.sortOption = SortOption.WEAKEST_FIRST
                                viewModel.applySort()
                                sortExpanded = false
                            })
                        }
                    }
                }
            }

            // list of category bars
            items(categoryScores) { item ->
                Column {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Text(item.category)
                        Text(String.format(Locale.US, "%.2f/%.0f", item.score, item.maxScore.toFloat()))
                    }
                    LinearProgressIndicator(
                        progress = { (item.score / item.maxScore).coerceIn(0f, 1f) },
                        modifier = Modifier.fillMaxWidth(),
                        color = MaterialTheme.colorScheme.primary
                    )
                }
            }

            item { HorizontalDivider(modifier = Modifier.padding(vertical = 8.dp)) }

            // total score bar
            item {
                Column {
                    Row(Modifier.fillMaxWidth(), Arrangement.SpaceBetween) {
                        Text("Total Food Quality Score", style = MaterialTheme.typography.titleMedium)
                        Text(String.format(Locale.US, "%.2f/%.0f", totalScore, 100f))
                    }
                    LinearProgressIndicator(
                        progress = { (totalScore / 100f).coerceIn(0f, 1f) },
                        modifier = Modifier.fillMaxWidth(),
                        color = MaterialTheme.colorScheme.primary,
                        trackColor = MaterialTheme.colorScheme.surfaceVariant
                    )
                }
            }

            // share button
            item {
                Spacer(modifier = Modifier.height(24.dp))
                Button(
                    onClick = {
                        val shareIntent = android.content.Intent(android.content.Intent.ACTION_SEND).apply {
                            type = "text/plain"
                            putExtra(
                                android.content.Intent.EXTRA_TEXT,
                                "My NutriTrack total score is %.2f out of 100!".format(totalScore)
                            )
                        }
                        context.startActivity(android.content.Intent.createChooser(shareIntent, "Share via"))
                    },
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Icon(Icons.Default.Share, contentDescription = null)
                    Spacer(modifier = Modifier.width(8.dp))
                    Text("Share with someone")
                }
            }

            // next nav button
            item {
                Button(
                    onClick = { navController.navigate("nutricoach/$userId") },
                    modifier = Modifier.fillMaxWidth(),
                    colors = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.primary)
                ) {
                    Icon(Icons.Default.ArrowForward, contentDescription = null)
                    Spacer(modifier = Modifier.width(8.dp))
                    Text("Improve my diet!")
                }
            }
        }
    }
}
