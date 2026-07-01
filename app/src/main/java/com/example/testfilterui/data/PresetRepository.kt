package com.example.testfilterui.data

data class Preset(
    val name: String,
    val displayName: String,
    val bands: List<Float>
)

object PresetRepository {
    val DEFAULT_FREQUENCIES = listOf(63f, 125f, 250f, 500f, 1000f, 2000f, 4000f, 8000f, 12000f, 16000f)

    val presets = listOf(
        Preset("Flat", "Flat (关闭)", List(10) { 0f }),
        Preset("BassBoost", "突出低音", listOf(7f, 6f, 4f, 2f, 0f, -1f, 0f, 0f, 0f, 0f)),
        Preset("TrebleBoost", "突出高音", listOf(0f, 0f, 0f, -1f, 0f, 2f, 4f, 6f, 7f, 5f)),
    )

    fun getPreset(name: String): Preset = presets.find { it.name == name } ?: presets[0]
}
