package com.vhsnik.guitarmanager.data.network

import com.squareup.moshi.Moshi
import com.vhsnik.guitarmanager.data.network.model.ErrorResponseDto
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.distinctUntilChanged
import kotlinx.coroutines.flow.flow
import kotlinx.coroutines.flow.retryWhen
import retrofit2.HttpException
import java.io.IOException
import javax.inject.Inject
import javax.inject.Singleton
import kotlin.math.min
import kotlin.time.Duration.Companion.milliseconds

@Singleton
class NetworkCallHandler @Inject constructor(private val moshi: Moshi) {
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
        val code = http?.code()
        val backendMessage = parseBackendErrorMessage(http)
        emit(NetworkResult.Error(e, code, backendMessage))
    }.distinctUntilChanged()

    private fun backoff(base: Long, attempt: Long): Long {
        val factor = 1L shl attempt.toInt()
        return min(base * factor, 4000L)
    }

    private fun parseBackendErrorMessage(httpException: HttpException?): String? {
        return try {
            val errorJson = httpException?.response()?.errorBody()?.string() ?: return null
            val adapter = moshi.adapter(ErrorResponseDto::class.java)
            adapter.fromJson(errorJson)?.message
        } catch (e: Exception) { null }
    }
}

