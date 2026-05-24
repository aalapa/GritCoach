package com.gritcoach.wear.tts

import android.content.Context
import android.speech.tts.TextToSpeech
import android.speech.tts.UtteranceProgressListener
import dagger.hilt.android.qualifiers.ApplicationContext
import java.util.Locale
import java.util.UUID
import javax.inject.Inject
import javax.inject.Singleton

val BUILTIN_MOTIVATIONS = listOf(
    "Keep going, you've got this!",
    "Stay strong, push through!",
    "You're doing great, keep it up!",
    "Almost there, don't stop now!",
    "Breathe and focus, you're crushing it!"
)

@Singleton
class TtsManager @Inject constructor(
    @ApplicationContext private val context: Context
) : TextToSpeech.OnInitListener {

    private var tts: TextToSpeech? = null
    private var isReady = false

    init {
        tts = TextToSpeech(context, this)
    }

    override fun onInit(status: Int) {
        if (status == TextToSpeech.SUCCESS) {
            tts?.language = Locale.US
            isReady = true
        }
    }

    fun speak(text: String, flush: Boolean = true) {
        if (!isReady) return
        val queueMode = if (flush) TextToSpeech.QUEUE_FLUSH else TextToSpeech.QUEUE_ADD
        tts?.speak(text, queueMode, null, UUID.randomUUID().toString())
    }

    fun speakCount(seconds: Int) = speak(formatTime(seconds))

    fun speakMotivation(percent: Int) {
        val message = when (percent) {
            25 -> BUILTIN_MOTIVATIONS[0]
            50 -> BUILTIN_MOTIVATIONS[1]
            75 -> BUILTIN_MOTIVATIONS[2]
            90 -> BUILTIN_MOTIVATIONS[3]
            else -> BUILTIN_MOTIVATIONS.random()
        }
        speak(message, flush = false)
    }

    fun onSpeakDone(listener: UtteranceProgressListener) {
        tts?.setOnUtteranceProgressListener(listener)
    }

    fun shutdown() {
        tts?.stop()
        tts?.shutdown()
        isReady = false
    }

    private fun formatTime(totalSeconds: Int): String {
        val minutes = totalSeconds / 60
        val seconds = totalSeconds % 60
        return if (minutes > 0) "$minutes minutes $seconds seconds" else "$seconds"
    }
}
