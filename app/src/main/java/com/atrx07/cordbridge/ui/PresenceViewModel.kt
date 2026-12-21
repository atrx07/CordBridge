package com.atrx07.cordbridge.ui

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import com.atrx07.cordbridge.data.PresetStore
import com.atrx07.cordbridge.data.defaultPresets
import com.atrx07.cordbridge.model.DiscordSdkState
import com.atrx07.cordbridge.model.Preset
import kotlinx.coroutines.Job
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.collectLatest
import kotlinx.coroutines.launch

class PresenceViewModel(private val presetStore: PresetStore) : ViewModel() {

    private val _sdkState = MutableStateFlow(DiscordSdkState())
    val sdkState: StateFlow<DiscordSdkState> = _sdkState.asStateFlow()

    private val _selectedPreset = MutableStateFlow<Preset>(defaultPresets.first())
    val selectedPreset: StateFlow<Preset> = _selectedPreset.asStateFlow()

    private val _editedDetails = MutableStateFlow(defaultPresets.first().details)
    val editedDetails: StateFlow<String> = _editedDetails.asStateFlow()

    private val _editedState = MutableStateFlow(defaultPresets.first().state)
    val editedState: StateFlow<String> = _editedState.asStateFlow()

    private var detailsJob: Job? = null
    private var stateJob: Job? = null

    init {
        viewModelScope.launch {
            presetStore.selectedPresetIdFlow.collectLatest { id ->
                val preset = defaultPresets.find { it.id == id } ?: defaultPresets.first()
                if (preset.id != _selectedPreset.value.id) {
                    _selectedPreset.value = preset
                    observePresetData(preset)
                }
            }
        }
        observePresetData(_selectedPreset.value)
    }

    private fun observePresetData(preset: Preset) {
        detailsJob?.cancel()
        stateJob?.cancel()
        
        detailsJob = viewModelScope.launch {
            presetStore.getDetailsFlow(preset.id, preset.details).collectLatest {
                _editedDetails.value = it
            }
        }
        
        stateJob = viewModelScope.launch {
            presetStore.getStateFlow(preset.id, preset.state).collectLatest {
                _editedState.value = it
            }
        }
    }

    fun selectPreset(preset: Preset) {
        viewModelScope.launch {
            presetStore.saveSelectedPreset(preset.id)
        }
    }

    fun updateDetails(details: String) {
        if (details.length <= 128) {
            _editedDetails.value = details
            saveCurrentEdits()
        }
    }

    fun updateState(state: String) {
        if (state.length <= 128) {
            _editedState.value = state
            saveCurrentEdits()
        }
    }

    private fun saveCurrentEdits() {
        val preset = _selectedPreset.value
        viewModelScope.launch {
            presetStore.savePresetEdits(preset.id, _editedDetails.value, _editedState.value)
        }
    }

    fun resetFields() {
        val preset = _selectedPreset.value
        viewModelScope.launch {
            presetStore.savePresetEdits(preset.id, preset.details, preset.state)
        }
    }

    fun applyPresence() {
        // Will be wired to native bridge
    }
    
    fun clearPresence() {
        // Will be wired to native bridge
    }

    class Factory(private val presetStore: PresetStore) : ViewModelProvider.Factory {
        @Suppress("UNCHECKED_CAST")
        override fun <T : ViewModel> create(modelClass: Class<T>): T {
            return PresenceViewModel(presetStore) as T
        }
    }
}
