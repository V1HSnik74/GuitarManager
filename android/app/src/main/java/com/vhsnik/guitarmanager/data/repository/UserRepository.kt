package com.vhsnik.guitarmanager.data.repository

import com.vhsnik.guitarmanager.data.local.TokenDataStore
import com.vhsnik.guitarmanager.data.network.NetworkCallHandler
import com.vhsnik.guitarmanager.data.network.NetworkResult
import com.vhsnik.guitarmanager.data.network.apiService.UserApiService
import com.vhsnik.guitarmanager.data.network.model.AuthResponseDto
import com.vhsnik.guitarmanager.data.network.model.ChangePasswordRequestDto
import com.vhsnik.guitarmanager.data.network.model.UpdateProfileResponseDto
import com.vhsnik.guitarmanager.data.network.model.UserProfileResponseDto
import com.vhsnik.guitarmanager.data.network.model.UserUpdateRequestDto
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.onEach
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class UserRepository @Inject constructor(
    private val userApiService: UserApiService,
    private val tokenDataStore: TokenDataStore,
    private val networkCallHandler: NetworkCallHandler
) {
    private val _currentUser = MutableStateFlow<UserProfileResponseDto?>(null)
    val currentUser: StateFlow<UserProfileResponseDto?> = _currentUser.asStateFlow()

    fun getMe(): Flow<NetworkResult<UserProfileResponseDto>> {
        return networkCallHandler.callAsFlow {
            userApiService.getMe()
        }.onEach {
            if (it is NetworkResult.Success) {
                _currentUser.value = it.data
            }
        }
    }

    suspend fun updateProfile(
        username: String,
        email: String
    ): NetworkResult<UpdateProfileResponseDto> {
        val result = networkCallHandler.call {
            userApiService.updateProfile(UserUpdateRequestDto(username, email))
        }
        if (result is NetworkResult.Success) {
            tokenDataStore.saveAccessToken(result.data.accessToken)
            _currentUser.value = result.data.user
        }
        return result
    }

    suspend fun changePassword(
        currentPassword: String,
        newPassword: String
    ): NetworkResult<AuthResponseDto> {
        val result = networkCallHandler.call {
            userApiService.changePassword(ChangePasswordRequestDto(currentPassword, newPassword))
        }
        if (result is NetworkResult.Success) {
            tokenDataStore.saveTokens(result.data.accessToken, result.data.refreshToken)
        }
        return result
    }

    fun clearCache() {
        _currentUser.value = null
    }
}