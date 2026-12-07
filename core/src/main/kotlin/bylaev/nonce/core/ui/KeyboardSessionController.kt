package bylaev.nonce.core.ui

import bylaev.nonce.core.engine.NonceGenerationConfig
import bylaev.nonce.core.engine.NonceLayoutGenerator
import bylaev.nonce.core.model.KeyAction
import bylaev.nonce.core.model.KeyId
import bylaev.nonce.core.model.KeyboardLayout
import bylaev.nonce.core.model.KeyboardLayoutValidator
import bylaev.nonce.core.model.LayoutMode
import bylaev.nonce.core.model.RowKind

/**
 * Minimal platform-neutral UI/session adapter for Stage 4.
 * Does not render widgets, insert text into an OS field, or retain typed text.
 */
data class KeyboardKeyPresentation(
    val id: KeyId,
    val label: String,
    val action: KeyAction,
    val rowKind: RowKind,
    val visualIndex: Int
)

data class KeyboardRowPresentation(
    val id: String,
    val kind: RowKind,
    val keys: List<KeyboardKeyPresentation>
)

data class KeyboardPresentation(
    val layoutId: String,
    val mode: LayoutMode,
    val rows: List<KeyboardRowPresentation>
)

enum class KeyboardSessionError {
    INVALID_LAYOUT,
    SESSION_NOT_ACTIVE,
    MANUAL_REGENERATION_DISABLED
}

sealed interface KeyboardSessionResult {
    data class Success(val layout: KeyboardLayout) : KeyboardSessionResult
    data class Failure(val error: KeyboardSessionError) : KeyboardSessionResult
}

class KeyboardSessionController(
    private val normalLayout: KeyboardLayout,
    private val generator: NonceLayoutGenerator,
    private val config: NonceGenerationConfig
) {
    private var activeLayout: KeyboardLayout? = null

    init {
        require(normalLayout.mode == LayoutMode.NORMAL) {
            "Session controller requires a conventional NORMAL source layout"
        }
        require(KeyboardLayoutValidator.isValid(normalLayout)) {
            "Session controller requires a valid conventional layout"
        }
    }

    /** Starting an already active session is idempotent: it never regenerates. */
    fun start(mode: LayoutMode = LayoutMode.NORMAL): KeyboardSessionResult {
        activeLayout?.let { return KeyboardSessionResult.Success(it) }
        val layout = when (mode) {
            LayoutMode.NORMAL -> normalLayout
            LayoutMode.NONCE -> {
                if (!config.enabled) return KeyboardSessionResult.Failure(KeyboardSessionError.INVALID_LAYOUT)
                generator.generate(normalLayout, config)
            }
        }
        activeLayout = layout
        return KeyboardSessionResult.Success(layout)
    }

    /** Explicit mode transition ends the old session and starts the requested mode. */
    fun changeMode(mode: LayoutMode): KeyboardSessionResult {
        activeLayout = null
        return start(mode)
    }

    /** Regeneration is an explicit action and only permitted when configured. */
    fun regenerateManually(): KeyboardSessionResult {
        val current = activeLayout
            ?: return KeyboardSessionResult.Failure(KeyboardSessionError.SESSION_NOT_ACTIVE)
        if (current.mode != LayoutMode.NONCE || !config.enabled) {
            return KeyboardSessionResult.Failure(KeyboardSessionError.INVALID_LAYOUT)
        }
        if (!config.allowManualRegeneration) {
            return KeyboardSessionResult.Failure(KeyboardSessionError.MANUAL_REGENERATION_DISABLED)
        }
        val regenerated = generator.generate(normalLayout, config)
        activeLayout = regenerated
        return KeyboardSessionResult.Success(regenerated)
    }

    /** Ending a session discards its layout; typed text is never stored here. */
    fun endSession() {
        activeLayout = null
    }

    fun currentLayout(): KeyboardLayout? = activeLayout

    fun presentation(): KeyboardPresentation? {
        val layout = activeLayout ?: return null
        val definitions = layout.keys.associateBy { it.id }
        return KeyboardPresentation(
            layoutId = layout.id,
            mode = layout.mode,
            rows = layout.rows.map { row ->
                KeyboardRowPresentation(
                    id = row.id.value,
                    kind = row.kind,
                    keys = row.keyIds.mapIndexed { index, keyId ->
                        val key = definitions[keyId]
                            ?: error("Validated layout unexpectedly references unknown key: ${keyId.value}")
                        KeyboardKeyPresentation(key.id, key.label, key.action, row.kind, index)
                    }
                )
            }
        )
    }

    /** Dispatch remains semantic; the platform adapter performs the actual input action. */
    fun actionFor(keyId: KeyId): KeyAction? =
        activeLayout?.keys?.singleOrNull { it.id == keyId }?.action
}
