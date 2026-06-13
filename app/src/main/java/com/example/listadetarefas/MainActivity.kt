package com.example.listadetarefas

import android.content.Intent
import android.media.AudioDeviceCallback
import android.media.AudioDeviceInfo
import android.media.AudioManager
import android.os.Bundle
import android.provider.Settings
import android.util.Log
import androidx.activity.ComponentActivity

class MainActivity : ComponentActivity() {

    private lateinit var audioManager: AudioManager

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        val audioHelper = AudioHelper(this)

        // Parte 2: verificar dispositivos disponíveis
        val isSpeakerAvailable =
            audioHelper.audioOutputAvailable(
                AudioDeviceInfo.TYPE_BUILTIN_SPEAKER
            )

        val isBluetoothConnected =
            audioHelper.audioOutputAvailable(
                AudioDeviceInfo.TYPE_BLUETOOTH_A2DP
            )

        Log.d("AUDIO_TEST", "Alto-falante: $isSpeakerAvailable")
        Log.d("AUDIO_TEST", "Bluetooth: $isBluetoothConnected")

        // Parte 3: detecção dinâmica
        audioManager = getSystemService(AUDIO_SERVICE) as AudioManager

        audioManager.registerAudioDeviceCallback(
            object : AudioDeviceCallback() {

                override fun onAudioDevicesAdded(
                    addedDevices: Array<out AudioDeviceInfo>?
                ) {
                    super.onAudioDevicesAdded(addedDevices)

                    if (audioHelper.audioOutputAvailable(
                            AudioDeviceInfo.TYPE_BLUETOOTH_A2DP
                        )
                    ) {
                        Log.d(
                            "AUDIO_TEST",
                            "Fone Bluetooth conectado"
                        )
                    }
                }

                override fun onAudioDevicesRemoved(
                    removedDevices: Array<out AudioDeviceInfo>?
                ) {
                    super.onAudioDevicesRemoved(removedDevices)

                    if (!audioHelper.audioOutputAvailable(
                            AudioDeviceInfo.TYPE_BLUETOOTH_A2DP
                        )
                    ) {
                        Log.d(
                            "AUDIO_TEST",
                            "Fone Bluetooth desconectado"
                        )
                    }
                }
            },
            null
        )

        // Parte 4: abrir configurações Bluetooth
        if (!isBluetoothConnected) {

            val intent =
                Intent(Settings.ACTION_BLUETOOTH_SETTINGS).apply {

                    addFlags(
                        Intent.FLAG_ACTIVITY_NEW_TASK or
                                Intent.FLAG_ACTIVITY_CLEAR_TASK
                    )

                    putExtra("EXTRA_CONNECTION_ONLY", true)

                    putExtra("EXTRA_CLOSE_ON_CONNECT", true)

                    putExtra(
                        "android.bluetooth.devicepicker.extra.FILTER_TYPE",
                        1
                    )
                }

            startActivity(intent)
        }
    }
}