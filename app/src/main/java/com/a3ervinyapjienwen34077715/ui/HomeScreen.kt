package com.a3ervinyapjienwen34077715.ui

import androidx.compose.foundation.Image
import androidx.compose.foundation.layout.*
import androidx.compose.material.icons.Icons
import androidx.compose.ui.graphics.Color
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.compose.ui.res.painterResource
import androidx.navigation.NavController
import com.a3ervinyapjienwen34077715.R
import com.a3ervinyapjienwen34077715.util.heifaTotalScore
import com.a3ervinyapjienwen34077715.utility.BottomNavBar
import com.a3ervinyapjienwen34077715.viewmodel.HomeScreenViewModel
import androidx.lifecycle.viewmodel.compose.viewModel

@Composable
fun HomeScreen(navController: NavController, userId: String) {
    val viewModel: HomeScreenViewModel = viewModel()
    val patient by viewModel.patient.collectAsState()

    // load patient data when screen starts (based on userId)
    LaunchedEffect(userId) {
        viewModel.loadPatient(userId)
    }

    // fallback if patient has no name yet
    val displayName = if (patient?.name.isNullOrBlank()) "User $userId" else patient?.name ?: "User $userId"

    // calculate overall HEIFA score using utility extension
    val foodScore = patient?.heifaTotalScore() ?: 0f

    Scaffold(
        bottomBar = { BottomNavBar(navController, userId) } // nav bar at bottom
    ) { innerPadding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
                .padding(16.dp)
        ) {

            // top greeting and Edit button
            Box(modifier = Modifier.fillMaxWidth()) {
                Column(modifier = Modifier.align(Alignment.TopStart)) {
                    Text("Hello,", style = MaterialTheme.typography.titleMedium)
                    Text(displayName, style = MaterialTheme.typography.headlineSmall)
                    Text(
                        "You've already filled in your Food Intake Questionnaire, but you can change details here:",
                        style = MaterialTheme.typography.bodySmall
                    )
                }

                // Edit button to return to questionnaire
                Button(
                    onClick = { navController.navigate("questionnaire/$userId") },
                    colors = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.primary),
                    contentPadding = PaddingValues(horizontal = 12.dp, vertical = 6.dp),
                    modifier = Modifier.align(Alignment.TopEnd)
                ) {
                    Icon(Icons.Default.Edit, contentDescription = "Edit", modifier = Modifier.size(18.dp))
                    Spacer(modifier = Modifier.width(4.dp))
                    Text("Edit", style = MaterialTheme.typography.labelLarge)
                }
            }

            Spacer(modifier = Modifier.height(16.dp))

            // food image
            Image(
                painter = painterResource(id = R.drawable.food_plate),
                contentDescription = "Food plate",
                modifier = Modifier
                    .fillMaxWidth()
                    .height(250.dp)
            )

            Spacer(modifier = Modifier.height(16.dp))

            // section heading + button to go to insights
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text("My Score", style = MaterialTheme.typography.titleMedium)
                TextButton(onClick = { navController.navigate("insights/$userId") }) {
                    Text("See all scores", style = MaterialTheme.typography.labelMedium)
                }
            }

            Spacer(modifier = Modifier.height(4.dp))

            // card displaying total HEIFA score
            Card(
                modifier = Modifier.fillMaxWidth(),
                elevation = CardDefaults.cardElevation(4.dp),
                colors = CardDefaults.cardColors(
                    containerColor = MaterialTheme.colorScheme.secondaryContainer
                )
            ) {
                Row(
                    modifier = Modifier.padding(16.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Icon(Icons.Default.ArrowUpward, contentDescription = null)
                    Spacer(modifier = Modifier.width(12.dp))
                    Column {
                        Text("Your Food Quality score")
                        Text(
                            "$foodScore/100",
                            color = Color(0xFF2E7D32),
                            style = MaterialTheme.typography.titleMedium
                        )
                    }
                }
            }

            Spacer(modifier = Modifier.height(16.dp))

            //HEIFA score explanation
            Text("What is the Food Quality Score?", style = MaterialTheme.typography.titleMedium)
            Spacer(modifier = Modifier.height(8.dp))
            Text(
                "Your Food Quality Score provides a snapshot of how well your eating patterns align with established food guidelines, helping you identify both strengths and opportunities for improvement in your diet.\n\n" +
                        "This personalized measurement considers various food groups including vegetables, fruits, whole grains, and proteins to give you practical insights for making healthier food choices.",
                style = MaterialTheme.typography.bodyMedium
            )
        }
    }
}
