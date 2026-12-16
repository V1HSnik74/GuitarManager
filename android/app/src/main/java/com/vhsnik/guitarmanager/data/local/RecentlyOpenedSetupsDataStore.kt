package com.vhsnik.guitarmanager.data.local

import android.content.Context
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import dagger.hilt.android.qualifiers.ApplicationContext
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import javax.inject.Inject
import javax.inject.Singleton

private val Context.recentDataStore by preferencesDataStore(name = "recent_setups")

@Singleton
class RecentlyOpenedSetupsDataStore @Inject constructor(
    @ApplicationContext private val context: Context
) {
    companion object {
        private val RECENT_KEY = stringPreferencesKey("recent_setups_ids")
    }

    val recentSetupIdsFlow: Flow<List<Long>> = context.recentDataStore.data.map {
        val ids = it[RECENT_KEY] ?: ""
        if (ids.isBlank()) emptyList()
        else ids.split(",").mapNotNull { it.toLongOrNull() }
    }

    suspend fun rememberSetupOpened(setupId: Long) {
        context.recentDataStore.edit {
            val ids = (it[RECENT_KEY] ?: "").split(",")
                .mapNotNull { it.toLongOrNull() }.toMutableList()
            ids.remove(setupId)
            ids.add(0, setupId)
            it[RECENT_KEY] = ids.take(3).joinToString(",")
        }
    }

    suspend fun removeSetup(setupId: Long) {
        context.recentDataStore.edit {
            val ids = (it[RECENT_KEY] ?: "").split(",")
                .mapNotNull { it.toLongOrNull() }.toMutableList()
            ids.remove(setupId)
            it[RECENT_KEY] = ids.joinToString(",")
        }
    }

    suspend fun clear() {
        context.recentDataStore.edit { it.clear() }
    }
}