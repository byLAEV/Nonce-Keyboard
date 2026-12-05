# Keyboard Functional Specification — Draft for Review

**Project:** Nonce Keyboard byLAEV  
**Status:** Draft — requires LAEV approval  
**Scope:** Phase 1, independent keyboard; no MetaMask implementation.

This document records the current functional requirements for review. It is not an approved final specification until LAEV confirms it.

## 1. Keyboard modes

The keyboard must provide two modes:

1. **Normal mode:** a conventional, familiar keyboard layout.
2. **Nonce mode:** a layout generated from the approved Nonce rules.

The user must be able to enable or disable Nonce mode in the keyboard settings. Normal typing must not require MetaMask, a wallet, an internet connection or a signature.

## 2. Required visual elements

The keyboard design must include:

- A numeric row.
- The normal alphabetic keyboard rows.
- An additional horizontal row above the normal keyboard for configurable keys or symbols.
- Space, backspace and Enter.
- Shift/case control.
- Access to punctuation and symbols.
- Spanish-language characters, including Ñ and accented vowels, where the selected language layout requires them.

The exact key labels and final visual arrangement must be approved before implementation.

## 3. Nonce layout behavior

Nonce mode may change the arrangement of eligible letters and other approved keys. The design may also support additional combinations and configurable keys.

Rules:

- The logical identity of a key must not change when its visual position changes.
- A key must always perform its assigned action.
- A generated layout must not contain duplicate logical keys or omit required keys.
- The active layout must remain stable during a typing session unless the user explicitly requests a change.
- Returning to normal mode must restore the conventional layout.

## 4. Space-key behavior

The space key is a special functional key.

The approved Nonce design may rotate or reposition the space key among permitted keyboard positions, including positions within the participating letter area.

Its action must remain **insert a space** regardless of its visual position.

The implementation must not accidentally convert a space action into a letter action, or vice versa.

## 5. Additional row

The additional horizontal row is part of the keyboard design, not a replacement for the numeric row.

It may contain configurable keys, symbols or other approved functions. The final row contents, number of keys and behavior are pending design approval.

## 6. Session and layout generation

Before implementation, the following decisions must be confirmed:

- When a Nonce layout is generated: keyboard activation, start of an input session, or explicit user action.
- Whether a new layout is generated for every input session.
- Which keys participate in reordering.
- Whether the additional row participates in Nonce.
- Which positions are allowed for the space key.
- Whether layout generation is deterministic for a test seed only, while production uses secure randomness.
- How layout changes are handled when the keyboard loses focus or the application changes.

The keyboard must not unexpectedly change its layout while the user is entering text.

## 7. Privacy and Phase 1 security boundaries

Phase 1 must:

- Process keyboard input locally.
- Avoid unnecessary storage of typed text.
- Avoid transmitting typed text.
- Avoid logging typed text in debug or release builds.
- Use secure randomness for security-relevant Nonce generation.
- Clearly document that layout reordering alone does not prevent keylogging or a compromised operating system from observing text.

## 8. MetaMask exclusion

MetaMask and wallet-based signature authorization are out of scope for this specification's Phase 1 implementation.

Phase 1 must be independently usable. A future Phase 2 may add an authorization protocol for starting or exiting a protected input session, after the keyboard has passed its acceptance tests.

## 9. Approval checklist

- [ ] Approve the normal keyboard visual layout.
- [ ] Approve numeric row contents and behavior.
- [ ] Approve additional-row contents and behavior.
- [ ] Approve eligible keys for Nonce rearrangement.
- [ ] Approve the space-key rotation rule.
- [ ] Approve the layout-generation timing.
- [ ] Approve session stability and reset behavior.
- [ ] Confirm Phase 1 remains independent of MetaMask.

**Implementation gate:** do not begin the Nonce engine until this draft has been reviewed and the relevant decisions are approved.
