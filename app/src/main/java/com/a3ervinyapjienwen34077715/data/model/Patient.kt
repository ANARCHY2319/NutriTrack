package com.a3ervinyapjienwen34077715.data.model

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "patients")
data class Patient(
    @PrimaryKey val userId: String,
    val phoneNumber: String,
    val name: String?,
    val password: String?,
    val sex: String,

    val vegetablesScore: Double,
    val fruitsScore: Double,
    val grainsScore: Double,
    val wholeGrainsScore: Double,
    val meatScore: Double,
    val dairyScore: Double,
    val waterScore: Double,
    val unsaturatedFatScore: Double,
    val saturatedFatScore: Double,
    val sodiumScore: Double,
    val sugarScore: Double,
    val alcoholScore: Double,
    val discretionaryScore: Double
)
