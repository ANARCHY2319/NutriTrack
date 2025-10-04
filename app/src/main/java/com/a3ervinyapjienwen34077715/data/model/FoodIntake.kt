package com.a3ervinyapjienwen34077715.data.model

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "food_intake")
data class FoodIntake(

    @PrimaryKey val userId: String,
    val selectedFoods: String,
    val persona: String,
    val mealTime: String,
    val sleepTime: String,
    val wakeTime: String
)
