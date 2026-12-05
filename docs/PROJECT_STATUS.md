# Project Status — Nonce Keyboard byLAEV

**Last updated:** 2026-12-05 (after PR #6 merge and post-merge CI run #44)  
**Current phase:** Phase 1 — Independent keyboard  
**Specification:** Stage 0 approved by LAEV  
**MetaMask:** Deferred to Phase 2 after Phase 1 acceptance.

## Current state
- Stage 0: Approved — Issue #1; see docs/KEYBOARD_SPEC.md.
- Stage 1: Minimal repository/build foundation complete — Issue #2 and PR #4.
- Stage 2: Keyboard data model complete and merged — Issue #5 closed; PR #6 merged; post-merge CI run #44 passed.
- Stage 3: Nonce layout engine not started.
- Stages 4–5: UI and local configuration not started.
- Stages 6–8: Android, Linux and Termux/LinDesk implementation/testing not started.
- Stages 9–10: Phase 1 verification and release not started.
- Stage 11: Phase 2 planning gated by formal Phase 1 acceptance.
- Stage 12: Language catalogue and downloadable language-pack requirement added to the workplan; implementation not started.
- Stage 13: Open-source licensing/security boundary and institutional one-time commercial edition requirements added; final license selection, legal review and implementation not completed.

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

## Stage 12 — Language catalogue and language packs
**Status: Requirement recorded; not implemented.**
The product must provide a language catalogue, selection of installed languages, and downloading/verifying/installing additional packs. The catalogue must be extensible and versioned; language packs should be declarative data, signed/verified, compatible with the core, and unable to execute code or alter Nonce security behavior. Full acceptance criteria are in docs/WORKPLAN.md.

## Stage 13 — Licensing and institutional edition
**Status: Requirement recorded; not implemented or legally finalized.**
The plan calls for an open-source community edition with a recognized license and documented dependency compatibility, plus a separately defined institutional/commercial edition for government, banking, institutional and digital-security use. The commercial model is a one-time fee for a specified version/scope, with no ongoing support, update, SLA or continuity obligation unless separately contracted. GitHub is the public repository/reference channel, not a service guarantee. Security must be based on auditable design and controls, not source-code secrecy. Final license, ownership/dual-licensing approach and contract wording require legal review.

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
