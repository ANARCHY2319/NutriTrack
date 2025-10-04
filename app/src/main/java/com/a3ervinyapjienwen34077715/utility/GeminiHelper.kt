package com.a3ervinyapjienwen34077715.utility

import com.a3ervinyapjienwen34077715.BuildConfig
import com.google.ai.client.generativeai.GenerativeModel
import com.google.ai.client.generativeai.type.content
import com.a3ervinyapjienwen34077715.data.model.Patient
import com.a3ervinyapjienwen34077715.util.heifaTotalScore
import android.util.Log

suspend fun generateInsightsFromAll(patients: List<Patient>): List<String> {
    val model = GenerativeModel(
        modelName = "models/gemini-1.5-flash",
        apiKey = BuildConfig.GEMINI_API_KEY
    )

    Log.d("GeminiDebug", "All patients: $patients")

    val inputText = patients.joinToString("\n\n") { patient ->
        """
    Patient ID: ${patient.userId}
    Sex: ${patient.sex}
    Age: Not available
    Weight: Not available
    Dietary Summary:
      - Vegetables Score: ${patient.vegetablesScore}
      - Fruits Score: ${patient.fruitsScore}
      - Grains Score: ${patient.grainsScore}
      - Dairy Score: ${patient.dairyScore}
      - Meat Score: ${patient.meatScore}
      - Discretionary Foods Score: ${patient.discretionaryScore}
      - Water Score: ${patient.waterScore}
      - Saturated Fat Score: ${patient.saturatedFatScore}
      - Sodium Score: ${patient.sodiumScore}
      - Sugar Score: ${patient.sugarScore}
      - Alcohol Score: ${patient.alcoholScore}
      - HEIFA Score: ${patient.heifaTotalScore()}
    """.trimIndent()
    }

    val prompt = """
        You are a certified nutrition analyst. Based on the dietary intake and nutrient scores for the following patients, Identify exactly 3 clear and distinct insights. Format each insight starting with **1.**, **2.**, and **3.**, each followed by a short explanation. Focus on dietary imbalances, population-level insights, or potential risk factors.
        
        Patient data:
        $inputText
        
        """.trimIndent()
    Log.d("GeminiInput", "Prompt sent to Gemini:\n$prompt")

    return try {
        val response = model.generateContent(content { text(prompt) })
        val text = response.text ?: return listOf("Gemini returned an empty response.")

        Regex("""(?=\*\*\d\.)""")
            .split(text)
            .map { it.trim() }
            .filter { it.isNotBlank() }
            .take(3)

    } catch (e: Exception) {
        Log.e("GeminiError", "Error during Gemini insight generation: ${e.message}", e)
        listOf("Failed to generate insights. Please try again later.")
    }
}

