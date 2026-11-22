package com.unshoo.pixelmusic.data.service.connect

import kotlinx.serialization.Serializable
import kotlinx.serialization.json.Json

@Serializable
data class RemoteCommand(
    val action: String,
    val value: String = ""
)

@Serializable
data class DiscoveredDevice(
    val name: String,
    val ip: String,
    val port: Int,
    val roomId: String = "",
    val isHost: Boolean = true
)

@Serializable
data class JamPlaybackState(
    val trackId: String = "",
    val title: String = "",
    val artist: String = "",
    val artworkUrl: String = "",
    val source: String = "YOUTUBE",
    val isPlaying: Boolean = false,
    val positionMs: Long = 0L,
    val durationMs: Long = 0L
)

object PixelMusicNativeConnect {
    private var isLoaded = false
    private val json = Json { ignoreUnknownKeys = true }

    init {
        try {
            System.loadLibrary("pixelmusic_core")
            isLoaded = true
            nativeInit()
            android.util.Log.i("PixelMusicNativeConnect", "libpixelmusic_core.so loaded successfully!")
        } catch (e: UnsatisfiedLinkError) {
            android.util.Log.e("PixelMusicNativeConnect", "Cannot load libpixelmusic_core.so", e)
        } catch (e: Exception) {
            android.util.Log.e("PixelMusicNativeConnect", "Error initializing native connect", e)
        }
    }

    val isAvailable: Boolean get() = isLoaded

    // Native declarations
    private external fun nativeInit()
    private external fun nativeStartHost(hostName: String, port: Int): Boolean
    private external fun nativeStopHost()
    private external fun nativeUpdatePlayback(
        trackId: String,
        title: String,
        artist: String,
        artworkUrl: String,
        durationMs: Long,
        positionMs: Long,
        isPlaying: Boolean
    )
    private external fun nativePollCommands(): String
    private external fun nativeStartDiscovery(): Boolean
    private external fun nativeStopDiscovery()
    private external fun nativeGetDiscoveredDevices(): String
    private external fun nativeConnectToDevice(ip: String, port: Int, guestName: String, deviceType: String): Boolean
    private external fun nativeDisconnect()
    private external fun nativeSendRemoteCommand(action: String, value: String): Boolean
    private external fun nativeGetRemotePlaybackState(): String
    private external fun nativeDiscoverSpotifyConnect(timeoutMs: Long): String

    fun startHost(hostName: String, port: Int = 0): Boolean {
        if (!isLoaded) return false
        return nativeStartHost(hostName, port)
    }

    fun stopHost() {
        if (!isLoaded) return
        nativeStopHost()
    }

    fun updatePlayback(
        trackId: String,
        title: String,
        artist: String,
        artworkUrl: String,
        durationMs: Long,
        positionMs: Long,
        isPlaying: Boolean
    ) {
        if (!isLoaded) return
        nativeUpdatePlayback(trackId, title, artist, artworkUrl, durationMs, positionMs, isPlaying)
    }

    fun pollCommands(): List<RemoteCommand> {
        if (!isLoaded) return emptyList()
        val raw = nativePollCommands()
        return try {
            json.decodeFromString<List<RemoteCommand>>(raw)
        } catch (e: Exception) {
            emptyList()
        }
    }

    fun startDiscovery(): Boolean {
        if (!isLoaded) return false
        return nativeStartDiscovery()
    }

    fun stopDiscovery() {
        if (!isLoaded) return
        nativeStopDiscovery()
    }

    fun getDiscoveredDevices(): List<DiscoveredDevice> {
        if (!isLoaded) return emptyList()
        val raw = nativeGetDiscoveredDevices()
        return try {
            json.decodeFromString<List<DiscoveredDevice>>(raw)
        } catch (e: Exception) {
            emptyList()
        }
    }

    fun connectToDevice(ip: String, port: Int, guestName: String, deviceType: String): Boolean {
        if (!isLoaded) return false
        return nativeConnectToDevice(ip, port, guestName, deviceType)
    }

    fun disconnect() {
        if (!isLoaded) return
        nativeDisconnect()
    }

    fun sendRemoteCommand(action: String, value: String = ""): Boolean {
        if (!isLoaded) return false
        return nativeSendRemoteCommand(action, value)
    }

    fun getRemotePlaybackState(): JamPlaybackState? {
        if (!isLoaded) return null
        val raw = nativeGetRemotePlaybackState()
        return try {
            json.decodeFromString<JamPlaybackState>(raw)
        } catch (e: Exception) {
            null
        }
    }
}
