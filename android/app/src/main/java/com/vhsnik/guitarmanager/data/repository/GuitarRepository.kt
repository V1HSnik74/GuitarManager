package com.vhsnik.guitarmanager.data.repository

import com.vhsnik.guitarmanager.data.network.NetworkCallHandler
import com.vhsnik.guitarmanager.data.network.NetworkResult
import com.vhsnik.guitarmanager.data.network.apiService.GuitarApiService
import com.vhsnik.guitarmanager.data.network.model.GuitarRequestDto
import com.vhsnik.guitarmanager.data.network.model.GuitarResponseDto
import kotlinx.coroutines.flow.Flow
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class GuitarRepository @Inject constructor(
    private val guitarApiService: GuitarApiService,
    private val networkCallHandler: NetworkCallHandler
) {
    suspend fun addGuitar(request: GuitarRequestDto): NetworkResult<GuitarResponseDto> =
        networkCallHandler.call { guitarApiService.addGuitar(request) }

    suspend fun updateGuitar(
        request: GuitarRequestDto,
        id: Long
    ): NetworkResult<GuitarResponseDto> =
        networkCallHandler.call { guitarApiService.updateGuitar(request, id) }

    suspend fun deleteGuitar(id: Long): NetworkResult<Unit> =
        networkCallHandler.call { guitarApiService.deleteGuitar(id) }

    fun getGuitarById(id: Long): Flow<NetworkResult<GuitarResponseDto>> {
        return networkCallHandler.callAsFlow {
            guitarApiService.getGuitarById(id)
        }
    }

    fun getAllGuitarsUser(): Flow<NetworkResult<List<GuitarResponseDto>>> {
        return networkCallHandler.callAsFlow {
            guitarApiService.getAllGuitarsUser()
        }
    }
}