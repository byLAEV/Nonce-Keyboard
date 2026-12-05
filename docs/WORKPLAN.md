# Development Workplan — Nonce Keyboard byLAEV

**Version:** 1.1  
**Owner and designer:** LAEV  
**Current phase:** Phase 1 — Independent keyboard  
**MetaMask:** Phase 2 only, after Phase 1 acceptance.

## Purpose and scope
Develop a minimal, auditable keyboard with a shared Kotlin core and separate platform adapters. Phase 1 includes conventional QWERTY, numeric row, additional configurable row, Spanish characters, Nonce layouts, movable space key with stable space action, local settings, Android IME, Linux desktop implementation, compatibility testing and release documentation. Phase 1 excludes MetaMask, wallet signing, Web3, private-key/seed-phrase handling and signature-based input-session authorization.

## Stage 0 — Confirm scope and rules
**Status: Approved.** The approved requirements are in docs/KEYBOARD_SPEC.md. Deliverable: approved keyboard behavior and layout rules.

## Stage 1 — Repository/build foundation
**Scope clarification:** Stage 1 means only the minimal repository/build foundation tracked by Issue #2. It does not include Android or Linux application modules; those are separate later stages.

Tasks: independent repository; Kotlin/Gradle structure; platform-neutral core; Java 17 and unit tests; committed Gradle Wrapper; GitHub Actions and ignore rules.

**Verified completion:** root Gradle Kotlin DSL, core module, Java 17 test setup, Gradle 8.10.2 Wrapper and CI merged through PR #4. Synchronized merge workflow passed in Actions run #37: https://github.com/byLAEV/Nonce-Keyboard/actions/runs/47467628452

## Stage 2 — Keyboard data model
**Status: Complete and merged.** Implemented through PR #6 and merged to `main` as commit `5c15aadacfd2f51519a1e7960bae67ebe7a6d9b5df63ccc70c9fc45afdac40c4`. Both PR checks and the post-merge workflow #44 passed: https://github.com/byLAEV/Nonce-Keyboard/actions/runs/47540244528

Tasks: stable key IDs; labels and logical actions; character variants/modifiers; row identity/kind/ordered placement; versioned layouts; validation invariants; normal and Nonce examples; implement shared core model and unit tests.

Deliverables: docs/KEYBOARD_DATA_MODEL.md, platform-neutral Kotlin model and automated tests.

Acceptance verified in the merged implementation: stable ID/action independent of placement; unique key/row IDs and placements; valid references; Space, Backspace and Enter exactly once; Numeric row contains digits 0–9 exactly once and rejects non-digit keys; Space is in an Alphabetic row; platform-neutral model; automated valid/invalid layout tests. CI evidence: PR #6 and post-merge run #44.

## Stage 3 — Nonce layout engine
**Status: Implementation in progress on `stage-3/nonce-layout-engine`; not merged.**

Initial Phase 1 policy: numeric row (0–9) fixed; additional row contains the twelve frequent-use symbols `? : _ - / ~ = % # + ( )` and remains fixed; only alphabetic letter keys are shuffled; Space has an independent fixed/movable-within-alphabetic-row policy; generation occurs on entering Nonce or explicit manual regeneration; layout remains stable during the active input session.

Implemented in the Stage 3 branch: conventional and Nonce reference fixtures; invalid fixtures; platform-neutral generation configuration; injectable bounded-random interface; JVM `SecureRandom` production source; constrained Fisher–Yates letter permutation; validation before returning a generated layout; seeded test-only random source; integrity and statistical tests. Corrective review: Space is located by `KeyAction.Space`, not a fixed ID; bounded random output is range-checked; tests cover both cases. `allowManualRegeneration` is a UI/platform policy flag only—the core generator does not enforce lifecycle or manual-trigger permission. Corrective review items completed: documentation distinguishes Space's logical control action from its visual placement in the alphabetic row; generator rejects a `NONCE` layout as a source when generation is enabled; regression test covers repeated generation. Verification: PR CI run #75 passed both Kotlin core tests and documentation/SHA-256 checkout checks. Remaining gate: independent technical code review and approval recorded in GitHub before merge.

## Stage 4 — Minimal keyboard UI
Render numeric, additional, alphabetic and control rows. Bind UI elements to logical IDs and share components across normal/Nonce modes.

## Stage 5 — Local configuration
Implement Nonce on/off, normal reset, local persistence and safe defaults. Never store typed text.

## Stage 6 — Android implementation
Implement Android IME service, lifecycle, text insertion and shared-core integration. Test with multiple applications.

## Stage 7 — Linux implementation
Select a minimal desktop UI/input backend. Evaluate X11 and Wayland separately and document unsupported environments.

## Stage 8 — Termux/LinDesk compatibility
Test exact graphical session, rendering, permissions, focus and key behavior in each target environment.

## Stage 9 — Phase 1 testing and review
Test layouts, key actions, Space movement, settings, lifecycle, privacy, logging, dependencies and licenses. Fix critical/high-severity defects. Deliver a test report.

## Stage 10 — Phase 1 release
Prepare reproducible build/install instructions, Android/Linux packages, known limitations and release tag.

## Stage 11 — Phase 2 planning gate
Only after formal Phase 1 acceptance, plan optional MetaMask/provider integration, challenge format, domain separation, verification, start/exit authorization and threat model. No Phase 2 code before a separately approved plan.

## Definition of Done
A stage is complete only when its deliverable is committed, acceptance criteria are verified, automated/manual tests are recorded, documentation is updated and a GitHub issue/PR provides evidence. A passing workflow proves only the checks it executes.

## GitHub workflow
Use a focused issue and branch, implement only its scope, run tests, open a PR, review CI/code, merge after checks pass and update docs/PROJECT_STATUS.md.

## Technical principles
Stable key identity is independent of visual position; labels and actions are separate; layouts are validated before display; security-relevant randomness uses the platform CSPRNG; layout rearrangement alone does not prevent keylogging; platform adapters stay outside the shared model; Termux/LinDesk compatibility must be demonstrated; MetaMask remains outside Phase 1.
