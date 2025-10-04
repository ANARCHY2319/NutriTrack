package com.a3ervinyapjienwen34077715.viewmodel

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.a3ervinyapjienwen34077715.data.AppDatabase
import com.a3ervinyapjienwen34077715.data.model.FoodIntake
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext

class QuestionnaireScreenViewModel(application: Application) : AndroidViewModel(application) {
    private val db = AppDatabase.getInstance(application) // get database instance

    // UI state variables
    val selectedFoods = mutableMapOf<String, Boolean>() // map of selected food categories
    var selectedPersona: String = ""
    var mealTime: String = ""
    var sleepTime: String = ""
    var wakeTime: String = ""

    // loads existing FoodIntake from DB into UI state
    fun loadFoodIntake(userId: String, onLoaded: () -> Unit) {
        viewModelScope.launch(Dispatchers.IO) {
            val foodIntake = db.foodIntakeDao().getFoodIntake(userId)
            if (foodIntake != null) {
                foodIntake.selectedFoods.split(",").forEach {
                    selectedFoods[it] = true // mark foods as selected
                }
                selectedPersona = foodIntake.persona
                mealTime = foodIntake.mealTime
                sleepTime = foodIntake.sleepTime
                wakeTime = foodIntake.wakeTime
            }
            withContext(Dispatchers.Main) {
                onLoaded() // callback to update UI
            }
        }
    }

    // saves the current UI state as a FoodIntake entry into DB
    fun saveFoodIntake(userId: String, onComplete: () -> Unit) {
        val foods = selectedFoods.filterValues { it }.keys.joinToString(",") // join selected food names
        val intake = FoodIntake(
            userId = userId,
            selectedFoods = foods,
            persona = selectedPersona,
            mealTime = mealTime,
            sleepTime = sleepTime,
            wakeTime = wakeTime
        )
        viewModelScope.launch(Dispatchers.IO) {
            db.foodIntakeDao().insertFoodIntake(intake)
            withContext(Dispatchers.Main) {
                onComplete() // callback to notify save completion
            }
        }
    }

    // checks if current selections are valid
    fun isValid(): Boolean {
        val hasFood = selectedFoods.any { it.value } // at least one food selected
        val hasPersona = selectedPersona.isNotBlank() // persona selected
        val noTimeConflict = mealTime != sleepTime && sleepTime != wakeTime && mealTime != wakeTime // time logic check
        return hasFood && hasPersona && noTimeConflict
    }
}
