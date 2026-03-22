package com.schedule.alarm

import android.os.Bundle
import android.os.Handler
import android.os.Looper
import android.view.WindowManager
import android.widget.TextView
import androidx.appcompat.app.AppCompatActivity

class AlarmRingActivity : AppCompatActivity() {

    private val handler = Handler(Looper.getMainLooper())

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        // Wake screen / show over lock screen
        @Suppress("DEPRECATION")
        window.addFlags(
            WindowManager.LayoutParams.FLAG_KEEP_SCREEN_ON or
            WindowManager.LayoutParams.FLAG_SHOW_WHEN_LOCKED or
            WindowManager.LayoutParams.FLAG_TURN_SCREEN_ON or
            WindowManager.LayoutParams.FLAG_DISMISS_KEYGUARD
        )

        setContentView(R.layout.activity_alarm_ring)

        val name = intent.getStringExtra("alarm_name") ?: "Alarm"
        findViewById<TextView>(R.id.tvAlarmName).text = name

        // Auto-dismiss after 10 seconds (matches service ring duration)
        handler.postDelayed({ finish() }, AlarmRingService.RING_DURATION)
    }

    override fun onDestroy() {
        handler.removeCallbacksAndMessages(null)
        super.onDestroy()
    }

    // Prevent back-button dismissal during the 10-second ring
    @Deprecated("Deprecated in Java")
    override fun onBackPressed() { /* intentionally blocked */ }
}
