package com.vhsnik.guitarmanager.data.network.apiService

import com.vhsnik.guitarmanager.data.network.model.GenerateSetupRequestDto
import com.vhsnik.guitarmanager.data.network.model.SetupRequestDto
import com.vhsnik.guitarmanager.data.network.model.SetupResponseDto
import retrofit2.http.Body
import retrofit2.http.DELETE
import retrofit2.http.GET
import retrofit2.http.POST
import retrofit2.http.PUT
import retrofit2.http.Path

interface SetupApiService {
    @POST("api/setups")
    suspend fun addSetup(@Body body: SetupRequestDto): SetupResponseDto

    @PUT("api/setups/{id}")
    suspend fun updateSetup(@Body body: SetupRequestDto, @Path("id") id: Long): SetupResponseDto

    @DELETE("api/setups/{id}")
    suspend fun deleteSetup(@Path("id") id: Long)

    @GET("api/setups/{id}")
    suspend fun getSetupById(@Path("id") id: Long): SetupResponseDto

    @GET("api/setups")
    suspend fun getAllSetupsUser(): List<SetupResponseDto>

    @GET("api/setups/admin")
    suspend fun getAllSetupsAdmin(): List<SetupResponseDto>

    @DELETE("api/setups/admin/{id}")
    suspend fun deleteSetupAdmin(@Path("id") id: Long)

    @POST("api/setups/generate")
    suspend fun generateSetup(@Body body: GenerateSetupRequestDto): SetupRequestDto
}