# Monkey Pilot

An Android-first project for an accessibility-based autonomous assistant for Bloons TD 6 Netflix Edition.

**Target device:** Samsung Galaxy A15 5G. **Platform:** native Android/Kotlin. **Constraints:** no root, no game-file modification, local gameplay processing and explicit Android permissions.

## Status
Repository foundation stage. The first milestone is a safe Android app shell, followed by screen-capture and touch-control prototypes. Autonomous gameplay, map coverage and strategy execution are not implemented yet.

## Goals
- Floating user-controlled overlay with emergency stop.
- User-consented screen capture through Android MediaProjection.
- Touch automation through an explicitly enabled AccessibilityService.
- Local game-state recognition and deterministic strategy decisions.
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
Open in Android Studio or use the repository's GitHub Actions workflow to build a debug APK. The Android project scaffold is being established.

## Disclaimer
Monkey Pilot is independent and is not affiliated with, endorsed by, or sponsored by Netflix or Ninja Kiwi. Bloons TD 6 and related marks belong to their respective owners.
