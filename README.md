# Monkey Pilot

An Android-first manual companion for Bloons TD 6 Netflix Edition.

**Target device:** Samsung Galaxy A15 5G. **Platform:** native Android/Kotlin.

## Activation

1. Open Monkey Pilot.
2. Enter the map, difficulty and mode you are about to play.
3. Tap **Start session**. This activates an in-app companion session only; it does not launch or control BTD6.
4. Play BTD6 normally.
5. Return to Monkey Pilot and tap **Mark this map / mode completed** when you have confirmed the result in-game.
6. Tap **End session**.

There is no background activation, auto-start, automatic tapping, screen reading or overlay.

## Current implementation

- Native Android app shell and explicit manual session start/end.
- Local map/difficulty/mode completion ledger.
- Manual completion confirmation with local persistence.
- GitHub Actions debug APK build and unit tests.

## Important compatibility and account notice

Ninja Kiwi's official support documentation confirms that BTD6 has an anti-cheat system and that accounts can be flagged for certain third-party programs and mods. Ninja Kiwi's published terms also prohibit unauthorised bots, autoplay and data capture. For that reason this project does not automate gameplay, capture the game screen, inspect game memory/files, or dispatch game inputs. Do not assume an accessibility bot or screenshot reader is safe merely because it does not modify game files. Obtain written permission from Ninja Kiwi before considering any integration that automates or captures gameplay.

## Privacy

Map progress entered by the player is stored locally using Android app preferences. No screenshots, account credentials or gameplay telemetry are collected or uploaded.

## Build

Use the repository's GitHub Actions workflow to build a debug APK. The latest verified CI run is linked from the Actions page.

## Disclaimer

Monkey Pilot is independent and is not affiliated with, endorsed by, or sponsored by Netflix or Ninja Kiwi. Bloons TD 6 and related marks belong to their respective owners.
