# Project Status — Nonce Keyboard byLAEV

**Last updated:** 2026-12-05 (PR #8 corrective commits; CI run #75 passed)  
**Current phase:** Phase 1 — Independent keyboard  
**Specification:** Stage 0 approved by LAEV  
**MetaMask:** Deferred to Phase 2 after Phase 1 acceptance.

## Current state
- Stage 0: Approved — Issue #1; see docs/KEYBOARD_SPEC.md.
- Stage 1: Minimal repository/build foundation complete — Issue #2 and PR #4.
- Stage 2: Keyboard data model complete and merged — Issue #5 closed; PR #6 merged; post-merge CI run #44 passed.
- Stage 3: Nonce layout engine implementation in PR #8 on `stage-3/nonce-layout-engine`; not merged to `main`. Space documentation and NONCE-source rejection corrections committed; regression test added; latest CI run #75 passed both jobs.
- Stages 4–5: UI and local configuration not started.
- Stages 6–8: Android, Linux and Termux/LinDesk implementation/testing not started.
- Stages 9–10: Phase 1 verification and release not started.
- Stage 11: Phase 2 planning gated by formal Phase 1 acceptance.

## Stage 0 — Approved
Approved scope includes normal QWERTY, digits 0–9, separate additional row, Spanish characters including Ñ and accented vowels, stable key identity/action, Nonce reordering, Space rotation within alphabetic positions, session stability and local Nonce on/off/reset. Exact Nonce algorithm, eligible-key policy and generation/session mechanics remain Stage 3 work.

## Stage 1 — Repository/build foundation complete
This status covers only the foundation defined by Stage 1 and Issue #2. It does not mean Android/Linux modules or keyboard behavior exist.
- [x] Root Gradle Kotlin DSL.
- [x] Platform-neutral core module.
- [x] Java 17 and Kotlin unit-test configuration.
- [x] Gradle 8.10.2 Wrapper committed.
- [x] GitHub Actions documentation and Kotlin test jobs.
- [x] SHA-256 object-format verification.
- [x] Merged through PR #4.
- [x] Synchronized merge workflow passed: https://github.com/byLAEV/Nonce-Keyboard/actions/runs/47467628452.

## Stage 2 — Keyboard data model
- [x] Technical model specification in docs/KEYBOARD_DATA_MODEL.md.
- [x] Platform-neutral key/action/row/layout model added in the Stage 2 branch.
- [x] Structural validator and automated tests merged to `main`.
- [x] Numeric row rejects non-digit keys; digits 0–9 are required exactly once.
- [x] PR #6 merged as `5c15aadacfd2f51519a1e7960bae67ebe7a6d9b5df63ccc70c9fc45afdac40c4`.
- [x] PR checks passed and post-merge GitHub Actions run #44 passed both jobs: https://github.com/byLAEV/Nonce-Keyboard/actions/runs/47540244528.
**Status: Complete.**

## Stage 3 — Nonce layout engine (in progress)
- [x] Conventional, Nonce-letter-reordered and Nonce-space-moved reference fixtures.
- [x] Invalid fixtures for duplicate placement, missing digit, non-digit numeric placement, misplaced Space and required-action errors.
- [x] Dedicated additional row with exactly twelve approved symbols: `? : _ - / ~ = % # + ( )`.
- [x] Platform-neutral generation configuration and Space policy.
- [x] Injectable bounded-random abstraction; production implementation backed by JVM `SecureRandom`.
- [x] Constrained Fisher–Yates permutation of alphabetic keys; numeric, additional-symbol and control rows are unchanged.
- [x] Validation of source layout and generated layout.
- [x] Deterministic seeded random source for tests only.
- [x] Integrity and distribution tests added.
- [x] Latest CI Kotlin test job passed on corrective commit: run #63.
- [ ] Independent technical code review completed and approval recorded in GitHub.
- [ ] Stage 3 merged to `main`.
**Status: In progress.** CI #75 is green and corrective review items are addressed. Stage 3 remains unmerged pending independent technical review and approval recorded in GitHub.

## Progress rules
A stage is complete only when its deliverable exists and acceptance checks pass. CI proves only the checks executed. Do not claim Android/Linux compatibility before testing. Do not add MetaMask or wallet dependencies to Phase 1.

## Phase 1 acceptance
- [ ] Conventional keyboard UI and text entry.
- [ ] Numeric and additional rows work.
- [ ] Spanish characters and variants work.
- [ ] Nonce engine passes tests.
- [ ] Space movement preserves its action.
- [ ] Local configuration persists safely.
- [ ] Android IME works in tested applications.
- [ ] Linux implementation works in declared environment.
- [ ] Termux/LinDesk results documented.
- [ ] Privacy/security review completed.
- [ ] Release artifacts and documentation prepared.
