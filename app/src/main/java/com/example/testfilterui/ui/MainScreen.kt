package com.example.testfilterui.ui

import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.example.testfilterui.audio.AudioEffectState
import com.example.testfilterui.data.PresetRepository
import com.example.testfilterui.ui.components.EqualizerGraph
import com.example.testfilterui.ui.components.EqualizerPanel
import com.example.testfilterui.ui.components.PresetSelector

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun MainScreen(
    state: AudioEffectState,
    onToggleEnabled: () -> Unit,
    onBandChanged: (Int, Float) -> Unit,
    onPresetSelected: (String) -> Unit,
    modifier: Modifier = Modifier
) {
    Scaffold(
        modifier = modifier,
        topBar = {
            TopAppBar(
                title = { Text("TestFilterUI") },
                actions = {
                    Switch(
                        checked = state.isEnabled,
                        onCheckedChange = { onToggleEnabled() }
                    )
                },
                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor = MaterialTheme.colorScheme.surface
                )
            )
        }
    ) { padding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding)
                .padding(horizontal = 16.dp)
        ) {
            Spacer(modifier = Modifier.height(8.dp))

            Text(
                text = if (state.isEnabled) "滤镜已启用 — 全局音频处理中"
                       else "点击开关启用音频滤镜",
                style = MaterialTheme.typography.bodyMedium,
                color = if (state.isEnabled) MaterialTheme.colorScheme.primary
                        else MaterialTheme.colorScheme.onSurfaceVariant
            )

            Spacer(modifier = Modifier.height(12.dp))

            EqualizerGraph(
                bands = state.bands,
                frequencies = PresetRepository.DEFAULT_FREQUENCIES,
                modifier = Modifier
                    .fillMaxWidth()
                    .height(160.dp)
            )

            Spacer(modifier = Modifier.height(12.dp))

            PresetSelector(
                presets = PresetRepository.presets,
                selectedPreset = if (state.selectedPreset == "Flat" || PresetRepository.presets.any {
                    it.name == state.selectedPreset
                }) state.selectedPreset else "Flat",
                onPresetSelected = onPresetSelected
            )

            Spacer(modifier = Modifier.height(12.dp))

            EqualizerPanel(
                bands = state.bands,
                frequencies = PresetRepository.DEFAULT_FREQUENCIES,
                onBandChanged = onBandChanged,
                enabled = state.isEnabled,
                modifier = Modifier.weight(1f)
            )

            state.errorMessage?.let { error ->
                Spacer(modifier = Modifier.height(8.dp))
                Text(
                    text = error,
                    color = MaterialTheme.colorScheme.error,
                    style = MaterialTheme.typography.bodySmall
                )
            }
        }
    }
}
