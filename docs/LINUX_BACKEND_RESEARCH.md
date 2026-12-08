# Linux backend research — Stage 7

**Project:** Nonce Keyboard byLAEV  
**Research date:** 2026-12-08  
**Status:** Preliminary technical comparison; no Linux backend selected yet.

## 1. The architectural distinction

A Linux desktop keyboard can mean two different products:

1. **Input-method engine:** the desktop input-method framework routes committed text to the focused application. This is the closest architectural match to Android's `InputMethodService` and avoids global synthetic key injection.
2. **On-screen keyboard:** a visible window with clickable keys. It still needs a permitted way to deliver text to the focused application; that delivery path differs between X11 and Wayland.

These should not be conflated. A keyboard window does not automatically gain permission to inject input into arbitrary Wayland applications.

## 2. Framework comparison

| Option | Strengths | Constraints |
|---|---|---|
| IBus | Established Linux input-method framework; engine API and D-Bus-based architecture; common in GNOME; commit-text and key-event engine operations are documented | Need to validate the preferred engine language/runtime and compatibility with each desktop; do not assume every application/toolkit behaves identically |
| Fcitx 5 | Explicit X11 and Wayland support; extensible addon/input-method architecture; documented developer path for custom engines | Native shared-library addon path is C++-oriented; a Kotlin core would need a carefully designed bridge or separate process boundary |
| Direct X11 injection | Straightforward proof of concept in a controlled X11 session | Not a Wayland solution; global synthetic input has broader privileges and should not be the default |
| Native Wayland virtual-keyboard injection | Can provide a compositor-authorized virtual keyboard where supported | Protocol and compositor support are not universal; must not claim generic Wayland support or silently fall back to privileged injection |

## 3. Wayland compatibility

Wayland input-method behavior depends on the compositor, toolkit and protocol version. Fcitx's own documentation describes different configurations for Plasma, GNOME, Sway and Weston, and notes that some application/toolkit combinations require different input-method modules or protocol versions. Therefore the project must publish a tested compatibility matrix rather than a blanket “Wayland supported” claim.

## 4. Preliminary direction

For the first Linux proof of concept:

- Treat a framework-backed input-method engine as the primary path, not global key injection.
- Evaluate IBus and Fcitx 5 with the same minimal acceptance test: activate the engine, render or expose the Nonce layout, commit one key, handle Space and Backspace, switch NORMAL/NONCE, and confirm that the active layout remains stable.
- Keep the Kotlin core as the source of truth for layout generation, validation, key identity and session rules.
- Keep all framework-specific code outside `core`.
- Choose the first backend only after verifying a practical bridge to the Kotlin/JVM core, package availability and a reproducible test environment.
- Test X11 and Wayland as separate targets. Initial release support should be limited to the exact desktop/compositor and toolkit combinations tested.

## 5. Security and privacy constraints

- Do not request surrounding editor text for normal key insertion.
- Do not store typed text, key history, passwords or suggestions.
- Do not log input content.
- Avoid root, `uinput` or broad global injection unless a separately reviewed requirement makes it unavoidable.
- Treat password/sensitive-field behavior as a separate acceptance test.
- Preserve semantic actions and stable key IDs; never infer an action from a displayed label or screen coordinate.

## 6. Sources

- Fcitx 5 project README and supported platforms: https://github.com/fcitx/fcitx5
- Fcitx 5 developer guide for custom input-method addons: https://fcitx-im.org/wiki/Develop_an_simple_input_method
- Fcitx 5 Wayland compatibility guide: https://fcitx-im.org/wiki/Using_Fcitx_5_on_Wayland
- IBus project and architecture: https://github.com/ibus/ibus
- IBus engine API reference: https://lazka.github.io/pgi-docs/IBus-1.0/classes/Engine.html

**Decision gate:** Stage 7 must not be marked complete until one backend is selected, the Kotlin-core bridge is demonstrated, an installable proof of concept exists, and tests pass in the declared environment.