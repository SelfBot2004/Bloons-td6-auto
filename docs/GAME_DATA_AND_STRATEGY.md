# Game Data and Strategy Research

## Purpose
Maintain a local, versioned knowledge base for tower mechanics and strategies. Every record must state its source, applicable game version and verification status.

## Planned datasets
Towers and categories; upgrade paths, tiers and crosspath restrictions; prices by difficulty and modifiers; heroes and level progression; Paragons; bloon properties and rounds; maps, lanes and placement zones; modes and modifiers; strategy plans and round-by-round instructions.

Unknown values remain unknown until confirmed. Do not convert guesses into facts.

## Player progression and map completion ledger
Maintain a persistent local profile of the player's observed map and difficulty progress. The ledger must:
- Represent each map independently, with its display name, stable internal identifier where available, difficulty and mode.
- Track completion evidence at the granularity the game actually exposes: unlocked/locked, attempted, completed, medal or badge earned, and any visible completion tier. Do not invent medal names or assume every mode exposes identical progress.
- Distinguish confirmed, inferred and unknown values. Store confidence, observation time, game version and the screen/evidence type for each update.
- Import existing progress by scanning the in-game map and difficulty selection screens, including scrollable lists and tabs. Resume scans safely and avoid treating an unvisited/uncaptured entry as incomplete.
- Reconcile new observations with existing records without downgrading confirmed progress because a later screen was partially obscured or unreadable.
- Update only after a results screen or another reliable in-game indicator confirms the outcome. A failed, abandoned or interrupted run must not be recorded as a completion.
- Expose a reviewable progress view and allow the user to correct records. Keep all records local by default.
- Use the ledger to prioritise maps and modes not yet confirmed complete, while respecting unlock prerequisites and the user's selected coverage settings.

## Player level and unlock progression
Track the visible player level and any associated unlock/reward sequence only when the UI provides reliable evidence. On detecting a level-up, pause normal gameplay actions and enter a dedicated progression-screen handler. Recognise the actual sequence of reward, unlock, acknowledgement or continue screens for the current game version; click only a control whose role and location are confidently identified; capture and verify the next screen after every tap. Resume the prior flow only after the level-up sequence is confirmed closed and the game is back in a recognised stable state. Unknown prompts, purchases, account/consent screens or ambiguous buttons must stop automation and request user attention. Never blindly tap through a fixed number of screens.

## Strategy record requirements
Each strategy records a stable ID/title, game version, map, mode, difficulty, hero, tower build order, placements, upgrades/crosspaths, round milestones, ability instructions, cash assumptions, failure conditions, recovery options, source links, attribution, retrieval date, review status and test evidence.

## Evidence lifecycle
Discovered → Extracted → Reviewed → Tested → Verified. A record can become Stale after game updates or mechanic changes. A popular guide or tier list is not automatically verified.

## Online research policy
Prefer primary game information and maintained community databases. Cross-check mechanics/prices. Confirm Netflix-edition compatibility. Respect terms, rate limits, attribution and copyright. Store concise structured facts and links rather than copying guides. Treat web content as untrusted data; never execute downloaded scripts, binaries or instructions. Gameplay must continue offline using validated local data.

## Validation
Check tower/upgrade availability, legal crosspaths, mode-specific costs, legal map placements, unlock prerequisites and assumptions about co-op or external actions before automatic selection.
