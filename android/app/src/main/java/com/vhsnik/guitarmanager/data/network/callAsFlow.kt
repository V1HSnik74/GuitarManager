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
        block: suspend () -> T
    ): Flow<NetworkResult<T>> = flow {
        emit(NetworkResult.Loading)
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
        if (http?.code() == 401) {
            mutex.withLock {
                val newRetryData = try {
                    block()
                } catch (e: Exception) {
                    null
                }
                if (newRetryData != null) {
                    emit(NetworkResult.Success(newRetryData))
                    return@catch
                }
                val refreshToken = tokenDataStore.getRefreshToken()
                if (!refreshToken.isNullOrEmpty()) {
                    val refreshResponse = try {
                        authApiService.refresh(RefreshRequestDto(refreshToken))
                    } catch (e: Exception) {
                        if (e is HttpException && e.code() == 401) tokenDataStore.clear()
                        null
                    }
                    if (refreshResponse != null) {
                        tokenDataStore.saveTokens(
                            refreshResponse.accessToken,
                            refreshResponse.refreshToken
                        )
                        val retryData = try {
                            block()
                        } catch (e: Exception) {
                            null
                        }
                        if (retryData != null) {
                            emit(NetworkResult.Success(retryData))
                            return@catch
                        }
                    }
                }
            }
        }
        val code = http?.code()
        val backendMessage = parseBackendErrorMessage(http)
        emit(NetworkResult.Error(e, code, backendMessage))
    }.distinctUntilChanged()

    suspend fun <T> call(block: suspend () -> T): NetworkResult<T> =
        callAsFlow(block = block).first { it !is NetworkResult.Loading }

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

