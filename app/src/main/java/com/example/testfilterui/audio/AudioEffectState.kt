package com.example.testfilterui.audio

data class AudioEffectState(
    val isEnabled: Boolean = false,
    val bands: List<Float> = List(10) { 0f },
    val selectedPreset: String = "Flat",
    val isLoading: Boolean = false,
    val errorMessage: String? = null
)
