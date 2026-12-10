package com.monkeypilot.app

import android.app.Activity
import android.content.Intent
import android.net.Uri
import android.os.Bundle
import android.provider.Settings
import android.view.ViewGroup
import android.widget.Button
import android.widget.LinearLayout
import android.widget.ScrollView
import android.widget.TextView

class MainActivity : Activity() {
    private lateinit var statusText: TextView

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
            text = "BTD6 Netflix · Android autonomous player"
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
        content.addView(actionButton("Open Accessibility settings") {
            startActivity(Intent(Settings.ACTION_ACCESSIBILITY_SETTINGS))
        })

        content.addView(section("Development status"))
        content.addView(bodyText(
            "Foundation build only. Screen recognition, touch automation and autonomous " +
                "gameplay are not implemented yet. This build performs no game actions."
        ))
        content.addView(section("Safety"))
        content.addView(bodyText(
            "Screen capture will require Android's consent flow. Touch automation will require " +
                "the user to enable the accessibility service and explicitly start automation. " +
                "Unknown states must stop the bot."
        ))
        content.addView(actionButton("Refresh permission status") { updateStatus() })

        val scroll = ScrollView(this).apply { addView(content) }
        scroll.setBackgroundColor(0xFF101418.toInt())
        setContentView(scroll)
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

    private fun updateStatus() {
        if (!::statusText.isInitialized) return
        val overlay = if (Settings.canDrawOverlays(this)) "Granted" else "Not granted"
        statusText.text = "Overlay permission: $overlay\n" +
            "Accessibility service: Not implemented\n" +
            "Screen capture: Not requested\n" +
            "Autopilot: Disabled"
    }
}
