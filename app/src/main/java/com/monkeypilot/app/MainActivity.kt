package com.monkeypilot.app

import android.app.Activity
import android.media.projection.MediaProjectionManager
import android.content.Context
import android.content.ComponentName
import android.content.Intent
import android.net.Uri
import android.os.Bundle
import android.provider.Settings
import android.view.ViewGroup
import android.widget.Button
import android.widget.LinearLayout
import android.widget.ScrollView
import android.widget.TextView
import android.provider.Settings.Secure
import android.text.TextUtils
import com.monkeypilot.app.accessibility.MonkeyPilotAccessibilityService

class MainActivity : Activity() {
    private lateinit var statusText: TextView
    private val captureRequestCode = 7104

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        render()
    }

    override fun onResume() {
        super.onResume()
        if (::statusText.isInitialized) updateStatus()
    }

    private fun render() {
        val content = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            setPadding(28, 32, 28, 28)
        }

        content.addView(TextView(this).apply {
            text = "MONKEY PILOT"
            textSize = 28f
            setTextColor(0xFFFFFFFF.toInt())
        })
        content.addView(TextView(this).apply {
            text = "BTD6 Netflix · Android automation"
            textSize = 14f
            setTextColor(0xFFB8C2CC.toInt())
            setPadding(0, 6, 0, 24)
        })

        statusText = TextView(this).apply {
            textSize = 14f
            setTextColor(0xFFE5EAF0.toInt())
            setPadding(16, 16, 16, 16)
            setBackgroundColor(0xFF202830.toInt())
        }
        content.addView(statusText)

        content.addView(section("Setup"))
        content.addView(actionButton("Grant overlay permission") {
            if (!Settings.canDrawOverlays(this)) {
                startActivity(Intent(
                    Settings.ACTION_MANAGE_OVERLAY_PERMISSION,
                    Uri.parse("package:$packageName")
                ))
            }
        })
        content.addView(actionButton("Enable Monkey Pilot accessibility service") {
            startActivity(Intent(Settings.ACTION_ACCESSIBILITY_SETTINGS))
        })

        content.addView(section("Development status"))
        content.addView(bodyText(
            "Accessibility input and user-consented screen capture foundations are present. " +
                "Frames are currently discarded locally; game recognition and automation are not implemented."
        ))
        content.addView(section("Safety"))
        content.addView(bodyText(
            "Accessibility must be enabled by you in Android Settings. Automation remains " +
                "disabled until capture, recognition, confidence checks and emergency stop are implemented."
        ))
        content.addView(actionButton("Start screen capture (Android consent)") { requestScreenCapture() })
        content.addView(actionButton("Stop screen capture") { stopScreenCapture() })
        content.addView(actionButton("Refresh permission status") { updateStatus() })

        val scroll = ScrollView(this).apply { addView(content) }
        scroll.setBackgroundColor(0xFF101418.toInt())
        setContentView(scroll)
        updateStatus()
    }

    private fun requestScreenCapture() {
        val manager = getSystemService(Context.MEDIA_PROJECTION_SERVICE) as MediaProjectionManager
        startActivityForResult(manager.createScreenCaptureIntent(), captureRequestCode)
    }

    @Deprecated("Uses the platform MediaProjection consent result")
    override fun onActivityResult(requestCode: Int, resultCode: Int, data: Intent?) {
        super.onActivityResult(requestCode, resultCode, data)
        if (requestCode == captureRequestCode && resultCode == RESULT_OK && data != null) {
            val serviceIntent = Intent(this, com.monkeypilot.app.capture.ScreenCaptureService::class.java).apply {
                action = com.monkeypilot.app.capture.ScreenCaptureService.ACTION_START
                putExtra(com.monkeypilot.app.capture.ScreenCaptureService.EXTRA_RESULT_CODE, resultCode)
                putExtra(com.monkeypilot.app.capture.ScreenCaptureService.EXTRA_RESULT_DATA, data)
            }
            startForegroundService(serviceIntent)
            updateStatus()
        }
    }

    private fun stopScreenCapture() {
        startService(Intent(this, com.monkeypilot.app.capture.ScreenCaptureService::class.java).apply {
            action = com.monkeypilot.app.capture.ScreenCaptureService.ACTION_STOP
        })
        updateStatus()
    }

    private fun section(label: String) = TextView(this).apply {
        text = label
        textSize = 18f
        setTextColor(0xFFFFFFFF.toInt())
        setPadding(0, 24, 0, 8)
    }

    private fun bodyText(value: String) = TextView(this).apply {
        text = value
        textSize = 14f
        setTextColor(0xFFB8C2CC.toInt())
        setPadding(0, 4, 0, 8)
    }

    private fun actionButton(label: String, action: () -> Unit) = Button(this).apply {
        text = label
        isAllCaps = false
        setOnClickListener { action() }
        layoutParams = LinearLayout.LayoutParams(
            ViewGroup.LayoutParams.MATCH_PARENT,
            ViewGroup.LayoutParams.WRAP_CONTENT
        ).apply { topMargin = 8 }
    }

    private fun isAccessibilityEnabled(): Boolean {
        val enabled = Secure.getString(contentResolver, Secure.ENABLED_ACCESSIBILITY_SERVICES) ?: return false
        val expected = ComponentName(this, MonkeyPilotAccessibilityService::class.java)
        val splitter = TextUtils.SimpleStringSplitter(':')
        splitter.setString(enabled)
        return splitter.any { ComponentName.unflattenFromString(it) == expected }
    }

    private fun updateStatus() {
        if (!::statusText.isInitialized) return
        val overlay = if (Settings.canDrawOverlays(this)) "Granted" else "Not granted"
        val accessibilityEnabled = isAccessibilityEnabled()
        val serviceStatus = when {
            !accessibilityEnabled -> "Not enabled"
            MonkeyPilotAccessibilityService.isConnected() -> "Enabled and connected"
            else -> "Enabled; waiting for connection"
        }
        statusText.text = "Overlay permission: $overlay\n" +
            "Accessibility service: $serviceStatus\n" +
            "Screen capture: " + (if (com.monkeypilot.app.capture.ScreenCaptureService.isActive()) "Active (local only)" else "Inactive") + "\n" +
            "Autopilot: Disabled"
    }
}
