package com.vhsnik.guitarmanager.data.repository

import com.vhsnik.guitarmanager.data.network.NetworkCallHandler
import com.vhsnik.guitarmanager.data.network.NetworkResult
import com.vhsnik.guitarmanager.data.network.apiService.AmpApiService
import com.vhsnik.guitarmanager.data.network.model.AmpRequestDto
import com.vhsnik.guitarmanager.data.network.model.AmpResponseDto
import kotlinx.coroutines.flow.Flow
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class AmpRepository @Inject constructor(
    private val ampApiService: AmpApiService,
    private val networkCallHandler: NetworkCallHandler
) {
    suspend fun addAmp(request: AmpRequestDto): NetworkResult<AmpResponseDto> {
        return networkCallHandler.call {
            ampApiService.addAmp(request)
        }
    }

    suspend fun updateAmp(request: AmpRequestDto, id: Long): NetworkResult<AmpResponseDto> {
        return networkCallHandler.call {
            ampApiService.updateAmp(request, id)
        }
    }

    suspend fun deleteAmp(id: Long): NetworkResult<Unit> {
        return networkCallHandler.call {
            ampApiService.deleteAmp(id)
        }
    }

    fun getAmpById(id: Long): Flow<NetworkResult<AmpResponseDto>> {
        return networkCallHandler.callAsFlow {
            ampApiService.getAmpById(id)
        }
    }

    fun getAllAmpsUser(): Flow<NetworkResult<List<AmpResponseDto>>> {
        return networkCallHandler.callAsFlow {
            ampApiService.getAllAmpsUser()
        }
    }
}