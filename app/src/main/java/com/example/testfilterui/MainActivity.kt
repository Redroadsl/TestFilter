package com.example.testfilterui

import android.Manifest
import android.content.ComponentName
import android.content.Context
import android.content.Intent
import android.content.ServiceConnection
import android.content.pm.PackageManager
import android.os.Build
import android.os.Bundle
import android.os.IBinder
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.core.content.ContextCompat
import com.example.testfilterui.audio.AudioEffectService
import com.example.testfilterui.audio.AudioEffectState
import com.example.testfilterui.data.PresetRepository
import com.example.testfilterui.ui.MainScreen
import com.example.testfilterui.ui.theme.TestFilterUITheme
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.cancel
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.launch

class MainActivity : ComponentActivity() {
    private var audioService: AudioEffectService? = null
    private val state = mutableStateOf(AudioEffectState())
    private val scope = CoroutineScope(Dispatchers.Main + SupervisorJob())

    private val requestPermissionLauncher = registerForActivityResult(
        ActivityResultContracts.RequestPermission()
    ) { granted ->
        if (granted) {
            startAndBindService()
        } else {
            state.value = state.value.copy(
                errorMessage = "通知权限被拒，滤镜仍可工作但通知不会显示"
            )
            startAndBindService()
        }
    }

    private val serviceConnection = object : ServiceConnection {
        override fun onServiceConnected(name: ComponentName?, binder: IBinder?) {
            val service = (binder as? AudioEffectService.LocalBinder)?.getService()
            audioService = service
            service?.let { svc ->
                scope.launch {
                    svc.state.collect { newState ->
                        state.value = newState
                    }
                }
            }
        }

        override fun onServiceDisconnected(name: ComponentName?) {
            audioService = null
        }
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()

        requestNotificationPermission()

        setContent {
            val currentState = state.value
            TestFilterUITheme {
                MainScreen(
                    state = currentState,
                    onToggleEnabled = {
                        val svc = audioService ?: return@MainScreen
                        if (currentState.isEnabled) {
                            svc.disableEffect()
                        } else {
                            svc.enableEffect()
                        }
                    },
                    onBandChanged = { index, value ->
                        val svc = audioService ?: return@MainScreen
                        val newBands = currentState.bands.toMutableList().apply {
                            this[index] = value
                        }
                        svc.updateBands(newBands)
                        svc.updatePreset("Flat")
                    },
                    onPresetSelected = { presetName ->
                        val svc = audioService ?: return@MainScreen
                        val preset = PresetRepository.getPreset(presetName)
                        svc.updatePreset(presetName)
                        svc.updateBands(preset.bands)
                    }
                )
            }
        }
    }

    private fun requestNotificationPermission() {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            when {
                checkSelfPermission(Manifest.permission.POST_NOTIFICATIONS) ==
                    PackageManager.PERMISSION_GRANTED -> startAndBindService()
                shouldShowRequestPermissionRationale(Manifest.permission.POST_NOTIFICATIONS) ->
                    requestPermissionLauncher.launch(Manifest.permission.POST_NOTIFICATIONS)
                else -> requestPermissionLauncher.launch(Manifest.permission.POST_NOTIFICATIONS)
            }
        } else {
            startAndBindService()
        }
    }

    private fun startAndBindService() {
        val intent = Intent(this, AudioEffectService::class.java)
        ContextCompat.startForegroundService(this, intent)
        bindService(intent, serviceConnection, Context.BIND_AUTO_CREATE)
    }

    override fun onDestroy() {
        scope.cancel()
        try {
            unbindService(serviceConnection)
        } catch (_: Exception) {}
        super.onDestroy()
    }
}
