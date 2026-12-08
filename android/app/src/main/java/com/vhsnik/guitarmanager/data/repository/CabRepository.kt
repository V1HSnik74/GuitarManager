package com.vhsnik.guitarmanager.data.repository

import com.vhsnik.guitarmanager.data.network.NetworkCallHandler
import com.vhsnik.guitarmanager.data.network.NetworkResult
import com.vhsnik.guitarmanager.data.network.apiService.CabApiService
import com.vhsnik.guitarmanager.data.network.model.CabRequestDto
import com.vhsnik.guitarmanager.data.network.model.CabResponseDto
import kotlinx.coroutines.flow.Flow
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class CabRepository @Inject constructor(
    private val cabApiService: CabApiService,
    private val networkCallHandler: NetworkCallHandler
) {
    suspend fun addCab(request: CabRequestDto): NetworkResult<CabResponseDto> {
        return networkCallHandler.call {
            cabApiService.addCab(request)
        }
    }

    suspend fun updateCab(request: CabRequestDto, id: Long): NetworkResult<CabResponseDto> {
        return networkCallHandler.call {
            cabApiService.updateCab(request, id)
        }
    }

    suspend fun deleteCab(id: Long): NetworkResult<Unit> {
        return networkCallHandler.call {
            cabApiService.deleteCab(id)
        }
    }

    fun getCabById(id: Long): Flow<NetworkResult<CabResponseDto>> {
        return networkCallHandler.callAsFlow {
            cabApiService.getCabById(id)
        }
    }

    fun getAllCabsUser(): Flow<NetworkResult<List<CabResponseDto>>> {
        return networkCallHandler.callAsFlow {
            cabApiService.getAllCabsUser()
        }
    }
}