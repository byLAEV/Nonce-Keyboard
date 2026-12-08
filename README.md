# Nonce Keyboard byLAEV

> I have never been able to make others understand how significant Hannah Wiggins, aka Hanbot, has been in my professional life. In the deepest and darkest part of my life as a miner of algorithms for extracting peer-to-peer electronic money, she wrote to me and encouraged me to write a proposal better than what I had expressed to her. That day changed the course of my professional focus. byLAEV. Thank you, thank you, Relax, forever.

Just a keyboard to meet the minimum requirements expected of a global decentralized personal identification node network.

**Repository:** byLAEV/Nonce-Keyboard  
**Author and designer:** LAEV  
**Target platforms:** Android and Linux  
**Current phase:** Phase 1 — Independent keyboard

Nonce Keyboard byLAEV is a minimal keyboard project with a conventional layout and an alternative Nonce layout. Android and Linux implementations will share a platform-neutral Kotlin core.

## Phase 1 — Independent keyboard
The approved design includes:
- Conventional QWERTY mode.
- Numeric row containing 0–9.
- Separate additional configurable horizontal row.
- Spanish characters, including Ñ and accented vowels.
- Uppercase/lowercase, punctuation and symbols.
- Space, backspace and Enter.
- Nonce layouts that may reorder eligible letters and other approved keys.
- Space may rotate among permitted alphabetic positions while retaining its logical space-insertion action.
- Local setting to enable/disable Nonce and return to the conventional layout.
- Stable active layout during an input session.

**Phase 1 excludes MetaMask, wallet connection/signing, Web3 dependencies, private-key/seed-phrase handling and signature-based input-session authorization.** MetaMask may be considered only in Phase 2 after Phase 1 acceptance and a separately approved plan.

## Architecture
- Shared core: platform-neutral Kotlin data model, validation and later Nonce logic.
- Android: native IME service and platform adapter (planned).
- Linux: desktop keyboard and platform-specific input adapter (planned).

External keyboard repositories may be researched, but their code must not be copied or mirrored into this repository.

## Project documents
- [Approved functional specification](docs/KEYBOARD_SPEC.md)
- [Technical keyboard data model](docs/KEYBOARD_DATA_MODEL.md)
- [Development workplan](docs/WORKPLAN.md)
- [Current project status](docs/PROJECT_STATUS.md)

## Build and verification
The repository uses Gradle Kotlin DSL, the committed Gradle 8.10.2 Wrapper and Java 17.

```bash
./gradlew test
```

GitHub Actions validates documentation, SHA-256 checkout configuration and Kotlin core tests. A passing workflow validates only the checks it runs.

## Verified foundation
The minimal repository/build foundation was merged through [PR #4](https://github.com/byLAEV/Nonce-Keyboard/pull/4). The synchronized foundation workflow passed in [Actions run #37](https://github.com/byLAEV/Nonce-Keyboard/actions/runs/47467628452).

The Android IME, Linux application, Nonce engine, keyboard UI, local settings and Phase 1 release remain implementation work.

**Designed and directed by LAEV.**
