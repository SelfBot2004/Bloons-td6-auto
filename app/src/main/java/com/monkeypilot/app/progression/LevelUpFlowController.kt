package com.monkeypilot.app.progression

enum class ProgressionScreen {
    LEVEL_UP_SUMMARY,
    REWARD_ACKNOWLEDGEMENT,
    UNLOCK_ACKNOWLEDGEMENT,
    STABLE_GAME,
    PURCHASE_OR_CONSENT,
    UNKNOWN
}

enum class ProgressionAction { NONE, TAP_ACKNOWLEDGEMENT, RESUME_GAMEPLAY, REQUEST_USER }

data class ProgressionObservation(
    val screen: ProgressionScreen,
    val confidence: Float,
    val acknowledgementTargetIsUnambiguous: Boolean,
    val frameSequence: Long
)

enum class LevelUpPhase { IDLE, HANDLING, VERIFY_NEXT_SCREEN, COMPLETE, PAUSED_FOR_USER }

data class LevelUpDecision(
    val phase: LevelUpPhase,
    val action: ProgressionAction,
    val reason: String
)

class LevelUpFlowController(
    private val minimumConfidence: Float = 0.95f,
    private val maxUnchangedFramesAfterTap: Int = 3
) {
    init {
        require(minimumConfidence.isFinite() && minimumConfidence in 0f..1f)
        require(maxUnchangedFramesAfterTap >= 1)
    }

    var phase: LevelUpPhase = LevelUpPhase.IDLE
        private set

    private var lastObservedFrameSequence = -1L
    private var lastActionFrameSequence = -1L
    private var awaitingTransitionFrom: ProgressionScreen? = null
    private var unchangedFramesAfterTap = 0

    fun begin(): LevelUpDecision {
        lastObservedFrameSequence = -1L
        lastActionFrameSequence = -1L
        awaitingTransitionFrom = null
        unchangedFramesAfterTap = 0
        phase = LevelUpPhase.HANDLING
        return LevelUpDecision(phase, ProgressionAction.NONE, "Level-up handling started; observe a captured frame.")
    }

    fun observe(observation: ProgressionObservation): LevelUpDecision {
        if (phase == LevelUpPhase.IDLE || phase == LevelUpPhase.COMPLETE) {
            return LevelUpDecision(phase, ProgressionAction.NONE, "No level-up sequence is active.")
        }
        if (phase == LevelUpPhase.PAUSED_FOR_USER) {
            return LevelUpDecision(phase, ProgressionAction.REQUEST_USER, "User confirmation is required before resuming.")
        }
        if (observation.frameSequence < 0L ||
            observation.frameSequence <= lastObservedFrameSequence ||
            (phase == LevelUpPhase.VERIFY_NEXT_SCREEN &&
                observation.frameSequence <= lastActionFrameSequence)
        ) {
            return LevelUpDecision(phase, ProgressionAction.NONE, "A new captured frame is required.")
        }
        if (!observation.confidence.isFinite() ||
            observation.confidence !in 0f..1f ||
            observation.confidence < minimumConfidence ||
            observation.screen == ProgressionScreen.UNKNOWN ||
            observation.screen == ProgressionScreen.PURCHASE_OR_CONSENT
        ) {
            phase = LevelUpPhase.PAUSED_FOR_USER
            return LevelUpDecision(phase, ProgressionAction.REQUEST_USER, "Uncertain or sensitive screen; automation paused.")
        }

        lastObservedFrameSequence = observation.frameSequence

        if (phase == LevelUpPhase.VERIFY_NEXT_SCREEN && observation.screen == awaitingTransitionFrom) {
            unchangedFramesAfterTap += 1
            if (unchangedFramesAfterTap >= maxUnchangedFramesAfterTap) {
                phase = LevelUpPhase.PAUSED_FOR_USER
                return LevelUpDecision(phase, ProgressionAction.REQUEST_USER, "The screen did not advance after repeated fresh frames; automation paused.")
            }
            return LevelUpDecision(phase, ProgressionAction.NONE, "Waiting for the acknowledged screen to transition; no repeat tap issued.")
        }

        awaitingTransitionFrom = null
        unchangedFramesAfterTap = 0
        phase = LevelUpPhase.HANDLING

        return when (observation.screen) {
            ProgressionScreen.LEVEL_UP_SUMMARY,
            ProgressionScreen.REWARD_ACKNOWLEDGEMENT,
            ProgressionScreen.UNLOCK_ACKNOWLEDGEMENT -> {
                if (!observation.acknowledgementTargetIsUnambiguous) {
                    phase = LevelUpPhase.PAUSED_FOR_USER
                    LevelUpDecision(phase, ProgressionAction.REQUEST_USER, "Acknowledgement control is ambiguous.")
                } else {
                    lastActionFrameSequence = observation.frameSequence
                    awaitingTransitionFrom = observation.screen
                    phase = LevelUpPhase.VERIFY_NEXT_SCREEN
                    LevelUpDecision(phase, ProgressionAction.TAP_ACKNOWLEDGEMENT, "One recognised acknowledgement; a newer frame and screen transition are required before another tap.")
                }
            }
            ProgressionScreen.STABLE_GAME -> {
                phase = LevelUpPhase.COMPLETE
                LevelUpDecision(phase, ProgressionAction.RESUME_GAMEPLAY, "Stable game screen confirmed; level-up sequence complete.")
            }
            else -> {
                phase = LevelUpPhase.PAUSED_FOR_USER
                LevelUpDecision(phase, ProgressionAction.REQUEST_USER, "Unexpected progression screen.")
            }
        }
    }

    fun reset() {
        lastObservedFrameSequence = -1L
        lastActionFrameSequence = -1L
        awaitingTransitionFrom = null
        unchangedFramesAfterTap = 0
        phase = LevelUpPhase.IDLE
    }
}
