package com.unshoo.pixelmusic.data.service.connect

import android.content.Context
import android.os.Build
import com.unshoo.pixelmusic.data.model.Song
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.isActive
import kotlinx.coroutines.launch

class ConnectManager private constructor() {
    private val scope = CoroutineScope(Dispatchers.IO)
    private var hostJob: Job? = null
    private var discoveryJob: Job? = null
    private var guestSyncJob: Job? = null

    private val _isHostRunning = MutableStateFlow(false)
    val isHostRunning: StateFlow<Boolean> = _isHostRunning.asStateFlow()

    private val _discoveredDevices = MutableStateFlow<List<DiscoveredDevice>>(emptyList())
    val discoveredDevices: StateFlow<List<DiscoveredDevice>> = _discoveredDevices.asStateFlow()

    private val _connectedDevice = MutableStateFlow<DiscoveredDevice?>(null)
    val connectedDevice: StateFlow<DiscoveredDevice?> = _connectedDevice.asStateFlow()

    private val _remotePlayback = MutableStateFlow<JamPlaybackState?>(null)
    val remotePlayback: StateFlow<JamPlaybackState?> = _remotePlayback.asStateFlow()

    var onRemoteCommandReceived: ((RemoteCommand) -> Unit)? = null

    fun startHost(deviceName: String = getDefaultDeviceName()) {
        if (_isHostRunning.value) return
        val started = PixelMusicNativeConnect.startHost(deviceName, 0)
        android.util.Log.i("ConnectManager", "startHost: deviceName=$deviceName, started=$started, nativeAvailable=${PixelMusicNativeConnect.isAvailable}")
        if (started) {
            _isHostRunning.value = true
            hostJob?.cancel()
            hostJob = scope.launch {
                while (isActive) {
                    val commands = PixelMusicNativeConnect.pollCommands()
                    for (cmd in commands) {
                        launch(Dispatchers.Main) {
                            onRemoteCommandReceived?.invoke(cmd)
                        }
                    }
                    delay(250)
                }
            }
        }
    }

    fun stopHost() {
        hostJob?.cancel()
        hostJob = null
        PixelMusicNativeConnect.stopHost()
        _isHostRunning.value = false
    }

    fun syncPlayback(song: Song?, isPlaying: Boolean, currentPositionMs: Long, totalDurationMs: Long) {
        if (!_isHostRunning.value) return
        PixelMusicNativeConnect.updatePlayback(
            trackId = song?.id ?: "",
            title = song?.title ?: "",
            artist = song?.artist ?: "",
            artworkUrl = song?.albumArtUriString ?: "",
            durationMs = totalDurationMs,
            positionMs = currentPositionMs,
            isPlaying = isPlaying
        )
    }

    fun startDiscovery() {
        PixelMusicNativeConnect.startDiscovery()
        discoveryJob?.cancel()
        discoveryJob = scope.launch {
            while (isActive) {
                _discoveredDevices.value = PixelMusicNativeConnect.getDiscoveredDevices()
                delay(1500)
            }
        }
    }

    fun stopDiscovery() {
        discoveryJob?.cancel()
        discoveryJob = null
        PixelMusicNativeConnect.stopDiscovery()
    }

    fun connectToDevice(device: DiscoveredDevice, clientName: String = getDefaultDeviceName()): Boolean {
        val success = PixelMusicNativeConnect.connectToDevice(
            ip = device.ip,
            port = device.port,
            guestName = clientName,
            deviceType = if (isTv()) "TV" else "PHONE"
        )
        if (success) {
            _connectedDevice.value = device
            startGuestSync()
        }
        return success
    }

    fun disconnect() {
        guestSyncJob?.cancel()
        guestSyncJob = null
        PixelMusicNativeConnect.disconnect()
        _connectedDevice.value = null
        _remotePlayback.value = null
    }

    private fun startGuestSync() {
        guestSyncJob?.cancel()
        guestSyncJob = scope.launch {
            while (isActive) {
                _remotePlayback.value = PixelMusicNativeConnect.getRemotePlaybackState()
                delay(500)
            }
        }
    }

    fun sendRemoteCommand(action: String, value: String = "") {
        scope.launch {
            PixelMusicNativeConnect.sendRemoteCommand(action, value)
        }
    }

    fun getDefaultDeviceName(): String {
        val model = Build.MODEL ?: "Android Device"
        return if (isTv()) "PixelMusic TV ($model)" else "PixelMusic ($model)"
    }

    private fun isTv(): Boolean {
        return Build.MODEL?.contains("TV", ignoreCase = true) == true ||
               Build.DEVICE?.contains("tv", ignoreCase = true) == true ||
               Build.PRODUCT?.contains("tv", ignoreCase = true) == true
    }

    companion object {
        val instance by lazy { ConnectManager() }
    }
}
