# QA Plan

## Unit tests
- Map/difficulty/mode identity matching.
- Progress-ledger merge behaviour.
- Confirmed completion is not downgraded by weaker or older observations.
- Corrupt local progress data is not silently overwritten.

## Android tests
- App installs and launches on Samsung Galaxy A15 5G.
- Start session requires map, difficulty and mode.
- Session can be ended and restarted.
- Completion cannot be recorded unless a session is active.
- Progress survives app process death and restart.
- Long map names and unusual characters remain readable.
- Empty and duplicate progress records behave safely.

## Privacy and permission checks
- No AccessibilityService is declared.
- No MediaProjection or overlay permission is requested.
- No BTD6 screen, account, files or memory are accessed.
- No game input is dispatched.
- No player progress is uploaded.

## Reporting
Record commit, build, device, Android version, expected and actual result, and pass/fail/blocked status. Never label an unexecuted test as passed.
