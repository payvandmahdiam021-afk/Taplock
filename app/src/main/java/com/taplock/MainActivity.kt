package com.taplock

import android.app.Activity
import android.app.admin.DevicePolicyManager
import android.content.ComponentName
import android.content.Context
import android.content.Intent
import android.graphics.Color
import android.os.Bundle
import android.view.Gravity
import android.view.MotionEvent
import android.view.View
import android.widget.Button
import android.widget.LinearLayout
import android.widget.TextView
import android.widget.Toast

class MainActivity : Activity() {
    private lateinit var status: TextView
    private lateinit var adminComponent: ComponentName
    private lateinit var policyManager: DevicePolicyManager
    private var tapCount = 0
    private var firstTapAt = 0L
    private val maxIntervalMs = 650L

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        adminComponent = ComponentName(this, LockAdminReceiver::class.java)
        policyManager = getSystemService(Context.DEVICE_POLICY_SERVICE) as DevicePolicyManager

        val layout = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            gravity = Gravity.CENTER
            setPadding(28, 32, 28, 32)
            setBackgroundColor(Color.rgb(247, 248, 250))
        }

        val title = TextView(this).apply {
            text = "TapLock"
            textSize = 30f
            setTextColor(Color.rgb(25, 45, 75))
            gravity = Gravity.CENTER
        }
        status = TextView(this).apply {
            textSize = 16f
            gravity = Gravity.CENTER
            setTextColor(Color.DKGRAY)
            setPadding(0, 22, 0, 22)
        }
        val adminButton = Button(this).apply {
            text = "فعال‌سازی مجوز قفل صفحه"
            setOnClickListener { requestAdmin() }
        }
        val testArea = TextView(this).apply {
            text = "برای آزمایش، این قسمت را سه بار سریع لمس کن"
            textSize = 18f
            gravity = Gravity.CENTER
            setTextColor(Color.WHITE)
            setBackgroundColor(Color.rgb(35, 105, 170))
            setPadding(24, 50, 24, 50)
            setOnTouchListener { _, event ->
                if (event.action == MotionEvent.ACTION_UP) {
                    registerTap()
                }
                true
            }
        }
        val note = TextView(this).apply {
            text = "نسخه آزمایشی: تشخیص سه لمس فعلاً فقط داخل همین برنامه فعال است. روشن‌کردن صفحه خاموش به قابلیت داخلی گوشی وابسته است."
            textSize = 14f
            gravity = Gravity.CENTER
            setTextColor(Color.GRAY)
            setPadding(0, 24, 0, 0)
        }

        layout.addView(title)
        layout.addView(status)
        layout.addView(adminButton)
        layout.addView(testArea, LinearLayout.LayoutParams(
            LinearLayout.LayoutParams.MATCH_PARENT, LinearLayout.LayoutParams.WRAP_CONTENT
        ).apply { topMargin = 24 })
        layout.addView(note)
        setContentView(layout)
        updateStatus()
    }

    private fun requestAdmin() {
        if (policyManager.isAdminActive(adminComponent)) {
            Toast.makeText(this, "مجوز از قبل فعال است", Toast.LENGTH_SHORT).show()
            return
        }
        val intent = Intent(DevicePolicyManager.ACTION_ADD_DEVICE_ADMIN).apply {
            putExtra(DevicePolicyManager.EXTRA_DEVICE_ADMIN, adminComponent)
            putExtra(DevicePolicyManager.EXTRA_ADD_EXPLANATION,
                "این دسترسی فقط برای قفل‌کردن صفحه پس از سه لمس استفاده می‌شود.")
        }
        startActivity(intent)
    }

    private fun registerTap() {
        val now = android.os.SystemClock.elapsedRealtime()
        if (tapCount == 0 || now - firstTapAt > maxIntervalMs) {
            tapCount = 1
            firstTapAt = now
        } else {
            tapCount++
        }

        if (tapCount >= 3) {
            tapCount = 0
            if (policyManager.isAdminActive(adminComponent)) {
                policyManager.lockNow()
            } else {
                Toast.makeText(this, "ابتدا مجوز قفل صفحه را فعال کن", Toast.LENGTH_LONG).show()
                requestAdmin()
            }
        }
    }

    private fun updateStatus() {
        status.text = if (policyManager.isAdminActive(adminComponent)) {
            "وضعیت: مجوز قفل صفحه فعال است"
        } else {
            "وضعیت: ابتدا مجوز قفل صفحه را فعال کن"
        }
    }

    override fun onResume() {
        super.onResume()
        if (::status.isInitialized) updateStatus()
    }
}
