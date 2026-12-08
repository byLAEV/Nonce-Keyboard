# Development Workplan — Nonce Keyboard byLAEV

**Version:** 1.7  
**Owner and designer:** LAEV  
**Current phase:** Phase 1 — Independent keyboard  
**MetaMask:** Phase 2 only, after Phase 1 acceptance.

## Purpose and scope
Develop a minimal, auditable keyboard with a shared Kotlin core and separate platform adapters. Phase 1 includes conventional QWERTY, numeric row, additional configurable row, Spanish characters, Nonce layouts, movable space key with stable space action, local settings, Android IME, Linux desktop implementation, compatibility testing and release documentation. Phase 1 excludes MetaMask, wallet signing, Web3, private-key/seed-phrase handling and signature-based input-session authorization.

The plan also includes language-pack architecture, open-source licensing/security boundaries and a separately licensed institutional/commercial edition, recorded in merged PR #9.

## Stage 0 — Confirm scope and rules
**Status: Approved.** See docs/KEYBOARD_SPEC.md.

## Stage 1 — Repository/build foundation
**Status: Complete.** Scope is the minimal repository/build foundation, not Android or Linux application modules. Kotlin/Gradle structure, platform-neutral core, Java 17, committed Gradle Wrapper and CI were merged through PR #4. Synchronized workflow #37 passed: https://github.com/byLAEV/Nonce-Keyboard/actions/runs/47467628452

## Stage 2 — Keyboard data model
**Status: Complete and merged.** PR #6 merged to `main` as `5c15aadacfd2f51519a1e7960bae67ebe7a6d9b5df63ccc70c9fc45afdac40c4`; post-merge workflow #44 passed: https://github.com/byLAEV/Nonce-Keyboard/actions/runs/47540244528.
Acceptance includes stable key IDs/actions, row identity and ordering, layout validation, Space/Backspace/Enter uniqueness, numeric digits 0–9 exactly once, and automated valid/invalid model tests.

## Stage 3 — Nonce layout engine
**Status: Complete and merged to `main` through PR #8.** Merge commit: `2a092eb6f02661fa2f75e9cd389cf9a0b30bb862b6e6134aa7c635951a216da4`. Current-head CI workflow #93 passed before merge.

Phase 1 policy: numeric row (0–9) fixed; additional row contains exactly twelve frequent-use symbols `? : _ - / ~ = % # + ( )` and remains fixed; alphabetic letter keys are shuffled; Space has an independent fixed/movable-within-alphabetic-row policy. The caller/UI must generate on entering Nonce or permitted manual regeneration and keep the layout stable during the active input session.

Implemented: conventional, Nonce and invalid-layout fixtures; platform-neutral generation configuration; injectable bounded-random interface; production JVM `SecureRandom`; deterministic seeded source for tests only; constrained Fisher–Yates shuffle; validation of source and generated layouts; preservation of key IDs/actions; Space lookup through `KeyAction.Space`; fixed numeric/additional rows; integrity, reproducibility and approximate distribution tests. Invalid random bounds and repeated generation from a NONCE source are rejected.

**Boundary:** core does not own UI/session lifecycle. The caller must enforce session stability and `allowManualRegeneration`; those behaviors are verified during Stage 4 and platform integration. Third-party technical review is deferred until installable application builds are available; it is not a merge prerequisite for Stage 3.

PR #8: https://github.com/byLAEV/Nonce-Keyboard/pull/8

## Stage 4 — Minimal keyboard UI
**Status: Complete.** PR #12 merged the platform-neutral presentation/session adapter and render model; PR #13 recorded the minimal-native-widget direction. PR #14 is now merged to `main` as commit `d6b3c702b59b00ba373d49e48a239eb0fe746f63c0092b58c76bab06599c81f6`.

