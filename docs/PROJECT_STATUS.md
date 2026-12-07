# Project Status — Nonce Keyboard byLAEV

**Last updated:** 2026-12-06 (Stage 4 Android minimal visual prototype prepared on branch; CI pending)  
**Current phase:** Phase 1 — Independent keyboard  
**Specification:** Stage 0 approved by LAEV  
**MetaMask:** Deferred to Phase 2 after Phase 1 acceptance.

## Current state
- Stage 0: Approved — Issue #1; see docs/KEYBOARD_SPEC.md.
- Stage 1: Minimal repository/build foundation complete — PR #4.
- Stage 2: Keyboard data model complete and merged — PR #6; post-merge CI run #44 passed.
- Stage 3: Nonce layout engine complete and merged to `main` through PR #8; current-head CI workflow #93 passed. Session lifecycle/manual regeneration remains a caller/UI integration responsibility and is scheduled for Stage 4/platform tests.
- Stage 4: In progress. PR #12 merged the platform-neutral session/presentation adapter and renderer contract; PR #13 merged the minimal visual approach. The actual native visual keyboard is not implemented yet.
- Stage 5: Local configuration not started.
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
**Status: Complete and merged to `main` through PR #8.** Merge commit: `2a092eb6f02661fa2f75e9cd389cf9a0b30bb862b6e6134aa7c635951a216da4`.
The branch contains fixtures, platform-neutral configuration, injectable bounded randomness, production SecureRandom source, deterministic test source, constrained Fisher–Yates permutation, fixed/movable Space policy, validation, integrity tests and approximate distribution tests.
- [x] Current-head CI workflow #93 passed before merge.
- [x] PR #8 merged to `main`.
- [ ] Verify caller/UI session lifecycle and manual regeneration policy during Stage 4 and platform integration.
- [ ] Third-party technical review deferred until installable application builds are available; not a Stage 3 merge gate.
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
Post-merge CI run #83 completed successfully for both jobs: https://github.com/byLAEV/Nonce-Keyboard/actions/runs/47586702437.

## Stage 4 — Minimal keyboard UI (in progress)
- [x] PR #12 merged: platform-neutral presentation/session adapter and visual render model.
- [x] PR #12 head CI workflow #98 passed before merge.
- [x] PR #13 merged: minimal UI approach; basic native widgets preferred, subject to approval; themes and heavy dependencies deferred.
- [x] Added `:app` Android prototype module on `stage-4/android-minimal-visual-prototype`, separate from `:core`.
- [x] Minimal native Activity/LinearLayout/Button/TextView screen uses the core session and renderer.
- [x] Demo includes numeric, approved additional-symbol, alphabetic/Spanish character and control keys; visually wraps rows without changing core layout order.
- [x] NORMAL/NONCE mode switch and policy-controlled manual regeneration controls.
- [x] Added Android debug APK build job to CI; build result pending.
- [ ] Verify compile and tests through GitHub Actions.
- [ ] Review actual APK on emulator/device for key sizing, accessibility, Space position and visual behavior.
- Stage 4 remains incomplete: this is a visual sandbox only; no text insertion, Android IME service or Linux input backend.

## Stages 5–11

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
- [ ] Nonce engine passes core tests; UI/session integration and third-party review are completed at their designated later stages.
- [ ] Space movement preserves its action.
- [ ] Local configuration persists safely.
- [ ] Android IME works in tested applications.
- [ ] Linux implementation works in declared environment.
- [ ] Termux/LinDesk results documented.
- [ ] Privacy/security review completed.
- [ ] Release artifacts and documentation prepared.
