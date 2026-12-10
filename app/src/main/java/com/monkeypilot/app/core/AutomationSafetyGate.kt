package com.monkeypilot.app.core

enum class AutomationMode {
    STOPPED,
    READY,
    RUNNING,
    PAUSED,
    EMERGENCY_STOPPED
}

data class SafetySnapshot(
    val mode: AutomationMode,
    val captureActive: Boolean,
    val accessibilityConnected: Boolean,
    val gameRecognised: Boolean,
    val criticalValuesConfident: Boolean,
    val frameAgeMillis: Long
)

sealed class SafetyDecision {
    data object AllowOneAction : SafetyDecision()
    data class Block(val reason: String) : SafetyDecision()
}

object AutomationSafetyGate {
    const val MAX_FRAME_AGE_MILLIS = 1_500L

    fun evaluate(snapshot: SafetySnapshot): SafetyDecision {
        if (snapshot.mode != AutomationMode.RUNNING) {
            return SafetyDecision.Block("Automation is not running")
        }
        if (!snapshot.captureActive) {
            return SafetyDecision.Block("Screen capture is unavailable")
        }
        if (!snapshot.accessibilityConnected) {
            return SafetyDecision.Block("Accessibility service is disconnected")
        }
        if (!snapshot.gameRecognised) {
            return SafetyDecision.Block("Game screen is not recognised")
        }
        if (!snapshot.criticalValuesConfident) {
            return SafetyDecision.Block("Critical game values are uncertain")
        }
        if (snapshot.frameAgeMillis < 0 || snapshot.frameAgeMillis > MAX_FRAME_AGE_MILLIS) {
            return SafetyDecision.Block("Latest screen frame is stale or invalid")
        }
        return SafetyDecision.AllowOneAction
    }
}
