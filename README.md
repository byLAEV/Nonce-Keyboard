# Nonce Keyboard byLAEV

**Project:** Teclado Nonce byLAEV  
**Repository:** `byLAEV/Nonce-Keyboard`  
**Author and designer:** LAEV  
**Target platforms:** Android and Linux  
**Current status:** Workplan and repository workflow prepared; implementation has not yet been approved to start.

## Project goal

Nonce Keyboard byLAEV is a minimal, configurable keyboard designed to provide a familiar text-entry experience while allowing the active keyboard layout to change through a Nonce-based process.

The project will have two platform implementations that share the same keyboard models and Nonce logic:

- **Android:** a native keyboard service using the Android Input Method Editor (IME).
- **Linux:** a desktop virtual-keyboard application with a platform-specific input adapter.

The first release is focused on a reliable keyboard. Wallet integration is a later, separate phase.

## Phase 1 — Independent keyboard (current development phase)

Phase 1 must be completed and accepted before work on wallet integration begins.

The first version will include:

- A conventional QWERTY layout.
- A numeric row containing 0–9.
- An additional configurable horizontal row for extra keys or symbols.
- Spanish characters, including Ñ and accented characters.
- Uppercase, lowercase, punctuation and symbol access.
- Space, backspace and Enter.
- Alternative Nonce layouts that can change letter order, character combinations, symbol positions and row composition.
- The ability to reposition the space key among the positions allowed by the approved layout rules, without changing its actual space-insertion function.
- A setting to switch between the conventional layout and Nonce mode.
- Local configuration storage.
- A shared keyboard/Nonce core for Android and Linux.
- Functional, compatibility, privacy and security tests.

**Phase 1 does not implement MetaMask, wallet connection, wallet signing, Web3 dependencies, private-key handling or signature-based input-session authorization.** These features must not be simulated with placeholder code or inactive controls.

A local Nonce implementation may use the operating system's cryptographically secure random-number generator. The Nonce value, the layout-selection rule and the rendered keyboard layout must be treated as distinct concepts and documented clearly.

## Phase 2 — Optional MetaMask integration (future phase)

Phase 2 may begin only after Phase 1 passes its acceptance criteria and the Android and Linux keyboard implementations have been reviewed.

The future integration may add:

- A provider adapter using supported MetaMask interfaces.
- A fresh, domain-separated challenge for each protected input-session operation.
- Separate authorization settings for starting and exiting a protected input session.
- Explicit approval and rejection handling.
- Application-side signature verification.
- Tests for expired, invalid, replayed and incorrectly bound signatures.

A signature for starting or exiting an input session is not a signature of every typed character, the complete text, a form submission or a blockchain transaction. The keyboard must never access wallet private keys or seed phrases.

A participating application must cooperate with and verify the protected-input protocol. A keyboard alone cannot enforce this policy in every arbitrary application.

## Design and implementation rules

1. **Minimal code:** implement only the components required by the approved workplan.
2. **Shared logic:** keep key identity, layout validation and Nonce selection independent from Android and Linux UI code.
3. **Stable key actions:** changing a key's visual position must not change its logical action.
4. **Layout integrity:** every valid layout must contain all required keys exactly once.
5. **Predictable sessions:** the active layout must not change unexpectedly while the user is typing.
6. **Privacy:** do not unnecessarily store, log or transmit typed text.
7. **Repository independence:** external keyboard repositories may be researched, but must not be copied or mirrored into this repository.
8. **Evidence-based progress:** a stage is complete only when its deliverable exists and its acceptance checks have passed.

## Proposed technical direction

| Area | Initial direction |
|---|---|
| Shared core | Kotlin |
| Build system | Gradle |
| Android | Kotlin and Android IME |
| Linux | Kotlin/JVM desktop application; input backend selected after technical research |
| Tests | Kotlin test framework / JUnit |
| Automation | GitHub Actions |

The Linux input backend and the level of support for X11, Wayland, Termux and LinDesk must be verified during development. Compatibility must not be claimed before it is tested in the named environment.

## Workplan and project tracking

- **[Detailed development workplan](docs/WORKPLAN.md)**
- **[Current stage and progress tracker](docs/PROJECT_STATUS.md)**

The workplan is the source of truth for development stages, deliverables and acceptance criteria. Each stage should be tracked through a GitHub issue and completed through a reviewed pull request.

## GitHub Actions

The workflow is defined in `.github/workflows/project-checks.yml` and runs two jobs:

- **Documentation:** checks the required project documents, whitespace and Git SHA-256 object format.
- **Kotlin core tests:** checks Git SHA-256, sets up Java 17, verifies the committed Gradle 8.10.2 Wrapper and runs `./gradlew test`.

Both jobs run on relevant pushes and pull requests. The workflow can also be started manually. The Gradle build uses the repository's committed Wrapper and does not depend on a globally installed Gradle version.

## Repository foundation status

The minimal Kotlin/Gradle foundation was merged into `main` through [PR #4](https://github.com/byLAEV/Nonce-Keyboard/pull/4). The merged foundation includes the platform-neutral `core` module, Gradle 8.10.2 Wrapper and automated documentation/Kotlin checks.

This foundation is not the completed keyboard. The Android IME, Linux application, Nonce layout engine, keyboard UI and security review remain future implementation work. Stage 0 scope and keyboard behavior approval remain prerequisites before implementing those features.

**Designed and directed by LAEV.**
