package com.vhsnik.guitarmanager.data.network.model

import com.squareup.moshi.JsonClass

@JsonClass(generateAdapter = true)
data class SetupRequestDto(
    val name: String,
    val description: String? = null,
    val guitarId: Long? = null,
    val ampId: Long? = null,
    val cabId: Long? = null,
    val ampConfig: AmpConfigDto? = null,
    val pedalboard: List<PedalSlotRequestDto>? = null,
    val imageUrl: String? = null
)

@JsonClass(generateAdapter = true)
data class SetupResponseDto(
    val id: Long,
    val name: String,
    val description: String? = null,
    val guitar: GuitarResponseDto? = null,
    val amp: AmpResponseDto? = null,
    val cab: CabResponseDto? = null,
    val ampConfig: AmpConfigDto? = null,
    val pedalboard: List<PedalSlotResponseDto>? = null,
    val imageUrl: String? = null
)

@JsonClass(generateAdapter = true)
data class GenerateSetupRequestDto(
    val prompt: String
)