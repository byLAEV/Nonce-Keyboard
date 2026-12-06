# Project Status — Nonce Keyboard byLAEV

**Last updated:** 2026-12-06 (after PR #9 merge; post-merge CI run #83 was still running at the time of review)  
**Current phase:** Phase 1 — Independent keyboard  
**Specification:** Stage 0 approved by LAEV  
**MetaMask:** Deferred to Phase 2 after Phase 1 acceptance.

## Current state
- Stage 0: Approved — Issue #1; see docs/KEYBOARD_SPEC.md.
- Stage 1: Minimal repository/build foundation complete — PR #4.
- Stage 2: Keyboard data model complete and merged — PR #6; post-merge CI run #44 passed.
- Stage 3: Nonce layout engine implemented on PR #8 branch; branch is synchronized with current main pending verification. CI run #75 passed on an earlier head; current-head CI and independent technical review remain required before merge.
- Stages 4–5: UI and local configuration not started.
- Stages 6–8: Android, Linux and Termux/LinDesk implementation/testing not started.
- Stages 9–10: Phase 1 verification and release not started.
- Stage 11: Phase 2 planning gated by formal Phase 1 acceptance.
- Stage 12: Language catalogue and downloadable language packs specified in merged PR #9; implementation not started.
- Stage 13: Open-source security/licensing policy and one-time institutional commercial model specified in merged PR #9; final license selection, legal review and implementation not completed.

## Stage 0 — Approved
Approved scope includes normal QWERTY, digits 0–9, separate additional row, Spanish characters including Ñ and accented vowels, stable key identity/action, Nonce reordering, Space rotation within allowed alphabetic positions, session stability and local Nonce on/off/reset. Exact Nonce algorithm, eligible-key policy and generation/session mechanics are Stage 3 work.

## Stage 1 — Repository/build foundation complete
This status covers only the minimal foundation defined by Stage 1. It does not mean Android/Linux modules or keyboard behavior exist.
- [x] Root Gradle Kotlin DSL.
- [x] Platform-neutral core module.
- [x] Java 17 and Kotlin unit-test configuration.
- [x] Gradle 8.10.2 Wrapper committed.
- [x] GitHub Actions documentation and Kotlin test jobs.
- [x] SHA-256 object-format verification.
- [x] Merged through PR #4.
- [x] Synchronized merge workflow passed: https://github.com/byLAEV/Nonce-Keyboard/actions/runs/47467628452.

## Stage 2 — Keyboard data model complete
- [x] Technical model specification in docs/KEYBOARD_DATA_MODEL.md.
- [x] Platform-neutral key/action/row/layout model.
- [x] Structural validator and automated tests merged to `main`.
- [x] Numeric row requires digits 0–9 exactly once and rejects non-digit keys.
- [x] PR #6 merged as `5c15aadacfd2f51519a1e7960bae67ebe7a6d9b5df63ccc70c9fc45afdac40c4`.
- [x] Post-merge GitHub Actions run #44 passed both jobs: https://github.com/byLAEV/Nonce-Keyboard/actions/runs/47540244528.
**Status: Complete.**

## Stage 3 — Nonce layout engine
**Status: Implemented on PR #8 branch; merge gates remain open.**
The branch contains fixtures, platform-neutral configuration, injectable bounded randomness, production SecureRandom source, deterministic test source, constrained Fisher–Yates permutation, fixed/movable Space policy, validation, integrity tests and approximate distribution tests.
- [x] CI run #75 passed Kotlin core tests and documentation/SHA-256 checks.
- [x] Later PR branch commits and documentation updates are present; current-head CI must be confirmed before merge.
- [x] Assisted code review recorded as a COMMENT on PR #8; it is explicitly not an independent approval.
- [ ] Independent technical review recorded in GitHub.
- [ ] Confirm current-head PR checks are green.
- [ ] Confirm caller/UI session lifecycle and manual regeneration policy at the integration stage.
The current approved layout model has one alphabetic row. The generator's one-row precondition is consistent with that model; it is not treated as a defect without an approved multi-row requirement.
PR: https://github.com/byLAEV/Nonce-Keyboard/pull/8

## PR #9 — Language and licensing workplan
**Status: Merged to main.**
Commit: `8b155656323a81582166f59c08ee31965b6e1e12127c5107f6d0e39908b0e2de`.
- [x] Stage 12 language catalogue and signed/downloadable data-only language pack requirements recorded.
- [x] Stage 13 open-source licensing/security boundary and one-time institutional commercial edition requirements recorded.
- [x] No-support/no-SLA/no-continuity default for the one-time institutional license documented.
- [ ] Actual language catalogue and pack implementation.
- [ ] Final open-source license selection and dependency compatibility review.
- [ ] Commercial license agreement and legal review.
Post-merge CI run #83: documentation/SHA-256 job passed; Kotlin core tests were still running when this status was written. Run: https://github.com/byLAEV/Nonce-Keyboard/actions/runs/47586702437.

## Stage 3 — Nonce layout engine (in progress)
- [x] Conventional, Nonce and invalid-layout fixtures.
- [x] Platform-neutral generation configuration and Space policy.
- [x] Injectable bounded-random interface; production JVM `SecureRandom` source.
- [x] Constrained Fisher–Yates shuffle for alphabetic letters.
- [x] Space located by `KeyAction.Space`, preserving key ID/action.
- [x] Source and generated-layout validation; reject NONCE input when generation is enabled.
- [x] Deterministic seeded source for tests only.
- [x] Integrity, reproducibility and approximate distribution tests.
- [x] Assisted review comment recorded; it is not independent approval.
- [ ] Fresh CI on synchronized branch HEAD.
- [ ] Independent technical review and approval recorded in GitHub.
- [ ] UI caller verifies input-session lifecycle and manual-regeneration policy.
- [ ] Stage 3 merged to main.
**Status: In progress.** The one-alphabetic-row requirement matches the approved current QWERTY model; it is not a defect by itself.
PR: https://github.com/byLAEV/Nonce-Keyboard/pull/8

## Stages 4–11
- Stage 4: Minimal keyboard UI — not started.
- Stage 5: Local configuration — not started.
- Stage 6: Android IME — not started.
- Stage 7: Linux implementation — not started.
- Stage 8: Termux/LinDesk compatibility — not started.
- Stage 9: Phase 1 testing and review — not started.
- Stage 10: Phase 1 release — not started.
- Stage 11: Phase 2 planning remains gated by formal Phase 1 acceptance.

## Progress rules
A stage is complete only when its deliverable exists and acceptance checks pass. CI proves only the checks it executes. Do not claim Android/Linux compatibility before testing. Do not add MetaMask or wallet dependencies to Phase 1.

## Phase 1 acceptance
- [ ] Conventional keyboard UI and text entry.
- [ ] Numeric and additional rows work.
- [ ] Spanish characters and variants work.
- [ ] Nonce engine passes tests and review gates.
- [ ] Space movement preserves its action.
- [ ] Local configuration persists safely.
- [ ] Android IME works in tested applications.
- [ ] Linux implementation works in declared environment.
- [ ] Termux/LinDesk results documented.
- [ ] Privacy/security review completed.
- [ ] Release artifacts and documentation prepared.
