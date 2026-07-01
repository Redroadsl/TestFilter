package com.example.testfilterui.audio

import android.media.audiofx.DynamicsProcessing
import android.util.Log

class AudioEngine {
    private var dynamicsProcessing: DynamicsProcessing? = null

    companion object {
        private const val TAG = "AudioEngine"
        val DEFAULT_FREQUENCIES = floatArrayOf(
            63f, 125f, 250f, 500f, 1000f, 2000f, 4000f, 8000f, 12000f, 16000f
        )
    }

    fun attach(sessionId: Int = 0): Boolean {
        if (dynamicsProcessing?.enabled == true) return true
        return try {
            val config = DynamicsProcessing.Config.Builder(
                DynamicsProcessing.VARIANT_FAVOR_FREQUENCY_RESOLUTION,
                2,
                true, 10,
                false, 0,
                false, 0,
                false
            ).build()

            dynamicsProcessing = DynamicsProcessing(0, sessionId, config)
            dynamicsProcessing?.enabled = true
            Log.d(TAG, "DynamicsProcessing attached to session $sessionId")
            true
        } catch (e: Exception) {
            Log.e(TAG, "Failed to attach DynamicsProcessing", e)
            false
        }
    }

    fun setBandGains(gains: List<Float>) {
        val dp = dynamicsProcessing ?: return
        if (!dp.enabled) dp.enabled = true
        try {
            gains.forEachIndexed { i, gain ->
                val band = DynamicsProcessing.EqBand(true, DEFAULT_FREQUENCIES[i], gain)
                for (ch in 0 until dp.getChannelCount()) {
                    dp.setPreEqBandByChannelIndex(ch, i, band)
                }
            }
        } catch (e: Exception) {
            Log.e(TAG, "Failed to set band gains", e)
        }
    }

    fun release() {
        try {
            dynamicsProcessing?.enabled = false
            dynamicsProcessing?.release()
        } catch (_: Exception) {}
        dynamicsProcessing = null
        Log.d(TAG, "DynamicsProcessing released")
    }
}
