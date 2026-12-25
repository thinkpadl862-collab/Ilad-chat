package com.example.audio

import android.annotation.SuppressLint
import android.content.Context
import android.media.AudioDeviceInfo
import android.media.AudioFormat
import android.media.AudioManager
import android.media.AudioRecord
import android.media.MediaRecorder
import com.example.data.model.AudioOutputDevice
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.isActive
import kotlinx.coroutines.withContext
import kotlin.math.sqrt

class VoiceAudioManager(private val context: Context) {
    private val audioManager = context.getSystemService(Context.AUDIO_SERVICE) as AudioManager

    private val _micLevel = MutableStateFlow(0f)
    val micLevel: StateFlow<Float> = _micLevel.asStateFlow()

    private val _isSpeaking = MutableStateFlow(false)
    val isSpeaking: StateFlow<Boolean> = _isSpeaking.asStateFlow()

    @Volatile
    private var isRecording = false

    fun getAvailableOutputDevices(): List<AudioOutputDevice> {
        val result = mutableListOf<AudioOutputDevice>()
        val devices = audioManager.getDevices(AudioManager.GET_DEVICES_OUTPUTS)
        val seenTypes = mutableSetOf<String>()
        devices.forEach { info ->
            when (info.type) {
                AudioDeviceInfo.TYPE_BUILTIN_SPEAKER -> {
                    if (seenTypes.add("speaker")) {
                        result.add(
                            AudioOutputDevice(
                                id = info.id,
                                name = "Speakerphone",
                                typeLabelEn = "Built-in Speaker",
                                typeLabelAr = "مكبر الصوت",
                                isSpeaker = true
                            )
                        )
                    }
                }
                AudioDeviceInfo.TYPE_BUILTIN_EARPIECE -> {
                    if (seenTypes.add("earpiece")) {
                        result.add(
                            AudioOutputDevice(
                                id = info.id,
                                name = "Phone Earpiece",
                                typeLabelEn = "Handset Earpiece",
                                typeLabelAr = "سماعة الهاتف"
                            )
                        )
                    }
                }
                AudioDeviceInfo.TYPE_BLUETOOTH_SCO,
                AudioDeviceInfo.TYPE_BLUETOOTH_A2DP,
                AudioDeviceInfo.TYPE_BLE_HEADSET -> {
                    val label = info.productName?.toString()?.takeIf { it.isNotBlank() } ?: "Bluetooth Audio"
                    if (seenTypes.add("bt_$label")) {
                        result.add(
                            AudioOutputDevice(
                                id = info.id,
                                name = label,
                                typeLabelEn = "Bluetooth Headset",
                                typeLabelAr = "سماعة بلوتوث",
                                isBluetooth = true
                            )
                        )
                    }
                }
                AudioDeviceInfo.TYPE_WIRED_HEADSET,
                AudioDeviceInfo.TYPE_WIRED_HEADPHONES,
                AudioDeviceInfo.TYPE_USB_HEADSET -> {
                    if (seenTypes.add("wired")) {
                        result.add(
                            AudioOutputDevice(
                                id = info.id,
                                name = "Wired Headset",
                                typeLabelEn = "Headphones",
                                typeLabelAr = "سماعات سلكية"
                            )
                        )
                    }
                }
            }
        }
        if (result.isEmpty()) {
            result.add(
                AudioOutputDevice(
                    id = 0,
                    name = "Speakerphone",
                    typeLabelEn = "Default Output",
                    typeLabelAr = "المخرج الافتراضي",
                    isSpeaker = true
                )
            )
        }
        return result
    }

    fun applyOutputDevice(device: AudioOutputDevice) {
        try {
            audioManager.mode = AudioManager.MODE_IN_COMMUNICATION
            @Suppress("DEPRECATION")
            audioManager.isSpeakerphoneOn = device.isSpeaker
        } catch (_: SecurityException) {
            // Ignore on restricted devices
        }
    }

    @SuppressLint("MissingPermission")
    suspend fun monitorMicrophone(shouldCapture: Boolean) = withContext(Dispatchers.IO) {
        if (!shouldCapture) {
            stopMonitoring()
            return@withContext
        }
        val sampleRate = 16000
        val minBuffer = AudioRecord.getMinBufferSize(
            sampleRate,
            AudioFormat.CHANNEL_IN_MONO,
            AudioFormat.ENCODING_PCM_16BIT
        )
        if (minBuffer <= 0) return@withContext

        var recorder: AudioRecord? = null
        try {
            recorder = AudioRecord(
                MediaRecorder.AudioSource.MIC,
                sampleRate,
                AudioFormat.CHANNEL_IN_MONO,
                AudioFormat.ENCODING_PCM_16BIT,
                minBuffer
            )
            if (recorder.state != AudioRecord.STATE_INITIALIZED) {
                recorder.release()
                return@withContext
            }
            recorder.startRecording()
            isRecording = true
            val buffer = ShortArray(minBuffer / 2)
            while (isActive && isRecording) {
                val read = recorder.read(buffer, 0, buffer.size)
                if (read > 0) {
                    var sum = 0.0
                    for (i in 0 until read) {
                        val v = buffer[i].toDouble()
                        sum += v * v
                    }
                    val rms = sqrt(sum / read)
                    val normalized = (rms / 6000.0).toFloat().coerceIn(0f, 1f)
                    _micLevel.value = normalized
                    _isSpeaking.value = normalized > 0.14f
                }
            }
        } catch (_: Exception) {
            _micLevel.value = 0f
            _isSpeaking.value = false
        } finally {
            try {
                recorder?.stop()
                recorder?.release()
            } catch (_: Exception) {
            }
            isRecording = false
            _micLevel.value = 0f
            _isSpeaking.value = false
        }
    }

    fun stopMonitoring() {
        isRecording = false
        _micLevel.value = 0f
        _isSpeaking.value = false
    }
}
