package com.vhsnik.guitarmanager.data.local

import android.content.Context
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import dagger.hilt.android.qualifiers.ApplicationContext
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.firstOrNull
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.launch
import javax.inject.Inject
import javax.inject.Singleton

private val Context.dataStore by preferencesDataStore(name = "auth_tokens")
@Singleton
class TokenDataStore @Inject constructor(
    @param:ApplicationContext private val context: Context
) {
    companion object {
        private val ACCESS_TOKEN = stringPreferencesKey("access_token")
        private val REFRESH_TOKEN = stringPreferencesKey("refresh_token")
    }

    @Volatile
    private var cachedAccessToken: String? = null

    val accessTokenFlow: Flow<String?> = context.dataStore.data.map {
            preferences -> preferences[ACCESS_TOKEN]
    }

    init {
        CoroutineScope(Dispatchers.IO).launch {
            accessTokenFlow.collect {
                cachedAccessToken = it
            }
        }
    }

    fun getCachedAccessToken(): String? = cachedAccessToken

    suspend fun saveTokens(accessToken: String, refreshToken: String) {
        cachedAccessToken = accessToken
        context.dataStore.edit { preferences ->
            preferences[ACCESS_TOKEN] = accessToken
            preferences[REFRESH_TOKEN] = refreshToken
        }
    }

    suspend fun getAccessToken(): String? {
        return accessTokenFlow.firstOrNull()
    }

    suspend fun getRefreshToken(): String? {
        return context.dataStore.data.map {
            preferences -> preferences[REFRESH_TOKEN]
        }.firstOrNull()
    }

    suspend fun clear() {
        cachedAccessToken = null
        context.dataStore.edit {
            preferences -> preferences.clear()
        }
    }
}
