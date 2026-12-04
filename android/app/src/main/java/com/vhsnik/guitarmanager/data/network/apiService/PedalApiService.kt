package com.vhsnik.guitarmanager.data.network.apiService

import com.vhsnik.guitarmanager.data.network.model.PedalRequestDto
import com.vhsnik.guitarmanager.data.network.model.PedalResponseDto
import retrofit2.http.Body
import retrofit2.http.DELETE
import retrofit2.http.GET
import retrofit2.http.POST
import retrofit2.http.PUT
import retrofit2.http.Path

interface PedalApiService {
    @POST("api/pedals")
    suspend fun addPedal(@Body body: PedalRequestDto): PedalResponseDto

    @PUT("api/pedals/{id}")
    suspend fun updatePedal(@Body body: PedalRequestDto, @Path("id") id: Long): PedalResponseDto

    @DELETE("api/pedals/{id}")
    suspend fun deletePedal(@Path("id") id: Long)

    @GET("api/pedals/{id}")
    suspend fun getPedalById(@Path("id") id: Long): PedalResponseDto

    @GET("api/pedals")
    suspend fun getAllPedalsUser(): List<PedalResponseDto>

    @GET("api/pedals/admin")
    suspend fun getAllPedalsAdmin(): List<PedalResponseDto>

    @DELETE("api/pedals/admin/{id}")
    suspend fun deletePedalAdmin(@Path("id") id: Long)
}