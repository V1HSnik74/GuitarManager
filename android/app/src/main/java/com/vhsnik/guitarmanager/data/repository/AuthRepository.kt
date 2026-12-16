package com.vhsnik.guitarmanager.data.repository

import com.vhsnik.guitarmanager.data.local.RecentlyOpenedSetupsDataStore
import com.vhsnik.guitarmanager.data.local.TokenDataStore
import com.vhsnik.guitarmanager.data.network.NetworkCallHandler
import com.vhsnik.guitarmanager.data.network.NetworkResult
import com.vhsnik.guitarmanager.data.network.apiService.AuthApiService
import com.vhsnik.guitarmanager.data.network.model.AuthResponseDto
import com.vhsnik.guitarmanager.data.network.model.LoginRequestDto
import com.vhsnik.guitarmanager.data.network.model.RefreshRequestDto
import com.vhsnik.guitarmanager.data.network.model.RegisterRequestDto
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.onEach
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class AuthRepository @Inject constructor(
    private val authApiService: AuthApiService,
    private val tokenDataStore: TokenDataStore,
    private val networkCallHandler: NetworkCallHandler,
    private val recentlyOpenedSetupsDataStore: RecentlyOpenedSetupsDataStore
) {
    fun register(request: RegisterRequestDto): Flow<NetworkResult<AuthResponseDto>> {
        return networkCallHandler.callAsFlow(maxRetries = 0, retryHttp5xx = false, allowRefresh = false) { authApiService.register(request) }
            .onEach {
                if (it is NetworkResult.Success) {
                    tokenDataStore.saveTokens(it.data.accessToken, it.data.refreshToken)
                }
            }
    }

    fun login(request: LoginRequestDto): Flow<NetworkResult<AuthResponseDto>> {
        return networkCallHandler.callAsFlow(maxRetries = 0, retryHttp5xx = false, allowRefresh = false) { authApiService.login(request) }
            .onEach {
                if (it is NetworkResult.Success) {
                    tokenDataStore.saveTokens(it.data.accessToken, it.data.refreshToken)
                }
            }
    }

    suspend fun logout() {
        val refreshToken = tokenDataStore.getRefreshToken()
        if (!refreshToken.isNullOrEmpty()) {
            try {
                authApiService.logout(RefreshRequestDto(refreshToken))
            } catch (e: Exception) {
                if (e is CancellationException) throw e
            }
        }
        tokenDataStore.clear()
        recentlyOpenedSetupsDataStore.clear()
    }

    val isUserLoggedInFlow: Flow<Boolean> = tokenDataStore.accessTokenFlow.map {
        !it.isNullOrEmpty()
    }
}