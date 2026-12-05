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
    fun addGuitar(request: GuitarRequestDto): Flow<NetworkResult<GuitarResponseDto>> {
        return networkCallHandler.callAsFlow {
            guitarApiService.addGuitar(request)
        }
    }

    fun updateGuitar(request: GuitarRequestDto, id: Long): Flow<NetworkResult<GuitarResponseDto>> {
        return networkCallHandler.callAsFlow {
            guitarApiService.updateGuitar(request, id)
        }
    }

    fun deleteGuitar(id: Long): Flow<NetworkResult<Unit>> {
        return networkCallHandler.callAsFlow {
            guitarApiService.deleteGuitar(id)
        }
    }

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

    fun getAllGuitarsAdmin(): Flow<NetworkResult<List<GuitarResponseDto>>> {
        return networkCallHandler.callAsFlow {
            guitarApiService.getAllGuitarsAdmin()
        }
    }

    fun deleteGuitarAdmin(id: Long): Flow<NetworkResult<Unit>> {
        return networkCallHandler.callAsFlow {
            guitarApiService.deleteGuitarAdmin(id)
        }
    }
}