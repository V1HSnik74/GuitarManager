package com.vhsnik.guitarmanager.data.network.apiService

import com.vhsnik.guitarmanager.data.network.model.AmpRequestDto
import com.vhsnik.guitarmanager.data.network.model.AmpResponseDto
import retrofit2.http.Body
import retrofit2.http.DELETE
import retrofit2.http.GET
import retrofit2.http.POST
import retrofit2.http.PUT
import retrofit2.http.Path

interface AmpApiService {
    @POST("api/amps")
    suspend fun addAmp(@Body body: AmpRequestDto): AmpResponseDto

    @PUT("api/amps/{id}")
    suspend fun updateAmp(@Body body: AmpRequestDto, @Path("id") id: Long): AmpResponseDto

    @DELETE("api/amps/{id}")
    suspend fun deleteAmp(@Path("id") id: Long)

    @GET("api/amps/{id}")
    suspend fun getAmpById(@Path("id") id: Long): AmpResponseDto

    @GET("api/amps")
    suspend fun getAllAmpsUser(): List<AmpResponseDto>

    @GET("api/amps/admin")
    suspend fun getAllAmpsAdmin(): List<AmpResponseDto>

    @DELETE("api/amps/admin/{id}")
    suspend fun deleteAmpAdmin(@Path("id") id: Long)
}