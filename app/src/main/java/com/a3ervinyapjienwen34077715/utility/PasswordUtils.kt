package com.a3ervinyapjienwen34077715.utility

import androidx.compose.ui.graphics.Color

enum class PasswordStrength(val label: String, val color: Color, val progress: Float) {
    WEAK("Weak", Color(0xFFD32F2F), 0.33f),
    MEDIUM("Medium", Color(0xFFFFA000), 0.66f),
    STRONG("Strong", Color(0xFF388E3C), 1.0f),
    EMPTY("", Color.Transparent, 0f)
}

fun evaluatePasswordStrength(password: String): PasswordStrength {
    val hasLetter = password.any { it.isLetter() }
    val hasDigit = password.any { it.isDigit() }
    val hasSymbol = password.any { !it.isLetterOrDigit() }

    return when {
        password.isBlank() -> PasswordStrength.EMPTY
        password.length <= 6 -> PasswordStrength.WEAK
        password.length > 8 && hasLetter && hasDigit && hasSymbol -> PasswordStrength.STRONG
        hasLetter && hasDigit -> PasswordStrength.MEDIUM
        else -> PasswordStrength.WEAK
    }
}
