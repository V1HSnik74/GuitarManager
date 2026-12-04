package com.vhsnik.guitarmanager.data.network.apiService

import com.vhsnik.guitarmanager.data.network.model.CabRequestDto
import com.vhsnik.guitarmanager.data.network.model.CabResponseDto
import retrofit2.http.Body
import retrofit2.http.DELETE
import retrofit2.http.GET
import retrofit2.http.POST
import retrofit2.http.PUT
import retrofit2.http.Path

interface CabApiService {
    @POST("api/cabs")
    suspend fun addCab(@Body body: CabRequestDto): CabResponseDto

    @PUT("api/cabs/{id}")
    suspend fun updateCab(@Body body: CabRequestDto, @Path("id") id: Long): CabResponseDto

    @DELETE("api/cabs/{id}")
    suspend fun deleteCab(@Path("id") id: Long)

    @GET("api/cabs/{id}")
    suspend fun getCabById(@Path("id") id: Long): CabResponseDto

    @GET("api/cabs")
    suspend fun getAllCabsUser(): List<CabResponseDto>

    @GET("api/cabs/admin")
    suspend fun getAllCabsAdmin(): List<CabResponseDto>

    @DELETE("api/cabs/admin/{id}")
    suspend fun deleteCabAdmin(@Path("id") id: Long)
}