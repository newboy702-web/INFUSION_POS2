package com.example.infusion_pos

import android.content.Context
import android.media.MediaPlayer
import android.media.RingtoneManager
import android.net.Uri

class SoundManager(private val context: Context) {
    private var mediaPlayer: MediaPlayer? = null

    fun playSound(
        soundChoice: String,
        customUriStr: String?,
        volume: Float,
        enabled: Boolean = true
    ) {
        if (!enabled || soundChoice == "silent") return
        try {
            mediaPlayer?.release()
            mediaPlayer = when {
                soundChoice == "system_default" -> {
                    try {
                        val defaultUri = RingtoneManager.getDefaultUri(RingtoneManager.TYPE_NOTIFICATION)
                        MediaPlayer.create(context, defaultUri)
                    } catch (e: Exception) {
                        MediaPlayer.create(context, R.raw.cash_register)
                    }
                }
                (soundChoice == "custom" || soundChoice == "system_picked") && !customUriStr.isNullOrBlank() -> {
                    try {
                        MediaPlayer.create(context, Uri.parse(customUriStr))
                    } catch (e: Exception) {
                        MediaPlayer.create(context, R.raw.cash_register)
                    }
                }
                soundChoice == "cash_register" -> MediaPlayer.create(context, R.raw.cash_register)
                soundChoice == "order_chime" -> MediaPlayer.create(context, R.raw.order_chime)
                soundChoice == "soft_chime" -> MediaPlayer.create(context, R.raw.soft_chime)
                soundChoice == "pop" -> MediaPlayer.create(context, R.raw.pop_chime)
                else -> MediaPlayer.create(context, R.raw.cash_register)
            }

            mediaPlayer?.apply {
                val clampedVolume = volume.coerceIn(0f, 1f)
                setVolume(clampedVolume, clampedVolume)
                setOnCompletionListener { it.release() }
                start()
            }
        } catch (e: Exception) {
            e.printStackTrace()
        }
    }

    fun vibrateDevice(
        durationMs: Long = 120,
        isTouch: Boolean = false,
        isAction: Boolean = false,
        intensityOverride: String? = null,
        prefsManager: AppPreferencesManager? = null
    ) {
        val prefs = prefsManager ?: AppPreferencesManager(context)
        if (!prefs.isVibrationEnabled()) return
        if (isTouch && !prefs.isVibrateOnTouchEnabled()) return
        if (isAction && !prefs.isVibrateOnSaveEnabled() && !prefs.isVibrateOnChargeEnabled()) return

        val intensity = intensityOverride ?: prefs.getVibrationIntensity()
        val (targetDuration, targetAmplitude) = when (intensity) {
            "LIGHT" -> 50L to 120
            "MEDIUM" -> 120L to 190
            "STRONG" -> 250L to 255
            "DOUBLE_PULSE" -> 100L to 200
            else -> if (durationMs > 0) durationMs to 120 else 50L to 120
        }

        try {
            val vibrator = if (android.os.Build.VERSION.SDK_INT >= android.os.Build.VERSION_CODES.S) {
                val vibratorManager = context.getSystemService(Context.VIBRATOR_MANAGER_SERVICE) as android.os.VibratorManager
                vibratorManager.defaultVibrator
            } else {
                @Suppress("DEPRECATION")
                context.getSystemService(Context.VIBRATOR_SERVICE) as android.os.Vibrator
            }

            if (!vibrator.hasVibrator()) return

            if (intensity == "DOUBLE_PULSE") {
                if (android.os.Build.VERSION.SDK_INT >= android.os.Build.VERSION_CODES.O) {
                    val timings = longArrayOf(0, 70, 80, 70)
                    val amplitudes = intArrayOf(0, targetAmplitude, 0, targetAmplitude)
                    vibrator.vibrate(android.os.VibrationEffect.createWaveform(timings, amplitudes, -1))
                } else {
                    @Suppress("DEPRECATION")
                    vibrator.vibrate(longArrayOf(0, 70, 80, 70), -1)
                }
            } else {
                if (android.os.Build.VERSION.SDK_INT >= android.os.Build.VERSION_CODES.O) {
                    vibrator.vibrate(android.os.VibrationEffect.createOneShot(targetDuration, targetAmplitude))
                } else {
                    @Suppress("DEPRECATION")
                    vibrator.vibrate(targetDuration)
                }
            }
        } catch (e: Exception) {
            e.printStackTrace()
        }
    }

    fun vibrateDeviceWithFloatIntensity(intensityFloat: Float) {
        try {
            val duration = (40L + (intensityFloat * 160L)).toLong()
            val amplitude = (50 + (intensityFloat * 205)).toInt().coerceIn(1, 255)
            val vibrator = if (android.os.Build.VERSION.SDK_INT >= android.os.Build.VERSION_CODES.S) {
                val vibratorManager = context.getSystemService(Context.VIBRATOR_MANAGER_SERVICE) as android.os.VibratorManager
                vibratorManager.defaultVibrator
            } else {
                @Suppress("DEPRECATION")
                context.getSystemService(Context.VIBRATOR_SERVICE) as android.os.Vibrator
            }

            if (!vibrator.hasVibrator()) return

            if (android.os.Build.VERSION.SDK_INT >= android.os.Build.VERSION_CODES.O) {
                vibrator.vibrate(android.os.VibrationEffect.createOneShot(duration, amplitude))
            } else {
                @Suppress("DEPRECATION")
                vibrator.vibrate(duration)
            }
        } catch (e: Exception) {
            e.printStackTrace()
        }
    }
}
