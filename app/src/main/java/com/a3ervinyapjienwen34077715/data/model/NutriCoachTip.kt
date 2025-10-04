package com.a3ervinyapjienwen34077715.data.model

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "nutri_coach_tips")
data class NutriCoachTip(
    @PrimaryKey(autoGenerate = true) val id: Int = 0,
    val userId: String,
    val tip: String,
    val timestamp: Long = System.currentTimeMillis()
)
