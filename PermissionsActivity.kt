package com.schedule.alarm

import android.app.AppOpsManager
import android.content.Context
import android.content.Intent
import android.net.Uri
import android.os.Bundle
import android.provider.Settings
import android.widget.*
import androidx.appcompat.app.AppCompatActivity

/**
 * One-time setup screen that walks the user through granting
 * the two special permissions required for Focus Lock:
 *
 *  1. PACKAGE_USAGE_STATS  — "Usage Access" — lets us see which app is foreground
 *  2. SYSTEM_ALERT_WINDOW  — "Display over other apps" — lets us show the lock overlay
 */
class PermissionsActivity : AppCompatActivity() {

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_permissions)
        refresh()

        // ── Usage Access ─────────────────────────────────────────────────
        findViewById<Button>(R.id.btnGrantUsage).setOnClickListener {
            startActivity(Intent(Settings.ACTION_USAGE_ACCESS_SETTINGS))
        }

        // ── Display Over Other Apps ──────────────────────────────────────
        findViewById<Button>(R.id.btnGrantOverlay).setOnClickListener {
            startActivity(
                Intent(Settings.ACTION_MANAGE_OVERLAY_PERMISSION,
                    Uri.parse("package:$packageName"))
            )
        }

        // ── Continue ─────────────────────────────────────────────────────
        findViewById<Button>(R.id.btnContinue).setOnClickListener {
            if (hasUsageAccess() && hasOverlayAccess()) {
                startActivity(Intent(this, MainActivity::class.java))
                finish()
            } else {
                Toast.makeText(this,
                    "Please grant both permissions first",
                    Toast.LENGTH_SHORT).show()
            }
        }
    }

    override fun onResume() {
        super.onResume()
        refresh()
    }

    private fun refresh() {
        val usageOk   = hasUsageAccess()
        val overlayOk = hasOverlayAccess()

        setStatus(R.id.tvUsageStatus,   usageOk,   "Usage Access")
        setStatus(R.id.tvOverlayStatus, overlayOk, "Display Over Apps")

        findViewById<Button>(R.id.btnGrantUsage).isEnabled   = !usageOk
        findViewById<Button>(R.id.btnGrantOverlay).isEnabled = !overlayOk
        findViewById<Button>(R.id.btnContinue).isEnabled     = usageOk && overlayOk
    }

    private fun setStatus(viewId: Int, granted: Boolean, label: String) {
        val tv = findViewById<TextView>(viewId)
        if (granted) {
            tv.text = "✅  $label — Granted"
            tv.setTextColor(0xFF2E7D32.toInt())
        } else {
            tv.text = "❌  $label — Not granted yet"
            tv.setTextColor(0xFFC62828.toInt())
        }
    }

    private fun hasUsageAccess(): Boolean {
        val ops = getSystemService(Context.APP_OPS_SERVICE) as AppOpsManager
        val mode = ops.checkOpNoThrow(
            AppOpsManager.OPSTR_GET_USAGE_STATS,
            android.os.Process.myUid(), packageName
        )
        return mode == AppOpsManager.MODE_ALLOWED
    }

    private fun hasOverlayAccess(): Boolean = Settings.canDrawOverlays(this)
}
