package com.vhsnik.guitarmanager.data.network

import com.squareup.moshi.Moshi
import com.squareup.moshi.kotlin.reflect.KotlinJsonAdapterFactory
import com.vhsnik.guitarmanager.data.local.TokenDataStore
import com.vhsnik.guitarmanager.data.network.apiService.AmpApiService
import com.vhsnik.guitarmanager.data.network.apiService.AuthApiService
import com.vhsnik.guitarmanager.data.network.apiService.CabApiService
import com.vhsnik.guitarmanager.data.network.apiService.CloudinaryApiService
import com.vhsnik.guitarmanager.data.network.apiService.GuitarApiService
import com.vhsnik.guitarmanager.data.network.apiService.PedalApiService
import com.vhsnik.guitarmanager.data.network.apiService.SetupApiService
import com.vhsnik.guitarmanager.data.network.apiService.UserApiService
import dagger.Module
import dagger.Provides
import dagger.hilt.InstallIn
import dagger.hilt.components.SingletonComponent
import okhttp3.Interceptor
import okhttp3.OkHttpClient
import okhttp3.logging.HttpLoggingInterceptor
import retrofit2.Retrofit
import retrofit2.converter.moshi.MoshiConverterFactory
import java.util.concurrent.TimeUnit
import javax.inject.Singleton

@Module
@InstallIn(SingletonComponent::class)
object NetworkModule {
    private const val BASE_URL = "http://192.168.1.115:8080/"

    @Provides
    @Singleton
    fun provideMoshi(): Moshi {
        return Moshi.Builder()
            .add(KotlinJsonAdapterFactory())
            .build()
    }

    @Provides
    @Singleton
    fun provideOkHttpClient(tokenDataStore: TokenDataStore): OkHttpClient {
        val loggingInterceptor = HttpLoggingInterceptor().apply {
            level = HttpLoggingInterceptor.Level.BODY
        }
        val authInterceptor = Interceptor { chain ->
            val originalRequest = chain.request()
            val requestBuilder = originalRequest.newBuilder()
            val accessToken = tokenDataStore.getCachedAccessToken()
            if (!accessToken.isNullOrEmpty()) {
                requestBuilder.addHeader("Authorization", "Bearer $accessToken")
            }
            chain.proceed(requestBuilder.build())
        }
        return OkHttpClient.Builder()
            .connectTimeout(35000, TimeUnit.MILLISECONDS)
            .readTimeout(35000, TimeUnit.MILLISECONDS)
            .writeTimeout(35000, TimeUnit.MILLISECONDS)
            .addInterceptor(loggingInterceptor)
            .addInterceptor(authInterceptor)
            .build()
    }

    @Provides
    @Singleton
    fun provideRetrofit(
        okHttpClient: OkHttpClient,
        moshi: Moshi
    ): Retrofit {
        return Retrofit.Builder()
            .baseUrl(BASE_URL)
            .client(okHttpClient)
            .addConverterFactory(MoshiConverterFactory.create(moshi))
            .build()
    }

    @Provides
    @Singleton
    fun provideAuthApiService(retrofit: Retrofit): AuthApiService {
        return retrofit.create(AuthApiService::class.java)
    }

    @Provides
    @Singleton
    fun provideAmpApiService(retrofit: Retrofit): AmpApiService {
        return retrofit.create(AmpApiService::class.java)
    }

    @Provides
    @Singleton
    fun provideCabApiService(retrofit: Retrofit): CabApiService {
        return retrofit.create(CabApiService::class.java)
    }

    @Provides
    @Singleton
    fun provideCloudinaryApiService(retrofit: Retrofit): CloudinaryApiService {
        return retrofit.create(CloudinaryApiService::class.java)
    }

    @Provides
    @Singleton
    fun provideGuitarApiService(retrofit: Retrofit): GuitarApiService {
        return retrofit.create(GuitarApiService::class.java)
    }

    @Provides
    @Singleton
    fun providePedalApiService(retrofit: Retrofit): PedalApiService {
        return retrofit.create(PedalApiService::class.java)
    }

    @Provides
    @Singleton
    fun provideSetupApiService(retrofit: Retrofit): SetupApiService {
        return retrofit.create(SetupApiService::class.java)
    }

    @Provides
    @Singleton
    fun provideUserApiService(retrofit: Retrofit): UserApiService {
        return retrofit.create(UserApiService::class.java)
    }
}