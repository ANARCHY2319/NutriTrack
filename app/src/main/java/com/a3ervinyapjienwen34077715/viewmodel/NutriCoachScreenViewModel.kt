package com.a3ervinyapjienwen34077715.viewmodel

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.a3ervinyapjienwen34077715.api.RetrofitInstance
import com.a3ervinyapjienwen34077715.data.AppDatabase
import com.a3ervinyapjienwen34077715.data.model.NutriCoachTip
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.launch
import com.a3ervinyapjienwen34077715.utility.generateTipFromGemini

class NutriCoachScreenViewModel(application: Application) : AndroidViewModel(application) {
    private val db = AppDatabase.getInstance(application) // access to Room DB

    private val _fruitScore = MutableStateFlow<Float?>(null) // user's fruit score from DB
    val fruitScore: StateFlow<Float?> = _fruitScore

    private val _fruitData = MutableStateFlow<String>("") // formatted fruit nutrition info
    val fruitData: StateFlow<String> = _fruitData

    private val _genaiTip = MutableStateFlow<String>("") // current generated GenAI tip
    val genaiTip: StateFlow<String> = _genaiTip

    private val _tipHistory = MutableStateFlow<List<NutriCoachTip>>(emptyList()) // stored tip history
    val tipHistory: StateFlow<List<NutriCoachTip>> = _tipHistory

    private val _fruitSuggestions = MutableStateFlow<List<String>>(emptyList()) // unused – can be hooked to autocomplete
    val fruitSuggestions: StateFlow<List<String>> = _fruitSuggestions

    private val _allFruits = MutableStateFlow<List<String>>(emptyList()) // cached list of fruit names from API
    val allFruits: StateFlow<List<String>> = _allFruits

    // retrieves user's fruit score from database
    fun loadFruitScore(userId: String) {
        viewModelScope.launch(Dispatchers.IO) {
            val patient = db.patientDao().getPatientById(userId)
            _fruitScore.value = patient?.fruitsScore?.toFloat()
        }
    }

    // fetches and formats nutrition info for a specific fruit
    fun fetchFruitInfo(fruitName: String) {
        viewModelScope.launch(Dispatchers.IO) {
            try {
                val response = RetrofitInstance.api.getAllFruits()
                if (response.isSuccessful) {
                    val fruits = response.body()
                    val match = fruits?.firstOrNull {
                        it.name.equals(fruitName.trim(), ignoreCase = true)
                    }

                    if (match != null) {
                        val display = """
                            🍎 Fruit: ${match.name}
                            👪 Family: ${match.family}
                            🧬 Genus: ${match.genus}
                            🔥 Calories: ${"%.0f".format(match.nutritions.calories)}
                            🧈 Fat: ${"%.1f".format(match.nutritions.fat)}
                            🍬 Sugar: ${"%.1f".format(match.nutritions.sugar)}
                            🍞 Carbs: ${"%.1f".format(match.nutritions.carbohydrates)}
                            💪 Protein: ${"%.1f".format(match.nutritions.protein)}
                        """.trimIndent()
                        _fruitData.value = display
                    } else {
                        _fruitData.value = "Fruit not found in database."
                    }
                } else {
                    _fruitData.value = "Error: ${response.code()} ${response.message()}"
                }
            } catch (e: Exception) {
                _fruitData.value = "Failed to load fruit info: ${e.message}"
            }
        }
    }

    // generates and stores a motivational tip using Gemini AI, then refreshes tip history
    fun generateTip(userId: String, contextInfo: String = "You’ve been tracking your meals.") {
        viewModelScope.launch(Dispatchers.IO) {
            val tip = generateTipFromGemini(contextInfo)
            db.nutriCoachTipDao().insertTip(NutriCoachTip(userId = userId, tip = tip))
            _genaiTip.value = tip
            refreshTipHistory(userId)
        }
    }

    // reloads all tips previously generated for this user
    fun refreshTipHistory(userId: String) {
        viewModelScope.launch(Dispatchers.IO) {
            val tips = db.nutriCoachTipDao().getTipsForUser(userId)
            _tipHistory.value = tips
        }
    }

    // loads all fruits from the FruityVice API and caches their names
    fun loadFruitSuggestions() {
        viewModelScope.launch(Dispatchers.IO) {
            try {
                val response = RetrofitInstance.api.getAllFruits()
                if (response.isSuccessful) {
                    val fruitList = response.body()?.map { it.name } ?: emptyList()
                    _allFruits.value = fruitList
                } else {
                    _allFruits.value = emptyList()
                }
            } catch (e: Exception) {
                _allFruits.value = emptyList()
            }
        }
    }
}
