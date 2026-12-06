# Development Workplan — Nonce Keyboard byLAEV

**Version:** 1.3  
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
**Status: Implemented on PR #8 branch; pending final merge gates.**
Implement and verify eligible keys, allowed positions, generation trigger and session lifecycle; conventional reference layout; secure local randomness; letter reordering; approved combinations; Space rotation in allowed alphabetic positions; deterministic test vectors; validation-before-display; session stability.

Implementation on PR #8 includes:
- Conventional and Nonce fixtures and invalid-layout fixtures.
- Platform-neutral generation configuration.
- Injectable bounded-random interface.
- Production JVM SecureRandom source and deterministic test-only source.
- Constrained Fisher–Yates shuffle of alphabetic letter keys.
- Fixed or movable Space policy; Space is identified by its unique logical action, preserving its key ID/action.
- Validation of source and generated layouts.
- Numeric and additional rows remain fixed; additional symbols are `? : _ - / ~ = % # + ( )`.
- Integrity, reproducibility and approximate distribution tests.

Evidence: workflow #75 passed both jobs. PR #8 has later commits beyond that evidence, so current-head CI must be checked. Assisted review was posted as a COMMENT and is not independent approval. Obtain an independent technical review in GitHub before merging. The one-alphabetic-row precondition matches the current approved QWERTY model and is not a defect by itself. UI/session lifecycle integration remains to be tested when the caller is implemented.

PR #8: https://github.com/byLAEV/Nonce-Keyboard/pull/8

## Stage 3 — Nonce layout engine
**Status: Implemented on PR #8 branch; pending independent review and current-head CI.**

Phase 1 policy: numeric row (0–9) fixed; additional row contains exactly twelve frequent-use symbols `? : _ - / ~ = % # + ( )` and remains fixed; alphabetic letter keys are shuffled; Space has an independent fixed/movable-within-alphabetic-row policy; layout is generated on entering Nonce or permitted manual regeneration and remains stable during the active input session.

Implementation on this branch:
- Conventional, Nonce and invalid-layout fixtures.
- Platform-neutral generation configuration and injectable bounded-random interface.
- Production randomness through JVM `SecureRandom`; deterministic seeded source is test-only.
- Constrained Fisher–Yates shuffle over alphabetic letter keys.
- Space is located by its unique `KeyAction.Space`, retaining its key ID and action.
- Source and generated layouts are validated; an already-NONCE source is rejected when generation is enabled.
- Numeric and additional rows remain fixed; Space moves only within the alphabetic row.
- Integrity, reproducibility and approximate distribution tests.

Review corrections include validation of injected random values against `[0, bound)`, Space resolution by logical action rather than hard-coded ID, and explicit rejection of repeated generation from a NONCE source. `allowManualRegeneration` is a UI/platform policy; the core does not enforce session lifecycle. The caller must enforce it.

CI run #75 passed on an earlier branch head. The current synchronized head must pass CI. Assisted review is recorded as a COMMENT, not independent approval. Independent technical review recorded in GitHub remains a merge gate. Session lifecycle/manual regeneration must be tested when the UI caller is implemented.

PR #8: https://github.com/byLAEV/Nonce-Keyboard/pull/8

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
