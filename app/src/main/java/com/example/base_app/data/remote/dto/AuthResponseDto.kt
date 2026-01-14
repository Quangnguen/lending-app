package com.example.base_app.data.remote.dto

import com.google.gson.annotations.SerializedName

data class AuthResponseDto(
    @SerializedName("data")
    val data: AuthDataDto?,
    @SerializedName("statusCode")
    val statusCode: Int?,
    @SerializedName("message")
    val message: String?
)

data class AuthDataDto(
    @SerializedName("user")
    val user: UserDto?,
    @SerializedName("accessToken")
    val accessToken: String?,
    @SerializedName("refreshToken")
    val refreshToken: String?,
    @SerializedName("accessTokenExpires")
    val accessTokenExpires: String?,
    @SerializedName("refreshTokenExpires")
    val refreshTokenExpires: String?
)