# Development Roadmap

Status lifecycle: PLANNED → IN DEVELOPMENT → IMPLEMENTED → AUTOMATED TESTED → DEVICE TESTED → RELEASED.

## Phase 0 — Repository and build foundation
- [x] Kotlin Android project and app shell.
- [x] GitHub Actions debug build and unit-test workflow.
- [x] Local progress ledger and merge tests.

## Phase 1 — Manual companion activation
- [x] Explicit in-app Start session and End session.
- [x] Manual map, difficulty and mode entry.
- [x] Explicit manual completion confirmation.
- [x] Local progress persistence.
- [x] No special Android permissions required.
- [ ] Install and test on the Galaxy A15 5G.

## Phase 2 — Strategy companion
- [ ] Versioned map catalogue for the Netflix game version.
- [ ] Search and filter maps by category and difficulty.
- [ ] Curated tower, hero, upgrade and round reference data.
- [ ] Strategy pages with source attribution and version compatibility.
- [ ] Offline strategy access.
- [ ] User-entered notes and favourites.

## Phase 3 — Progress quality
- [ ] Editable completion records and correction history.
- [ ] Import/export progress backup initiated by the user.
- [ ] Clear distinction between completed, attempted, unlocked and unknown.
- [ ] Coverage summary across the manually catalogued maps and modes.

## Account and permission boundary
No autoplay, automatic taps, MediaProjection capture, game-screen OCR, memory/file inspection, network interception or BTD6 overlay is planned. Ninja Kiwi's official anti-cheat guidance and published terms identify unauthorised bots, autoplay and data capture as account risks. Any future integration requires written permission first.

## Release gate
Do not claim a feature is implemented until code exists, automated tests pass and target-device behaviour is verified.
