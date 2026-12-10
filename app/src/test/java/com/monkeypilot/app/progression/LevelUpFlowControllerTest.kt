package com.monkeypilot.app.progression

import org.junit.Assert.assertEquals
import org.junit.Test

class LevelUpFlowControllerTest {
    private fun observation(
        screen: ProgressionScreen,
        confidence: Float = 0.99f,
        target: Boolean = true
    ) = ProgressionObservation(screen, confidence, target)

    @Test fun requiresFreshObservationAfterEveryTap() {
        val flow = LevelUpFlowController()
        flow.begin()
        val tap = flow.observe(observation(ProgressionScreen.LEVEL_UP_SUMMARY))
        assertEquals(ProgressionAction.TAP_ACKNOWLEDGEMENT, tap.action)
        assertEquals(ProgressionAction.NONE, flow.afterTapFrameCaptured().action)
        assertEquals(ProgressionAction.TAP_ACKNOWLEDGEMENT,
            flow.observe(observation(ProgressionScreen.REWARD_ACKNOWLEDGEMENT)).action)
    }

    @Test fun unknownScreenPausesForUser() {
        val flow = LevelUpFlowController()
        flow.begin()
        val result = flow.observe(observation(ProgressionScreen.UNKNOWN))
        assertEquals(LevelUpPhase.PAUSED_FOR_USER, result.phase)
        assertEquals(ProgressionAction.REQUEST_USER, result.action)
    }

    @Test fun purchaseOrConsentScreenNeverGetsTapped() {
        val flow = LevelUpFlowController()
        flow.begin()
        val result = flow.observe(observation(ProgressionScreen.PURCHASE_OR_CONSENT))
        assertEquals(ProgressionAction.REQUEST_USER, result.action)
    }

    @Test fun ambiguousAcknowledgementNeverGetsTapped() {
        val flow = LevelUpFlowController()
        flow.begin()
        val result = flow.observe(observation(ProgressionScreen.UNLOCK_ACKNOWLEDGEMENT, target = false))
        assertEquals(ProgressionAction.REQUEST_USER, result.action)
    }

    @Test fun lowConfidenceNeverGetsTapped() {
        val flow = LevelUpFlowController()
        flow.begin()
        val result = flow.observe(observation(ProgressionScreen.LEVEL_UP_SUMMARY, confidence = 0.7f))
        assertEquals(ProgressionAction.REQUEST_USER, result.action)
    }

    @Test fun invalidConfidenceValuesNeverAuthoriseTaps() {
        val flow = LevelUpFlowController()
        flow.begin()
        assertEquals(ProgressionAction.REQUEST_USER,
            flow.observe(observation(ProgressionScreen.LEVEL_UP_SUMMARY, confidence = Float.NaN)).action)
    }

    @Test fun resumesOnlyOnStableGameScreen() {
        val flow = LevelUpFlowController()
        flow.begin()
        val result = flow.observe(observation(ProgressionScreen.STABLE_GAME))
        assertEquals(LevelUpPhase.COMPLETE, result.phase)
        assertEquals(ProgressionAction.RESUME_GAMEPLAY, result.action)
    }
}
