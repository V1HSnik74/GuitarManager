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
){
    fun addCab(request: CabRequestDto): Flow<NetworkResult<CabResponseDto>> {
        return networkCallHandler.callAsFlow {
            cabApiService.addCab(request)
        }
    }

    fun updateCab(request: CabRequestDto, id: Long): Flow<NetworkResult<CabResponseDto>> {
        return networkCallHandler.callAsFlow {
            cabApiService.updateCab(request, id)
        }
    }

    fun deleteCab(id: Long): Flow<NetworkResult<Unit>> {
        return networkCallHandler.callAsFlow {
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

    fun getAllCabsAdmin(): Flow<NetworkResult<List<CabResponseDto>>> {
        return networkCallHandler.callAsFlow {
            cabApiService.getAllCabsAdmin()
        }
    }

    fun deleteCabAdmin(id: Long): Flow<NetworkResult<Unit>> {
        return networkCallHandler.callAsFlow {
            cabApiService.deleteCabAdmin(id)
        }
    }
}