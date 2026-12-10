# Monkey Pilot

An Android-first project for an accessibility-based autonomous assistant for Bloons TD 6 Netflix Edition.

**Target device:** Samsung Galaxy A15 5G. **Platform:** native Android/Kotlin. **Constraints:** no root, no game-file modification, local gameplay processing and explicit Android permissions.

## Status
Early implementation stage. The native app shell now declares an opt-in AccessibilityService gesture bridge and a user-consented MediaProjection foreground capture service. Captured frames are currently discarded locally; no visual game recognition or automatic gameplay is active. A local map-progress ledger and a conservative level-up screen state machine are implemented as logic foundations, but they are not yet connected to screen recognition or tested on the target phone.

## Goals
- Floating user-controlled overlay with emergency stop (planned).
- User-consented screen capture through Android MediaProjection (initial service implemented; device verification pending).
- Bounded touch gesture bridge through an explicitly enabled AccessibilityService (no automatic taps yet).
- Local game-state recognition and deterministic strategy decisions (planned).\n- Evidence-based local map/difficulty completion ledger.\n- Level-up handling that requires a fresh recognised screen after every acknowledgement.
- Versioned tower, upgrade, hero, map, round and mode data.
- Offline-capable strategy library with optional online research.
- Repeatable tests and installable debug APKs through GitHub Actions.

## Constraints
No root access, game-file modification, permission bypass, DRM/anti-cheat circumvention or external payment automation. Full mode coverage is a target, not a claim of existing compatibility. Gameplay should work offline after strategy data is downloaded.

## Documentation
- docs/ARCHITECTURE.md
- docs/DEVELOPMENT_ROADMAP.md
- docs/QA_PLAN.md
- docs/GAME_DATA_AND_STRATEGY.md
- docs/ANDROID_PERMISSIONS.md

## Build
Open in Android Studio or use the repository's GitHub Actions workflow to build a debug APK. CI builds are triggered on repository updates; install and real-device capture verification are still pending.

## Disclaimer
Monkey Pilot is independent and is not affiliated with, endorsed by, or sponsored by Netflix or Ninja Kiwi. Bloons TD 6 and related marks belong to their respective owners.
