package bylaev.nonce.core.ui

import bylaev.nonce.core.model.KeyAction
import bylaev.nonce.core.model.KeyId
import bylaev.nonce.core.model.KeyModifier
import bylaev.nonce.core.model.KeyboardLayout
import bylaev.nonce.core.model.KeyboardLayoutValidator
import bylaev.nonce.core.model.LayoutMode
import bylaev.nonce.core.model.RowKind

/**
 * Toolkit-neutral visual contract. A platform renderer maps these semantic
 * properties to native widgets; this module contains no UI framework types.
 */
enum class KeyVisualRole {
    CHARACTER,
    SPACE,
    BACKSPACE,
    ENTER,
    MODIFIER,
    MODE_SWITCH,
    SYMBOL_SWITCH
}

data class RenderedKey(
    val id: KeyId,
    val label: String,
    val accessibilityLabel: String,
    val action: KeyAction,
    val role: KeyVisualRole,
    /** Relative width only; platform renderers decide actual dimensions. */
    val widthWeight: Int,
    val alternateOutputs: List<String>
)

data class RenderedRow(
    val id: String,
    val kind: RowKind,
    val keys: List<RenderedKey>
)

data class KeyboardRenderModel(
    val layoutId: String,
    val mode: LayoutMode,
    val rows: List<RenderedRow>
)

object KeyboardRenderer {
    /**
     * Builds a visual description only after validating the complete layout.
     * It neither draws widgets nor handles/stores typed text.
     */
    fun render(layout: KeyboardLayout): KeyboardRenderModel {
        val errors = KeyboardLayoutValidator.validate(layout)
        require(errors.isEmpty()) {
            "Cannot render invalid keyboard layout: " + errors.joinToString { it.code.name }
        }

        val definitions = layout.keys.associateBy { it.id }
        return KeyboardRenderModel(
            layoutId = layout.id,
            mode = layout.mode,
            rows = layout.rows.map { row ->
                RenderedRow(
                    id = row.id.value,
                    kind = row.kind,
                    keys = row.keyIds.map { id ->
                        val key = definitions.getValue(id)
                        val role = roleFor(key.action)
                        RenderedKey(
                            id = key.id,
                            label = key.label,
                            accessibilityLabel = accessibilityLabel(key.label, key.action, key.variants.map { it.output }),
                            action = key.action,
                            role = role,
                            widthWeight = widthWeight(role, row.kind),
                            alternateOutputs = key.variants.map { it.output }.distinct()
                        )
                    }
                )
            }
        )
    }

    private fun roleFor(action: KeyAction): KeyVisualRole = when (action) {
        is KeyAction.TextInput -> KeyVisualRole.CHARACTER
        KeyAction.Space -> KeyVisualRole.SPACE
        KeyAction.Backspace -> KeyVisualRole.BACKSPACE
        KeyAction.Enter -> KeyVisualRole.ENTER
        KeyAction.Shift -> KeyVisualRole.MODIFIER
        KeyAction.SwitchMode -> KeyVisualRole.MODE_SWITCH
        KeyAction.SwitchSymbols -> KeyVisualRole.SYMBOL_SWITCH
    }

    private fun widthWeight(role: KeyVisualRole, rowKind: RowKind): Int = when {
        rowKind == RowKind.NUMERIC || rowKind == RowKind.ADDITIONAL -> 1
        role == KeyVisualRole.SPACE -> 2
        role == KeyVisualRole.BACKSPACE || role == KeyVisualRole.ENTER -> 2
        role == KeyVisualRole.MODIFIER || role == KeyVisualRole.MODE_SWITCH ||
            role == KeyVisualRole.SYMBOL_SWITCH -> 2
        else -> 1
    }

    private fun accessibilityLabel(label: String, action: KeyAction, variants: List<String>): String {
        val base = when (action) {
            is KeyAction.TextInput -> label
            KeyAction.Space -> "Espacio"
            KeyAction.Backspace -> "Borrar carácter"
            KeyAction.Enter -> "Intro"
            KeyAction.Shift -> "Mayúsculas"
            KeyAction.SwitchMode -> "Cambiar modo"
            KeyAction.SwitchSymbols -> "Símbolos"
        }
        val distinctVariants = variants.distinct().filter { it != label }
        return if (distinctVariants.isEmpty()) base
        else base + ". Alternativas: " + distinctVariants.joinToString(", ")
    }
}
