package com.a3ervinyapjienwen34077715.data.dao

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import com.a3ervinyapjienwen34077715.data.model.FoodIntake

@Dao
interface FoodIntakeDao {

    // Inserts or replaces a user's food intake data
    @Insert(onConflict = OnConflictStrategy.REPLACE)
    fun insertFoodIntake(foodIntake: FoodIntake)

    // Fetches the food intake record for a specific user ID
    @Query("SELECT * FROM food_intake WHERE userId = :userId LIMIT 1")
    fun getFoodIntake(userId: String): FoodIntake?
}
