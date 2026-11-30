package com.exho.music.data

import android.content.Context
import androidx.datastore.preferences.core.booleanPreferencesKey
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

private val Context.exhoDataStore by preferencesDataStore(name = "exho_preferences")

class ExhoPreferences(private val context: Context) {
    private val reduceMotionKey = booleanPreferencesKey("reduce_motion")
    private val accentKey = stringPreferencesKey("accent_style")

    val reduceMotion: Flow<Boolean> = context.exhoDataStore.data.map { it[reduceMotionKey] ?: false }
    val accentStyle: Flow<String> = context.exhoDataStore.data.map { it[accentKey] ?: "lime" }

    suspend fun setReduceMotion(enabled: Boolean) {
        context.exhoDataStore.edit { it[reduceMotionKey] = enabled }
    }

    suspend fun setAccentStyle(value: String) {
        context.exhoDataStore.edit { it[accentKey] = value }
    }
}
