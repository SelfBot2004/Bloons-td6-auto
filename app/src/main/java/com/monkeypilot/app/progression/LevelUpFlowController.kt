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
    val acknowledgementTargetIsUnambiguous: Boolean
)

enum class LevelUpPhase { IDLE, HANDLING, VERIFY_NEXT_SCREEN, COMPLETE, PAUSED_FOR_USER }

data class LevelUpDecision(
    val phase: LevelUpPhase,
    val action: ProgressionAction,
    val reason: String
)

/**
 * One-screen-at-a-time level-up handler. It never emits a blind multi-tap sequence.
 * Caller must obtain a fresh observation after every TAP_ACKNOWLEDGEMENT.
 */
class LevelUpFlowController(
    private val minimumConfidence: Float = 0.95f
) {
    var phase: LevelUpPhase = LevelUpPhase.IDLE
        private set

    fun begin(): LevelUpDecision {
        phase = LevelUpPhase.HANDLING
        return LevelUpDecision(phase, ProgressionAction.NONE, "Level-up handling started; observe the current screen.")
    }

    fun observe(observation: ProgressionObservation): LevelUpDecision {
        if (phase == LevelUpPhase.IDLE || phase == LevelUpPhase.COMPLETE) {
            return LevelUpDecision(phase, ProgressionAction.NONE, "No level-up sequence is active.")
        }
        if (!observation.confidence.isFinite() || observation.confidence !in 0f..1f ||\n            observation.confidence < minimumConfidence ||
            observation.screen == ProgressionScreen.UNKNOWN ||
            observation.screen == ProgressionScreen.PURCHASE_OR_CONSENT
        ) {
            phase = LevelUpPhase.PAUSED_FOR_USER
            return LevelUpDecision(phase, ProgressionAction.REQUEST_USER, "Uncertain or sensitive screen; automation paused.")
        }

        return when (observation.screen) {
            ProgressionScreen.LEVEL_UP_SUMMARY,
            ProgressionScreen.REWARD_ACKNOWLEDGEMENT,
            ProgressionScreen.UNLOCK_ACKNOWLEDGEMENT -> {
                if (!observation.acknowledgementTargetIsUnambiguous) {
                    phase = LevelUpPhase.PAUSED_FOR_USER
                    LevelUpDecision(phase, ProgressionAction.REQUEST_USER, "Acknowledgement control is ambiguous.")
                } else {
                    phase = LevelUpPhase.VERIFY_NEXT_SCREEN
                    LevelUpDecision(phase, ProgressionAction.TAP_ACKNOWLEDGEMENT, "One recognised acknowledgement; capture again before another action.")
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

    fun afterTapFrameCaptured(): LevelUpDecision {
        if (phase != LevelUpPhase.VERIFY_NEXT_SCREEN) {
            return LevelUpDecision(phase, ProgressionAction.NONE, "No acknowledgement tap is awaiting verification.")
        }
        phase = LevelUpPhase.HANDLING
        return LevelUpDecision(phase, ProgressionAction.NONE, "Fresh frame required; inspect it before any further tap.")
    }

    fun reset() {
        phase = LevelUpPhase.IDLE
    }
}
