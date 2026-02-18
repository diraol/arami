package br.eng.diraol.arami.core.systemapi.audio

import android.content.Context
import android.content.Intent
import android.media.AudioDeviceCallback
import android.media.AudioDeviceInfo
import android.media.AudioManager
import dagger.hilt.android.qualifiers.ApplicationContext
import kotlinx.coroutines.channels.awaitClose
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.callbackFlow
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class AudioStateMonitor @Inject constructor(
    @ApplicationContext private val context: Context,
) {
    private val audioManager: AudioManager by lazy {
        context.getSystemService(AudioManager::class.java)
    }

    fun isAudioDeviceConnected(): Boolean {
        val devices = audioManager.getDevices(AudioManager.GET_DEVICES_OUTPUTS)
        return devices.any { device ->
            device.type in listOf(
                AudioDeviceInfo.TYPE_WIRED_HEADSET,
                AudioDeviceInfo.TYPE_WIRED_HEADPHONES,
                AudioDeviceInfo.TYPE_BLUETOOTH_A2DP,
                AudioDeviceInfo.TYPE_BLUETOOTH_SCO,
                AudioDeviceInfo.TYPE_USB_HEADSET,
            )
        }
    }

    fun observeAudioConnection(): Flow<Boolean> = callbackFlow {
        fun checkAndSend() {
            trySend(isAudioDeviceConnected())
        }

        val callback = object : AudioDeviceCallback() {
            override fun onAudioDevicesAdded(addedDevices: Array<out AudioDeviceInfo>) {
                checkAndSend()
            }

            override fun onAudioDevicesRemoved(removedDevices: Array<out AudioDeviceInfo>) {
                checkAndSend()
            }
        }

        audioManager.registerAudioDeviceCallback(callback, null)
        checkAndSend()

        awaitClose {
            audioManager.unregisterAudioDeviceCallback(callback)
        }
    }

    fun getDefaultMusicPlayerPackage(): String? {
        val intent = Intent(Intent.ACTION_VIEW).apply {
            setDataAndType(android.net.Uri.parse("content://media/external/audio/media/1"), "audio/*")
        }
        return context.packageManager.resolveActivity(intent, 0)?.activityInfo?.packageName
    }
}
