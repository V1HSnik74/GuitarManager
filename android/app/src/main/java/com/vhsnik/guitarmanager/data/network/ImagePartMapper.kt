package com.vhsnik.guitarmanager.data.network

import android.content.Context
import android.net.Uri
import dagger.hilt.android.qualifiers.ApplicationContext
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import okhttp3.MediaType.Companion.toMediaType
import okhttp3.MultipartBody
import okhttp3.RequestBody.Companion.toRequestBody
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class ImagePartMapper @Inject constructor(
    @param:ApplicationContext private val context: Context
) {
    suspend fun uriToPhotoPart(uri: Uri): MultipartBody.Part? = withContext(Dispatchers.IO) {
        val resolver = context.contentResolver
        val mime = resolver.getType(uri) ?: "image/*"
        val bytes =
            resolver.openInputStream(uri)?.use { it.readBytes() } ?: return@withContext null
        MultipartBody.Part.createFormData(
            "file",
            "${System.currentTimeMillis()}photo.jpg",
            bytes.toRequestBody(mime.toMediaType())
        )
    }
}