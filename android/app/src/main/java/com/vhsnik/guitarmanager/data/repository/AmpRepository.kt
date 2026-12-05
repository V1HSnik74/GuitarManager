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
    fun addAmp(request: AmpRequestDto): Flow<NetworkResult<AmpResponseDto>> {
        return networkCallHandler.callAsFlow {
            ampApiService.addAmp(request)
        }
    }

    fun updateAmp(request: AmpRequestDto, id: Long): Flow<NetworkResult<AmpResponseDto>> {
        return networkCallHandler.callAsFlow {
            ampApiService.updateAmp(request, id)
        }
    }

    fun deleteAmp(id: Long): Flow<NetworkResult<Unit>> {
        return networkCallHandler.callAsFlow {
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

    fun getAllAmpsAdmin(): Flow<NetworkResult<List<AmpResponseDto>>> {
        return networkCallHandler.callAsFlow {
            ampApiService.getAllAmpsAdmin()
        }
    }

    fun deleteAmpAdmin(id: Long): Flow<NetworkResult<Unit>> {
        return networkCallHandler.callAsFlow {
            ampApiService.deleteAmpAdmin(id)
        }
    }
}