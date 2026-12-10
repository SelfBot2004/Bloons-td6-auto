package com.monkeypilot.app

import android.app.Activity
import android.os.Bundle
import android.text.InputType
import android.view.ViewGroup
import android.widget.Button
import android.widget.EditText
import android.widget.LinearLayout
import android.widget.ScrollView
import android.widget.TextView
import com.monkeypilot.app.progression.EvidenceConfidence
import com.monkeypilot.app.progression.MapProgressKey
import com.monkeypilot.app.progression.MapProgressLedger
import com.monkeypilot.app.progression.MapProgressRecord
import com.monkeypilot.app.progression.MapProgressState

/** Manual BTD6 companion. It does not inspect, overlay, control or automate the game. */
class MainActivity : Activity() {
    private lateinit var mapInput: EditText
    private lateinit var difficultyInput: EditText
    private lateinit var modeInput: EditText
    private lateinit var statusText: TextView
    private lateinit var progressText: TextView
    private lateinit var sessionButton: Button
    private lateinit var completionButton: Button
    private var sessionActive = false
    private var activeSessionKey: MapProgressKey? = null

    private val ledger by lazy {
        MapProgressLedger(getSharedPreferences("monkey_pilot_progress", MODE_PRIVATE))
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        render()
        refreshProgress()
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
        content.addView(bodyText("BTD6 Netflix · Manual companion"))
        content.addView(section("How activation works"))
        content.addView(bodyText(
            "Open Monkey Pilot, enter the map and rules you are playing, then tap Start session. " +
                "Play Bloons TD 6 normally yourself. Return here to record your result and tap End session. " +
                "Nothing starts in the background."
        ))

        statusText = TextView(this).apply {
            textSize = 15f
            setTextColor(0xFFE5EAF0.toInt())
            setPadding(16, 16, 16, 16)
            setBackgroundColor(0xFF202830.toInt())
            text = "Session: Not started"
        }
        content.addView(statusText)

        content.addView(section("Current game"))
        mapInput = textField("Map name (for example, Monkey Meadow)")
        difficultyInput = textField("Difficulty (for example, Easy)")
        modeInput = textField("Mode (for example, Standard)")
        content.addView(mapInput)
        content.addView(difficultyInput)
        content.addView(modeInput)

        sessionButton = actionButton("Start session") { toggleSession() }
        content.addView(sessionButton)

        content.addView(section("Record progress"))
        content.addView(bodyText(
            "Progress is recorded only when you explicitly press the button. Monkey Pilot does not scan the game or infer unseen map results."
        ))
        completionButton = actionButton("Mark this map / mode completed") { recordCompletion() }
        completionButton.isEnabled = false
        content.addView(completionButton)

        content.addView(section("Saved map progress"))
        progressText = bodyText("No progress recorded yet.")
        content.addView(progressText)
        content.addView(actionButton("Refresh progress") { refreshProgress() })

        content.addView(section("Privacy and compatibility"))
        content.addView(bodyText(
            "This build does not request Accessibility, screen-capture or overlay permissions. " +
                "It does not read or send game data, press game buttons, or run autoplay. " +
                "Your manually entered progress stays in this app's local storage."
        ))

        val scroll = ScrollView(this).apply { addView(content) }
        scroll.setBackgroundColor(0xFF101418.toInt())
        setContentView(scroll)
    }

    private fun toggleSession() {
        if (!sessionActive) {
            if (mapInput.text.toString().isBlank() ||
                difficultyInput.text.toString().isBlank() ||
                modeInput.text.toString().isBlank()
            ) {
                statusText.text = "Session not started: enter a map, difficulty and mode first."
                return
            }
            val key = currentKey()
            activeSessionKey = key
            sessionActive = true
            mapInput.isEnabled = false
            difficultyInput.isEnabled = false
            modeInput.isEnabled = false
            sessionButton.text = "End session"
            completionButton.isEnabled = true
            statusText.text = "Session active\n" + key.mapId + " · " + key.difficulty + " · " + key.mode +
                "\nPlay the game normally, then return here to record the result."
        } else {
            sessionActive = false
            activeSessionKey = null
            mapInput.isEnabled = true
            difficultyInput.isEnabled = true
            modeInput.isEnabled = true
            sessionButton.text = "Start session"
            completionButton.isEnabled = false
            statusText.text = "Session ended. Your saved progress is retained."
        }
    }

    private fun recordCompletion() {
        if (!sessionActive) return
        val key = activeSessionKey ?: return
        try {
            ledger.observe(
            MapProgressRecord(
                key = key,
                state = MapProgressState.COMPLETED,
                completionMarks = emptySet(),
                confidence = EvidenceConfidence.CONFIRMED,
                observedAtEpochMillis = System.currentTimeMillis(),
                gameVersion = "user-entered",
                evidenceType = "manual-user-confirmation"
            )
            )
            statusText.text = "Completion saved locally for " + key.mapId + " · " + key.difficulty + " · " + key.mode + "."
            refreshProgress()
        } catch (error: IllegalStateException) {
            statusText.text = "Could not save progress safely. Existing local data was left untouched. " + (error.message ?: "")
        }
    }

    private fun currentKey() = MapProgressKey(
        mapId = mapInput.text.toString().trim(),
        difficulty = difficultyInput.text.toString().trim(),
        mode = modeInput.text.toString().trim()
    )

    private fun refreshProgress() {
        if (!::progressText.isInitialized) return
        val records = try { ledger.snapshot() } catch (error: IllegalStateException) {
            progressText.text = "Progress could not be read. Existing local data has not been overwritten."
            return
        }
        progressText.text = if (records.isEmpty()) {
            "No progress recorded yet."
        } else {
            records.joinToString("\n") {
                "✓ " + it.key.mapId + " · " + it.key.difficulty + " · " + it.key.mode
            }
        }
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

    private fun textField(hintText: String) = EditText(this).apply {
        hint = hintText
        textSize = 15f
        setSingleLine(true)
        inputType = InputType.TYPE_CLASS_TEXT or InputType.TYPE_TEXT_FLAG_CAP_SENTENCES
        setTextColor(0xFFFFFFFF.toInt())
        setHintTextColor(0xFF87939E.toInt())
        layoutParams = LinearLayout.LayoutParams(
            ViewGroup.LayoutParams.MATCH_PARENT,
            ViewGroup.LayoutParams.WRAP_CONTENT
        ).apply { topMargin = 6 }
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
}
