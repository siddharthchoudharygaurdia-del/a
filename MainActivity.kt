package com.schedule.alarm

import android.app.AlarmManager
import android.app.AppOpsManager
import android.content.Context
import android.content.Intent
import android.os.Build
import android.os.Bundle
import android.os.Handler
import android.os.Looper
import android.provider.Settings
import android.widget.*
import androidx.appcompat.app.AppCompatActivity

class MainActivity : AppCompatActivity() {

    private val handler = Handler(Looper.getMainLooper())

    private lateinit var tvStatus     : TextView
    private lateinit var tvCycle      : TextView
    private lateinit var tvFocusCard  : TextView
    private lateinit var tvPermUsage  : TextView
    private lateinit var tvPermOverlay: TextView
    private lateinit var tvSchedule   : TextView

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_main)

        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            requestPermissions(arrayOf(android.Manifest.permission.POST_NOTIFICATIONS), 1)
        }

        tvStatus      = findViewById(R.id.tvStatus)
        tvCycle       = findViewById(R.id.tvCycle)
        tvFocusCard   = findViewById(R.id.tvFocusCard)
        tvPermUsage   = findViewById(R.id.tvPermUsage)
        tvPermOverlay = findViewById(R.id.tvPermOverlay)
        tvSchedule    = findViewById(R.id.tvSchedule)

        AlarmScheduler.initStartDate(this)
        requestExactAlarmPermission()

        findViewById<Button>(R.id.btnActivate).setOnClickListener {
            requestExactAlarmPermission()
            AlarmScheduler.scheduleAll(this)
            refreshUI()
            Toast.makeText(this, "✅ Alarms scheduled for 28 days!", Toast.LENGTH_LONG).show()
        }

        findViewById<Button>(R.id.btnReset).setOnClickListener {
            AlarmScheduler.resetStartDate(this)
            AlarmScheduler.scheduleAll(this)
            refreshUI()
            Toast.makeText(this, "🔄 Cycle restarted from today", Toast.LENGTH_SHORT).show()
        }

        findViewById<Button>(R.id.btnGrantUsage).setOnClickListener {
            startActivity(Intent(Settings.ACTION_USAGE_ACCESS_SETTINGS))
        }

        findViewById<Button>(R.id.btnGrantOverlay).setOnClickListener {
            startActivity(Intent(Settings.ACTION_MANAGE_OVERLAY_PERMISSION,
                android.net.Uri.parse("package:$packageName")))
        }

        findViewById<Button>(R.id.btnEndFocus).setOnClickListener {
            FocusSession.stop(this)
            refreshUI()
            Toast.makeText(this, "Focus session ended", Toast.LENGTH_SHORT).show()
        }

        findViewById<Button>(R.id.btnTestFocus).setOnClickListener {
            FocusSession.start(this, "Slot 1 (Test)")
            refreshUI()
            Toast.makeText(this, "🔒 30-min Focus Lock started!", Toast.LENGTH_SHORT).show()
        }

        refreshUI()
        startLiveRefresh()
    }

    override fun onResume() { super.onResume(); refreshUI() }

    override fun onDestroy() {
        handler.removeCallbacksAndMessages(null)
        super.onDestroy()
    }

    private fun startLiveRefresh() {
        handler.postDelayed(object : Runnable {
            override fun run() { refreshUI(); handler.postDelayed(this, 1_000) }
        }, 1_000)
    }

    private fun refreshUI() {
        refreshCycleStatus()
        refreshFocusCard()
        refreshPermissions()
        tvSchedule.text = buildScheduleText()
    }

    private fun refreshCycleStatus() {
        val today    = AlarmScheduler.todayEpochDay()
        val onDay    = AlarmScheduler.isOnDay(this, today)
        val cycleDay = AlarmScheduler.cycleDay(this, today)
        tvStatus.text = if (onDay)
            "🟢  TODAY — Alarm Day  (Cycle Day $cycleDay of 3)"
        else "🔴  TODAY — Rest Day  (Day 4 / off)"
        tvStatus.setBackgroundColor(if (onDay) 0xFFD8F5D8.toInt() else 0xFFFFE5E5.toInt())

        val sb = StringBuilder("Next 4-day cycle:\n")
        for (i in 0..3) {
            val d     = AlarmScheduler.todayEpochDay() + i
            val label = if (AlarmScheduler.isOnDay(this, d)) "✅ Alarm ON" else "⛔ Day Off"
            val tag   = when (i) { 0 -> " ← Today"; 1 -> " ← Tomorrow"; else -> "" }
            sb.appendLine("Day ${i + 1}: $label$tag")
        }
        tvCycle.text = sb.trimEnd()
    }

    private fun refreshFocusCard() {
        val active = FocusSession.isActive(this)
        if (active) {
            val rem  = FocusSession.remainingMs(this)
            val min  = rem / 60_000
            val sec  = (rem % 60_000) / 1_000
            val slot = FocusSession.slotName(this)
            tvFocusCard.text =
                "🔒  FOCUS LOCK ACTIVE\nSession: $slot\n" +
                "Time remaining: %02d:%02d\nOnly phone calls allowed".format(min, sec)
            tvFocusCard.setBackgroundColor(0xFFFFCDD2.toInt())
            findViewById<Button>(R.id.btnEndFocus).isEnabled  = true
            findViewById<Button>(R.id.btnTestFocus).isEnabled = false
        } else {
            tvFocusCard.text =
                "✅  No active focus lock\n" +
                "Focus lock starts automatically when Slot 1–10 alarms fire\n" +
                "(30 min · calls only)"
            tvFocusCard.setBackgroundColor(0xFFE8F5E9.toInt())
            findViewById<Button>(R.id.btnEndFocus).isEnabled  = false
            findViewById<Button>(R.id.btnTestFocus).isEnabled = true
        }
    }

    private fun refreshPermissions() {
        val usageOk   = hasUsageAccess()
        val overlayOk = Settings.canDrawOverlays(this)
        tvPermUsage.text = if (usageOk) "✅ Usage Access — Granted"
            else "❌ Usage Access — Required for Focus Lock"
        tvPermUsage.setTextColor(if (usageOk) 0xFF2E7D32.toInt() else 0xFFC62828.toInt())
        tvPermOverlay.text = if (overlayOk) "✅ Display Over Apps — Granted"
            else "❌ Display Over Apps — Required for Focus Lock"
        tvPermOverlay.setTextColor(if (overlayOk) 0xFF2E7D32.toInt() else 0xFFC62828.toInt())
        findViewById<Button>(R.id.btnGrantUsage).visibility =
            if (usageOk) android.view.View.GONE else android.view.View.VISIBLE
        findViewById<Button>(R.id.btnGrantOverlay).visibility =
            if (overlayOk) android.view.View.GONE else android.view.View.VISIBLE
    }

    private fun buildScheduleText(): String {
        val sb = StringBuilder("Daily Alarm Schedule (49 alarms):\n\n")
        AlarmData.alarms.forEach { a ->
            val h12  = if (a.hour % 12 == 0) 12 else a.hour % 12
            val ampm = if (a.hour < 12) "AM" else "PM"
            val min  = a.minute.toString().padStart(2, '0')
            val lock = if (a.name in FocusSession.FOCUS_TRIGGER_NAMES) " 🔒" else ""
            sb.appendLine("$h12:$min $ampm  —  ${a.name}$lock")
        }
        return sb.trimEnd().toString()
    }

    private fun hasUsageAccess(): Boolean {
        val ops  = getSystemService(Context.APP_OPS_SERVICE) as AppOpsManager
        val mode = ops.checkOpNoThrow(AppOpsManager.OPSTR_GET_USAGE_STATS,
            android.os.Process.myUid(), packageName)
        return mode == AppOpsManager.MODE_ALLOWED
    }

    private fun requestExactAlarmPermission() {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
            val am = getSystemService(ALARM_SERVICE) as AlarmManager
            if (!am.canScheduleExactAlarms())
                startActivity(Intent(Settings.ACTION_REQUEST_SCHEDULE_EXACT_ALARM))
        }
    }
}
