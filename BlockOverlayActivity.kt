package com.schedule.alarm

import android.content.*
import android.os.*
import android.view.WindowManager
import android.widget.*
import androidx.appcompat.app.AppCompatActivity

/**
 * Full-screen overlay shown whenever a blocked app tries to come to the foreground.
 * Stays on top until the focus session ends or the user taps "Open Phone".
 * Counts down the remaining focus time live.
 */
class BlockOverlayActivity : AppCompatActivity() {

    companion object {
        const val ACTION_DISMISS = "com.schedule.alarm.DISMISS_OVERLAY"
    }

    private val handler = Handler(Looper.getMainLooper())
    private var endTimeMs = 0L

    private lateinit var tvCountdown : TextView
    private lateinit var tvSlot      : TextView
    private lateinit var tvBlocked   : TextView

    // Listen for service telling us to dismiss (session ended)
    private val dismissReceiver = object : BroadcastReceiver() {
        override fun onReceive(context: Context?, intent: Intent?) = finish()
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        // Show on top of everything, including lock screen
        @Suppress("DEPRECATION")
        window.addFlags(
            WindowManager.LayoutParams.FLAG_KEEP_SCREEN_ON or
            WindowManager.LayoutParams.FLAG_SHOW_WHEN_LOCKED or
            WindowManager.LayoutParams.FLAG_TURN_SCREEN_ON
        )

        setContentView(R.layout.activity_block_overlay)

        endTimeMs   = intent.getLongExtra("end_time",  0L)
        val slot    = intent.getStringExtra("slot_name")  ?: ""
        val blocked = intent.getStringExtra("blocked_pkg") ?: ""

        tvSlot      = findViewById(R.id.tvFocusSlot)
        tvCountdown = findViewById(R.id.tvCountdown)
        tvBlocked   = findViewById(R.id.tvBlockedApp)

        tvSlot.text    = "🔒  Focus Mode — $slot"
        tvBlocked.text = "App blocked: ${friendlyName(blocked)}"

        // Register dismiss receiver
        registerReceiver(dismissReceiver, IntentFilter(ACTION_DISMISS),
            RECEIVER_NOT_EXPORTED)

        startCountdown()

        // ── Open Phone button ────────────────────────────────────────────
        findViewById<Button>(R.id.btnOpenPhone).setOnClickListener {
            openDialer()
        }

        // ── End Session Early button ─────────────────────────────────────
        findViewById<Button>(R.id.btnEndFocus).setOnClickListener {
            FocusSession.stop(this)
            finish()
        }
    }

    // onNewIntent: update data if service re-launches overlay for a different blocked app
    override fun onNewIntent(intent: Intent) {
        super.onNewIntent(intent)
        val blocked = intent.getStringExtra("blocked_pkg") ?: ""
        tvBlocked.text = "App blocked: ${friendlyName(blocked)}"
    }

    override fun onDestroy() {
        handler.removeCallbacksAndMessages(null)
        runCatching { unregisterReceiver(dismissReceiver) }
        super.onDestroy()
    }

    // Block back button — can't escape the focus lock
    @Deprecated("Deprecated in Java")
    override fun onBackPressed() { /* intentionally blocked */ }

    // ── Countdown timer ────────────────────────────────────────────────

    private val countdownRunnable: Runnable = object : Runnable {
        override fun run() {
            val remaining = endTimeMs - System.currentTimeMillis()
            if (remaining <= 0) {
                tvCountdown.text = "00:00"
                FocusSession.stop(this@BlockOverlayActivity)
                finish()
                return
            }
            val min = remaining / 60_000
            val sec = (remaining % 60_000) / 1_000
            tvCountdown.text = "%02d:%02d".format(min, sec)
            handler.postDelayed(this, 1_000)
        }
    }

    private fun startCountdown() {
        handler.post(countdownRunnable)
    }

    // ── Helpers ────────────────────────────────────────────────────────

    private fun openDialer() {
        startActivity(
            Intent(android.provider.Settings.ACTION_MANAGE_DEFAULT_APPS_SETTINGS).apply {
                // Just open the dialer directly
            }.let {
                Intent(android.content.Intent.ACTION_DIAL)
                    .addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
            }
        )
    }

    /** Strip package suffix to a readable name */
    private fun friendlyName(pkg: String): String {
        if (pkg.isEmpty()) return "Unknown"
        return try {
            val pm = packageManager
            val info = pm.getApplicationInfo(pkg, 0)
            pm.getApplicationLabel(info).toString()
        } catch (e: Exception) {
            pkg.substringAfterLast(".")
                .replaceFirstChar { it.uppercase() }
        }
    }
}
