package com.a3ervinyapjienwen34077715.viewmodel

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.a3ervinyapjienwen34077715.data.AppDatabase
import com.a3ervinyapjienwen34077715.data.model.Patient
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.launch

class HomeScreenViewModel(application: Application) : AndroidViewModel(application) {
    private val db = AppDatabase.getInstance(application)

    private val _patient = MutableStateFlow<Patient?>(null)
    val patient: StateFlow<Patient?> = _patient

    fun loadPatient(userId: String) {
        viewModelScope.launch {
            val found = db.patientDao().getPatientById(userId)
            _patient.value = found
        }
    }
}
