# Project Status — Nonce Keyboard byLAEV

**Last updated:** 2026-12-04  
**Current phase:** Phase 1 — Independent keyboard  
**MetaMask integration:** Deferred to Phase 2  
**Implementation status:** Stage 0 has started; the keyboard code has not yet been implemented.

## Current priorities

1. Complete and approve the keyboard layout and Nonce rules (Stage 0).
2. Set up the Kotlin/Gradle project skeleton.
3. Define the shared key and layout models.
4. Implement and test the Nonce layout engine.
5. Build the minimal keyboard UI.
6. Implement Android IME.
7. Implement Linux desktop keyboard.
8. Validate Termux/LinDesk compatibility.
9. Complete Phase 1 testing and release.
10. Plan MetaMask integration only after Phase 1 acceptance.

## Stage status

| Stage | Name | Status |
|---|---|---|
| 0 | Confirm scope and rules | In progress — [Issue #1](https://github.com/byLAEV/Nonce-Keyboard/issues/1) |
| 1 | Repository and build foundation | Planned |
| 2 | Keyboard data model | Planned |
| 3 | Nonce layout engine | Planned |
| 4 | Minimal keyboard UI | Planned |
| 5 | Local configuration | Planned |
| 6 | Android implementation | Planned |
| 7 | Linux implementation | Planned |
| 8 | Termux/LinDesk compatibility | Planned |
| 9 | Phase 1 testing and review | Planned |
| 10 | Phase 1 release | Planned |
| 11 | Phase 2 planning gate | Blocked until Phase 1 is accepted |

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
