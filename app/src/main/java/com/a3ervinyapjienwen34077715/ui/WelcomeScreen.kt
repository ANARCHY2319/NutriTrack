package com.a3ervinyapjienwen34077715.ui

import android.content.Context
import androidx.compose.foundation.Image
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.text.ClickableText
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalUriHandler
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.navigation.NavController
import com.a3ervinyapjienwen34077715.R
import androidx.compose.ui.platform.LocalContext

@Composable
fun WelcomeScreen(navController: NavController) {

    val context = LocalContext.current

    // Automatically skip to Home screen if user is already logged in
    LaunchedEffect(Unit) {
        val prefs = context.getSharedPreferences("app_prefs", Context.MODE_PRIVATE)
        val userId = prefs.getString("logged_in_user", null)
        if (userId != null) {
            navController.navigate("home/$userId") {
                popUpTo("welcome") { inclusive = true } // Clears welcome from backstack
            }
        }
    }

    //If not logged in, show welcome screen as usual
    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(24.dp),
        verticalArrangement = Arrangement.SpaceBetween,
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Spacer(modifier = Modifier.height(40.dp))

        Column(horizontalAlignment = Alignment.CenterHorizontally) {
            // Top: Logo, title, disclaimer
            Image(
                painter = painterResource(id = R.drawable.logo),
                contentDescription = "NutriTrack Logo",
                modifier = Modifier
                    .size(300.dp)
            )

            Spacer(modifier = Modifier.height(16.dp))

            Text(
                text = "NutriTrack",
                fontSize = 28.sp,
                fontWeight = FontWeight.Bold
            )

            Spacer(modifier = Modifier.height(24.dp))

            // disclaimer text
            Text(
                text = "This app provides general health and nutrition information\n" +
                        "for educational purposes only. It is not intended as\n" +
                        "medical advice, diagnosis, or treatment. Always consult a\n" +
                        "qualified healthcare professional before making any\n" +
                        "changes to your diet, exercise, or health regimen.\n" +
                        "Use this app at your own risk.",
                textAlign = TextAlign.Center,
                fontSize = 14.sp
            )

            Spacer(modifier = Modifier.height(12.dp))

            val uriHandler = LocalUriHandler.current
            //clickable link
            ClickableText(
                text = AnnotatedString("https://www.monash.edu/medicine/scs/nutrition/clinics/nutrition"),
                style = TextStyle(
                    color = Color.Blue,
                    fontSize = 14.sp
                ),
                onClick = {
                    uriHandler.openUri("https://www.monash.edu/medicine/scs/nutrition/clinics/nutrition")
                }
            )


        }

        Column(horizontalAlignment = Alignment.CenterHorizontally) {
            // Login button
            Button(
                onClick = { navController.navigate("login") },
                modifier = Modifier
                    .fillMaxWidth()
                    .height(50.dp)
            ) {
                Text("Login")
            }

            Spacer(modifier = Modifier.height(16.dp))


            Text(
                text = "Designed ️ by Ervin Yap (34077715)",
                fontSize = 12.sp,
                textAlign = TextAlign.Center
            )
        }
    }
}

