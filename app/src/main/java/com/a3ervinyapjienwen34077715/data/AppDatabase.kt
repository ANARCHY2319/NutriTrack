package com.a3ervinyapjienwen34077715.data

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase
import com.a3ervinyapjienwen34077715.data.model.Patient
import com.a3ervinyapjienwen34077715.data.dao.PatientDao
import com.a3ervinyapjienwen34077715.data.model.FoodIntake
import com.a3ervinyapjienwen34077715.data.dao.FoodIntakeDao
import com.a3ervinyapjienwen34077715.data.dao.NutriCoachTipDao
import com.a3ervinyapjienwen34077715.data.model.NutriCoachTip

@Database(
    entities = [
        Patient::class,
        FoodIntake::class,
        NutriCoachTip::class
    ],
    version = 1
)
abstract class AppDatabase : RoomDatabase() {

    // Abstract getters for each DAO
    abstract fun patientDao(): PatientDao
    abstract fun foodIntakeDao(): FoodIntakeDao
    abstract fun nutriCoachTipDao(): NutriCoachTipDao

    companion object {
        @Volatile
        private var INSTANCE: AppDatabase? = null

        fun getInstance(context: Context): AppDatabase {
            return INSTANCE ?: synchronized(this) {
                val instance = Room.databaseBuilder(
                    context.applicationContext,
                    AppDatabase::class.java,
                    "nutritrack.db"
                ).build()
                INSTANCE = instance
                instance
            }
        }
    }
}



