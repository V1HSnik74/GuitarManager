package com.vhsnik.guitarmanager.data.network.model

import com.squareup.moshi.JsonClass

@JsonClass(generateAdapter = true)
data class LoginRequestDto(val login: String, val password: String)

@JsonClass(generateAdapter = true)
data class AuthResponseDto(
    val accessToken: String,
    val refreshToken: String,
    val expiresIn: Long
)

@JsonClass(generateAdapter = true)
data class RefreshRequestDto(val refreshToken: String)

@JsonClass(generateAdapter = true)
data class RegisterRequestDto(
    val username: String,
    val email: String,
    val password: String
)
