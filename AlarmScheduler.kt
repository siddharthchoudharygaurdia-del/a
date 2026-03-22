package com.schedule.alarm

import android.app.AlarmManager
import android.app.PendingIntent
import android.content.Context
import android.content.Intent
import java.util.Calendar

object AlarmScheduler {

    private const val PREFS_NAME  = "alarm_prefs"
    private const val KEY_START   = "start_epoch_day"
    private const val DAYS_AHEAD  = 28   // 7 complete 4-day cycles

    // ---------- Day-pattern helpers ----------

    /** Save today as "Day 1" if not already set. */
    fun initStartDate(context: Context) {
        val prefs = context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
        if (!prefs.contains(KEY_START)) {
            prefs.edit().putLong(KEY_START, todayEpochDay()).apply()
        }
    }

    /** Force today to be Day 1 of a new cycle. */
    fun resetStartDate(context: Context) {
        context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
            .edit().putLong(KEY_START, todayEpochDay()).apply()
    }

    /** Returns true if the given epoch-day is an ON day (days 1-3 of the 4-day cycle). */
    fun isOnDay(context: Context, epochDay: Long): Boolean {
        val start = context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
            .getLong(KEY_START, epochDay)
        val idx = ((epochDay - start) % 4 + 4) % 4   // always non-negative
        return idx < 3   // 0,1,2 → ON   |   3 → OFF
    }

    fun cycleDay(context: Context, epochDay: Long): Int {
        val start = context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
            .getLong(KEY_START, epochDay)
        return (((epochDay - start) % 4 + 4) % 4 + 1).toInt()  // 1-based
    }

    // ---------- Scheduling ----------

    fun scheduleAll(context: Context) {
        cancelAll(context)
        val am = context.getSystemService(Context.ALARM_SERVICE) as AlarmManager
        val today = todayEpochDay()
        val now   = System.currentTimeMillis()

        for (offset in 0..DAYS_AHEAD) {
            val day = today + offset
            if (isOnDay(context, day)) {
                AlarmData.alarms.forEach { alarm ->
                    val cal = Calendar.getInstance().apply {
                        add(Calendar.DAY_OF_YEAR, offset)
                        set(Calendar.HOUR_OF_DAY, alarm.hour)
                        set(Calendar.MINUTE,      alarm.minute)
                        set(Calendar.SECOND,      0)
                        set(Calendar.MILLISECOND, 0)
                    }
                    if (cal.timeInMillis > now) {
                        val reqCode = (offset * 1000 + alarm.id).toInt()
                        val pi = makePendingIntent(context, reqCode, alarm.name)
                        try {
                            am.setAlarmClock(
                                AlarmManager.AlarmClockInfo(cal.timeInMillis, pi), pi
                            )
                        } catch (e: SecurityException) { /* permission not granted yet */ }
                    }
                }
            }
        }
    }

    fun cancelAll(context: Context) {
        val am = context.getSystemService(Context.ALARM_SERVICE) as AlarmManager
        for (offset in 0..DAYS_AHEAD) {
            AlarmData.alarms.forEach { alarm ->
                val reqCode = (offset * 1000 + alarm.id).toInt()
                val pi = PendingIntent.getBroadcast(
                    context, reqCode,
                    Intent(context, AlarmReceiver::class.java),
                    PendingIntent.FLAG_NO_CREATE or PendingIntent.FLAG_IMMUTABLE
                )
                pi?.let { am.cancel(it) }
            }
        }
    }

    // ---------- Helpers ----------

    private fun makePendingIntent(context: Context, reqCode: Int, name: String): PendingIntent {
        val intent = Intent(context, AlarmReceiver::class.java).apply {
            putExtra("alarm_name", name)
            putExtra("req_code",   reqCode)
        }
        return PendingIntent.getBroadcast(
            context, reqCode, intent,
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        )
    }

    fun todayEpochDay(): Long = System.currentTimeMillis() / 86_400_000L
}
