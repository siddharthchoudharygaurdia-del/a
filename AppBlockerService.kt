package com.schedule.alarm

import android.app.*
import android.app.usage.UsageEvents
import android.app.usage.UsageStatsManager
import android.content.Context
import android.content.Intent
import android.os.*
import androidx.core.app.NotificationCompat

/**
 * Foreground service that:
 *  1. Every second checks which app is in the foreground
 *  2. If the app is NOT in the allowed list → launches the BlockOverlayActivity
 *  3. Auto-stops when the 30-minute focus window expires
 */
class AppBlockerService : Service() {

    companion object {
        const val CHANNEL_ID = "focus_lock_ch"
        const val NOTIF_ID   = 202
        private const val POLL_INTERVAL = 1_000L   // 1 second
    }

    private val handler    = Handler(Looper.getMainLooper())
    private var endTimeMs  = 0L
    private var slotName   = ""
    private var lastBlocked = ""

    // ── Lifecycle ─────────────────────────────────────────────────────────

    override fun onCreate() {
        super.onCreate()
        createChannel()
    }

    override fun onStartCommand(intent: Intent?, flags: Int, startId: Int): Int {
        slotName  = intent?.getStringExtra("slot_name") ?: ""
        endTimeMs = intent?.getLongExtra("end_time", 0L) ?: 0L

        startForeground(NOTIF_ID, buildNotification(slotName, endTimeMs))
        scheduleNextPoll()
        return START_STICKY
    }

    override fun onDestroy() {
        handler.removeCallbacksAndMessages(null)
        // Dismiss the overlay if it's showing
        sendBroadcast(Intent(BlockOverlayActivity.ACTION_DISMISS))
        super.onDestroy()
    }

    override fun onBind(intent: Intent?): IBinder? = null

    // ── Poll loop ─────────────────────────────────────────────────────────

    private val pollRunnable = Runnable {
        if (System.currentTimeMillis() >= endTimeMs) {
            // Session expired → stop everything
            FocusSession.stop(this)
            return@Runnable
        }

        val fg = getForegroundPackage()
        if (fg != null && fg !in FocusSession.ALLOWED_PACKAGES) {
            if (fg != lastBlocked) {
                lastBlocked = fg
                launchOverlay(fg)
            }
        } else {
            lastBlocked = ""
        }

        // Update notification countdown
        updateNotification()
        scheduleNextPoll()
    }

    private fun scheduleNextPoll() = handler.postDelayed(pollRunnable, POLL_INTERVAL)

    // ── Foreground detection via UsageStatsManager ────────────────────────

    private fun getForegroundPackage(): String? {
        return try {
            val usm = getSystemService(Context.USAGE_STATS_SERVICE) as UsageStatsManager
            val now = System.currentTimeMillis()
            val events = usm.queryEvents(now - 3_000, now)
            val event  = UsageEvents.Event()
            var lastPkg: String? = null
            while (events.hasNextEvent()) {
                events.getNextEvent(event)
                if (event.eventType == UsageEvents.Event.MOVE_TO_FOREGROUND) {
                    lastPkg = event.packageName
                }
            }
            lastPkg
        } catch (e: Exception) {
            null
        }
    }

    // ── Overlay launcher ──────────────────────────────────────────────────

    private fun launchOverlay(blockedPkg: String) {
        val remaining = FocusSession.remainingMs(this)
        startActivity(
            Intent(this, BlockOverlayActivity::class.java)
                .addFlags(Intent.FLAG_ACTIVITY_NEW_TASK or
                          Intent.FLAG_ACTIVITY_CLEAR_TOP or
                          Intent.FLAG_ACTIVITY_SINGLE_TOP)
                .putExtra("slot_name",   slotName)
                .putExtra("end_time",    endTimeMs)
                .putExtra("blocked_pkg", blockedPkg)
        )
    }

    // ── Notification ──────────────────────────────────────────────────────

    private fun buildNotification(slot: String, endTime: Long): Notification {
        val remaining = ((endTime - System.currentTimeMillis()) / 60_000).coerceAtLeast(0)
        val openIntent = PendingIntent.getActivity(
            this, 0,
            Intent(this, MainActivity::class.java),
            PendingIntent.FLAG_IMMUTABLE
        )
        return NotificationCompat.Builder(this, CHANNEL_ID)
            .setContentTitle("🔒  Focus Lock — $slot")
            .setContentText("All apps blocked · ${remaining} min remaining · Calls allowed")
            .setSmallIcon(android.R.drawable.ic_lock_lock)
            .setPriority(NotificationCompat.PRIORITY_HIGH)
            .setOngoing(true)
            .setContentIntent(openIntent)
            .build()
    }

    private fun updateNotification() {
        val nm = getSystemService(Context.NOTIFICATION_SERVICE) as NotificationManager
        nm.notify(NOTIF_ID, buildNotification(slotName, endTimeMs))
    }

    private fun createChannel() {
        val ch = NotificationChannel(
            CHANNEL_ID, "Focus Lock",
            NotificationManager.IMPORTANCE_HIGH
        ).apply {
            description = "Active while a Slot focus session is running"
            setBypassDnd(true)
        }
        (getSystemService(Context.NOTIFICATION_SERVICE) as NotificationManager)
            .createNotificationChannel(ch)
    }
}
