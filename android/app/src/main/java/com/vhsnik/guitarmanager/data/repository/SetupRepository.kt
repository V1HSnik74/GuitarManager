package com.vhsnik.guitarmanager.data.repository

import com.vhsnik.guitarmanager.data.network.NetworkCallHandler
import com.vhsnik.guitarmanager.data.network.NetworkResult
import com.vhsnik.guitarmanager.data.network.apiService.SetupApiService
import com.vhsnik.guitarmanager.data.network.model.SetupRequestDto
import com.vhsnik.guitarmanager.data.network.model.SetupResponseDto
import kotlinx.coroutines.flow.Flow
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class SetupRepository @Inject constructor(
    private val setupApiService: SetupApiService,
    private val networkCallHandler: NetworkCallHandler
) {
    fun addSetup(request: SetupRequestDto): Flow<NetworkResult<SetupResponseDto>> {
        return networkCallHandler.callAsFlow {
            setupApiService.addSetup(request)
        }
    }

    fun updateSetup(request: SetupRequestDto, id: Long): Flow<NetworkResult<SetupResponseDto>> {
        return networkCallHandler.callAsFlow {
            setupApiService.updateSetup(request, id)
        }
    }

    fun deleteSetup(id: Long): Flow<NetworkResult<Unit>> {
        return networkCallHandler.callAsFlow {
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

    fun getAllSetupsAdmin(): Flow<NetworkResult<List<SetupResponseDto>>> {
        return networkCallHandler.callAsFlow {
            setupApiService.getAllSetupsAdmin()
        }
    }

    fun deleteSetupAdmin(id: Long): Flow<NetworkResult<Unit>> {
        return networkCallHandler.callAsFlow {
            setupApiService.deleteSetupAdmin(id)
        }
    }
}