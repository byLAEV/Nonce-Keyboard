# Teclado Nonce byLAEV

## Dynamic Input and Cryptographic Access Infrastructure for Decentralized Electronic Ecosystems

**Author and designer:** LAEV  
**Repository:** `byLAEV/Nonce-Keyboard`  
**Status:** Architecture and workplan under review  
**Document version:** 1.0  
**Target platforms:** Android and Linux

---

## 1. Project definition

Teclado Nonce byLAEV is a configurable keyboard and secure-input infrastructure designed for decentralized electronic ecosystems.

The project combines two independent security capabilities:

1. **Dynamic Nonce-based keyboard configuration:** a Nonce workflow selects an active layout from a catalogue of keyboard configurations. Layouts may change letter positions, character combinations, symbol placement and row composition.
2. **Cryptographic authorization of input-session transitions:** when enabled in keyboard settings and supported by the receiving application, a cryptographic signature is required to start writing in a protected input session, to exit that session, or both.

The keyboard also provides a conventional layout for ordinary text entry. Android and Linux implementations will follow a common functional specification while using platform-specific input mechanisms.

Teclado Nonce is not a cryptocurrency wallet, password manager, identity issuer or blockchain consensus system. It does not custody private keys, independently sign transactions or establish a person's legal identity. Wallet custody and cryptographic authorization remain with the configured wallet or provider; application policy and verification remain with the participating application or protocol.

## 2. Design principles

- **User-configurable security:** start and exit authorization are separate settings.
- **Separation of responsibilities:** keyboard rendering, Nonce handling, wallet interaction and application authorization are distinct components.
- **Provider neutrality:** MetaMask is an optional integration, not a mandatory dependency.
- **Platform consistency:** Android and Linux follow the same functional and protocol specifications.
- **Application cooperation:** a keyboard alone cannot enforce cryptographic input authorization in arbitrary applications.
- **Minimal data handling:** entered text must not be unnecessarily retained, logged or transmitted.
- **Auditable behavior:** configuration identifiers, Nonce profiles, state transitions and failure handling must be documented and testable.
- **Repository independence:** external keyboard projects may be evaluated as references, but their repositories remain independent.

## 3. System architecture

### 3.1 Keyboard Interface Engine

Presents the active layout and processes user interaction.

Responsibilities:
- Render conventional and alternative layouts.
- Process characters, modifiers and keyboard actions.
- Keep the numeric row available in supported layouts.
- Support additional rows and symbol groups.
- Apply the active configuration.
- Integrate with the operating system's input-method mechanism.

### 3.2 Keyboard Configuration Engine

Manages the catalogue and rendering rules for layouts.

A configuration is a versioned description of rows, keys, character mappings, modifiers and actions. It must be independent of Android or Linux presentation code.

Responsibilities:
- Load the conventional configuration.
- Load approved Nonce configurations.
- Apply character-position and row-composition changes.
- Validate configuration identifiers and schema versions.
- Provide deterministic rendering for a given configuration.
- Preserve essential keyboard functions.

### 3.3 Nonce Engine

Manages freshness values and selection of dynamic keyboard configurations.

The implementation must distinguish:

- **Nonce/challenge:** a fresh value associated with a protocol operation or session.
- **Cryptographic source:** a source used to create or contribute material to a derivation workflow.
- **Configuration selector:** a derived value or identifier used to choose a layout.
- **Keyboard configuration:** the actual versioned layout rendered by the keyboard.

A Nonce is not automatically a secret key, password or source of entropy. Its purpose, uniqueness scope, lifetime and consumption rules must be defined by the protocol.

Supported profiles may include:

**A. Local CSPRNG profile**  
Creates fresh values using a cryptographically secure random number generator provided by the operating system.

**B. Application-provided challenge profile**  
Receives a fresh challenge from a participating application or protocol coordinator.

**C. Wallet-assisted configuration profile**  
Uses a wallet-authorized signature over a fresh, domain-separated challenge as an input to a deterministic configuration-selection procedure.

