package com.vhsnik.guitarmanager.data.network.model

import com.squareup.moshi.JsonClass

@JsonClass(generateAdapter = true)
data class CabRequestDto(
    val brand: String,
    val model: String,
    val speakers: String,
    val description: String? = null,
    val imageUrl: String? = null
)

@JsonClass(generateAdapter = true)
data class CabResponseDto(
    val id: Long,
    val brand: String,
    val model: String,
    val speakers: String,
    val description: String? = null,
    val imageUrl: String? = null
)