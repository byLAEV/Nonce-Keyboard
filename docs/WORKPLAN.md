# Development Workplan — Nonce Keyboard byLAEV

**Version:** 1.4  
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
**Status: In progress.** PR #12 merged the platform-neutral presentation/session adapter and visual render model. PR #13 merged the minimal UI approach: plain native/basic widgets are preferred for the first platform prototype, subject to approval; no visual toolkit or dependency has been selected or added.

The merged Stage 4 core increment maps validated layouts to presentation/render models, preserves stable key IDs and semantic actions, supports session start/end, explicit mode changes and policy-controlled manual Nonce regeneration, and provides deterministic tests. PR #12 CI workflow #98 passed on the PR head before merge. This does not constitute an Android visual screen or OS input integration.

Next increment implemented on branch stage-4/android-minimal-visual-prototype: a separate Android app module using basic native Activity/LinearLayout/Button/TextView widgets, connected to :core. The demo displays numeric, additional, alphabetic and control keys; visually wraps the long alphabetic row while preserving the logical core row; supports NORMAL/NONCE and manual regeneration; and dispatches by semantic KeyAction. Text-input keys intentionally do not insert or retain text. This is a visual sandbox, not an Android IME or installable daily-use keyboard.

The app module adds Android Gradle Plugin 8.7.3 and Kotlin Android 2.0.21; compile SDK 35/min SDK 23. CI includes an Android debug APK build. No theme engine, animation, persistence, IME service or Linux input backend is added. Linux toolkit selection remains Stage 7.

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
