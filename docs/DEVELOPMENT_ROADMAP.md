# Development Roadmap

Status lifecycle: PLANNED → IN DEVELOPMENT → IMPLEMENTED → AUTOMATED TESTED → DEVICE TESTED → RELEASED. Code existing is not proof of completion.

## Phase 0 — Repository foundation
- [x] Establish documentation and constraints.
- [ ] Add Android Gradle project and app shell.
- [ ] Add CI debug build and reproducible APK artifact.

## Phase 1 — Android foundation
- [ ] Native Kotlin app launches on Android.
- [ ] Setup screen explains permissions.
- [ ] Overlay permission can be requested through Android Settings.
- [ ] Accessibility service is declared and user-enabled in Settings.
- [ ] MediaProjection consent flow handles revocation.
- [ ] Emergency stop state is global and tested.
- [ ] Diagnostics show permission/service status.

## Phase 2 — Capture and input prototypes
- [ ] Capture a still frame after explicit consent.
- [ ] Validate frame dimensions, orientation and freshness.
- [ ] Bound frame lifecycle and release buffers.
- [ ] Dispatch a test gesture only after explicit user activation.
- [ ] Verify cancellation and emergency-stop behaviour.
- [ ] Test against Netflix BTD6 on the target phone.

## Phase 3 — Visual recognition
- [ ] Detect game versus menu/system screen.
- [ ] Detect UI regions and orientation.
- [ ] Read round, cash and lives with confidence scores.
- [ ] Detect shop, tower selection and upgrade panels.
- [ ] Calibrate game coordinates and map viewport.
- [ ] Build a labelled screenshot test corpus.

## Phase 4 — First bounded gameplay loop
- [ ] Recognise one supported map and standard mode.
- [ ] Identify a small validated tower subset.
- [ ] Place one tower and verify placement.
- [ ] Purchase one validated upgrade and verify state.
- [ ] Start a round only when state is certain.
- [ ] Complete and verify a basic match.

## Phase 5 — Game data and strategy
- [ ] Versioned tower, upgrade, hero and round schemas.
- [ ] Costs, crosspath constraints, targeting and abilities.
- [ ] Map geometry and placement constraints.
- [ ] Import public strategy references with attribution and review status.
- [ ] Validate strategies against the exact Netflix game version.
- [ ] Add deterministic decisions and recovery logic.

## Phase 6 — Player progression and completion tracking
- [ ] Discover existing map/difficulty progress from in-game selection screens.
- [ ] Scan scrollable lists and tabs without treating unseen entries as incomplete.
- [ ] Persist a local per-map/per-difficulty completion ledger with confidence and evidence.
- [ ] Detect and confirm completion from reliable victory/results indicators.
- [ ] Provide a readable progress summary and manual correction path.
- [ ] Detect player level changes and pause ordinary automation.
- [ ] Handle each recognised level-up/reward/unlock screen one tap at a time.
- [ ] Verify every screen transition and resume only after returning to a stable game screen.
- [ ] Halt on unknown prompts, purchases, account/consent screens or ambiguous controls.

## Phase 7 — Coverage expansion
- [ ] Beginner, Intermediate, Advanced and Expert maps.
- [ ] Standard difficulties and alternate rules.
- [ ] CHIMPS, Half Cash, Alternate Bloons Rounds and other modes.
- [ ] Freeplay and late-game performance.
- [ ] Bosses, Odysseys and challenge adapters.
- [ ] Research co-op separately; do not claim support until proven.

## Phase 8 — Learning and optimisation
- [ ] Record structured session outcomes.
- [ ] Analyse leaks and losses where visually observable.
- [ ] Compare strategy variants using repeatable tests.
- [ ] Optimise frame rate, CPU, memory, battery and thermals.
- [ ] Keep gameplay functional offline.

## Phase 9 — Release readiness
- [ ] Automated unit and instrumentation tests pass.
- [ ] Galaxy A15 device tests pass.
- [ ] Permission revocation and interruption tests pass.
- [ ] Long-session stability test passes.
- [ ] Privacy disclosures and documentation complete.
- [ ] Debug/release builds reproducible; APK installation verified.

## Release gate
Do not claim full autonomy or full coverage until a documented test matrix demonstrates successful completion for each claimed map, mode and game version.
