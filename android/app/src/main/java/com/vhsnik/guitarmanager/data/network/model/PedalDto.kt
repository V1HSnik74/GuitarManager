package com.vhsnik.guitarmanager.data.network.model

import com.squareup.moshi.JsonClass

@JsonClass(generateAdapter = true)
data class PedalRequestDto(
    val brand: String,
    val model: String,
    val pedalType: PedalTypesDto,
    val description: String? = null,
    val imageUrl: String? = null
)

@JsonClass(generateAdapter = true)
data class PedalResponseDto(
    val id: Long,
    val brand: String,
    val model: String,
    val pedalType: PedalTypesDto,
    val description: String? = null,
    val imageUrl: String? = null
)