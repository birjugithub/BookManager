package com.bookshelfmanager.utils


import android.content.Context
import androidx.datastore.preferences.core.*
import androidx.datastore.preferences.preferencesDataStore
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

private val Context.dataStore by preferencesDataStore(name = "settings")

class PreferenceManager(context: Context) {
    private val dataStore = context.dataStore

    private val SORT_ORDER = stringPreferencesKey("sort_order")
    private val IS_DARK_MODE = booleanPreferencesKey("dark_mode")

    val sortOrderFlow: Flow<String> = dataStore.data.map { it[SORT_ORDER] ?: "DATE" }

    val isDarkModeFlow: Flow<Boolean> = dataStore.data.map { it[IS_DARK_MODE] ?: false }

    suspend fun saveSortOrder(order: String) {
        dataStore.edit { it[SORT_ORDER] = order }
    }

    suspend fun toggleTheme(enabled: Boolean) {
        dataStore.edit { it[IS_DARK_MODE] = enabled }
    }
}