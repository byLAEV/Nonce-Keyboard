# Development Workplan — Nonce Keyboard byLAEV

**Version:** 1.2  
**Owner and designer:** LAEV  
**Current phase:** Phase 1 — Independent keyboard  
**MetaMask:** Phase 2 only, after Phase 1 acceptance.

## Purpose and scope
Develop a minimal, auditable keyboard with a shared Kotlin core and separate platform adapters. Phase 1 includes conventional QWERTY, numeric row, additional configurable row, Spanish characters, Nonce layouts, movable space key with stable space action, local settings, Android IME, Linux desktop implementation, compatibility testing and release documentation. Phase 1 excludes MetaMask, wallet signing, Web3, private-key/seed-phrase handling and signature-based input-session authorization.

This workplan now also includes language-pack architecture, an open-source licensing policy, security boundaries for published code, and a separately licensed institutional/commercial edition.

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
Define eligible keys, allowed positions, generation trigger and session lifecycle. Implement conventional reference layout, secure local random selection, letter reordering, approved combinations, Space rotation in allowed alphabetic positions, deterministic test vectors, validation-before-display and session stability.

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
**Status: Added to the workplan; not implemented or verified.**

Goal: provide a language-selection experience comparable in breadth to established digital keyboards, without hard-coding the product to one language.

Tasks:
- Define a versioned language catalogue with language name in its own script and a clear localized/display name, locale identifier (BCP 47 where applicable), writing direction, supported script, pack version, compatibility range, download size and integrity metadata.
- Allow users to select an already installed language, switch active language/layout, or browse the catalogue and download an additional language pack.
- Separate language, script, locale, physical/input layout and keyboard UI configuration; one language may have multiple layouts and one layout may support multiple languages.
- Support language-specific characters, diacritics, dead keys, composition/IME behavior, punctuation and appropriate number/symbol arrangements where required by the pack.
- Make language packs modular and independently versioned so the core application does not need a release for every language addition.
- Use a trusted catalogue/release source. Verify each downloaded pack against a signed manifest and cryptographic digest before installation; reject altered, malformed, incompatible or rollback-disallowed packs.
- Download/install atomically, preserve the currently working language if installation fails, and provide uninstall/update/rollback behavior.
- Keep packs free of executable code where possible: declarative data only, parsed with strict schema and resource limits. No pack may change Nonce security rules or core cryptographic behavior.
- Include offline operation for installed packs and clear download/storage/error states.
- Establish a contribution and review workflow for adding languages, including native-speaker review and automated layout/schema tests.

Acceptance criteria:
- Catalogue can be browsed and a language selected from installed packs.
- A missing language can be downloaded, verified, installed and activated.
- Failed or tampered downloads do not replace a working pack.
- Core supports language/layout switching without losing stable logical key actions.
- Tests cover multiple scripts, right-to-left text, composition/diacritics, malformed packs, version compatibility and offline use.
- Documentation states which languages/layouts are included in each release; do not claim every world language is supported until the catalogue proves it.

## Stage 13 — Open-source licensing, security boundary and institutional edition
**Status: Policy requirement added; final license and legal text require a dedicated review and approval.**

### Open-source community edition
- Publish the community code under a recognized open-source license selected after reviewing the repository's dependencies, intended reuse and compatibility. Add the full license text, copyright notices, SPDX identifiers where appropriate, and a third-party license inventory.
- Clearly identify which repository components are open source and which, if any, are separately licensed. Do not label a component “open source” if its license restricts use by sector, purpose or customer.
- Preserve security through architecture and verification, not through a claim that hiding source code makes cryptography safe. Publish and document security-sensitive logic for inspection where appropriate; minimize trusted code, use platform CSPRNG, domain separation, strict input validation, reproducible builds where feasible, dependency review, signed releases and a vulnerability-reporting process.
- Keep private signing keys, release credentials, production secrets and user data out of the repository. Protect release signing and repository administration with least privilege, MFA, protected branches and reviewed changes.
- Language packs must be data-only and signed/verified as specified in Stage 12. A language pack cannot execute code or modify the security core.
- Do not promise that public code is automatically secure. Security claims require threat modeling, tests and review evidence.

### Institutional / government / banking / digital-security edition
Create a separately defined commercial offering for government agencies, institutions, banks and digital-security organizations.

Commercial model:
- One-time license fee for a clearly identified edition/version and agreed deployment scope.
- License grants usage rights under the signed contract; price, number of installations/users, redistribution, modification, source access and deployment limits must be explicitly defined.
- No recurring support fee and no obligation to provide technical support, maintenance, upgrades, incident response, uptime, future compatibility or service continuity unless separately contracted.
- GitHub repository publication is the public reference and transparency channel; repository availability or future updates are not an SLA, warranty or continuity guarantee.
- State plainly that a one-time license does not entitle the customer to perpetual updates or support. The customer may retain and use the licensed version according to the contract even if later releases change.
- If the commercial edition contains proprietary modules or dual-licensed code, establish that LAEV has the legal rights to offer it: review ownership of all contributions, contributor agreements/assignments if needed, dependency license compatibility and the exact boundary between open-source and commercial components.
- Do not imply that a paid license alone makes the product certified, compliant or suitable for regulated deployment. Institutional buyers must conduct their own security, legal, accessibility and procurement review.

Deliverables:
- LICENSE and third-party notices for the open-source edition.
- docs/LICENSING.md explaining community license, component boundaries and commercial licensing route.
- Commercial license agreement template defining one-time fee, scope, version, warranty/disclaimer, liability, no-support/no-SLA policy and applicable law, reviewed by qualified legal counsel.
- Security architecture/threat model and release verification checklist.

Acceptance criteria:
- License terms are unambiguous and compatible with all distributed dependencies.
- Open-source and commercial component boundaries are documented.
- No secrets or release credentials are committed.
- Institutional contract explicitly states one-time payment and absence of ongoing support/continuity obligations unless separately purchased.
- No marketing claim of certification or security assurance without evidence.

## Definition of Done
A stage is complete only when its deliverable is committed, acceptance criteria are verified, automated/manual tests are recorded, documentation is updated and a GitHub issue/PR provides evidence. A passing workflow proves only the checks it executes.

## GitHub workflow
Use a focused issue and branch, implement only its scope, run tests, open a PR, review CI/code, merge after checks pass and update docs/PROJECT_STATUS.md.

## Technical principles
Stable key identity is independent of visual position; labels and actions are separate; layouts are validated before display; security-relevant randomness uses the platform CSPRNG; layout rearrangement alone does not prevent keylogging; platform adapters stay outside the shared model; Termux/LinDesk compatibility must be demonstrated; MetaMask remains outside Phase 1.
