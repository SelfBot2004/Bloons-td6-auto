package com.monkeypilot.app.progression

import org.junit.Assert.assertEquals
import org.junit.Test

class LevelUpFlowControllerTest {
    private fun observation(
        screen: ProgressionScreen,
        frame: Long,
        confidence: Float = 0.99f,
        target: Boolean = true
    ) = ProgressionObservation(screen, confidence, target, frame)

    @Test fun requiresNewFrameAfterEveryTap() {
        val flow = LevelUpFlowController()
        flow.begin()
        val first = observation(ProgressionScreen.LEVEL_UP_SUMMARY, frame = 10)
        assertEquals(ProgressionAction.TAP_ACKNOWLEDGEMENT, flow.observe(first).action)
        assertEquals(ProgressionAction.NONE, flow.observe(first).action)
        assertEquals(ProgressionAction.TAP_ACKNOWLEDGEMENT,
            flow.observe(observation(ProgressionScreen.REWARD_ACKNOWLEDGEMENT, frame = 11)).action)
    }

    @Test fun repeatedUnchangedFramesNeverCauseRepeatedTaps() {
        val flow = LevelUpFlowController(maxUnchangedFramesAfterTap = 2)
        flow.begin()
        assertEquals(ProgressionAction.TAP_ACKNOWLEDGEMENT,
            flow.observe(observation(ProgressionScreen.LEVEL_UP_SUMMARY, frame = 1)).action)
        assertEquals(ProgressionAction.NONE,
            flow.observe(observation(ProgressionScreen.LEVEL_UP_SUMMARY, frame = 2)).action)
        assertEquals(ProgressionAction.REQUEST_USER,
            flow.observe(observation(ProgressionScreen.LEVEL_UP_SUMMARY, frame = 3)).action)
    }

    @Test fun rejectsOutOfOrderFrames() {
        val flow = LevelUpFlowController()
        flow.begin()
        flow.observe(observation(ProgressionScreen.LEVEL_UP_SUMMARY, frame = 12))
        assertEquals(ProgressionAction.NONE,
            flow.observe(observation(ProgressionScreen.REWARD_ACKNOWLEDGEMENT, frame = 11)).action)
    }

    @Test fun unknownScreenPausesForUser() {
        val flow = LevelUpFlowController()
        flow.begin()
        val result = flow.observe(observation(ProgressionScreen.UNKNOWN, frame = 1))
        assertEquals(LevelUpPhase.PAUSED_FOR_USER, result.phase)
        assertEquals(ProgressionAction.REQUEST_USER, result.action)
    }

    @Test fun pausedFlowCannotResumeWithoutReset() {
        val flow = LevelUpFlowController()
        flow.begin()
        flow.observe(observation(ProgressionScreen.UNKNOWN, frame = 1))
        assertEquals(ProgressionAction.REQUEST_USER,
            flow.observe(observation(ProgressionScreen.STABLE_GAME, frame = 2)).action)
    }

    @Test fun purchaseOrConsentScreenNeverGetsTapped() {
        val flow = LevelUpFlowController()
        flow.begin()
        val result = flow.observe(observation(ProgressionScreen.PURCHASE_OR_CONSENT, frame = 1))
        assertEquals(ProgressionAction.REQUEST_USER, result.action)
    }

    @Test fun ambiguousAcknowledgementNeverGetsTapped() {
        val flow = LevelUpFlowController()
        flow.begin()
        val result = flow.observe(observation(ProgressionScreen.UNLOCK_ACKNOWLEDGEMENT, frame = 1, target = false))
        assertEquals(ProgressionAction.REQUEST_USER, result.action)
    }

    @Test fun lowConfidenceNeverGetsTapped() {
        val flow = LevelUpFlowController()
        flow.begin()
        val result = flow.observe(observation(ProgressionScreen.LEVEL_UP_SUMMARY, frame = 1, confidence = 0.7f))
        assertEquals(ProgressionAction.REQUEST_USER, result.action)
    }

    @Test fun invalidConfidenceValuesNeverAuthoriseTaps() {
        val flow = LevelUpFlowController()
        flow.begin()
        assertEquals(ProgressionAction.REQUEST_USER,
            flow.observe(observation(ProgressionScreen.LEVEL_UP_SUMMARY, frame = 1, confidence = Float.NaN)).action)
    }

    @Test fun resumesOnlyOnStableGameScreen() {
        val flow = LevelUpFlowController()
        flow.begin()
        val result = flow.observe(observation(ProgressionScreen.STABLE_GAME, frame = 1))
        assertEquals(LevelUpPhase.COMPLETE, result.phase)
        assertEquals(ProgressionAction.RESUME_GAMEPLAY, result.action)
    }
}
