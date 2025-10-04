package com.a3ervinyapjienwen34077715.viewmodel

import android.app.Application
import android.util.Log
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.a3ervinyapjienwen34077715.data.AppDatabase
import com.a3ervinyapjienwen34077715.data.model.Patient
import com.a3ervinyapjienwen34077715.util.heifaTotalScore
import com.a3ervinyapjienwen34077715.utility.*
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.launch
import kotlinx.coroutines.Dispatchers

class AdminViewModel(application: Application) : AndroidViewModel(application) {

    private val db = AppDatabase.getInstance(application) // get reference to Room database

    // avg scores for male and female
    private val _maleAvg = MutableStateFlow(0f)
    val maleAvg: StateFlow<Float> = _maleAvg

    private val _femaleAvg = MutableStateFlow(0f)
    val femaleAvg: StateFlow<Float> = _femaleAvg

    private val _allPatients = MutableStateFlow<List<Patient>>(emptyList()) // stores all patient data

    private val _insights = MutableStateFlow<List<String>>(emptyList()) // stores generated insights
    val insights: StateFlow<List<String>> = _insights

    // calculates average scores for each gender
    fun loadAverages() {
        viewModelScope.launch(Dispatchers.IO) {
            val patients = db.patientDao().getAllPatients()
            val males = patients.filter { it.sex.lowercase() == "male" }
            val females = patients.filter { it.sex.lowercase() == "female" }

            _maleAvg.value = if (males.isNotEmpty()) males.map { it.heifaTotalScore() }.average().toFloat() else 0f
            _femaleAvg.value = if (females.isNotEmpty()) females.map { it.heifaTotalScore() }.average().toFloat() else 0f
        }
    }

    // loads all patients from db and stores them in _allPatients
    fun loadAllPatients(onLoaded: (() -> Unit)? = null) {
        viewModelScope.launch(Dispatchers.IO) {
            val data = db.patientDao().getAllPatients()
            _allPatients.value = data
            if (data.isNotEmpty()) {
                Log.d("GeminiInsights", "Loaded ${data.size} patients.") // just for debug
            }
            onLoaded?.invoke() // optional callback after loading
        }
    }

    // generates insights using helper method and patient list
    fun generateInsights() {
        val patients = _allPatients.value
        if (patients.isEmpty()) {
            Log.w("GeminiInsights", "No patient data available yet.") // safety check
            return
        }

        viewModelScope.launch {
            val result = generateInsightsFromAll(patients) // uses Gemini or local logic
            _insights.value = result
        }
    }
}