**D. Hybrid profile**  
Combines locally generated session material with an external, verified protocol contribution.

Profiles must be independently selectable and documented. MetaMask must not be required for ordinary keyboard operation or a local-only Nonce profile.

### 3.4 Wallet Integration Adapter

Provides a controlled interface to a compatible external wallet or cryptographic provider.

The adapter requests supported operations, handles approval or rejection, and returns results to the application-side coordinator.

The keyboard must not access wallet databases, private keys or seed phrases. Wallet handoff must use supported wallet or application interfaces, not private wallet internals.

### 3.5 Secure Input Session Coordinator

Coordinates cryptographic authorization when the receiving application marks an input session as protected.

It manages:
- Protected input-session identification.
- Start and exit authorization settings.
- Fresh challenges for each transition.
- Wallet/provider requests.
- Verification results returned by the application.
- Session-state transitions.
- Cancellation, expiry, rejection and recovery.

This component may reside in an application SDK, companion component or another suitable integration layer. Its final placement is a platform-specific design decision.

### 3.6 Application Integration Interface

A common interface, provisionally named **Secure Input Session API (SISA)**, will allow participating applications to declare and manage protected input sessions.

SISA must be specified independently of the keyboard UI. It communicates the requested operation and session context and returns an authorization result for application verification.

Applications that do not implement this integration may still use the keyboard for ordinary input, but cannot be assumed to enforce cryptographic start/exit authorization.

## 4. Keyboard layouts

### 4.1 Conventional configuration

The conventional configuration is the reference layout and must include:
- Numeric row containing 0–9.
- Conventional alphabetic arrangement.
- Spanish-language support, including Ñ and accented characters.
- Uppercase and lowercase operation.
- Punctuation and special characters.
- Space, backspace and enter.
- Shift and applicable modifiers.
- Access to numbers and additional symbols.

The visual arrangement may adapt to screen size and platform while preserving defined character and action mappings.

### 4.2 Nonce configurations

Nonce configurations may modify more than letter order. They may include:
- Alternative letter arrangements.
- Alternative character combinations.
- Additional horizontal rows.
- Expanded access to frequently used symbols.
- Repositioned punctuation and special characters.
- Different groupings of numbers, letters and symbols.
- Other versioned arrangements defined by the project.

The numeric row and essential keyboard actions must remain available in all initial configurations.

Example configuration catalogue:

| ID | Example configuration |
|---|---|
| N-00 | Conventional layout |
| N-01 | Alternative letter ordering |
| N-02 | Alternative symbol arrangement |
| N-03 | Additional upper character row |
| N-04 | Combined dynamic arrangement |

These identifiers are examples, not a limit on the number of configurations.

### 4.3 Configuration selection

Authorized participants must be able to derive or identify the same configuration when protocol verification requires it.

The selector must use a versioned, domain-separated derivation procedure and a defined mapping to the configuration catalogue. If numeric reduction is used, the implementation must avoid modulo bias.

Changing key positions alone does not guarantee input security. Dynamic layouts are one measure and must be evaluated against the actual threat model.

## 5. Cryptographic authorization of input sessions

### 5.1 Purpose

This feature controls two transitions of a protected text-input session:

- **Start authorization:** approval is required before writing can begin.
- **Exit authorization:** approval is required before the protected input session can be exited.

The signature authorizes the session transition. It is not a signature of every character, is not automatically a signature of the complete text, and does not authorize a blockchain transaction or form submission.

The feature is optional and controlled through keyboard settings. The participating application must also enforce the protocol.

### 5.2 Independent settings

The keyboard must expose separate settings:

- Require cryptographic authorization to start input: on/off.
- Require cryptographic authorization to exit input: on/off.

| Start | Exit | Behavior |
|---|---|---|
| Off | Off | Conventional input-session behavior |
| On | Off | Authorize before writing begins |
| Off | On | Authorize before exiting protected input |
| On | On | Authorize both transitions |

