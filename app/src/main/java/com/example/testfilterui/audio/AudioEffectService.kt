package com.example.testfilterui.audio

import android.app.Notification
import android.app.NotificationChannel
import android.app.NotificationManager
import android.app.Service
import android.content.Intent
import android.os.Binder
import android.os.IBinder
import android.util.Log
import androidx.core.app.NotificationCompat
import com.example.testfilterui.data.SettingsRepository
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.cancel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.launch

class AudioEffectService : Service() {
    private val audioEngine = AudioEngine()
    private val binder = LocalBinder()
    private val _state = MutableStateFlow(AudioEffectState())
    val state: StateFlow<AudioEffectState> = _state.asStateFlow()
    private lateinit var settingsRepository: SettingsRepository
    private val scope = CoroutineScope(Dispatchers.IO + SupervisorJob())

    inner class LocalBinder : Binder() {
        fun getService() = this@AudioEffectService
    }

    override fun onCreate() {
        super.onCreate()
        settingsRepository = SettingsRepository(this)
        createNotificationChannel()
        scope.launch {
            val preset = settingsRepository.presetFlow.first()
            val bands = settingsRepository.bandsFlow.first()
            _state.value = _state.value.copy(
                selectedPreset = preset,
                bands = bands
            )
        }
    }

    override fun onStartCommand(intent: Intent?, flags: Int, startId: Int): Int {
        val notification = buildNotification()
        startForeground(NOTIFICATION_ID, notification)
        return START_STICKY
    }

    override fun onBind(intent: Intent?): IBinder = binder

    fun enableEffect(): Boolean {
        val success = audioEngine.attach()
        if (success) {
            audioEngine.setBandGains(_state.value.bands)
        }
        _state.value = _state.value.copy(
            isEnabled = success,
            errorMessage = if (!success) "无法创建音频滤镜，请检查设备兼容性" else null
        )
        updateNotification()
        return success
    }

    fun disableEffect() {
        audioEngine.release()
        _state.value = _state.value.copy(isEnabled = false, errorMessage = null)
        updateNotification()
    }

    fun updateBands(bands: List<Float>) {
        _state.value = _state.value.copy(bands = bands)
        if (_state.value.isEnabled) {
            audioEngine.setBandGains(bands)
        }
        scope.launch {
            settingsRepository.saveBands(bands)
        }
    }

    fun updatePreset(presetName: String) {
        _state.value = _state.value.copy(selectedPreset = presetName)
        scope.launch {
            settingsRepository.savePreset(presetName)
        }
    }

    private fun createNotificationChannel() {
        val channel = NotificationChannel(
            CHANNEL_ID,
            "音频滤镜",
            NotificationManager.IMPORTANCE_LOW
        ).apply {
            description = "音频滤镜服务状态"
            setShowBadge(false)
        }
        val manager = getSystemService(NotificationManager::class.java)
        manager.createNotificationChannel(channel)
    }

    private fun buildNotification(): Notification {
        val active = _state.value.isEnabled
        return NotificationCompat.Builder(this, CHANNEL_ID)
            .setContentTitle(if (active) "音频滤镜已启用" else "音频滤镜待激活")
            .setContentText(if (active) "正在处理全局音频" else "打开 App 以启用")
            .setSmallIcon(android.R.drawable.ic_media_play)
            .setOngoing(true)
            .setSilent(true)
            .build()
    }

    private fun updateNotification() {
        try {
            val manager = getSystemService(NotificationManager::class.java)
            manager.notify(NOTIFICATION_ID, buildNotification())
        } catch (_: Exception) {}
    }

    override fun onDestroy() {
        audioEngine.release()
        scope.cancel()
        super.onDestroy()
    }

    companion object {
        private const val CHANNEL_ID = "audio_filter_service"
        private const val NOTIFICATION_ID = 1001
    }
}
