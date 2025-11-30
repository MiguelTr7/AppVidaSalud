package com.example.appvidasalud.data.remote

import retrofit2.Retrofit
import retrofit2.converter.gson.GsonConverterFactory

object AdviceRetrofitInstance {

    private const val BASE_URL = "https://api.adviceslip.com/"

    val api: AdviceApi by lazy {
        Retrofit.Builder()
            .baseUrl(BASE_URL)
            .addConverterFactory(GsonConverterFactory.create())
            .build()
            .create(AdviceApi::class.java)
    }
}
