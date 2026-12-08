package app.gymbro.ui

import android.content.Context
import android.media.AudioManager
import android.media.ToneGenerator
import android.os.Build
import android.os.VibrationEffect
import android.os.Vibrator
import android.os.VibratorManager

/** Beeps and buzzes for timers. */
object Feedback {
    private var tone: ToneGenerator? = null

    private fun tone(): ToneGenerator? {
        if (tone == null) tone = runCatching { ToneGenerator(AudioManager.STREAM_MUSIC, 90) }.getOrNull()
        return tone
    }

    fun beep(long: Boolean = false) {
        tone()?.startTone(if (long) ToneGenerator.TONE_PROP_BEEP2 else ToneGenerator.TONE_PROP_BEEP, if (long) 600 else 150)
    }

    fun vibrate(context: Context, ms: Long = 400) {
        val vibrator: Vibrator? = if (Build.VERSION.SDK_INT >= 31) {
            context.getSystemService(VibratorManager::class.java)?.defaultVibrator
        } else {
            @Suppress("DEPRECATION")
            context.getSystemService(Vibrator::class.java)
        }
        runCatching { vibrator?.vibrate(VibrationEffect.createOneShot(ms, VibrationEffect.DEFAULT_AMPLITUDE)) }
    }

    /** End of a timer: long beep (if sound is on) and a buzz. */
    fun done(context: Context, sound: Boolean) {
        if (sound) beep(long = true)
        vibrate(context, 500)
    }
}
