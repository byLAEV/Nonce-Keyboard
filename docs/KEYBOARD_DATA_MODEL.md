# Keyboard Data Model — Technical Specification

**Project:** Nonce Keyboard byLAEV  
**Stage:** 2 — Keyboard data model  
**Version:** 1.0.0  
**Status:** Implementation specification

## 1. Purpose
Define the smallest platform-neutral representation of a keyboard. The model represents logical keys and placement. It does not render UI, insert text into an OS field, generate Nonce layouts or access Android/Linux APIs.

## 2. Invariants
1. Stable key identity: KeyId is independent of label and position.
2. Moving a key never changes its logical action.
3. Each declared key appears in exactly one row position.
4. Every row reference points to a declared key.
5. Key and row IDs are unique.
6. Space, Backspace and Enter each occur exactly once.
7. Space is a dedicated action, not a whitespace TextInput.
8. The Numeric row contains digits 0–9 exactly once.
9. Space is placed in an Alphabetic row; Stage 3 may move it only among approved alphabetic positions.
10. Every layout has a positive schema version.
11. No Android/Linux/UI toolkit types occur in the model.
12. Layout transformations produce new immutable value instances.

## 3. Entities
- KeyId: stable non-empty identifier, e.g. letter.q, digit.1, control.space.
- RowId: stable non-empty row identifier.
- KeyAction: TextInput(text), Space, Backspace, Enter, Shift, SwitchMode or SwitchSymbols. Adapters execute the intent.
- KeyVariant: modifier set and output string; variants do not change key identity.
- KeyDefinition: KeyId, display label, base action and optional variants.
- KeyboardRow: RowId, row kind (Numeric, Additional, Alphabetic, Control, Symbols) and ordered KeyId list. List order is visual position.
- KeyboardLayout: stable ID, schema version, mode (Normal/Nonce), key definitions and ordered rows.

## 4. Reference layout requirements
A valid Phase 1 layout contains digits 0–9 in one Numeric row, a separate Additional row, alphabetic keys including Ñ, and Space/Backspace/Enter exactly once. Shift and mode/symbol controls are represented as logical actions where configured. Accented vowels may be variants or use a symbol/diacritic mechanism. Exact UI interaction is outside this contract.

## 5. Normal and Nonce layouts
Normal uses conventional QWERTY ordering. Nonce may change ordered KeyId references while reusing the same logical definitions. The validator checks structure and invariants; Stage 3 determines permitted permutations and cryptographic randomness.

## 6. Validation
Validation returns stable error codes and never silently repairs malformed layouts. It detects blank IDs, unsupported schema versions, duplicate IDs, duplicate placements, unplaced keys, unknown references, missing/duplicate required actions, empty text input, missing/duplicate/misplaced digits and non-digit keys in the Numeric row, missing Space and Space outside an Alphabetic row. Invalid layouts must not be rendered as valid keyboards.

## 7. Acceptance matrix
| Case | Expected |
|---|---|
| Normal reference layout | Valid |
| Nonce with reordered letters and moved Space in alphabetic row | Valid |
| Same key moved to another position | Same ID/action |
| Duplicate key or row ID | Invalid |
| Duplicate placement or unplaced key | Invalid |
| Unknown key reference | Invalid |
| Missing/duplicate Space, Backspace or Enter | Invalid |
| Space in Numeric/Additional row | Invalid |
| Missing/duplicate/misplaced digit | Invalid |
| Non-digit key in Numeric row | Invalid |
| Empty TextInput payload | Invalid |
| Schema version below 1 | Invalid |

## 8. Exclusions
No Nonce generation/randomization, Android IME, Linux UI, text insertion, settings persistence, MetaMask, wallet, Web3, signature, network or telemetry code in Stage 2.
