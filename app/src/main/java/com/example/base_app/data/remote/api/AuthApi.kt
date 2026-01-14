package com.example.base_app.data.remote.api

import com.example.base_app.data.remote.dto.LoginRequestDto
import com.example.base_app.data.remote.dto.RegisterRequestDto
import com.example.base_app.data.remote.dto.AuthResponseDto
import retrofit2.Response
import retrofit2.http.Body
import retrofit2.http.POST

interface AuthApi {
    @POST("auth/register")
    suspend fun register(@Body request: RegisterRequestDto): Response<AuthResponseDto>

    @POST("auth/login")
    suspend fun login(@Body request: LoginRequestDto): Response<AuthResponseDto>
}