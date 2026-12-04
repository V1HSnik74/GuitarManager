package com.vhsnik.guitarmanager.data.network.model

import com.squareup.moshi.JsonClass

@JsonClass(generateAdapter = true)
data class PedalSlotRequestDto(
    val pedalId: Long,
    val config: String? = null
)

@JsonClass(generateAdapter = true)
data class PedalSlotResponseDto(
    val id: Long,
    val pedal: PedalResponseDto,
    val orderIndex: Int,
    val chainZone: ChainZoneDto,
    val config: String? = null
)