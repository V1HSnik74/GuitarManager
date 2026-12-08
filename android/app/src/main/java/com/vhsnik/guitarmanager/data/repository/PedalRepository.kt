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
    suspend fun addPedal(request: PedalRequestDto): NetworkResult<PedalResponseDto> {
        return networkCallHandler.call {
            pedalApiService.addPedal(request)
        }
    }

    suspend fun updatePedal(request: PedalRequestDto, id: Long): NetworkResult<PedalResponseDto> {
        return networkCallHandler.call {
            pedalApiService.updatePedal(request, id)
        }
    }

    suspend fun deletePedal(id: Long): NetworkResult<Unit> {
        return networkCallHandler.call {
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
}