package com.jotamarks.ecoacessmanaus.ui.accessibility

import android.content.Context
import android.media.AudioManager
import android.media.ToneGenerator
import android.os.Build
import android.os.VibrationEffect
import android.os.Vibrator
import android.os.VibratorManager
import android.speech.tts.TextToSpeech
import java.util.Locale

/**
 * Gerenciador multimodal nativo do Android SDK:
 * - TextToSpeech em Português do Brasil (PT-BR)
 * - Feedback sonoro via ToneGenerator
 * - Feedback háptico via Vibrator / VibratorManager
 */
class AccessibilityFeedbackManager(private val context: Context) {

    private var tts: TextToSpeech? = null
    private var isTtsReady = false
    private var pendingSpeech: String? = null

    private val toneGenerator: ToneGenerator? by lazy {
        runCatching { ToneGenerator(AudioManager.STREAM_SYSTEM, 45) }.getOrNull()
    }

    init {
        tts = TextToSpeech(context.applicationContext) { status ->
            if (status == TextToSpeech.SUCCESS) {
                val ptBr = Locale("pt", "BR")
                tts?.language = ptBr
                tts?.setSpeechRate(0.95f)
                isTtsReady = true
                pendingSpeech?.let {
                    speak(it, enabled = true)
                    pendingSpeech = null
                }
            }
        }
    }

    fun speak(text: String, enabled: Boolean) {
        if (!enabled || text.isBlank()) return
        if (!isTtsReady) {
            pendingSpeech = text
            return
        }
        tts?.stop()
        tts?.speak(text, TextToSpeech.QUEUE_FLUSH, null, "ecoacess-${System.currentTimeMillis()}")
    }

    fun stopSpeaking() {
        tts?.stop()
    }

    fun playClick(soundEnabled: Boolean, vibrationEnabled: Boolean) {
        if (soundEnabled) {
            runCatching { toneGenerator?.startTone(ToneGenerator.TONE_PROP_BEEP, 45) }
        }
        if (vibrationEnabled) {
            vibrate(35L)
        }
    }

    fun playSuccess(soundEnabled: Boolean, vibrationEnabled: Boolean) {
        if (soundEnabled) {
            runCatching { toneGenerator?.startTone(ToneGenerator.TONE_PROP_ACK, 120) }
        }
        if (vibrationEnabled) {
            vibratePattern(longArrayOf(0, 45, 40, 65))
        }
    }

    private fun vibrate(durationMs: Long) {
        runCatching {
            val vibrator = getVibrator() ?: return
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
                vibrator.vibrate(VibrationEffect.createOneShot(durationMs, VibrationEffect.DEFAULT_AMPLITUDE))
            } else {
                @Suppress("DEPRECATION")
                vibrator.vibrate(durationMs)
            }
        }
    }

    private fun vibratePattern(pattern: LongArray) {
        runCatching {
            val vibrator = getVibrator() ?: return
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
                vibrator.vibrate(VibrationEffect.createWaveform(pattern, -1))
            } else {
                @Suppress("DEPRECATION")
                vibrator.vibrate(pattern, -1)
            }
        }
    }

    private fun getVibrator(): Vibrator? {
        return if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
            val manager = context.getSystemService(Context.VIBRATOR_MANAGER_SERVICE) as? VibratorManager
            manager?.defaultVibrator
        } else {
            @Suppress("DEPRECATION")
            context.getSystemService(Context.VIBRATOR_SERVICE) as? Vibrator
        }
    }

    fun shutdown() {
        runCatching {
            tts?.stop()
            tts?.shutdown()
            toneGenerator?.release()
        }
    }
}
