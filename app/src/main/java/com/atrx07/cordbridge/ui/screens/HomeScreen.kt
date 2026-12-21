package com.atrx07.cordbridge.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.atrx07.cordbridge.data.defaultPresets
import com.atrx07.cordbridge.model.Preset
import com.atrx07.cordbridge.ui.PresenceViewModel

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun HomeScreen(
    viewModel: PresenceViewModel,
    onApplyClick: () -> Unit,
    onClearClick: () -> Unit
) {
    val selectedPreset by viewModel.selectedPreset.collectAsState()
    val editedDetails by viewModel.editedDetails.collectAsState()
    val editedState by viewModel.editedState.collectAsState()
    val sdkState by viewModel.sdkState.collectAsState()

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("CordBridge", fontWeight = FontWeight.Bold) },
                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor = MaterialTheme.colorScheme.background
                )
            )
        }
    ) { paddingValues ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(paddingValues)
                .verticalScroll(rememberScrollState())
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(24.dp)
        ) {
            PresetSelector(
                presets = defaultPresets,
                selectedPreset = selectedPreset,
                onPresetSelected = viewModel::selectPreset
            )

            PresenceEditor(
                details = editedDetails,
                state = editedState,
                onDetailsChange = viewModel::updateDetails,
                onStateChange = viewModel::updateState,
                onReset = viewModel::resetFields
            )

            ActionButtons(
                onApply = {
                    viewModel.applyPresence()
                    onApplyClick()
                },
                onClear = {
                    viewModel.clearPresence()
                    onClearClick()
                }
            )
        }
    }
}

@Composable
fun PresetSelector(
    presets: List<Preset>,
    selectedPreset: Preset,
    onPresetSelected: (Preset) -> Unit
) {
    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
        Text("Presets", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.SemiBold)
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .horizontalScroll(rememberScrollState()),
            horizontalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            presets.forEach { preset ->
                val isSelected = preset.id == selectedPreset.id
                Box(
                    modifier = Modifier
                        .clip(RoundedCornerShape(12.dp))
                        .background(
                            if (isSelected) MaterialTheme.colorScheme.primaryContainer 
                            else MaterialTheme.colorScheme.surfaceVariant
                        )
                        .clickable { onPresetSelected(preset) }
                        .padding(horizontal = 16.dp, vertical = 12.dp)
                ) {
                    Text(
                        text = preset.name,
                        color = if (isSelected) MaterialTheme.colorScheme.onPrimaryContainer 
                                else MaterialTheme.colorScheme.onSurfaceVariant,
                        fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Normal
                    )
                }
            }
        }
    }
}

@Composable
fun PresenceEditor(
    details: String,
    state: String,
    onDetailsChange: (String) -> Unit,
    onStateChange: (String) -> Unit,
    onReset: () -> Unit
) {
    Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text("Presence Editor", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.SemiBold)
            TextButton(onClick = onReset) {
                Text("Reset")
            }
        }

        OutlinedTextField(
            value = details,
            onValueChange = onDetailsChange,
            label = { Text("Details") },
            modifier = Modifier.fillMaxWidth(),
            singleLine = true,
            supportingText = { Text("${details.length}/128") }
        )

        OutlinedTextField(
            value = state,
            onValueChange = onStateChange,
            label = { Text("State") },
            modifier = Modifier.fillMaxWidth(),
            singleLine = true,
            supportingText = { Text("${state.length}/128") }
        )
    }
}

@Composable
fun ActionButtons(
    onApply: () -> Unit,
    onClear: () -> Unit
) {
    Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
        Button(
            onClick = onApply,
            modifier = Modifier.fillMaxWidth(),
            contentPadding = PaddingValues(16.dp)
        ) {
            Text("Apply Presence")
        }
        
        OutlinedButton(
            onClick = onClear,
            modifier = Modifier.fillMaxWidth(),
            contentPadding = PaddingValues(16.dp)
        ) {
            Text("Clear Presence")
        }
    }
}
