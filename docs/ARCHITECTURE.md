# Architecture

## Product scope

Monkey Pilot is a manual companion, not an autoplay bot. The app does not inspect, capture, overlay, modify or send input to Bloons TD 6.

## Components

- App shell: manual session setup, status and progress display.
- Session controller: explicit Start session and End session actions within Monkey Pilot.
- Manual progress ledger: local records keyed by map, difficulty and mode.
- Strategy library (planned): curated, versioned advice that the player reads and applies themselves.
- Data importer (planned): public strategy references with attribution and human review; no remote instructions or executable code.

## Activation flow

1. Player opens Monkey Pilot.
2. Player enters the map, difficulty and mode.
3. Player explicitly starts a companion session.
4. Player switches to BTD6 and plays normally.
5. Player returns and manually records a confirmed completion.
6. Player ends the companion session.

Starting a companion session does not start a background service or interact with BTD6.

## Persistence

Progress records are stored locally in app preferences. Each record is keyed by map, difficulty and mode. Only player-confirmed completions are currently written by the UI. Unknown or unobserved maps are not marked incomplete.

## Prohibited integration in this project

No MediaProjection screen capture, AccessibilityService game gestures, floating overlay over BTD6, game memory/file inspection, network interception, modified clients, autoplay or automatic level-up clicks. Ninja Kiwi's published anti-cheat guidance and terms make unauthorised automation and data capture a material account risk. Reconsider only after written authorisation from the rights holder.
