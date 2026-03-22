package com.schedule.alarm

import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent

class AlarmReceiver : BroadcastReceiver() {
    override fun onReceive(context: Context, intent: Intent) {
        val name = intent.getStringExtra("alarm_name") ?: "Alarm"

        // 1. Ring for 10 seconds
        context.startForegroundService(
            Intent(context, AlarmRingService::class.java)
                .putExtra("alarm_name", name)
        )

        // 2. If this is a Slot alarm → start 30-min focus lock
        if (name in FocusSession.FOCUS_TRIGGER_NAMES) {
            FocusSession.start(context, name)
        }
    }
}
