package com.a3ervinyapjienwen34077715.viewmodel

import android.app.Application
import androidx.lifecycle.*
import com.a3ervinyapjienwen34077715.data.AppDatabase
import com.a3ervinyapjienwen34077715.data.model.Patient
import com.a3ervinyapjienwen34077715.ui.FoodCategoryScore
import com.a3ervinyapjienwen34077715.util.getCategoryScoresFromPatient
import com.a3ervinyapjienwen34077715.util.heifaTotalScore
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch

class InsightsScreenViewModel(
    application: Application,
    private val savedStateHandle: SavedStateHandle
) : AndroidViewModel(application) {

    private val db = AppDatabase.getInstance(application) // get database instance

    private val _patient = MutableLiveData<Patient?>() // holds current patient data
    val patient: LiveData<Patient?> = _patient

    private val _originalScores = mutableListOf<FoodCategoryScore>() // stores raw scores (unsorted)
    private val _categoryScores = MutableLiveData<List<FoodCategoryScore>>() // exposed sorted scores
    val categoryScores: LiveData<List<FoodCategoryScore>> = _categoryScores

    private val _totalScore = MutableLiveData<Float>() // HEIFA total score
    val totalScore: LiveData<Float> = _totalScore

    val SORT_KEY = "sort_option" // key used to save current sort option in SavedStateHandle

    // getter/setter for current sort option (backed by SavedStateHandle)
    var sortOption: SortOption
        get() = savedStateHandle.get<String>(SORT_KEY)?.let { SortOption.valueOf(it) } ?: SortOption.DEFAULT
        set(value) {
            savedStateHandle[SORT_KEY] = value.name
        }

    // loads patient data and computes scores
    fun loadPatient(userId: String) {
        viewModelScope.launch(Dispatchers.IO) {
            val patientData = db.patientDao().getPatientById(userId)
            _patient.postValue(patientData)

            if (patientData != null) {
                val scores = getCategoryScoresFromPatient(patientData) // convert patient data to category scores
                _originalScores.clear()
                _originalScores.addAll(scores)
                _totalScore.postValue(patientData.heifaTotalScore()) // compute total HEIFA score
                applySort() // apply current sort
            }
        }
    }

    // applies selected sort option to the original scores list
    fun applySort() {
        val sorted = when (sortOption) {
            SortOption.ALPHABETICAL -> _originalScores.sortedBy { it.category }
            SortOption.STRONGEST_FIRST -> _originalScores.sortedByDescending { it.score / it.maxScore }
            SortOption.WEAKEST_FIRST -> _originalScores.sortedBy { it.score / it.maxScore }
            SortOption.DEFAULT -> _originalScores
        }
        _categoryScores.postValue(sorted) // post sorted list to LiveData
    }
}

// options for sorting category scores
enum class SortOption {
    DEFAULT, ALPHABETICAL, STRONGEST_FIRST, WEAKEST_FIRST
}
