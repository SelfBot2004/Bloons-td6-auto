package com.monkeypilot.app.core

import org.junit.Assert.assertEquals
import org.junit.Test

class AutomationSafetyGateTest {
    private fun safeSnapshot() = SafetySnapshot(
        mode = AutomationMode.RUNNING,
        captureActive = true,
        accessibilityConnected = true,
        gameRecognised = true,
        criticalValuesConfident = true,
        frameAgeMillis = 100
    )

    @Test
    fun allowsOneActionWhenEverySafetyConditionPasses() {
        assertEquals(SafetyDecision.AllowOneAction, AutomationSafetyGate.evaluate(safeSnapshot()))
    }

    @Test
    fun blocksWhenAutomationIsNotRunning() {
        val snapshot = safeSnapshot().copy(mode = AutomationMode.PAUSED)
        assertEquals(
            SafetyDecision.Block("Automation is not running"),
            AutomationSafetyGate.evaluate(snapshot)
        )
    }

    @Test
    fun blocksWhenCaptureIsUnavailable() {
        val snapshot = safeSnapshot().copy(captureActive = false)
        assertEquals(
            SafetyDecision.Block("Screen capture is unavailable"),
            AutomationSafetyGate.evaluate(snapshot)
        )
    }

    @Test
    fun blocksWhenAccessibilityIsDisconnected() {
        val snapshot = safeSnapshot().copy(accessibilityConnected = false)
        assertEquals(
            SafetyDecision.Block("Accessibility service is disconnected"),
            AutomationSafetyGate.evaluate(snapshot)
        )
    }

    @Test
    fun blocksUnknownGameScreen() {
        val snapshot = safeSnapshot().copy(gameRecognised = false)
        assertEquals(
            SafetyDecision.Block("Game screen is not recognised"),
            AutomationSafetyGate.evaluate(snapshot)
        )
    }

    @Test
    fun blocksUncertainCriticalValues() {
        val snapshot = safeSnapshot().copy(criticalValuesConfident = false)
        assertEquals(
            SafetyDecision.Block("Critical game values are uncertain"),
            AutomationSafetyGate.evaluate(snapshot)
        )
    }

    @Test
    fun blocksStaleFrames() {
        val snapshot = safeSnapshot().copy(frameAgeMillis = 1_501)
        assertEquals(
            SafetyDecision.Block("Latest screen frame is stale or invalid"),
            AutomationSafetyGate.evaluate(snapshot)
        )
    }

    @Test
    fun blocksNegativeFrameAge() {
        val snapshot = safeSnapshot().copy(frameAgeMillis = -1)
        assertEquals(
            SafetyDecision.Block("Latest screen frame is stale or invalid"),
            AutomationSafetyGate.evaluate(snapshot)
        )
    }
}
