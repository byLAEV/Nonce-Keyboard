package bylaev.nonce.core.ui

import bylaev.nonce.core.model.KeyAction
import bylaev.nonce.core.model.KeyId
import bylaev.nonce.core.model.KeyModifier
import bylaev.nonce.core.model.KeyboardLayout
import bylaev.nonce.core.model.KeyboardLayoutValidator
import bylaev.nonce.core.model.LayoutMode
import bylaev.nonce.core.model.RowKind
import bylaev.nonce.core.model.KeyVariant

/**
 * Framework-neutral render contract. Platform UI owns pixels, touch events,
 * accessibility APIs and OS text insertion; this layer only maps validated data.
 */
data class VisualKey(
    val id: KeyId,
    val label: String,
    val accessibilityLabel: String,
    val action: KeyAction,
    val variants: List<KeyVariant>,
    val visualIndex: Int
)

data class VisualRow(
    val id: String,
    val kind: RowKind,
    val keys: List<VisualKey>
)

data class VisualKeyboard(
    val layoutId: String,
    val mode: LayoutMode,
    val rows: List<VisualRow>
)

sealed interface RenderResult {
    data class Ready(val keyboard: VisualKeyboard) : RenderResult
    data class Rejected(val validationErrors: List<String>) : RenderResult
}

object KeyboardVisualRenderer {
    /** Refuses malformed layouts rather than silently omitting or repairing keys. */
    fun render(layout: KeyboardLayout): RenderResult {
        val errors = KeyboardLayoutValidator.validate(layout)
        if (errors.isNotEmpty()) {
            return RenderResult.Rejected(errors.map { "${it.code}: ${it.detail}" })
        }
        val keysById = layout.keys.associateBy { it.id }
        val visualRows = layout.rows.map { row ->
            VisualRow(
                id = row.id.value,
                kind = row.kind,
                keys = row.keyIds.mapIndexed { index, id ->
                    val key = checkNotNull(keysById[id])
                    VisualKey(
                        id = key.id,
                        label = key.label,
                        accessibilityLabel = accessibleName(key.label, key.action),
                        action = key.action,
                        variants = key.variants.toList(),
                        visualIndex = index
                    )
                }
            )
        }
        return RenderResult.Ready(VisualKeyboard(layout.id, layout.mode, visualRows))
    }

    /** Dispatch resolves by stable identity; the returned action is never inferred from display text. */
    fun actionFor(layout: KeyboardLayout, keyId: KeyId): KeyAction? {
        if (!KeyboardLayoutValidator.isValid(layout)) return null
        return layout.keys.singleOrNull { it.id == keyId }?.action
    }

    private fun accessibleName(label: String, action: KeyAction): String = when (action) {
        KeyAction.Space -> "Espacio"
        KeyAction.Backspace -> "Borrar carácter anterior"
        KeyAction.Enter -> "Intro"
        KeyAction.Shift -> "Mayúsculas"
        KeyAction.SwitchMode -> "Cambiar modo de teclado"
        KeyAction.SwitchSymbols -> "Cambiar a símbolos"
        is KeyAction.TextInput -> label
    }
}
