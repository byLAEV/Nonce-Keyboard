# Nonce generation configuration — Stage 3

**Status:** Phase 1 baseline decisions implemented in the Stage 3 branch. Corrective commits verified by GitHub Actions run #75 (Kotlin core tests and documentation/SHA-256 checkout checks passed). Independent technical review approval remains pending.

## Keyboard structure

1. Numeric row: digits 0–9, fixed and isolated.
2. Additional row: exactly twelve frequent-use symbols, fixed in the initial Phase 1 profile.
3. Alphabetic row: QWERTY letters including Ñ, eligible for Nonce permutation.
4. Control row: Backspace, Enter, Shift and mode/symbol controls. Space is a logical control action placed visually in the alphabetic row so it can remain fixed or move among the permitted alphabetic positions.

Additional-row inventory: `? : _ - / ~ = % # + ( )`.

## Phase 1 generation policy

| Dimension | Policy |
|---|---|
| Nonce activation | Local on/off |
| Generation trigger | Entering Nonce; manual regeneration may be permitted by platform/UI configuration |
| Session lifetime | Stable during the active input session |
| Letter shuffle | Enabled within the alphabetic row |
| Space | Independently configurable: fixed or movable within the alphabetic row |
| Additional symbol row | Fixed; excluded from letter permutations |
| Numeric row | Fixed; digits 0–9 remain isolated |
| Production randomness | JVM SecureRandom provider |
| Test randomness | Injected deterministic seeded source only |
| Validation | Validate source and generated layout |
| Failure behavior | Reject invalid generation; caller retains conventional/last-valid layout |
| Reset | Explicit return to conventional layout |
| Typed text | Never stored or logged by the engine |

## Implementation constraints

- The engine belongs in platform-neutral `core`.
- Use Fisher–Yates over the explicit set of alphabetic letter IDs.
- Never change a key ID, definition, label or action during permutation.
- Space is identified by its unique `KeyAction.Space`, not by a fixed key ID; its existing ID and action are preserved. Its logical action is a control, but its visual placement is in the alphabetic row.
- The injected bounded-random source must return a value in `[0, bound)`; the generator rejects out-of-range output.
- Numeric, additional-symbol and control rows remain unchanged in their key order.
- Never regenerate per keystroke.
- UI/platform code owns input-session lifecycle and decides when a generation call is allowed.
- `allowManualRegeneration` records UI/platform policy; the core generator does not enforce it. The caller must check it before exposing a manual regenerate action.
- Production entropy must come from a cryptographic provider; deterministic randomness is test-only.

## Statistical and integrity verification

Tests check key/action preservation, row isolation, Space placement, deterministic reproducibility, source-layout rejection, generated-layout validation and approximate position frequencies over repeatable trials. Frequency tests can expose gross bias or implementation defects; they are not proof of cryptographic unpredictability or resistance to keylogging.

## Deferred

Symbol shuffling, numeric shuffling, cross-row mixing, timed automatic regeneration, user-defined arbitrary key zones, and user-facing movement-intensity profiles remain out of the Phase 1 baseline.
