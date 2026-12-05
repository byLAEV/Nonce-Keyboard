# Development Workplan — Nonce Keyboard byLAEV

**Document version:** 1.0  
**Language:** English  
**Owner and designer:** LAEV  
**Current phase:** Phase 1 — Independent keyboard  
**MetaMask:** Out of scope for Phase 1; planned only for Phase 2 after Phase 1 acceptance.

## 1. Purpose

This workplan defines the coding sequence, deliverables, verification steps and release gates for the Nonce Keyboard byLAEV project.

The project must be developed in small, reviewable steps. Do not begin a later stage until its required output exists and its acceptance criteria have been checked.

## 2. Scope boundary

### Phase 1 — Independent keyboard

Build and validate the keyboard without MetaMask or wallet dependencies.

Phase 1 includes:
- Conventional QWERTY keyboard.
- Numeric row.
- Additional configurable horizontal row.
- Spanish characters, including Ñ and accented characters.
- Uppercase/lowercase, punctuation and symbols.
- Space, backspace and Enter.
- Nonce-based layout selection and reordering.
- Configurable placement of the space key within approved layout positions.
- Stable key actions regardless of visual position.
- Local settings.
- Android IME implementation.
- Linux desktop keyboard implementation.
- Compatibility investigation for Termux and LinDesk.
- Automated and manual tests.
- Documentation and first independent release.

Phase 1 excludes:
- MetaMask connection.
- Wallet connection or signing.
- Web3 libraries.
- Signature-based input-session authorization.
- Private-key or seed-phrase handling.

### Phase 2 — MetaMask integration (future)

Phase 2 may start only after Phase 1 is accepted. It will have its own implementation plan and acceptance gate.

Potential scope:
- Supported MetaMask/provider integration.
- Fresh, domain-separated authorization challenges.
- Separate start-input and exit-input authorization.
- Explicit approval and rejection.
- Application-side signature verification.
- Replay, expiry and session-binding tests.

A wallet signature must not be described as a source of secret entropy. It authorizes a specific request; it does not sign every character or automatically submit the entered text.

## 3. Development stages

### Stage 0 — Confirm scope and rules

**Tasks**
1. Approve the conventional keyboard layout.
2. Define the numeric row and additional row.
3. Define the key set and logical actions.
4. Define which keys may move under Nonce.
5. Define how the space key may be repositioned.
6. Define when a new layout is selected.
7. Define how the active layout remains stable during a typing session.
8. Define the reset-to-normal behavior.

**Deliverable:** approved keyboard behavior and layout rules.

**Acceptance**
- Every required key and action is specified.
- No Phase 2 wallet feature is required for ordinary keyboard operation.

### Stage 1 — Repository and build foundation

**Tasks**
1. Keep this repository independent from external keyboard repositories.
2. Select and document the Kotlin/Gradle project layout.
3. Create the shared core module.
4. Create the Android application module.
5. Create the Linux desktop module.
6. Add a Gradle wrapper.
7. Add unit-test configuration.
8. Add GitHub Actions checks.

**Deliverable:** minimal project skeleton that builds.

**Acceptance**
- The shared core can be tested.
- Android and Linux modules compile when their source is added.
- No external keyboard repository is copied into this repository.

### Stage 2 — Keyboard data model

**Tasks**
1. Define a stable key identifier.
2. Define displayed character or label.
3. Define key action.
4. Define row and position.
5. Define modifiers and character variants.
6. Define the versioned layout model.
7. Define validation rules.

**Deliverable:** platform-neutral key and layout models.

**Acceptance**
- A key's action remains the same when its position changes.
- Invalid layouts are rejected.
- Required keys cannot be duplicated or omitted.

### Stage 3 — Nonce layout engine

**Tasks**
1. Implement the conventional layout as the reference configuration.
2. Implement layout selection.
3. Implement secure local randomness using the platform CSPRNG where randomness is required.
4. Implement letter reordering.
5. Implement permitted character/symbol combinations.
6. Implement additional-row configurations.
7. Implement permitted space-key repositioning.
8. Validate the generated layout.
9. Add deterministic test vectors for repeatable tests.
10. Keep the active layout stable during typing.

**Deliverable:** tested Nonce layout engine.

**Acceptance**
- All required keys remain present.
- No logical action is lost.
- Reordering does not cause duplicate or missing characters.
- The same test input produces the expected layout in deterministic tests.

### Stage 4 — Minimal keyboard UI

**Tasks**
1. Render the numeric row.
2. Render the additional row.
3. Render alphabetic rows.
4. Render space, backspace and Enter.
5. Render shift and symbol controls.
6. Bind UI keys to logical key identifiers.
7. Display conventional and Nonce layouts using the same UI components.

**Deliverable:** keyboard UI prototype.

**Acceptance**
- UI rendering is separate from layout-generation logic.
- Each key triggers its assigned action.
- The layout remains readable and usable.

### Stage 5 — Local configuration

