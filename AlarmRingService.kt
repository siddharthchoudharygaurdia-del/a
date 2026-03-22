package com.schedule.alarm

import android.app.Notification
import android.app.NotificationChannel
import android.app.NotificationManager
import android.app.Service
import android.content.Context
import android.content.Intent
import android.media.AudioAttributes
import android.media.MediaPlayer
import android.media.RingtoneManager
import android.os.Handler
import android.os.IBinder
import android.os.Looper
import android.os.PowerManager
import androidx.core.app.NotificationCompat

class AlarmRingService : Service() {

    private var player: MediaPlayer? = null
    private var wakeLock: PowerManager.WakeLock? = null
    private val handler = Handler(Looper.getMainLooper())

    companion object {
        const val CHANNEL_ID     = "schedule_alarm_ch"
        const val NOTIF_ID       = 101
        const val RING_DURATION  = 10_000L   // 10 seconds
    }

    override fun onCreate() {
        super.onCreate()
        createChannel()
    }

    override fun onStartCommand(intent: Intent?, flags: Int, startId: Int): Int {
        val name = intent?.getStringExtra("alarm_name") ?: "Alarm"

        // Keep CPU alive for exactly the ring duration
        val pm = getSystemService(Context.POWER_SERVICE) as PowerManager
        wakeLock = pm.newWakeLock(PowerManager.PARTIAL_WAKE_LOCK, "ScheduleAlarm:ring")
            .apply { acquire(RING_DURATION + 3_000L) }

        // Mandatory foreground notification (shows alarm name)
        startForeground(NOTIF_ID, buildNotification(name))

        // Launch full-screen alarm UI
        startActivity(
            Intent(this, AlarmRingActivity::class.java)
                .addFlags(Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_NO_USER_ACTION)
                .putExtra("alarm_name", name)
        )

        // Play default alarm ringtone, looping
        try {
            val uri = RingtoneManager.getDefaultUri(RingtoneManager.TYPE_ALARM)
                ?: RingtoneManager.getDefaultUri(RingtoneManager.TYPE_NOTIFICATION)
            player = MediaPlayer().apply {
                setAudioAttributes(
                    AudioAttributes.Builder()
                        .setUsage(AudioAttributes.USAGE_ALARM)
                        .setContentType(AudioAttributes.CONTENT_TYPE_SONIFICATION)
                        .build()
                )
                setDataSource(applicationContext, uri)
                isLooping = true
                prepare()
                start()
            }
        } catch (e: Exception) {
            e.printStackTrace()
        }

        // Auto-stop after 10 seconds — no snooze, no repeat
        handler.postDelayed(::stopRing, RING_DURATION)

        return START_NOT_STICKY
    }

    private fun stopRing() {
        player?.runCatching { if (isPlaying) stop(); release() }
        player = null
        wakeLock?.runCatching { if (isHeld) release() }
        wakeLock = null
        stopForeground(true)
        stopSelf()
    }

    private fun buildNotification(name: String): Notification =
        NotificationCompat.Builder(this, CHANNEL_ID)
            .setContentTitle("⏰  $name")
            .setContentText("Ringing — stops automatically in 10 s")
            .setSmallIcon(android.R.drawable.ic_lock_idle_alarm)
            .setPriority(NotificationCompat.PRIORITY_MAX)
            .setCategory(NotificationCompat.CATEGORY_ALARM)
            .setOngoing(true)
            .build()

    private fun createChannel() {
        val ch = NotificationChannel(CHANNEL_ID, "Schedule Alarms",
            NotificationManager.IMPORTANCE_HIGH).apply {
            description = "Alarm notifications"
            setBypassDnd(true)
            lockscreenVisibility = Notification.VISIBILITY_PUBLIC
        }
        (getSystemService(Context.NOTIFICATION_SERVICE) as NotificationManager)
            .createNotificationChannel(ch)
    }

    override fun onDestroy() {
        handler.removeCallbacksAndMessages(null)
        stopRing()
        super.onDestroy()
    }

    override fun onBind(intent: Intent?): IBinder? = null
}
