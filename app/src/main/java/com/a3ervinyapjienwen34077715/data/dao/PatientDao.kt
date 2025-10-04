package com.a3ervinyapjienwen34077715.data.dao

import androidx.lifecycle.LiveData
import androidx.room.*
import com.a3ervinyapjienwen34077715.data.model.Patient

@Dao
interface PatientDao {

    // Returns a patient object based on their user ID
    @Query("SELECT * FROM patients WHERE userId = :userId")
    suspend fun getPatientById(userId: String): Patient?

    // Inserts a list of patients, replacing any existing records with the same userId
    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertAll(patients: List<Patient>)

    // Updates a specific patient record
    @Update
    suspend fun updatePatient(patient: Patient)

    // Gets a live list of all user IDs, sorted alphabetically
    @Query("SELECT userId FROM patients ORDER BY userId ASC")
    fun getAllUserIds(): LiveData<List<String>>

    // Returns all patient records as a regular list
    @Query("SELECT * FROM patients")
    fun getAllPatients(): List<Patient>

}
