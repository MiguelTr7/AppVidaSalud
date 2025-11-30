
package com.example.appvidasalud.data.remote

import retrofit2.Response
import retrofit2.http.GET

data class SlipAdvice(
    val slip: Advice
)

data class Advice(
    val id: Int,
    val advice: String
)

interface AdviceApi {
    @GET("advice")
    suspend fun getAdvice(): Response<SlipAdvice>
}
