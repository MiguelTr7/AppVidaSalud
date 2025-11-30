package com.example.appvidasalud.data.remote

import retrofit2.Response
import retrofit2.http.Body
import retrofit2.http.GET
import retrofit2.http.POST

interface VidaSaludApi {

    @POST("auth/register")
    suspend fun register(@Body body: RegisterRequest): Response<Void>


    @POST("auth/login")
    suspend fun login(@Body body: LoginRequest): Response<LoginResponse>

    @GET("posts")
    suspend fun getPosts(): Response<List<PostDto>>

}
