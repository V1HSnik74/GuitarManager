package com.vhsnik.guitarmanager.data.network.model

import com.squareup.moshi.JsonClass

@JsonClass(generateAdapter = true)
data class ImageUploadResponseDto(val imageUrl: String? = null)