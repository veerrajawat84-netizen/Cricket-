package com.example.audio

import android.content.Context
import android.media.AudioAttributes
import android.media.AudioFormat
import android.media.AudioTrack
import android.speech.tts.TextToSpeech
import com.example.data.AppLanguage
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.launch
import java.util.Locale
import kotlin.math.PI
import kotlin.math.exp
import kotlin.math.sin
import kotlin.random.Random

class CricketAudioEngine(context: Context) {
    private val sampleRate = 22050
    private val scope = CoroutineScope(SupervisorJob() + Dispatchers.IO)
    @Volatile var sfxEnabled: Boolean = true
    @Volatile var commentaryEnabled: Boolean = true
    @Volatile var language: AppLanguage = AppLanguage.ENGLISH

    private var tts: TextToSpeech? = null
    private var ttsReady = false

    init {
        runCatching {
            tts = TextToSpeech(context.applicationContext) { status ->
                ttsReady = status == TextToSpeech.SUCCESS
            }
        }
    }

    fun playBatCrack(isSweetSpot: Boolean) {
        if (!sfxEnabled) return
        scope.launch {
            val dur = if (isSweetSpot) 0.16f else 0.10f
            val n = (sampleRate * dur).toInt()
            val pcm = ShortArray(n) { i ->
                val t = i.toFloat() / sampleRate
                val env = exp(-t * (if (isSweetSpot) 28f else 42f))
                val knock = sin(2.0 * PI * (if (isSweetSpot) 460 else 610) * t) * 0.65
                val wood = sin(2.0 * PI * 1120 * t) * 0.28
                val snap = (Random.nextDouble(-1.0, 1.0) * exp(-t * 140f)) * 0.55
                ((knock + wood + snap) * env * Short.MAX_VALUE * 0.72).toInt().coerceIn(Short.MIN_VALUE.toInt(), Short.MAX_VALUE.toInt()).toShort()
            }
            playPcm(pcm)
        }
    }

    fun playStumpsRattle() {
        if (!sfxEnabled) return
        scope.launch {
            val dur = 0.42f
            val n = (sampleRate * dur).toInt()
            val pcm = ShortArray(n) { i ->
                val t = i.toFloat() / sampleRate
                val hit1 = if (t < 0.12f) exp(-t * 30f) * sin(2.0 * PI * 860 * t) else 0.0
                val hit2 = if (t > 0.06f && t < 0.22f) exp(-(t - 0.06f) * 32f) * sin(2.0 * PI * 1080 * t) else 0.0
                val hit3 = if (t > 0.14f) exp(-(t - 0.14f) * 20f) * sin(2.0 * PI * 720 * t) else 0.0
                val rattle = Random.nextDouble(-0.4, 0.4) * exp(-t * 10f)
                ((hit1 + hit2 + hit3 + rattle) * Short.MAX_VALUE * 0.55).toInt().coerceIn(Short.MIN_VALUE.toInt(), Short.MAX_VALUE.toInt()).toShort()
            }
            playPcm(pcm)
        }
    }

    fun playCrowdRoar(big: Boolean = true) {
        if (!sfxEnabled) return
        scope.launch {
            val dur = if (big) 1.35f else 0.70f
            val n = (sampleRate * dur).toInt()
            var lp = 0.0
            val pcm = ShortArray(n) { i ->
                val t = i.toFloat() / sampleRate
                val progress = t / dur
                val env = if (progress < 0.18f) progress / 0.18f else (1f - (progress - 0.18f) / 0.82f).coerceAtLeast(0f)
                val noise = Random.nextDouble(-1.0, 1.0)
                lp = lp * 0.86 + noise * 0.14
                val cheer = sin(2.0 * PI * 195 * t) * 0.05 + sin(2.0 * PI * 310 * t) * 0.04
                val amp = if (big) 0.58 else 0.32
                ((lp * 1.9 + cheer) * env * Short.MAX_VALUE * amp).toInt().coerceIn(Short.MIN_VALUE.toInt(), Short.MAX_VALUE.toInt()).toShort()
            }
            playPcm(pcm)
        }
    }

