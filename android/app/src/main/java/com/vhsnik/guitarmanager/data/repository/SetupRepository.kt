package com.vhsnik.guitarmanager.data.repository

import com.vhsnik.guitarmanager.data.network.NetworkCallHandler
import com.vhsnik.guitarmanager.data.network.NetworkResult
import com.vhsnik.guitarmanager.data.network.apiService.SetupApiService
import com.vhsnik.guitarmanager.data.network.model.GenerateSetupRequestDto
import com.vhsnik.guitarmanager.data.network.model.SetupRequestDto
import com.vhsnik.guitarmanager.data.network.model.SetupResponseDto
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.first
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class SetupRepository @Inject constructor(
    private val setupApiService: SetupApiService,
    private val networkCallHandler: NetworkCallHandler
) {
    suspend fun addSetup(request: SetupRequestDto): NetworkResult<SetupResponseDto> {
        return networkCallHandler.call {
            setupApiService.addSetup(request)
        }
    }

    suspend fun updateSetup(request: SetupRequestDto, id: Long): NetworkResult<SetupResponseDto> {
        return networkCallHandler.call {
            setupApiService.updateSetup(request, id)
        }
    }

    suspend fun deleteSetup(id: Long): NetworkResult<Unit> {
        return networkCallHandler.call {
            setupApiService.deleteSetup(id)
        }
    }

    fun getSetupById(id: Long): Flow<NetworkResult<SetupResponseDto>> {
        return networkCallHandler.callAsFlow {
            setupApiService.getSetupById(id)
        }
    }

    fun getAllSetupsUser(): Flow<NetworkResult<List<SetupResponseDto>>> {
        return networkCallHandler.callAsFlow {
            setupApiService.getAllSetupsUser()
        }
    }

    suspend fun generateSetup(prompt: String): NetworkResult<SetupRequestDto> {
        return networkCallHandler.callAsFlow(0, retryHttp5xx = false) {
            setupApiService.generateSetup(GenerateSetupRequestDto(prompt))
        }.first { it !is NetworkResult.Loading }
    }
}