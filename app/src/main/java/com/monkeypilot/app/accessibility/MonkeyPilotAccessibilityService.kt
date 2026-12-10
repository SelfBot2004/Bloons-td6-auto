package com.monkeypilot.app.accessibility

import android.accessibilityservice.AccessibilityService
import android.accessibilityservice.GestureDescription
import android.graphics.Path
import android.view.accessibility.AccessibilityEvent

/**
 * User-enabled input bridge. It deliberately performs no actions on its own.
 * Future automation must pass the central safety gate before calling dispatchTap.
 */
class MonkeyPilotAccessibilityService : AccessibilityService() {

    override fun onServiceConnected() {
        super.onServiceConnected()
        instance = this
    }

    override fun onAccessibilityEvent(event: AccessibilityEvent?) {
        // Events are intentionally not interpreted until the visual recognition pipeline exists.
    }

    override fun onInterrupt() {
        // An Android interruption must never trigger a compensating action.
    }

    override fun onUnbind(intent: android.content.Intent?): Boolean {
        if (instance === this) instance = null
        return super.onUnbind(intent)
    }

    override fun onDestroy() {
        if (instance === this) instance = null
        super.onDestroy()
    }

    /**
     * Dispatches one short tap only when explicitly called by the future action controller.
     * Coordinates are checked against the current display bounds supplied by that controller.
     */
    fun dispatchTap(x: Float, y: Float, displayWidth: Int, displayHeight: Int): Boolean {
        if (displayWidth <= 0 || displayHeight <= 0) return false
        if (!x.isFinite() || !y.isFinite()) return false
        if (x < 0f || y < 0f || x >= displayWidth || y >= displayHeight) return false

        val path = Path().apply { moveTo(x, y) }
        val gesture = GestureDescription.Builder()
            .addStroke(GestureDescription.StrokeDescription(path, 0L, 60L))
            .build()
        return dispatchGesture(gesture, null, null)
    }

    companion object {
        @Volatile private var instance: MonkeyPilotAccessibilityService? = null

        fun isConnected(): Boolean = instance != null
    }
}
