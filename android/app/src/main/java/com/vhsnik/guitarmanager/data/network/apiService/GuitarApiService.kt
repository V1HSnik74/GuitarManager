package com.vhsnik.guitarmanager.data.network.apiService

import com.vhsnik.guitarmanager.data.network.model.GuitarRequestDto
import com.vhsnik.guitarmanager.data.network.model.GuitarResponseDto
import retrofit2.http.Body
import retrofit2.http.DELETE
import retrofit2.http.GET
import retrofit2.http.POST
import retrofit2.http.PUT
import retrofit2.http.Path

interface GuitarApiService {
    @POST("api/guitars")
    suspend fun addGuitar(@Body body: GuitarRequestDto): GuitarResponseDto

    @PUT("api/guitars/{id}")
    suspend fun updateGuitar(@Body body: GuitarRequestDto, @Path("id") id: Long): GuitarResponseDto

    @DELETE("api/guitars/{id}")
    suspend fun deleteGuitar(@Path("id") id: Long)

    @GET("api/guitars/{id}")
    suspend fun getGuitarById(@Path("id") id: Long): GuitarResponseDto

    @GET("api/guitars")
    suspend fun getAllGuitarsUser(): List<GuitarResponseDto>

    @GET("api/guitars/admin")
    suspend fun getAllGuitarsAdmin(): List<GuitarResponseDto>

    @DELETE("api/guitars/admin/{id}")
    suspend fun deleteGuitarAdmin(@Path("id") id: Long)
}