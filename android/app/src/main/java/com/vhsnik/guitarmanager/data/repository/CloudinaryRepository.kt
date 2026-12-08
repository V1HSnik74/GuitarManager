package com.vhsnik.guitarmanager.data.repository

import com.vhsnik.guitarmanager.data.network.NetworkCallHandler
import com.vhsnik.guitarmanager.data.network.NetworkResult
import com.vhsnik.guitarmanager.data.network.apiService.CloudinaryApiService
import com.vhsnik.guitarmanager.data.network.model.ImageUploadResponseDto
import okhttp3.MultipartBody
import javax.inject.Inject

class CloudinaryRepository @Inject constructor(
    private val cloudinaryApiService: CloudinaryApiService,
    private val networkCallHandler: NetworkCallHandler
) {
    suspend fun uploadPhoto(file: MultipartBody.Part): NetworkResult<ImageUploadResponseDto> {
        return networkCallHandler.call { cloudinaryApiService.uploadPhoto(file) }
    }
}