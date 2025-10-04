package com.a3ervinyapjienwen34077715.api

import retrofit2.Retrofit
import retrofit2.converter.gson.GsonConverterFactory

// provides a Retrofit instance across the app
object RetrofitInstance {
    val api: FruityViceApi by lazy {
        Retrofit.Builder()
            .baseUrl("https://www.fruityvice.com/")
            .addConverterFactory(GsonConverterFactory.create())
            .build()
            .create(FruityViceApi::class.java)
    }
}
