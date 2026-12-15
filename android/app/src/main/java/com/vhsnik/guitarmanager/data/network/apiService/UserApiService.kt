package com.vhsnik.guitarmanager.data.network.apiService

import com.vhsnik.guitarmanager.data.network.model.AuthResponseDto
import com.vhsnik.guitarmanager.data.network.model.ChangePasswordRequestDto
import com.vhsnik.guitarmanager.data.network.model.UpdateProfileResponseDto
import com.vhsnik.guitarmanager.data.network.model.UserProfileResponseDto
import com.vhsnik.guitarmanager.data.network.model.UserUpdateRequestDto
import retrofit2.http.Body
import retrofit2.http.GET
import retrofit2.http.PUT

interface UserApiService {
    @GET("api/users/me")
    suspend fun getMe(): UserProfileResponseDto

    @PUT("api/users/me")
    suspend fun updateProfile(@Body body: UserUpdateRequestDto): UpdateProfileResponseDto

    @PUT("api/users/me/password")
    suspend fun changePassword(@Body body: ChangePasswordRequestDto): AuthResponseDto
}