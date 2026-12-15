package com.vhsnik.guitarmanager.data.network.model

import com.squareup.moshi.JsonClass

@JsonClass(generateAdapter = true)
data class UserProfileResponseDto(
    val id: Long,
    val username: String,
    val email: String
)

@JsonClass(generateAdapter = true)
data class UpdateProfileResponseDto(
    val user: UserProfileResponseDto,
    val accessToken: String
)

@JsonClass(generateAdapter = true)
data class UserUpdateRequestDto(
    val username: String,
    val email: String
)

@JsonClass(generateAdapter = true)
data class ChangePasswordRequestDto(
    val currentPassword: String,
    val newPassword: String
)