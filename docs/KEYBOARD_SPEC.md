# Keyboard Functional Specification

**Project:** Nonce Keyboard byLAEV  
**Status:** Approved for Phase 1 implementation  
**Approval record:** LAEV explicitly authorized completion of Stage 0 and progression to Stage 2 on 2026-12-05.  
**Scope:** Phase 1 independent keyboard. MetaMask remains excluded.

## 1. Modes
The keyboard provides a conventional QWERTY mode and an alternative Nonce mode. The user can enable or disable Nonce in local settings. Ordinary typing must not require MetaMask, a wallet, network access or a signature.

## 2. Required structure
- Numeric row containing digits 0–9.
- Separate additional horizontal row above the alphabetic rows for configurable keys or symbols.
- Alphabetic rows based on conventional QWERTY.
- Space, backspace, Enter, Shift/case control and punctuation/symbol access.
- Spanish support, including Ñ and accented vowels through character variants or the selected symbol/diacritic mechanism.

The additional row does not replace the numeric row.

## 3. Key identity and action
Every key has a stable logical identifier independent of its label, row or visual position. Moving a key changes only its placement; its logical action remains unchanged. A valid layout cannot duplicate a logical key or omit a required key. Display labels and character variants are separate from logical actions.

## 4. Nonce behavior
Nonce mode may reorder letters and other explicitly eligible keys and may support additional combinations or symbol arrangements. A generated layout must preserve the required key set, pass validation before display and remain stable during an input session. Returning to normal mode restores the conventional layout.

The exact randomization algorithm, eligible-key policy and generation trigger belong to Stage 3 and must be specified and tested before the Nonce engine is implemented. Control keys are not assumed to be freely movable.

## 5. Space-key rule
The space key is a distinct logical key whose action is always insert space. In Nonce mode it may rotate among permitted positions within the participating alphabetic-key area, including positions between letters. Its position must never change its action; it must not disappear, duplicate or become a character key. The numeric and additional rows remain structurally distinct from the alphabetic area.

## 6. Session behavior
The selected layout remains stable until the input session ends or the user explicitly changes mode/layout. Losing focus or switching applications must not silently mutate the layout. The Nonce-engine stage will define the exact generation trigger and reset mechanics and provide deterministic test vectors plus secure local randomness in production.

## 7. Configuration and privacy
Phase 1 settings are local and include Nonce on/off, return to conventional layout, persistence across restart and safe defaults for missing/invalid settings. Configuration must not store typed text. Input processing is local; typed text must not be unnecessarily stored, logged or transmitted. Security-relevant randomness must use a cryptographically secure random-number generator. Layout rearrangement alone does not prevent keylogging, screen capture or observation by a compromised operating system.

## 8. Phase boundary
Phase 1 excludes MetaMask, wallet connection/signing, Web3 libraries, private-key/seed-phrase handling and signature-based input-session authorization. That optional start/exit authorization concept remains a future Phase 2 design item; it is not a per-character signature, complete-text signature, form submission or transaction signature.

## 9. Approval checklist
- [x] Conventional QWERTY mode and normal fallback.
- [x] Numeric row with digits 0–9.
- [x] Additional horizontal row distinct from numeric row.
- [x] Spanish characters, including Ñ and accented vowels.
- [x] Stable key identity independent of visual position.
- [x] Nonce reordering without changing logical actions.
- [x] Space may rotate among permitted alphabetic-area positions while retaining its space action.
- [x] Active layout remains stable during an input session.
- [x] Local Nonce on/off and reset to normal.
- [x] Phase 1 independent of MetaMask and wallet authorization.

**Approval:** Stage 0 is approved by LAEV for progression to Stage 2. Details assigned to Stage 3 remain Stage 3 work, not unstated assumptions.
