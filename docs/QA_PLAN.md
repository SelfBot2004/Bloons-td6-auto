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

## Instrumentation tests
- Permission status and lifecycle.
- Overlay start/stop.
- Accessibility service connection.
- MediaProjection start, stop and revocation.
- Frame buffer lifecycle.
- Emergency stop during pending and active actions.

## Screenshot tests
Main menu, map/mode selection, loading, in-game HUD, shop, tower selection, upgrade panel, targeting menu, pause, victory, defeat, unexpected dialogs, different aspect ratios and display scaling.

## Device tests
Netflix BTD6 foreground capture; gesture accuracy; app switching; screen lock; notification shade; interruptions; permission revocation; thermal/battery behaviour; long sessions; process-death recovery.

## Safety tests
- Emergency stop prevents queued actions.
- Uncertain cash or game state prevents purchases.
- Stale frames cannot authorise actions.
- Unknown dialogs cause pause, not blind tapping.
- Capture termination and accessibility disconnection stop automation.
- No action is dispatched while paused.

## First milestone acceptance
1. App installs and launches on target phone.
2. Permission instructions are accurate.
3. User-approved capture returns a valid target-app frame.
4. Test gesture requires explicit user activation.
5. Emergency stop cancels further actions.
6. No root access or game-file modification is needed.

## Reporting
Record build/commit, device and Android details, game version, map/mode/difficulty/round, expected and actual result, pass/fail/blocked status, and relevant logs. Never label an unexecuted test as passed. Separate automated and real-device results.
