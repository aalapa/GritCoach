package com.gritcoach.wear.timer

import android.app.Notification
import android.app.NotificationChannel
import android.app.NotificationManager
import android.app.PendingIntent
import android.app.Service
import android.content.Intent
import android.os.IBinder
import android.os.PowerManager
import com.gritcoach.shared.model.CountDirection
import com.gritcoach.shared.model.EventType
import com.gritcoach.shared.model.SessionMode
import com.gritcoach.shared.model.SessionType
import com.gritcoach.shared.repository.SessionRepository
import com.gritcoach.wear.MainActivity
import com.gritcoach.wear.R
import com.gritcoach.wear.tts.TtsManager
import dagger.hilt.android.AndroidEntryPoint
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.launch
import javax.inject.Inject

@AndroidEntryPoint
class TimerService : Service() {

    @Inject lateinit var timerEngine: TimerEngine
    @Inject lateinit var ttsManager: TtsManager
    @Inject lateinit var sessionRepository: SessionRepository

    private val scope = CoroutineScope(SupervisorJob() + Dispatchers.IO)
    private var wakeLock: PowerManager.WakeLock? = null
    private var currentSessionId: String? = null

    companion object {
        const val ACTION_START = "ACTION_START"
        const val ACTION_PAUSE = "ACTION_PAUSE"
        const val ACTION_RESUME = "ACTION_RESUME"
        const val ACTION_STOP = "ACTION_STOP"
        const val EXTRA_TARGET_SECONDS = "target_seconds"
        const val EXTRA_DIRECTION = "direction"
        const val EXTRA_INTERVAL = "interval_seconds"
        const val CHANNEL_ID = "gritcoach_timer"
        const val NOTIF_ID = 1
    }

    override fun onCreate() {
        super.onCreate()
        createNotificationChannel()
        wireTimerCallbacks()
    }

    override fun onStartCommand(intent: Intent?, flags: Int, startId: Int): Int {
        when (intent?.action) {
            ACTION_START -> {
                val target = intent.getIntExtra(EXTRA_TARGET_SECONDS, 60)
                val dir = intent.getStringExtra(EXTRA_DIRECTION)
                    ?.let { CountDirection.valueOf(it) } ?: CountDirection.DOWN
                val interval = intent.getIntExtra(EXTRA_INTERVAL, 10)

                timerEngine.configure(target, dir, interval, listOf(25, 50, 75, 90))
                timerEngine.resetMilestones()

                acquireWakeLock()
                startForeground(NOTIF_ID, buildNotification("Timer running"))

                scope.launch {
                    val sessionId = sessionRepository.startSession(
                        userId = "local",
                        type = SessionType.TIMER,
                        mode = if (dir == CountDirection.DOWN) SessionMode.COUNTDOWN else SessionMode.COUNTUP
                    )
                    currentSessionId = sessionId
                    timerEngine.start(sessionId)
                }
            }
            ACTION_PAUSE -> {
                timerEngine.pause()
                logEvent(EventType.PAUSE)
                updateNotification("Timer paused")
            }
            ACTION_RESUME -> {
                currentSessionId?.let {
                    timerEngine.resume(it)
                    logEvent(EventType.RESUME)
                    updateNotification("Timer running")
                }
            }
            ACTION_STOP -> stopTimer()
        }
        return START_STICKY
    }

    private fun wireTimerCallbacks() {
        timerEngine.onTick = { seconds ->
            ttsManager.speakCount(seconds)
            logEvent(EventType.COUNT_TICK, seconds.toString())
        }
        timerEngine.onMilestone = { percent ->
            ttsManager.speakMotivation(percent)
        }
        timerEngine.onComplete = {
            ttsManager.speak("Time's up! Great work!")
            logEvent(EventType.COMPLETE)
            scope.launch {
                currentSessionId?.let { sessionRepository.closeSession(it) }
            }
            stopTimer()
        }
    }

    private fun stopTimer() {
        timerEngine.stop()
        logEvent(EventType.ABORT)
        scope.launch { currentSessionId?.let { sessionRepository.closeSession(it) } }
        releaseWakeLock()
        stopForeground(STOP_FOREGROUND_REMOVE)
        stopSelf()
    }

    private fun logEvent(type: EventType, value: String? = null) {
        val sessionId = currentSessionId ?: return
        scope.launch { sessionRepository.logEvent(sessionId, type, value) }
    }

    private fun acquireWakeLock() {
        val pm = getSystemService(POWER_SERVICE) as PowerManager
        wakeLock = pm.newWakeLock(PowerManager.PARTIAL_WAKE_LOCK, "GritCoach::TimerWakeLock")
        wakeLock?.acquire(6 * 60 * 60 * 1000L) // max 6 hours
    }

    private fun releaseWakeLock() {
        if (wakeLock?.isHeld == true) wakeLock?.release()
        wakeLock = null
    }

    private fun createNotificationChannel() {
        val channel = NotificationChannel(CHANNEL_ID, "Timer", NotificationManager.IMPORTANCE_LOW)
        getSystemService(NotificationManager::class.java).createNotificationChannel(channel)
    }

    private fun buildNotification(text: String): Notification {
        val intent = PendingIntent.getActivity(
            this, 0,
            Intent(this, MainActivity::class.java),
            PendingIntent.FLAG_IMMUTABLE
        )
        return Notification.Builder(this, CHANNEL_ID)
            .setContentTitle("GritCoach")
            .setContentText(text)
            .setSmallIcon(android.R.drawable.ic_media_play)
            .setContentIntent(intent)
            .build()
    }

    private fun updateNotification(text: String) {
        getSystemService(NotificationManager::class.java)
            .notify(NOTIF_ID, buildNotification(text))
    }

    override fun onBind(intent: Intent?): IBinder? = null

    override fun onDestroy() {
        releaseWakeLock()
        ttsManager.shutdown()
        super.onDestroy()
    }
}
