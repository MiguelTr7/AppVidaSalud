package com.example.appvidasalud.data.remote

import retrofit2.Response
import retrofit2.http.GET

data class AdviceSlip(
    val slip: AdviceContent
)

data class AdviceContent(
    val id: Int,
    val advice: String
)

interface HealthTipApi {

    @GET("advice")
    suspend fun getAdvice(): Response<AdviceSlip>
}
