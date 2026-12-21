package com.atrx07.cordbridge.data

import android.content.Context
import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

val Context.dataStore: DataStore<Preferences> by preferencesDataStore(name = "presence_prefs")

class PresetStore(private val context: Context) {

    companion object {
        val SELECTED_PRESET_ID = stringPreferencesKey("selected_preset_id")

        fun detailsKey(presetId: String) = stringPreferencesKey("details_$presetId")
        fun stateKey(presetId: String) = stringPreferencesKey("state_$presetId")
    }

    val selectedPresetIdFlow: Flow<String?> = context.dataStore.data.map { prefs ->
        prefs[SELECTED_PRESET_ID]
    }

    fun getDetailsFlow(presetId: String, defaultDetails: String): Flow<String> = context.dataStore.data.map { prefs ->
        prefs[detailsKey(presetId)] ?: defaultDetails
    }

    fun getStateFlow(presetId: String, defaultState: String): Flow<String> = context.dataStore.data.map { prefs ->
        prefs[stateKey(presetId)] ?: defaultState
    }

    suspend fun saveSelectedPreset(presetId: String) {
        context.dataStore.edit { prefs ->
            prefs[SELECTED_PRESET_ID] = presetId
        }
    }

    suspend fun savePresetEdits(presetId: String, details: String, state: String) {
        context.dataStore.edit { prefs ->
            prefs[detailsKey(presetId)] = details
            prefs[stateKey(presetId)] = state
        }
    }
}
