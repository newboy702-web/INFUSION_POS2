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
                        MediaPlayer.create(context, R.raw.order_chime)
                    }
                }
                (soundChoice == "custom" || soundChoice == "system_picked") && !customUriStr.isNullOrBlank() -> {
                    try {
                        MediaPlayer.create(context, Uri.parse(customUriStr))
                    } catch (e: Exception) {
                        MediaPlayer.create(context, R.raw.order_chime)
                    }
                }
                soundChoice == "cash_register" -> MediaPlayer.create(context, R.raw.cash_register)
                soundChoice == "soft_chime" -> MediaPlayer.create(context, R.raw.soft_chime)
                soundChoice == "pop" -> MediaPlayer.create(context, R.raw.pop_chime)
                else -> MediaPlayer.create(context, R.raw.order_chime)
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

    fun vibrateDevice(durationMs: Long = 120) {
        try {
            val vibrator = if (android.os.Build.VERSION.SDK_INT >= android.os.Build.VERSION_CODES.S) {
                val vibratorManager = context.getSystemService(Context.VIBRATOR_MANAGER_SERVICE) as android.os.VibratorManager
                vibratorManager.defaultVibrator
            } else {
                @Suppress("DEPRECATION")
                context.getSystemService(Context.VIBRATOR_SERVICE) as android.os.Vibrator
            }

            if (android.os.Build.VERSION.SDK_INT >= android.os.Build.VERSION_CODES.O) {
                vibrator.vibrate(android.os.VibrationEffect.createOneShot(durationMs, android.os.VibrationEffect.DEFAULT_AMPLITUDE))
            } else {
                @Suppress("DEPRECATION")
                vibrator.vibrate(durationMs)
            }
        } catch (e: Exception) {
            e.printStackTrace()
        }
    }
}
