# Project Status — Nonce Keyboard byLAEV

**Last updated:** 2026-12-05  
**Current phase:** Phase 1 — Independent keyboard  
**MetaMask integration:** Deferred to Phase 2  
**Implementation status:** Stage 0 scope and keyboard behavior approval remain in progress. The minimal repository/build foundation (Issue #2 / PR #4) is complete; keyboard behavior has not yet been implemented.

## Current priorities

1. Complete and approve the keyboard layout and Nonce rules (Stage 0).
2. Define the shared key and layout models.
3. Implement and test the Nonce layout engine.
4. Build the minimal keyboard UI.
5. Implement Android IME.
6. Implement Linux desktop keyboard.
7. Validate Termux/LinDesk compatibility.
8. Complete Phase 1 testing and release.
9. Plan MetaMask integration only after Phase 1 acceptance.

## Stage status

| Stage | Name | Status |
|---|---|---|
| 0 | Confirm scope and rules | In progress — [Issue #1](https://github.com/byLAEV/Nonce-Keyboard/issues/1) |
| 1 | Repository and build foundation | Complete — [Issue #2](https://github.com/byLAEV/Nonce-Keyboard/issues/2), [PR #4](https://github.com/byLAEV/Nonce-Keyboard/pull/4) |
| 2 | Keyboard data model | Planned — gated by Stage 0 approval |
| 3 | Nonce layout engine | Planned |
| 4 | Minimal keyboard UI | Planned |
| 5 | Local configuration | Planned |
| 6 | Android implementation | Planned |
| 7 | Linux implementation | Planned |
| 8 | Termux/LinDesk compatibility | Planned |
| 9 | Phase 1 testing and review | Planned |
| 10 | Phase 1 release | Planned |
| 11 | Phase 2 planning gate | Blocked until Phase 1 is accepted |

## Stage 1 — Verified repository/build foundation

- [x] Root Gradle Kotlin DSL configuration.
- [x] Platform-neutral `core` module.
- [x] Java 17 toolchain and Kotlin unit-test configuration.
- [x] Gradle 8.10.2 Wrapper committed to the repository.
- [x] GitHub Actions documentation and Kotlin test jobs.
- [x] SHA-256 object-format verification in both jobs.
- [x] `./gradlew test` passed in [GitHub Actions run #34](https://github.com/byLAEV/Nonce-Keyboard/actions/runs/47467351607).
- [x] Stage 1 foundation merged through [PR #4](https://github.com/byLAEV/Nonce-Keyboard/pull/4).

This completion refers to the repository/build foundation tracked by Issue #2. It does not claim that the Android or Linux keyboard modules or keyboard functionality are implemented.

## Progress update rules

- Change a stage to **In progress** only when work has actually started.
- Change a stage to **Blocked** when a dependency prevents progress; explain the dependency.
- Change a stage to **Complete** only after its deliverable and acceptance criteria are verified.
- Link the relevant GitHub issue, pull request or release when available.
- Do not report an implementation, test or audit as complete without evidence.

## Phase 1 acceptance summary

- [ ] Conventional QWERTY keyboard works.
- [ ] Numeric row works.
- [ ] Additional row works.
- [ ] Spanish characters work.
- [ ] Nonce layout selection works.
- [ ] Space-key movement follows approved rules.
- [ ] Logical key actions remain correct after reordering.
- [ ] Android IME works in tested applications.
- [ ] Linux keyboard works in declared environment.
- [ ] Termux/LinDesk results are documented.
- [ ] Privacy and security review completed.
- [ ] Release packages and documentation prepared.

## Phase 2 gate

MetaMask implementation must remain deferred until all Phase 1 acceptance items are verified and Phase 1 is formally accepted.
