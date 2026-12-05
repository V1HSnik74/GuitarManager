package com.vhsnik.guitarmanager.data.repository

import com.vhsnik.guitarmanager.data.network.NetworkCallHandler
import com.vhsnik.guitarmanager.data.network.NetworkResult
import com.vhsnik.guitarmanager.data.network.apiService.PedalApiService
import com.vhsnik.guitarmanager.data.network.model.PedalRequestDto
import com.vhsnik.guitarmanager.data.network.model.PedalResponseDto
import kotlinx.coroutines.flow.Flow
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class PedalRepository @Inject constructor(
    private val pedalApiService: PedalApiService,
    private val networkCallHandler: NetworkCallHandler
) {
    fun addPedal(request: PedalRequestDto): Flow<NetworkResult<PedalResponseDto>> {
        return networkCallHandler.callAsFlow {
            pedalApiService.addPedal(request)
        }
    }

    fun updatePedal(request: PedalRequestDto, id: Long): Flow<NetworkResult<PedalResponseDto>> {
        return networkCallHandler.callAsFlow {
            pedalApiService.updatePedal(request, id)
        }
    }

    fun deletePedal(id: Long): Flow<NetworkResult<Unit>> {
        return networkCallHandler.callAsFlow {
            pedalApiService.deletePedal(id)
        }
    }

    fun getPedalById(id: Long): Flow<NetworkResult<PedalResponseDto>> {
        return networkCallHandler.callAsFlow {
            pedalApiService.getPedalById(id)
        }
    }

    fun getAllPedalsUser(): Flow<NetworkResult<List<PedalResponseDto>>> {
        return networkCallHandler.callAsFlow {
            pedalApiService.getAllPedalsUser()
        }
    }

    fun getAllPedalsAdmin(): Flow<NetworkResult<List<PedalResponseDto>>> {
        return networkCallHandler.callAsFlow {
            pedalApiService.getAllPedalsAdmin()
        }
    }

    fun deletePedalAdmin(id: Long): Flow<NetworkResult<Unit>> {
        return networkCallHandler.callAsFlow {
            pedalApiService.deletePedalAdmin(id)
        }
    }
}