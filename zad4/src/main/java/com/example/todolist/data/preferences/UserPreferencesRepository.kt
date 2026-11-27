package com.example.todolist.data.preferences

import android.content.Context
import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.booleanPreferencesKey
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.longPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.map

private val Context.dataStore: DataStore<Preferences> by preferencesDataStore(name = "user_preferences")

// Настройки пользователя в Preferences DataStore
class UserPreferencesRepository(private val ctx: Context) {
    private object Keys {
        val COLOR_ENABLED = booleanPreferencesKey("completed_color_enabled")
        val COLOR = longPreferencesKey("completed_color")
        val IMPORTED = booleanPreferencesKey("json_imported")
    }

    val completedColorEnabled: Flow<Boolean> = ctx.dataStore.data.map { it[Keys.COLOR_ENABLED] ?: false }
    val completedColor: Flow<Long> = ctx.dataStore.data.map { it[Keys.COLOR] ?: DEFAULT_COLOR }

    suspend fun setCompletedColorEnabled(enabled: Boolean) = ctx.dataStore.edit { it[Keys.COLOR_ENABLED] = enabled }
    suspend fun setCompletedColor(color: Long) = ctx.dataStore.edit { it[Keys.COLOR] = color }

    suspend fun isImported(): Boolean = ctx.dataStore.data.first()[Keys.IMPORTED] ?: false
    suspend fun setImported() = ctx.dataStore.edit { it[Keys.IMPORTED] = true }

    companion object { const val DEFAULT_COLOR = 0xFFC8E6C9 }
}
