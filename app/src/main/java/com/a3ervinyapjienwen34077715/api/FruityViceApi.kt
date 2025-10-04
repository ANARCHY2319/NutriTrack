package com.a3ervinyapjienwen34077715.api

import retrofit2.http.GET
import retrofit2.Response

data class Nutrition(
    val calories: Double,
    val fat: Double,
    val sugar: Double,
    val carbohydrates: Double,
    val protein: Double
)

data class FruitResponse(
    val name: String,
    val family: String,
    val genus: String,
    val nutritions: Nutrition
)

// Retrofit interface for the FruityVice API
interface FruityViceApi {
    // Performs a GET request to fetch all fruit data from the endpoint
    @GET("api/fruit/all")
    suspend fun getAllFruits(): Response<List<FruitResponse>>
}