PR #14 adds a separate Android `:app` module connected to the platform-neutral `:core`, using basic native Activity/LinearLayout/Button/TextView components. The visual sandbox displays numeric, additional-symbol, alphabetic (including Spanish characters) and control keys; supports NORMAL/NONCE switching and policy-controlled manual regeneration; and dispatches semantic actions. Long logical rows are wrapped for display without changing core row identity/order. Text-input keys intentionally do not insert or retain text.

CI run #47722079718 passed documentation validation, Kotlin core tests and Android debug APK compilation on the PR head. The SDK workflow was corrected to avoid the obsolete `tools` package, and Java/Kotlin JVM targets were aligned to 17. A subsequent `main` run #47738418069 passed all three jobs and published the downloadable debug APK artifact `nonce-keyboard-android-debug-apk` (853,434 bytes; expires 2027-01-06): https://github.com/byLAEV/Nonce-Keyboard/actions/runs/47738418069. Artifact ZIP: https://api.github.com/repos/byLAEV/Nonce-Keyboard/actions/artifacts/16024194475/zip. SHA-256 of artifact ZIP: `575d08fd3336f3aa1e404efe40bd374ccf49cd32a962a4a98c41da756484ded0`.

Stage 4 acceptance was completed through PR #15 (semantic input adapter and Activity-session retention) and PR #16 (local Nonce preference, default OFF and reset to NORMAL). The project owner confirmed installation and execution of the prototype. Issue #11 was closed after these criteria were satisfied. Android system-wide input is Stage 6; Linux remains Stage 7.

## Stage 5 — Local configuration
**Status: Complete in code; device persistence check recorded as owner-confirmed follow-up.** Branch `stage5-local-settings`.
- [x] Add a dedicated SharedPreferences-backed settings store for the Nonce enabled flag; no typed text or key history is exposed or stored.
- [x] Safe default: Nonce disabled when the preference is missing.
- [x] Persist the user's Nonce on/off choice.
- [x] Reset local preference to conventional mode.
- [x] Connect persisted preference to prototype startup, mode toggle and reset controls.
- [x] Settings implementation merged through PR #16; CI passed.
- [x] Nonce setting defaults OFF, persists the boolean preference and reset returns to NORMAL.
- [x] Settings store exposes no typed-text, keystroke, password or input-history API.
- [x] Project owner confirmed prototype installation and execution; detailed restart persistence evidence remains part of hands-on acceptance.

Privacy boundary: settings contain only the Nonce enabled boolean. They do not store typed text, keystrokes, passwords, or input history.

## Stage 6 — Android implementation
**Status: In progress.** PR #17 (`stage6-android-ime`) contains the Android `InputMethodService`, manifest registration, direct `InputConnection` text insertion, Backspace, Space, Shift, symbols layer, editor-action-aware Enter, Nonce/Normal switching and manual regeneration. The initial CI failure was caused by invalid `currentInputView` references. The fix stores the actual root view and re-renders through that reference. The updated CI run #48063846665 is being validated; do not merge or publish a Stage 6 release until all jobs pass. Physical-device validation is required and cannot be represented by CI compilation alone.

## Stage 7 — Linux implementation
**Started: research and issue definition. Implementation not yet started.** Issue #18 tracks the work. Preliminary comparison is recorded in [docs/LINUX_BACKEND_RESEARCH.md](LINUX_BACKEND_RESEARCH.md). Compare IBus and Fcitx 5 as framework-backed input-method paths and distinguish them from X11/Wayland virtual-keyboard injection. Keep the Kotlin core platform-neutral, choose the first backend only after a demonstrable bridge and reproducible environment exist, and scope support to tested desktop/compositor/toolkit combinations. The installable proof of concept and real application tests remain outstanding.

## Stage 8 — Termux/LinDesk compatibility
Test exact graphical session, rendering, permissions, focus and key behavior in each target environment.

## Stage 9 — Phase 1 testing and review
Test layouts, key actions, Space movement, settings, lifecycle, privacy, logging, dependencies and licenses. Fix critical/high-severity defects. Deliver a test report.

