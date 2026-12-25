package com.example.audio

import android.content.Context
import android.media.AudioAttributes
import android.media.AudioFormat
import android.media.AudioTrack
import android.media.MediaPlayer
import android.net.Uri
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.Job
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.isActive
import kotlinx.coroutines.launch
import kotlin.math.PI
import kotlin.math.exp
import kotlin.math.sin

/**
 * Lightweight audio engine for Stories Moroccan music presets & custom audio URLs/files.
 * - Plays real remote/local audio URIs via MediaPlayer with 15-second clip trim offset.
 * - Plays built-in Moroccan rhythm loops (Chaabi 6/8, Rai, Moroccan Rap, Gnawa) via AudioTrack
 *   so preset tracks play audible music immediately offline with zero external dependencies.
 */
class MoroccanBeatPlayer(private val context: Context) {
    private val scope = CoroutineScope(SupervisorJob() + Dispatchers.IO)
    private var mediaPlayer: MediaPlayer? = null
    private var synthJob: Job? = null
    private var audioTrack: AudioTrack? = null
    private var isMuted = false
    private var currentlyPlayingId: String? = null

    fun setMuted(muted: Boolean) {
        isMuted = muted
        try {
            val vol = if (muted) 0f else 1f
            mediaPlayer?.setVolume(vol, vol)
        } catch (_: Exception) {
        }
        if (muted) {
            stopSynth()
        }
    }

    fun play(
        trackKey: String,
        genre: String,
        audioUri: String = "",
        bpm: Int = 112,
        startSec: Int = 0
    ) {
        if (currentlyPlayingId == trackKey && (mediaPlayer?.isPlaying == true || synthJob?.isActive == true)) {
            return
        }
        stop()
        currentlyPlayingId = trackKey
        if (isMuted || genre.isBlank()) return

        if (audioUri.isNotBlank()) {
            playExternalUri(audioUri, startSec, fallbackGenre = genre, bpm = bpm)
        } else {
            startSynthLoop(genre, bpm.coerceIn(70, 155), startSec)
        }
    }

    private fun playExternalUri(uriString: String, startSec: Int, fallbackGenre: String, bpm: Int) {
        try {
            val mp = MediaPlayer().apply {
                setAudioAttributes(
                    AudioAttributes.Builder()
                        .setUsage(AudioAttributes.USAGE_MEDIA)
                        .setContentType(AudioAttributes.CONTENT_TYPE_MUSIC)
                        .build()
                )
                if (uriString.startsWith("content://") || uriString.startsWith("file://")) {
                    setDataSource(context, Uri.parse(uriString))
                } else {
                    setDataSource(uriString)
                }
                isLooping = true
                setOnPreparedListener { player ->
                    val seekMs = (startSec * 1000).coerceAtMost((player.duration - 2000).coerceAtLeast(0))
                    if (seekMs > 0) player.seekTo(seekMs)
                    val vol = if (isMuted) 0f else 1f
                    player.setVolume(vol, vol)
                    player.start()
                }
                setOnErrorListener { _, _, _ ->
                    // Gracefully fall back to built-in Moroccan rhythm loop
                    startSynthLoop(fallbackGenre, bpm, startSec)
                    true
                }
                prepareAsync()
            }
            mediaPlayer = mp
        } catch (_: Exception) {
            startSynthLoop(fallbackGenre, bpm, startSec)
        }
    }

    private fun startSynthLoop(genre: String, bpm: Int, startSec: Int) {
        stopSynth()
        synthJob = scope.launch {
            val sampleRate = 22050
            val stepsPerBeat = 2
            val stepSec = 60.0 / bpm / stepsPerBeat
            val stepSamples = (sampleRate * stepSec).toInt().coerceAtLeast(1000)

            // Different Moroccan scale/groove notes per genre (Hz)
            val patternHz = when (genre.lowercase()) {
                "chaabi" -> doubleArrayOf(196.0, 220.0, 246.9, 293.7, 246.9, 220.0, 196.0, 164.8) // energetic 6/8 feel
                "rai" -> doubleArrayOf(220.0, 0.0, 261.6, 246.9, 220.0, 196.0, 207.7, 220.0)   // nostalgic Hijaz pulse
                "moroccan rap" -> doubleArrayOf(55.0, 0.0, 55.0, 65.4, 0.0, 55.0, 49.0, 61.7)  // deep 808 trap bass
                "gnawa" -> doubleArrayOf(73.4, 73.4, 98.0, 0.0, 82.4, 73.4, 110.0, 98.0)       // guembri bass trance
                else -> doubleArrayOf(196.0, 220.0, 261.6, 246.9, 196.0, 0.0, 220.0, 293.7)
            }
            val startStep = (startSec / stepSec).toInt().mod(patternHz.size)

            val minBuf = AudioTrack.getMinBufferSize(
                sampleRate,
                AudioFormat.CHANNEL_OUT_MONO,
                AudioFormat.ENCODING_PCM_16BIT
            ).coerceAtLeast(stepSamples * 2)

            val track = try {
                AudioTrack.Builder()
                    .setAudioAttributes(
                        AudioAttributes.Builder()
                            .setUsage(AudioAttributes.USAGE_MEDIA)
                            .setContentType(AudioAttributes.CONTENT_TYPE_MUSIC)
                            .build()
                    )
                    .setAudioFormat(
                        AudioFormat.Builder()
                            .setEncoding(AudioFormat.ENCODING_PCM_16BIT)
                            .setSampleRate(sampleRate)
                            .setChannelMask(AudioFormat.CHANNEL_OUT_MONO)
                            .build()
                    )
                    .setBufferSizeInBytes(minBuf)
                    .setTransferMode(AudioTrack.MODE_STREAM)
                    .build()
            } catch (_: Exception) {
                return@launch
            }

            audioTrack = track
            try {
                track.play()
                val buf = ShortArray(stepSamples)
                var step = startStep
                while (isActive && !isMuted) {
                    val freq = patternHz[step % patternHz.size]
                    val accent = if (step % 4 == 0) 0.42 else 0.28
                    for (i in 0 until stepSamples) {
                        val t = i.toDouble() / sampleRate
                        val env = exp(-t * if (genre.equals("Gnawa", true)) 7.0 else 5.5)
                        val kick = if (step % 2 == 0) {
                            sin(2.0 * PI * (120.0 * exp(-t * 28.0) + 42.0) * t) * exp(-t * 16.0) * 0.25
                        } else 0.0
                        val melody = if (freq > 0.0) {
                            (sin(2.0 * PI * freq * t) + 0.35 * sin(4.0 * PI * freq * t)) * env * accent
                        } else 0.0
                        val sample = ((melody + kick) * 0.55).coerceIn(-0.9, 0.9)
                        buf[i] = (sample * Short.MAX_VALUE).toInt().toShort()
                    }
                    track.write(buf, 0, buf.size)
                    step++
                }
            } catch (_: Exception) {
            } finally {
                try {
                    track.stop()
                    track.release()
                } catch (_: Exception) {
                }
                if (audioTrack === track) audioTrack = null
            }
        }
    }

    private fun stopSynth() {
        synthJob?.cancel()
        synthJob = null
        try {
            audioTrack?.stop()
            audioTrack?.release()
        } catch (_: Exception) {
        }
        audioTrack = null
    }

    fun stop() {
        currentlyPlayingId = null
        stopSynth()
        try {
            mediaPlayer?.stop()
            mediaPlayer?.release()
        } catch (_: Exception) {
        }
        mediaPlayer = null
    }
}