These settings express the user's keyboard preference. They do not override an application's own security policy. Policy conflicts must be resolved explicitly rather than silently weakening application requirements.

### 5.3 Start authorization workflow

1. The user focuses a field declared protected by a participating application.
2. The application-side coordinator creates a fresh challenge for `INPUT_START`.
3. The request is bound to the application domain, input-session identifier, intended account or public identifier, challenge and expiry.
4. The configured provider presents the request for explicit user approval.
5. The provider returns a signature or rejection.
6. The application verifies signer, operation, domain, challenge, expiry and session association.
7. On successful verification, the application authorizes the input session and the keyboard permits writing.
8. On rejection, expiry or verification failure, protected writing remains unavailable and a clear recovery path is provided.

### 5.4 Exit authorization workflow

1. The user requests to exit the protected input session.
2. The application-side coordinator creates a fresh challenge for `INPUT_EXIT`.
3. The request is bound to the relevant application and session context, with a distinct operation identifier.
4. The provider presents the request for explicit approval.
5. The application verifies the signature and challenge.
6. On success, the application authorizes the session to close.
7. On rejection or failure, the session must not be silently marked as successfully closed. The application preserves entered data according to its recovery policy and provides retry or cancellation.

The exit signature authorizes leaving the input session. It does not itself submit, store, publish, sign or discard the text. Those remain separate application decisions.

### 5.5 Session states

Initial state model:

`IDLE → AUTHORIZING_START → ACTIVE → AUTHORIZING_EXIT → CLOSED`

Additional states:
- `START_REJECTED`
- `EXIT_REJECTED`
- `EXPIRED`
- `CANCELLED`
- `PROVIDER_UNAVAILABLE`
- `VERIFICATION_FAILED`
- `RECOVERY_REQUIRED`

A start signature cannot authorize exit, and an exit signature cannot authorize start. Each transition requires a fresh, single-use challenge.

## 6. MetaMask integration

### 6.1 Optional provider

MetaMask is an optional integration target for wallet-assisted configuration derivation and cryptographic input-session authorization.

The integration must use supported wallet interfaces and must not depend on private MetaMask implementation details.

### 6.2 Wallet-assisted configuration derivation

When the wallet-assisted profile is enabled, the protocol may:

1. Create a fresh challenge and session context.
2. Request a signature over a clearly described, domain-separated payload.
3. Verify that the signature corresponds to the expected account and payload.
4. Use the verified signature result together with the fresh challenge and a versioned derivation procedure to select a keyboard configuration.
5. Record only non-sensitive session/configuration metadata needed for verification.

A wallet signature is an authorization artifact, not an independent source of secret entropy. The project must not describe a signature as a random-number generator. Fresh challenges prevent reuse of earlier authorization; the local CSPRNG or another specified source remains responsible for cryptographic freshness.

The selector must be treated according to its actual security properties. It must not be described as secret if the protocol exposes it to the application or verifier.

### 6.3 Input start and exit authorization

MetaMask may authorize `INPUT_START` and `INPUT_EXIT`.

The request should use a structured, human-readable payload where supported and identify:
- Requesting application/domain.
- Requested operation.
- Input-session identifier.
- Fresh challenge.
- Intended account or signer context.
- Expiry or validity policy.
- Protocol version.

The provider must request explicit approval. User rejection, unavailable wallet, account change, provider failure and invalid response must be handled as defined failure states.

### 6.4 Separation from transaction signing

The following are different operations and must not be conflated:
- Wallet connection.
- Message or structured-data signature.
- Input-session start authorization.
- Input-session exit authorization.
- Blockchain transaction signing.

Teclado Nonce does not require transaction-signing permission for input-session authorization. Any transaction requested by an application must be a separate wallet request with its own review and approval.

## 7. Security and privacy requirements

