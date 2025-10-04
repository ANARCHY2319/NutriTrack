package com.a3ervinyapjienwen34077715.utility

import com.google.ai.client.generativeai.GenerativeModel
import com.google.ai.client.generativeai.type.content
import com.a3ervinyapjienwen34077715.BuildConfig
import android.util.Log

suspend fun generateTipFromGemini(contextInfo: String): String {
    return try {
        val model = GenerativeModel(
            modelName = "models/gemini-1.5-flash",
            apiKey = BuildConfig.GEMINI_API_KEY
        )

        val prompt = """
            You are a friendly and encouraging nutrition coach.
            Based on this context: "$contextInfo",
            generate one short motivational health tip.
            Keep it practical, positive and no more than 2 sentences.
        """.trimIndent()

        val response = model.generateContent(content { text(prompt) })
        response.text?.trim() ?: "You're doing great! Keep it up."
    } catch (e: Exception) {
        Log.e("GeminiTipError", "Failed to generate tip: ${e.message}", e)
        return "Couldn't generate a tip at the moment. Try again later!"
    }
}