    fun playBallBounce() {
        if (!sfxEnabled) return
        scope.launch {
            val dur = 0.06f
            val n = (sampleRate * dur).toInt()
            val pcm = ShortArray(n) { i ->
                val t = i.toFloat() / sampleRate
                val env = exp(-t * 65f)
                val thump = sin(2.0 * PI * 190 * t) * env
                (thump * Short.MAX_VALUE * 0.36).toInt().toShort()
            }
            playPcm(pcm)
        }
    }

    fun playClick() {
        if (!sfxEnabled) return
        scope.launch {
            val dur = 0.035f
            val n = (sampleRate * dur).toInt()
            val pcm = ShortArray(n) { i ->
                val t = i.toFloat() / sampleRate
                val env = exp(-t * 110f)
                (sin(2.0 * PI * 920 * t) * env * Short.MAX_VALUE * 0.25).toInt().toShort()
            }
            playPcm(pcm)
        }
    }

    fun playCoinFlip() {
        if (!sfxEnabled) return
        scope.launch {
            val dur = 0.32f
            val n = (sampleRate * dur).toInt()
            val pcm = ShortArray(n) { i ->
                val t = i.toFloat() / sampleRate
                val env = exp(-t * 9f)
                val ping = sin(2.0 * PI * 2450 * t) * 0.6 + sin(2.0 * PI * 3720 * t) * 0.4
                (ping * env * Short.MAX_VALUE * 0.35).toInt().toShort()
            }
            playPcm(pcm)
        }
    }

    fun speak(enText: String, hiText: String) {
        if (!commentaryEnabled || !ttsReady) return
        val engine = tts ?: return
        val text = if (language == AppLanguage.HINDI) hiText else enText
        if (text.isBlank()) return
        runCatching {
            val locale = if (language == AppLanguage.HINDI) Locale("hi", "IN") else Locale.US
            val res = engine.setLanguage(locale)
            if (res == TextToSpeech.LANG_MISSING_DATA || res == TextToSpeech.LANG_NOT_SUPPORTED) {
                engine.language = Locale.US
                engine.speak(enText, TextToSpeech.QUEUE_FLUSH, null, "rc_comm_${System.nanoTime()}")
            } else {
                engine.speak(text, TextToSpeech.QUEUE_FLUSH, null, "rc_comm_${System.nanoTime()}")
            }
        }
    }

    private fun playPcm(pcm: ShortArray) {
        runCatching {
            val minBuf = AudioTrack.getMinBufferSize(
                sampleRate,
                AudioFormat.CHANNEL_OUT_MONO,
                AudioFormat.ENCODING_PCM_16BIT
            )
            val bufferBytes = maxOf(minBuf, pcm.size * 2)
            val track = AudioTrack.Builder()
                .setAudioAttributes(
                    AudioAttributes.Builder()
                        .setUsage(AudioAttributes.USAGE_GAME)
                        .setContentType(AudioAttributes.CONTENT_TYPE_SONIFICATION)
                        .build()
                )
                .setAudioFormat(
                    AudioFormat.Builder()
                        .setEncoding(AudioFormat.ENCODING_PCM_16BIT)
                        .setSampleRate(sampleRate)
                        .setChannelMask(AudioFormat.CHANNEL_OUT_MONO)
                        .build()
                )
                .setBufferSizeInBytes(bufferBytes)
                .setTransferMode(AudioTrack.MODE_STATIC)
                .build()
            track.write(pcm, 0, pcm.size)
            track.play()
            Thread.sleep((pcm.size * 1000L / sampleRate) + 40L)
            track.stop()
            track.release()
        }
    }

    fun release() {
        runCatching {
            tts?.stop()
            tts?.shutdown()
        }
        tts = null
    }
}
