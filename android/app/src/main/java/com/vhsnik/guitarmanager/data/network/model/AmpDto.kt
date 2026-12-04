package com.vhsnik.guitarmanager.data.network.model

import com.squareup.moshi.JsonClass

@JsonClass(generateAdapter = true)
data class AmpRequestDto(
    val brand: String,
    val model: String,
    val ampType: AmpTypesDto,
    val description: String? = null,
    val imageUrl: String? = null
)

@JsonClass(generateAdapter = true)
data class AmpResponseDto(
    val id: Long,
    val brand: String,
    val model: String,
    val ampType: AmpTypesDto,
    val description: String? = null,
    val imageUrl: String? = null
)