## Stage 10 — Phase 1 release
Prepare reproducible build/install instructions, Android/Linux packages, known limitations and release tag.

## Stage 11 — Phase 2 planning gate
Only after formal Phase 1 acceptance, plan optional MetaMask/provider integration, challenge format, domain separation, verification, start/exit authorization and threat model. No Phase 2 code before a separately approved plan.

## Stage 12 — Language catalogue and downloadable language packs
**Status: Requirement recorded in merged PR #9; implementation not started.**
Create a versioned catalogue with localized language names, BCP 47 locale identifiers where applicable, scripts, writing direction, pack version, compatibility, size and integrity metadata. Users can select installed languages or browse/download packs. Keep language, script, locale and input layout distinct. Support language-specific characters, diacritics, composition, punctuation and relevant number/symbol arrangements. Packs are modular, data-only where possible, signed and digest-verified before atomic installation; reject tampered, malformed, incompatible or disallowed rollback versions. Preserve a working pack on failure; support offline use, update, uninstall and safe rollback. Require native-speaker review and schema/layout tests. Never claim universal language coverage until verified.

## Stage 13 — Open-source licensing, security boundary and institutional edition
**Status: Requirements recorded in merged PR #9; license and legal work not finalized.**

### Open-source community edition
Choose a recognized open-source license after dependency and ownership review. Include license text, notices, SPDX identifiers where appropriate and a third-party license inventory. Clearly define component boundaries. Security must rely on auditable architecture and controls, not secrecy: minimize trusted code, use platform CSPRNG, validate inputs, review dependencies, protect signing credentials, use protected branches/MFA, sign releases and establish vulnerability reporting. Keep secrets and user data out of GitHub. Language packs cannot execute code or alter the Nonce security core. Do not claim code is secure merely because it is public.

### Institutional/commercial edition
Offer a separately defined license for government, institutional, banking and digital-security deployments. Model: one-time fee for a named version and deployment scope. Contract must define installations/users, redistribution, modification, source access and scope. No recurring support fee or obligation for support, maintenance, updates, incident response, uptime, future compatibility or continuity unless separately contracted. GitHub is the public repository/reference channel, not an SLA or continuity guarantee. One-time payment does not imply perpetual updates/support. Verify ownership and rights for any proprietary/dual-licensed components. A paid license is not certification or regulatory approval.

Deliverables: community LICENSE and third-party notices; docs/LICENSING.md; commercial agreement template reviewed by qualified legal counsel; security threat model and release verification checklist.

## Definition of Done
A stage is complete only when its deliverable is committed, acceptance criteria are verified, automated/manual tests are recorded, documentation is updated and a GitHub issue/PR provides evidence. A passing workflow proves only the checks it executes.

## GitHub workflow
Use a focused issue and branch, implement only its scope, run tests, open a PR, review CI/code, merge after checks pass and update docs/PROJECT_STATUS.md.

## Technical principles
Stable key identity is independent of visual position; labels and actions are separate; layouts are validated before display; security-relevant randomness uses the platform CSPRNG; layout rearrangement alone does not prevent keylogging; platform adapters stay outside the shared model; Termux/LinDesk compatibility must be demonstrated; MetaMask remains outside Phase 1.


## Public Android APK distribution

The Android visual prototype is distributed as a public GitHub Release asset, not solely as a temporary Actions artifact. Release `android-prototype-122` was published after all required CI jobs passed and contains the raw `app-debug.apk`. Direct download: https://github.com/byLAEV/Nonce-Keyboard/releases/download/android-prototype-122/app-debug.apk . SHA-256: `4b345d1588ece49d1067b0452a50f8c9a420848953435e96a9360ec0ac07047e`. This is a debug/testing build, not a production or daily-use system keyboard. Release details: https://github.com/byLAEV/Nonce-Keyboard/releases/tag/android-prototype-122 .
