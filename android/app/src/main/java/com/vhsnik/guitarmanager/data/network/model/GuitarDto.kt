package com.vhsnik.guitarmanager.data.network.model

import com.squareup.moshi.JsonClass

@JsonClass(generateAdapter = true)
data class GuitarRequestDto(
    val brand: String,
    val model: String,
    val stringsCount: Int,
    val pickupType: String,
    val guitarType: String,
    val description: String? = null,
    val imageUrl: String? = null
)

@JsonClass(generateAdapter = true)
data class GuitarResponseDto(
    val id: Long,
    val brand: String,
    val model: String,
    val stringsCount: Int,
    val pickupType: String,
    val guitarType: String,
    val description: String? = null,
    val imageUrl: String? = null
)