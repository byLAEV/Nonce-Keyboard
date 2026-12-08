# Project Status — Nonce Keyboard byLAEV

**Last updated:** 2026-12-08 (Stages 4–5 documentation reconciled; Stage 6 IME PR under CI validation)  
**Current phase:** Phase 1 — Independent keyboard  
**Specification:** Stage 0 approved by LAEV  
**MetaMask:** Deferred to Phase 2 after Phase 1 acceptance.

## Current state
- Stage 0: Approved — Issue #1; see docs/KEYBOARD_SPEC.md.
- Stage 1: Minimal repository/build foundation complete — PR #4.
- Stage 2: Keyboard data model complete and merged — PR #6; post-merge CI run #44 passed.
- Stage 3: Nonce layout engine complete and merged to `main` through PR #8; current-head CI workflow #93 passed. Session lifecycle/manual regeneration remains a caller/UI integration responsibility and is scheduled for Stage 4/platform tests.
- Stage 4: Complete. PRs #12–#16 delivered the platform-neutral presentation/session adapter, minimal Android UI, semantic input adapter and local settings. The project owner confirmed prototype installation and execution. Issue #11 closed.
- Stage 5: Complete in code through PR #16: Nonce setting defaults OFF, persists only its boolean value and Reset restores NORMAL. CI passed; no text/history is stored by settings.
- Stage 6: In progress in PR #17. Android `InputMethodService` implementation includes direct `InputConnection` insertion, Unicode-code-point Backspace (API 24+) with API 23 fallback, editor-action-aware Enter, symbols layer and mode controls. Initial CI failed on `currentInputView`; corrected by retaining the created root view. Updated run #48063846665 is still undergoing validation at this status update. No APK/release or device test is claimed yet.
- Stage 7: Linux implementation is next and not started. Stage 8: Termux/LinDesk compatibility not started.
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

## Stage 4 — Minimal keyboard UI (complete)
- [x] PR #12 merged: platform-neutral presentation/session adapter and visual render model.
- [x] PR #12 head CI workflow #98 passed before merge.
- [x] PR #13 merged: minimal UI approach; basic native widgets preferred, subject to approval; themes and heavy dependencies deferred.
- [x] PR #14 merged to `main`: `d6b3c702b59b00ba373d49e48a239eb0fe746f63c0092b58c76bab06599c81f6`.
- [x] Separate Android `:app` module connected to `:core`, built with basic native widgets.
- [x] Demo shows numeric, additional-symbol, alphabetic/Spanish and control keys; wraps rows visually without changing core semantics.
- [x] NORMAL/NONCE mode switch and policy-controlled manual regeneration controls.
- [x] CI run #47722079718 passed documentation, Kotlin core tests and Android debug APK build on PR head.
- [x] Main CI run #47738418069 passed all three jobs and published `nonce-keyboard-android-debug-apk` (853,434 bytes; expires 2027-01-06): https://github.com/byLAEV/Nonce-Keyboard/actions/runs/47738418069.
- [x] APK artifact ZIP: https://api.github.com/repos/byLAEV/Nonce-Keyboard/actions/artifacts/16024194475/zip; SHA-256: `575d08fd3336f3aa1e404efe40bd374ccf49cd32a962a4a98c41da756484ded0`.
- [x] Public direct APK release `android-prototype-122` published after CI run #47739355342 passed: https://github.com/byLAEV/Nonce-Keyboard/releases/tag/android-prototype-122.
- [x] Direct APK download (raw `.apk`, no Actions artifact ZIP): https://github.com/byLAEV/Nonce-Keyboard/releases/download/android-prototype-122/app-debug.apk; size 860,522 bytes; SHA-256: `4b345d1588ece49d1067b0452a50f8c9a420848953435e96a9360ec0ac07047e`.
- [x] PR #15 merged: semantic input adapter and session retention across Activity configuration changes.
- [x] PR #16 merged: persisted Nonce-enabled preference with safe default OFF and Reset to NORMAL.
- [x] Project owner confirmed installing and running the prototype.
- [x] Issue #11 closed after the Stage 4 deliverables were satisfied.
- Stage 4 is complete as the minimal in-app UI and platform-neutral session layer; system-wide Android IME remains Stage 6.

## Stage 5 — Local configuration (complete in code)
- [x] SharedPreferences stores only the Nonce-enabled boolean.
- [x] Missing preference defaults to OFF.
- [x] Enable/disable and Reset to NORMAL are implemented.
- [x] Merged through PR #16; CI passed.

## Stage 6 — Android IME (in progress)
- [x] Initial Android `InputMethodService` and manifest registration in PR #17.
- [x] Direct `InputConnection` text and Space insertion; no typed-text buffer or history.
- [x] Backspace handles selected text and Unicode code points; API 23 fallback avoids splitting surrogate pairs.
- [x] Enter respects common editor actions (Go/Search/Send/Next/Done/Previous) unless `IME_FLAG_NO_ENTER_ACTION` is set; otherwise inserts newline.
- [x] Symbols layer and Spanish letter uppercase variants implemented.
- [x] Fixed invalid `currentInputView` references by retaining the root view.
- [ ] Updated CI run #48063846665 must complete successfully before PR #17 is merged.
- [ ] Device installation, IME enablement and real-app tests (text fields, password fields, multiline, selection/cursor, Unicode, process recreation and accessibility).
- [ ] Publish a Stage 6 APK only after CI passes; mark it as a debug/test build.

## Stage 7 — Linux implementation (next; not started)
- [ ] Compare X11 and Wayland input integration options and permissions.
- [ ] Select a minimal UI/input backend and document why.
- [ ] Preserve the shared Kotlin core; keep Linux-specific input code in an adapter.
- [ ] Build a minimal installable Linux proof of concept and automate available tests.

## Stages 8–11
- Stage 8: Termux/LinDesk compatibility — not started.
- Stage 9: Phase 1 verification and review — not started.
- Stage 10: Phase 1 release — not started.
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
