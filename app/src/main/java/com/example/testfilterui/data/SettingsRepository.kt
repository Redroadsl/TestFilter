package com.example.testfilterui.data

import android.content.Context
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.floatPreferencesKey
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

private val Context.dataStore by preferencesDataStore(name = "audio_settings")

class SettingsRepository(private val context: Context) {
    private val PRESET_KEY = stringPreferencesKey("preset")
    private val BAND_KEYS = List(10) { floatPreferencesKey("band_$it") }

    val presetFlow: Flow<String> = context.dataStore.data.map { prefs ->
        prefs[PRESET_KEY] ?: "Flat"
    }

    val bandsFlow: Flow<List<Float>> = context.dataStore.data.map { prefs ->
        BAND_KEYS.map { key -> prefs[key] ?: 0f }
    }

    suspend fun savePreset(name: String) {
        context.dataStore.edit { prefs ->
            prefs[PRESET_KEY] = name
        }
    }

    suspend fun saveBands(bands: List<Float>) {
        context.dataStore.edit { prefs ->
            BAND_KEYS.forEachIndexed { i, key ->
                prefs[key] = bands[i]
            }
        }
    }
}
