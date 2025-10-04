package com.a3ervinyapjienwen34077715.util

import com.a3ervinyapjienwen34077715.data.model.Patient
import com.a3ervinyapjienwen34077715.ui.FoodCategoryScore

fun Patient.heifaTotalScore(): Float {
    return vegetablesScore.toFloat() + fruitsScore.toFloat() + grainsScore.toFloat() +
            wholeGrainsScore.toFloat() + meatScore.toFloat() + dairyScore.toFloat() +
            waterScore.toFloat() + unsaturatedFatScore.toFloat() + saturatedFatScore.toFloat() +
            sodiumScore.toFloat() + sugarScore.toFloat() + alcoholScore.toFloat() + discretionaryScore.toFloat()
}

fun getCategoryScoresFromPatient(patient: Patient): List<FoodCategoryScore> {
    return listOf(
        FoodCategoryScore("Vegetables", patient.vegetablesScore.toFloat(), 10),
        FoodCategoryScore("Fruits", patient.fruitsScore.toFloat(), 10),
        FoodCategoryScore("Grains & Cereals", patient.grainsScore.toFloat(), 10),
        FoodCategoryScore("Whole Grains", patient.wholeGrainsScore.toFloat(), 10),
        FoodCategoryScore("Meat & Alternatives", patient.meatScore.toFloat(), 10),
        FoodCategoryScore("Dairy", patient.dairyScore.toFloat(), 10),
        FoodCategoryScore("Water", patient.waterScore.toFloat(), 5),
        FoodCategoryScore("Unsaturated Fats", patient.unsaturatedFatScore.toFloat(), 10),
        FoodCategoryScore("Saturated Fats", patient.saturatedFatScore.toFloat(), 10),
        FoodCategoryScore("Sodium", patient.sodiumScore.toFloat(), 10),
        FoodCategoryScore("Sugar", patient.sugarScore.toFloat(), 10),
        FoodCategoryScore("Alcohol", patient.alcoholScore.toFloat(), 5),
        FoodCategoryScore("Discretionary Foods", patient.discretionaryScore.toFloat(), 10)
    )
}
