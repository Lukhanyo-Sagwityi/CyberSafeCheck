package com.lsagwityi.cybersafecheck

import android.content.Context
import androidx.datastore.preferences.core.booleanPreferencesKey
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

private val Context.dataStore by preferencesDataStore(name = "settings")
class SettingsDataStore(private val context: Context){

    private val rememberSearchKey = booleanPreferencesKey("remember_search")
    private val lastSearchKey = stringPreferencesKey("last_history_search")
    val rememberSearch: Flow<Boolean> = context.dataStore.data.map { preferences ->
            preferences[rememberSearchKey] ?: false
        }

    val lastSearch: Flow<String> = context.dataStore.data.map { preferences ->
            preferences[lastSearchKey] ?: ""
        }
    suspend fun setRememberSearch(remember: Boolean) { context.dataStore.edit { preferences ->
            preferences[rememberSearchKey] = remember
        }
    }
    suspend fun saveLastSearch(query: String) { context.dataStore.edit { preferences ->
            preferences[lastSearchKey] = query
        }
    }
}