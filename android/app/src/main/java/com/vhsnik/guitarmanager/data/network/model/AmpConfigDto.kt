package com.vhsnik.guitarmanager.data.network.model

import com.squareup.moshi.JsonClass

@JsonClass(generateAdapter = true)
data class AmpConfigDto(
    val gain: Double? = null,
    val bass: Double? = null,
    val mid: Double? = null,
    val high: Double? = null,
    val volume: Double? = null,
    val description: String? = null
)
