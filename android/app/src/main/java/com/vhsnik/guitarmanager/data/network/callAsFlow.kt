package com.vhsnik.guitarmanager.data.network

import com.squareup.moshi.Moshi
import com.vhsnik.guitarmanager.data.local.TokenDataStore
import com.vhsnik.guitarmanager.data.network.apiService.AuthApiService
import com.vhsnik.guitarmanager.data.network.model.ErrorResponseDto
import com.vhsnik.guitarmanager.data.network.model.RefreshRequestDto
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.distinctUntilChanged
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.flow
import kotlinx.coroutines.flow.retryWhen
import kotlinx.coroutines.sync.Mutex
import kotlinx.coroutines.sync.withLock
import retrofit2.HttpException
import java.io.IOException
import javax.inject.Inject
import javax.inject.Singleton
import kotlin.math.min
import kotlin.time.Duration.Companion.milliseconds

@Singleton
class NetworkCallHandler @Inject constructor(
    private val moshi: Moshi,
    private val tokenDataStore: TokenDataStore,
    private val authApiService: AuthApiService
) {
    private val mutex = Mutex()
    fun <T> callAsFlow(
        maxRetries: Int = 3,
        baseDelayMs: Long = 500L,
        retryHttp5xx: Boolean = true,
        allowRefresh: Boolean = true,
        block: suspend () -> T
    ): Flow<NetworkResult<T>> {
        var tokenUsed: String? = null
        return flow {
            emit(NetworkResult.Loading)
            tokenUsed = tokenDataStore.getAccessToken()
            val data = block()
            emit(NetworkResult.Success(data))
        }.retryWhen { cause, attempt ->
            if (cause is CancellationException) return@retryWhen false
            val http = cause as? HttpException
            val retriable = when {
                cause is IOException -> true
                http != null && http.code() in 500..599 -> retryHttp5xx
                else -> false
            }
            val moreTries = attempt < maxRetries
            if (retriable && moreTries) {
                delay(backoff(baseDelayMs, attempt).milliseconds)
                true
            } else false
        }.catch { e ->
            if (e is CancellationException) throw e
            val http = e as? HttpException
            if (allowRefresh && http?.code() == 401) {
                val refreshed = mutex.withLock {
                    val currentToken = tokenDataStore.getAccessToken()
                    !currentToken.isNullOrEmpty() && currentToken != tokenUsed || refreshTokensLocked()
                }
                if (refreshed) {
                    try {
                        emit(NetworkResult.Success(block()))
                        return@catch
                    } catch (retryEx: Exception) {
                        if (retryEx is CancellationException) throw retryEx
                        val retryHttp = retryEx as? HttpException
                        emit(
                            NetworkResult.Error(
                                retryEx,
                                retryHttp?.code(),
                                parseBackendErrorMessage(retryHttp)
                            )
                        )
                        return@catch
                    }
                }
            }
            val code = http?.code()
            val backendMessage = parseBackendErrorMessage(http)
            emit(NetworkResult.Error(e, code, backendMessage))
        }.distinctUntilChanged()
    }

    suspend fun <T> call(
        maxRetries: Int = 0,
        retryHttp5xx: Boolean = false,
        allowRefresh: Boolean = true,
        block: suspend () -> T
    ): NetworkResult<T> =
        callAsFlow(
            maxRetries = maxRetries,
            retryHttp5xx = retryHttp5xx,
            allowRefresh = allowRefresh,
            block = block
        ).first { it !is NetworkResult.Loading }

    private suspend fun refreshTokensLocked(): Boolean {
        val refreshToken = tokenDataStore.getRefreshToken() ?: return false
        return try {
            val refreshResponse = authApiService.refresh(RefreshRequestDto(refreshToken))
            tokenDataStore.saveTokens(
                refreshResponse.accessToken,
                refreshResponse.refreshToken
            )
            true
        } catch (e: Exception) {
            if (e is CancellationException) throw e
            if (e is HttpException && e.code() == 401) tokenDataStore.clear()
            false
        }
    }

    private fun backoff(base: Long, attempt: Long): Long {
        val factor = 1L shl attempt.toInt()
        return min(base * factor, 4000L)
    }

    private fun parseBackendErrorMessage(httpException: HttpException?): String? {
        return try {
            val errorJson = httpException?.response()?.errorBody()?.string() ?: return null
            val adapter = moshi.adapter(ErrorResponseDto::class.java)
            adapter.fromJson(errorJson)?.message
        } catch (e: Exception) {
            null
        }
    }
}

