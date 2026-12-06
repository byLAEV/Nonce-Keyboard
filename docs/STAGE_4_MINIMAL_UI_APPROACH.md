# Stage 4 — Minimal UI Approach and Toolkit Evaluation

**Status:** Proposal for LAEV approval  
**Scope:** Stage 4 visual presentation only  
**Related:** Issue #11; PR #12 (session and presentation adapter)

## Design objective

The first visual keyboard must be intentionally plain, lightweight and easy to maintain. It is a functional prototype, not a polished product interface.

Do not add a theme engine, animation system, custom visual effects, advanced settings, or a large UI dependency just to draw keys.

## Minimum visual specification

- Draw validated rows in the declared order.
- Use simple rectangular key surfaces with readable labels.
- Use basic spacing and a restrained, system-default appearance.
- Give semantic controls such as Space, Backspace and Enter only the minimum width needed for usability.
- Show the NORMAL/NONCE mode and only essential mode/regeneration controls.
- Use the same presentation path for NORMAL and NONCE.
- Dispatch actions by stable key ID and semantic action, never by label or screen coordinate.
- Respect accessibility labels and platform touch/click conventions.
- Do not collect, retain or log typed text in the shared core.

Visual themes, color palettes, animation, alternate key shapes, customizable sizing and advanced previews are future-stage enhancements.

## Toolkit options

| Option | Benefits | Costs / risks | Assessment for first version |
|---|---|---|---|
| Platform-native basic widgets | Standard for the platform; small surface area; familiar accessibility and input behavior; no cross-platform UI runtime required | Separate thin UI adapter per platform | Preferred direction for a minimal first version, subject to approval |
| Cross-platform UI toolkit | May share UI code and appearance across platforms | Adds framework/tooling/dependencies; may be unnecessary for a simple key grid; requires a broader platform decision | Do not introduce solely for the first basic screen |
| Custom drawing / custom widget engine | Full visual control | Must implement sizing, hit-testing, accessibility, focus and platform behavior; increases maintenance | Avoid for the initial version |

## Platform direction (not yet approved)

- **Android:** evaluate basic native View widgets for the first screen. Avoid adopting a declarative or cross-platform framework solely for visual polish.
- **Linux:** defer the concrete toolkit choice to Stage 7, when target desktop/input environments are defined. Evaluate the simplest native option against the actual target rather than selecting a universal toolkit now.
- **Shared core:** remain Kotlin/platform-neutral. The existing presentation/render model should supply row/key semantics; platform code should draw and dispatch.

This is a recommendation, not a framework approval or dependency authorization. No toolkit or platform UI dependency is added by this document.

## Implementation sequence

1. Approve or revise the platform direction above.
2. Implement the smallest visual host for the approved first target using basic widgets.
3. Connect it to the existing presentation/session layer.
4. Verify row order, stable key actions, NORMAL/NONCE rendering, Space identity, session stability and manual regeneration policy.
5. Run CI and record actual test results.
6. Keep themes and visual customization outside this increment.

## Definition of done for the minimal visual increment

- The keyboard is visible and interactive in the selected prototype host.
- Required rows and essential controls are visible.
- NORMAL and NONCE use the same rendering path.
- Key actions remain tied to stable IDs.
- No text capture/logging or visual-framework dependency is added to the shared core.
- Tests and CI evidence are recorded.
- The UI remains deliberately simple; visual polish is not a completion requirement.
