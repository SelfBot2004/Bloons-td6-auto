# QA Plan

## Test environment
Primary device: Samsung Galaxy A15 5G (SM-A156U1/DS), 4 GB RAM. Target game: official Netflix edition installed directly on the phone. Record Android version, game version, resolution, display scaling, orientation and app build for every device test.

## Unit tests
- Game-state parsing and validation.
- OCR normalisation and confidence thresholds.
- Coordinate transforms and viewport calibration.
- Upgrade/crosspath legality.
- Strategy preconditions and decision ordering.
- Action cancellation and state transitions.
- Versioned data loading and migration.
- Map/difficulty identity matching and progress-ledger reconciliation.
- Completion evidence classification: confirmed, inferred and unknown.
- Level-up screen state machine and allowed-button classification.

## Instrumentation tests
- Permission status and lifecycle.
- Overlay start/stop.
- Accessibility service connection.
- MediaProjection start, stop and revocation.
- Frame buffer lifecycle.
- Emergency stop during pending and active actions.
- Progress ledger persistence across process death and app restart.
- Level-up handler pause, tap, recapture, transition verification and safe exit.

## Screenshot tests
Main menu, map/mode selection, scrollable map lists, map details, difficulty selection, locked/unlocked states, completion medals/badges, loading, in-game HUD, shop, tower selection, upgrade panel, targeting menu, pause, victory, defeat, level-up notification, each observed reward/unlock screen, unexpected dialogs, different aspect ratios and display scaling.

## Device tests
Netflix BTD6 foreground capture; gesture accuracy; app switching; screen lock; notification shade; interruptions; permission revocation; thermal/battery behaviour; long sessions; process-death recovery. Verify map-list scanning across all tabs and scroll positions without skipping or duplicating entries. Verify the level-up flow on-device for each distinct screen sequence encountered in the tested game version.

## Safety tests
- Emergency stop prevents queued actions.
- Uncertain cash or game state prevents purchases.
- Stale frames cannot authorise actions.
- Unknown dialogs cause pause, not blind tapping.
- Capture termination and accessibility disconnection stop automation.
- No action is dispatched while paused.
- An unreadable map entry remains unknown, not marked incomplete.
- A partial map scan cannot overwrite unobserved entries.
- A loss, abandon or interrupted match cannot be recorded as a completion.
- Level-up actions require a recognised screen and a high-confidence safe control.
- Every level-up tap is followed by a fresh frame and verified transition.
- Unexpected purchase, consent, account or system prompts halt the sequence.
- Emergency stop works during level-up handling and prevents further taps.

## First milestone acceptance
1. App installs and launches on target phone.
2. Permission instructions are accurate.
3. User-approved capture returns a valid target-app frame.
4. Test gesture requires explicit user activation.
5. Emergency stop cancels further actions.
6. No root access or game-file modification is needed.

## Reporting
Record build/commit, device and Android details, game version, map/mode/difficulty/round, expected and actual result, pass/fail/blocked status, and relevant logs. Never label an unexecuted test as passed. Separate automated and real-device results.
