package com.vhsnik.guitarmanager.data.network.model

import com.squareup.moshi.JsonClass

@JsonClass(generateAdapter = true)
data class ErrorResponseDto(
    val status: Int,
    val message: String,
    val code: String? = null
)
