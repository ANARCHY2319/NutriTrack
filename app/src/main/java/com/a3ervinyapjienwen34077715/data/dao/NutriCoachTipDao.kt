package com.a3ervinyapjienwen34077715.data.dao

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import com.a3ervinyapjienwen34077715.data.model.NutriCoachTip

@Dao
interface NutriCoachTipDao {

    // Adds a tip into the database, replacing it if one with the same primary key already exists
    @Insert(onConflict = OnConflictStrategy.REPLACE)
    fun insertTip(tip: NutriCoachTip)

    // Returns all tips for a specific user, ordered from newest to oldest by timestamp
    @Query("SELECT * FROM nutri_coach_tips WHERE userId = :userId ORDER BY timestamp DESC")
    fun getTipsForUser(userId: String): List<NutriCoachTip>
}
