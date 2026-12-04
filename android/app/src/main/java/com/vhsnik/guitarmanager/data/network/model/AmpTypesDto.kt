package com.vhsnik.guitarmanager.data.network.model

import com.squareup.moshi.Json

enum class AmpTypesDto {
    @Json(name = "HEAD") HEAD,
    @Json(name = "COMBO") COMBO
}