The implementation must address:
- Cryptographically secure generation of fresh challenges.
- Single-use challenge tracking and expiry.
- Domain and operation separation.
- Session binding and account-change handling.
- Signature verification by the requesting application.
- Explicit wallet approval and rejection paths.
- No private-key or seed-phrase access by the keyboard.
- No silent signing or transaction approval.
- No unnecessary logging, analytics or persistent history of sensitive input.
- Secure handling of temporary input data.
- Clear behavior on application interruption, wallet disconnection and process restart.
- Versioned configuration schemas and derivation procedures.
- Tests for replay, cross-session reuse and cross-application reuse.

A dynamic layout does not prevent malware, operating-system keylogging, screen capture, malicious applications, phishing, clipboard compromise or observation of the display. It must not be marketed as protection against those threats without additional controls and evidence.

A wallet signature proves that the relevant cryptographic account signed the specified request. It does not by itself prove the physical identity of the operator or that the device is uncompromised.

## 8. Platform implementation

### 8.1 Android

The Android implementation is intended to operate as a system keyboard through the Android Input Method Editor (IME) framework.

The implementation must evaluate:
- Keyboard lifecycle and input connections.
- Conventional and dynamic layout rendering.
- Session-state handling.
- Platform permissions and keyboard privacy expectations.
- Interaction with a participating application.
- Wallet handoff through supported application/wallet integration.

An IME cannot independently impose cryptographic policy on every arbitrary application. Protected input requires an application-side coordinator or equivalent integration. Wallet requests should be coordinated outside the keyboard process where required by the platform and wallet interface.

### 8.2 Linux

The Linux implementation will be evaluated as one of:
- A virtual keyboard within its own application.
- A desktop virtual keyboard.
- A system-integrated input method.

The selected architecture must support the common configuration model and protected-input integration where the desktop environment permits it. Relevant input-method frameworks and desktop-session constraints must be reviewed before selection.

### 8.3 Termux and LinDesk

Compatibility with Termux and LinDesk is a target for investigation, not an assumed guarantee.

Testing must establish whether the graphical session, input-method mechanism and permissions support the selected Linux implementation in each environment.

## 9. Common specification and interoperability

Android and Linux must share a platform-neutral specification covering:
- Configuration identifiers and schema versions.
- Rows, keys, characters and action mappings.
- Numeric-row behavior.
- Nonce profiles and challenge lifecycle.
- Configuration-selector derivation.
- Input authorization settings.
- `INPUT_START` and `INPUT_EXIT` semantics.
- Session states and recovery.
- SISA request/response contracts.
- Error codes and compatibility rules.

Platform-specific UI and operating-system integration may differ. Protocol meaning and expected state transitions must not.

## 10. External code and repository independence

This repository is the independent project repository for Teclado Nonce byLAEV.

External keyboard repositories may be used as research references or possible sources of individually selected components. The project must not import or mirror an entire external keyboard repository merely to use its functionality.

Before reusing any external component:
1. Identify the component and why it is needed.
2. Review architecture and maintenance status.
3. Verify license and compatibility obligations.
4. Review security implications and dependencies.
5. Adapt only necessary code permitted by its license.
6. Preserve required copyright and attribution notices.
7. Document provenance and modifications.

No external source code is approved merely because it appears in a research list.

## 11. Development workplan

### Stage 0 — Architecture and scope approval
- Review and approve this README.
- Confirm keyboard functions and initial layouts.
- Confirm independent start/exit settings.
- Confirm Nonce profiles and MetaMask's optional role.
- Confirm application-cooperation requirements.
- Confirm repository independence.

**Deliverable:** approved architecture and scope.

### Stage 1 — Technical research
- Evaluate Android IME foundations.
- Evaluate Linux virtual-keyboard and input-method options.
- Review external repositories and licenses.
- Evaluate supported MetaMask integration mechanisms.
- Evaluate Termux and LinDesk constraints.
- Compare reuse, adaptation and independent implementation.

**Deliverable:** technical evaluation and platform-selection report.

### Stage 2 — Common specification
- Define keyboard configuration schema.
- Define conventional and initial Nonce layouts.
- Define Nonce profiles and selector rules.
- Define SISA contracts.
- Define input-session state transitions.
- Define failure and recovery behavior.