**Tasks**
1. Add a Nonce on/off setting.
2. Add conventional-layout reset.
3. Store configuration locally.
4. Restore configuration after restart.
5. Validate stored configuration before use.
6. Provide safe defaults for missing or invalid settings.

**Deliverable:** working local settings.

**Acceptance**
- Settings work offline.
- Invalid settings fall back safely.
- No typed text is stored as a configuration value.

### Stage 6 — Android implementation

**Tasks**
1. Implement Android IME service.
2. Register the input method.
3. Connect the keyboard UI.
4. Implement text insertion.
5. Implement backspace, space and Enter.
6. Implement shift and symbol switching.
7. Connect the shared Nonce engine.
8. Test focus changes and IME lifecycle.
9. Test with multiple applications.

**Deliverable:** Android keyboard prototype.

**Acceptance**
- It can be enabled as an Android input method.
- It can type into supported fields.
- Core key actions and Nonce layouts work.
- The keyboard does not require MetaMask.

### Stage 7 — Linux implementation

**Tasks**
1. Select a minimal desktop UI framework.
2. Implement the virtual-keyboard window.
3. Connect the shared key/layout models.
4. Implement text insertion for the selected input backend.
5. Implement key actions and Nonce mode.
6. Test the selected desktop environment.
7. Evaluate X11 and Wayland separately.
8. Document limitations.

**Deliverable:** Linux keyboard prototype and environment report.

**Acceptance**
- It works in the declared test environment.
- Unsupported input backends are documented, not claimed as supported.

### Stage 8 — Termux and LinDesk compatibility

**Tasks**
1. Identify the available graphical session.
2. Install and run the Linux application.
3. Verify keyboard rendering.
4. Verify input permissions and focus behavior.
5. Test Nonce and key actions.
6. Record compatibility results for each environment.

**Deliverable:** Termux/LinDesk compatibility report.

**Acceptance**
- Compatibility is demonstrated in the exact environment tested.
- Unsupported configurations are clearly listed.

### Stage 9 — Phase 1 testing and review

**Tasks**
1. Test conventional and Nonce layouts.
2. Test numeric and additional rows.
3. Test space-key movement.
4. Test all key actions.
5. Test repeated layout changes.
6. Test restart and configuration recovery.
7. Test input interruption and focus loss.
8. Review data retention and logging.
9. Review dependencies and licenses.
10. Fix critical and high-severity defects.

**Deliverable:** Phase 1 test report.

**Acceptance**
- No known critical defect remains.
- All Phase 1 acceptance criteria pass.
- Android and Linux behavior is documented.

### Stage 10 — Phase 1 release

**Tasks**
1. Prepare installation instructions.
2. Prepare configuration instructions.
3. Document known limitations.
4. Verify reproducible build steps.
5. Prepare Android package.
6. Prepare Linux package.
7. Tag the release.
8. Publish the independent keyboard version.

**Deliverable:** first stable independent release.

**Acceptance**
- Installation and basic usage instructions are complete.
- Release artifacts match the documented source version.
- Phase 1 is formally marked accepted.

### Stage 11 — Phase 2 planning gate (not implementation)

**Tasks**
1. Review Phase 1 test report.
2. Define MetaMask/provider interface requirements.
3. Define challenge format and domain separation.
4. Define application-side verification responsibilities.
5. Define start/exit authorization state machine.
6. Define security and privacy threat model.
7. Approve a separate Phase 2 workplan.

**Deliverable:** approved MetaMask integration plan.

**Acceptance**
- Phase 1 is accepted.
- Phase 2 scope and security responsibilities are reviewed.
- No MetaMask code is added before this gate.

## 4. Definition of Done for a stage

A stage is complete only when:
- Its deliverable is committed to the repository.
- Its acceptance criteria are checked.
- Relevant automated tests pass.
- Manual tests are recorded when required.
- Documentation is updated.
- A GitHub issue or pull request records the work and review.

## 5. GitHub workflow

Recommended process:

1. Create or select a GitHub issue for the stage.
2. Create a focused branch.
3. Implement only the issue's scope.
4. Run local tests.
5. Open a pull request.
6. Allow GitHub Actions checks to run.
7. Review the code and test evidence.
8. Merge only after required checks pass.
9. Update `docs/PROJECT_STATUS.md`.

Do not mark a stage complete merely because a workflow passed. Workflow success validates the checks that exist; it does not prove the entire keyboard is secure or complete.

## 6. Progress tracker

Use `docs/PROJECT_STATUS.md` as the current progress summary. Keep detailed task history in GitHub issues and pull requests.

## 7. Technical and security notes

- Nonce, configuration selector and keyboard layout are separate concepts.
- Use cryptographically secure randomness for security-relevant fresh values.
- Layout changes alone do not prevent keylogging, screen capture or compromised operating systems.
- The keyboard must not unnecessarily log or transmit typed text.
- Android and Linux may require different input adapters.
- Termux and LinDesk support must be tested, not assumed.
- MetaMask is excluded from Phase 1.

**Project direction:** build a simple, independently functioning keyboard first; integrate wallet-based authorization only after the keyboard is validated.
