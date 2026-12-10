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
    /** Monotonically increasing capture-frame sequence supplied by the capture pipeline. */
    val frameSequence: Long
)

enum class LevelUpPhase { IDLE, HANDLING, VERIFY_NEXT_SCREEN, COMPLETE, PAUSED_FOR_USER }

data class LevelUpDecision(
    val phase: LevelUpPhase,
    val action: ProgressionAction,
    val reason: String
)

/**
 * One-screen-at-a-time level-up handler.
 * Each acknowledgement is bound to one frame sequence. A new, strictly later frame
 * is required before another acknowledgement can be considered.
 */
class LevelUpFlowController(
    private val minimumConfidence: Float = 0.95f
) {
    var phase: LevelUpPhase = LevelUpPhase.IDLE
        private set

    private var lastObservedFrameSequence = -1L
    private var lastActionFrameSequence = -1L

    fun begin(): LevelUpDecision {
        lastObservedFrameSequence = -1L
        lastActionFrameSequence = -1L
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
                    phase = LevelUpPhase.VERIFY_NEXT_SCREEN
                    LevelUpDecision(phase, ProgressionAction.TAP_ACKNOWLEDGEMENT, "One recognised acknowledgement; a newer frame is required before another tap.")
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
        phase = LevelUpPhase.IDLE
    }
}