**Deliverable:** platform-neutral functional specification.

### Stage 3 — Nonce prototype
- Implement local CSPRNG profile.
- Implement challenge freshness and single-use tracking.
- Implement configuration selection.
- Evaluate wallet-assisted derivation with fresh, domain-separated challenges.
- Test deterministic reproduction where required.
- Test replay and cross-session rejection.

**Deliverable:** working Nonce/configuration-selection prototype.

### Stage 4 — Android prototype
- Implement conventional keyboard mode.
- Implement numeric and additional character rows.
- Implement alternative configurations.
- Integrate Nonce engine.
- Implement application-side protected-input flow.
- Test input lifecycle and failure handling.

**Deliverable:** Android prototype.

### Stage 5 — Linux prototype
- Select Linux integration model.
- Implement conventional and dynamic configurations.
- Integrate Nonce engine.
- Implement protected-input integration where supported.
- Test desktop integration.
- Evaluate Termux and LinDesk.

**Deliverable:** Linux prototype and compatibility report.

### Stage 6 — Wallet integration
- Implement provider-neutral wallet adapter.
- Add MetaMask connection and supported signing requests.
- Implement wallet-assisted configuration derivation.
- Implement start and exit authorization.
- Verify signer, operation, domain, challenge and expiry.
- Test rejection, disconnection and recovery.

**Deliverable:** wallet-integration prototype.

### Stage 7 — Security and functional validation
- Test every start/exit setting combination.
- Test conventional and Nonce layouts.
- Test freshness and replay rejection.
- Test invalid signatures and wrong accounts.
- Test interrupted sessions and wallet failures.
- Review data retention and logging.
- Document vulnerabilities, residual risks and limitations.

**Deliverable:** security and functional test report.

### Stage 8 — Release preparation
- Audit source and dependencies.
- Review license obligations.
- Prepare reproducible build and installation instructions.
- Define versioning and configuration compatibility.
- Add automated functional and protocol tests.
- Publish approved platform releases.

**Deliverable:** documented Android and Linux releases.

## 12. Initial acceptance criteria

**Keyboard**
- Conventional text entry works.
- Numeric row is available in initial layouts.
- Spanish character support is implemented.
- At least one alternative Nonce layout works.
- Additional row or symbol configuration works.
- Configuration switching is valid.

**Nonce**
- At least one local cryptographic freshness profile exists.
- Configuration selection is defined.
- Session association and challenge expiry work.
- Replayed challenges are rejected.
- Wallet-assisted derivation behavior is documented if implemented.

**Input authorization**
- Start authorization can be enabled independently.
- Exit authorization can be enabled independently.
- All four setting combinations behave as specified.
- Protected-input enforcement is performed by a participating application.
- Approval, rejection and recovery paths work.

**Wallet integration**
- Supported wallet connection and signing requests work.
- Operation/domain/session binding is correct.
- The application verifies the signature.
- The keyboard does not access private keys or seed phrases.
- Transaction signing is not implicit in input authorization.

**Cross-platform**
- Android prototype works as an IME.
- Linux prototype works in its selected environment.
- Both follow the common specification.
- Termux and LinDesk findings are documented.

## 13. Project status and priorities

The project is in the architecture and technical-research stage. This README defines the proposed scope and workplan; it does not claim that the features have already been implemented, audited or security-certified.

Immediate priorities:
1. Approve the functional and security architecture.
2. Complete the Android/Linux technical comparison.
3. Define the common configuration schema and SISA protocol.
4. Validate the Nonce and wallet-assisted derivation design.
5. Build and test prototypes before integrating the keyboard into WICI Cliente Test Network.

## 14. Project statement

**Teclado Nonce byLAEV is a cross-platform dynamic keyboard and secure-input infrastructure for decentralized electronic ecosystems. It provides configurable Nonce-based keyboard layouts and optional cryptographic authorization for starting and exiting protected text-input sessions, while preserving the separation between keyboard operation, wallet custody and application-level verification.**

**Designed and directed by LAEV.**
