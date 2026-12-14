package com.idansteinberg.obstaclerace.utilities

import android.content.Context
import android.media.MediaPlayer
import android.os.Build
import android.os.VibrationEffect
import android.os.Vibrator
import android.os.VibratorManager
import android.widget.Toast
import androidx.annotation.RawRes

class SignalManager private constructor(context: Context) {
    private val context: Context = context.applicationContext

    private var currentToast: Toast? = null

    enum class ToastLength(val length: Int) {
        SHORT(Toast.LENGTH_SHORT),
        LONG(Toast.LENGTH_LONG)
    }

    companion object {
        @Volatile
        private var instance: SignalManager? = null

        fun init(context: Context): SignalManager {
            return instance ?: synchronized(this) {
                instance ?: SignalManager(context).also { instance = it }
            }
        }

        fun getInstance(): SignalManager {
            return instance ?: throw IllegalStateException(
                "SignalManager must be initialized by calling init(context) before use."
            )
        }
    }

    fun toast(text: String, duration: ToastLength = ToastLength.SHORT) {
        // replace the previous toast instead of queueing them:
        currentToast?.cancel()
        currentToast = Toast
            .makeText(context, text, duration.length)
            .also { it.show() }
    }

    fun vibrate(duration: Long = Constants.Signals.VIBRATION_DURATION) {
        val vibrator: Vibrator =
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
                val vibratorManager = context.getSystemService(
                    Context.VIBRATOR_MANAGER_SERVICE
                ) as VibratorManager
                vibratorManager.defaultVibrator
            } else {
                @Suppress("DEPRECATION")
                context.getSystemService(Context.VIBRATOR_SERVICE) as Vibrator
            }

        vibrator.vibrate(
            VibrationEffect.createOneShot(duration, VibrationEffect.DEFAULT_AMPLITUDE)
        )
    }

    fun playSound(@RawRes soundRes: Int) {
        val mediaPlayer = MediaPlayer.create(context, soundRes) ?: return
        mediaPlayer.setOnCompletionListener { it.release() }
        mediaPlayer.start()
    }
}
