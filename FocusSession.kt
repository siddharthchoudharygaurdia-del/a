package com.schedule.alarm

import android.content.Context
import android.content.Intent

/**
 * Tracks the active focus-lock session.
 * A session starts when a Slot 1–10 alarm fires and lasts 30 minutes.
 * During a session every app EXCEPT the phone/dialer is blocked.
 */
object FocusSession {

    private const val PREFS         = "focus_prefs"
    private const val KEY_END_TIME  = "focus_end_ms"
    private const val KEY_SLOT_NAME = "focus_slot"

    const val FOCUS_DURATION_MS = 30 * 60 * 1000L   // 30 minutes

    /** Slot alarm names that trigger a focus lock */
    val FOCUS_TRIGGER_NAMES = setOf(
        "Slot 1","Slot 2","Slot 3","Slot 4","Slot 5",
        "Slot 6","Slot 7","Slot 8","Slot 9","Slot 10"
    )

    /**
     * Packages allowed to stay in foreground during focus lock.
     * Phone / Dialer apps across major Android flavours + this app itself.
     */
    val ALLOWED_PACKAGES = setOf(
        // Stock Android / AOSP dialer
        "com.android.dialer",
        "com.android.phone",
        "com.android.server.telecom",
        // Samsung
        "com.samsung.android.dialer",
        // Xiaomi / MIUI
        "com.miui.incallui",
        "com.android.incallui",
        // OnePlus
        "com.oneplus.dialer",
        // Realme / OPPO / ColorOS
        "com.coloros.contacts",
        "com.oppo.contacts",
        // Vivo
        "com.vivo.contacts",
        // Google Phone
        "com.google.android.dialer",
        // Emergency calls (always allowed)
        "com.android.emergency",
        // This app (never block ourselves)
        "com.schedule.alarm",
        // Android system UI (needed for status bar / notifications)
        "com.android.systemui",
        "android"
    )

    // ── State ─────────────────────────────────────────────────────────────

    fun start(context: Context, slotName: String) {
        val endTime = System.currentTimeMillis() + FOCUS_DURATION_MS
        context.getSharedPreferences(PREFS, Context.MODE_PRIVATE).edit()
            .putLong(KEY_END_TIME,  endTime)
            .putString(KEY_SLOT_NAME, slotName)
            .apply()

        // Start the blocker service
        context.startForegroundService(
            Intent(context, AppBlockerService::class.java)
                .putExtra("slot_name", slotName)
                .putExtra("end_time",  endTime)
        )
    }

    fun stop(context: Context) {
        context.getSharedPreferences(PREFS, Context.MODE_PRIVATE).edit()
            .remove(KEY_END_TIME)
            .remove(KEY_SLOT_NAME)
            .apply()
        context.stopService(Intent(context, AppBlockerService::class.java))
    }

    fun isActive(context: Context): Boolean {
        val endTime = context.getSharedPreferences(PREFS, Context.MODE_PRIVATE)
            .getLong(KEY_END_TIME, 0L)
        return System.currentTimeMillis() < endTime
    }

    fun endTime(context: Context): Long =
        context.getSharedPreferences(PREFS, Context.MODE_PRIVATE)
            .getLong(KEY_END_TIME, 0L)

    fun slotName(context: Context): String =
        context.getSharedPreferences(PREFS, Context.MODE_PRIVATE)
            .getString(KEY_SLOT_NAME, "") ?: ""

    fun remainingMs(context: Context): Long =
        (endTime(context) - System.currentTimeMillis()).coerceAtLeast(0L)
}
