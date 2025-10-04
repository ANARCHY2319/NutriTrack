package com.a3ervinyapjienwen34077715.viewmodel

import android.app.Application
import androidx.lifecycle.*
import androidx.room.Room
import com.a3ervinyapjienwen34077715.data.AppDatabase
import com.a3ervinyapjienwen34077715.data.model.Patient
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch

class PatientViewModel(application: Application) : AndroidViewModel(application) {

    // initializes the Room database instance
    private val db = Room.databaseBuilder(
        application,
        AppDatabase::class.java,
        "nutritrack.db"
    ).build()

    private val _patient = MutableLiveData<Patient?>() // holds validated patient object
    val patient: LiveData<Patient?> = _patient

    val allUserIds: LiveData<List<String>> = db.patientDao().getAllUserIds() // list of all registered user IDs

    // fetches and sets patient based on user ID (used during login/validation)
    fun validateUser(userId: String) {
        viewModelScope.launch(Dispatchers.IO) {
            val found = db.patientDao().getPatientById(userId)
            _patient.postValue(found)
        }
    }

    // updates an existing patient in the database
    fun updatePatient(patient: Patient) {
        viewModelScope.launch(Dispatchers.IO) {
            db.patientDao().updatePatient(patient)
        }
    }
}
