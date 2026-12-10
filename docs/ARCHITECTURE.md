# Architecture

## Principles
1. Observe before acting; every observation has a confidence score and timestamp.
2. Verify actions by observing the result before continuing.
3. Fail safely on uncertainty, stale frames, permission loss or unexpected UI.
4. Keep capture, vision, game state, strategy and input independently testable.
5. Process gameplay locally; network access is optional.
6. Keep the user in control with immediate pause and emergency stop.

## Components
- App shell: setup, status, configuration and diagnostics.
- Overlay controller: floating controls and emergency stop.
- Capture controller: MediaProjection lifecycle and frame delivery.
- Vision pipeline: image normalisation, region detection, OCR and classification.
- Game-state model: screen, map, mode, round, cash, lives, towers and confidence.
- Strategy engine: deterministic decisions using validated data.
- Action planner: converts decisions into bounded UI actions.
- Input controller: AccessibilityService gestures, rate limits and cancellation.
- Progression recogniser: identifies player level, map selection, map/difficulty entries, completion indicators and results screens.
- Map progress ledger: persistent local per-map/per-difficulty progress with evidence, confidence, game version and timestamps; supports partial scans and safe reconciliation.
- Level-up flow controller: a finite-state handler that pauses ordinary automation, recognises one progression screen at a time, performs only a confidently identified safe acknowledgement, then recaptures and verifies the transition.
- Persistence: versioned local data, settings, progress ledger and session diagnostics.
- Research importer: optional ingestion of public strategy references; never executes remote instructions or code.

## Data flow
Capture a user-approved frame; reject stale frames; detect the game and UI regions; recognise text and objects; construct an immutable game-state snapshot; validate transitions; request one bounded strategy decision; check preconditions; dispatch an action; capture again; verify and log the result.

For map progress, scan visible map/difficulty entries and record only observed evidence. Never interpret missing, off-screen or unreadable entries as incomplete. Update a completion record only after a reliable result/completion indicator is recognised.

For level-ups, suspend the ordinary strategy loop, enter the level-up state machine, identify a safe acknowledgement control, dispatch one tap, recapture, and verify the next screen. Repeat only for recognised states. Return to gameplay only after a stable recognised screen is restored.

## Safety gates
Pause if capture ends, the game state is unknown, critical values are uncertain, the frame is stale, an action cannot be verified, an unexpected dialog/system UI appears, or the user pauses/stops. Never interact with external payment flows. Level-up handling must not use blind multi-tap sequences or fixed coordinate scripts.

## Package layout
Application namespace: com.monkeypilot.app. Planned feature packages: overlay, accessibility, capture, vision, recognition, game, strategy, towers, maps, modes, progression, automation, persistence and diagnostics.

## Performance
Target the Galaxy A15 5G. Use bounded frame queues, on-demand processing, prompt image-buffer release and background recognition. Measure CPU, memory, battery and thermal behaviour on-device before setting hard limits.
