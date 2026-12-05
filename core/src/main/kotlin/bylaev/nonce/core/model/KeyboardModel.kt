package bylaev.nonce.core.model

@JvmInline
value class KeyId(val value: String) {
    init { require(value.isNotBlank()) { "KeyId must not be blank" } }
}

@JvmInline
value class RowId(val value: String) {
    init { require(value.isNotBlank()) { "RowId must not be blank" } }
}

enum class LayoutMode { NORMAL, NONCE }
enum class RowKind { NUMERIC, ADDITIONAL, ALPHABETIC, CONTROL, SYMBOLS }
enum class KeyModifier { SHIFT, ALT, DEAD_KEY }

sealed interface KeyAction {
    data class TextInput(val text: String) : KeyAction
    data object Space : KeyAction
    data object Backspace : KeyAction
    data object Enter : KeyAction
    data object Shift : KeyAction
    data object SwitchMode : KeyAction
    data object SwitchSymbols : KeyAction
}

data class KeyVariant(val modifiers: Set<KeyModifier>, val output: String)

data class KeyDefinition(
    val id: KeyId,
    val label: String,
    val action: KeyAction,
    val variants: List<KeyVariant> = emptyList()
)

data class KeyboardRow(
    val id: RowId,
    val kind: RowKind,
    /** Ordered logical key references; index is the visual position. */
    val keyIds: List<KeyId>
)

data class KeyboardLayout(
    val id: String,
    val schemaVersion: Int,
    val mode: LayoutMode,
    val keys: List<KeyDefinition>,
    val rows: List<KeyboardRow>
)

enum class LayoutErrorCode {
    BLANK_LAYOUT_ID, UNSUPPORTED_SCHEMA_VERSION, DUPLICATE_KEY_ID, DUPLICATE_ROW_ID,
    DUPLICATE_KEY_PLACEMENT, UNPLACED_KEY, UNKNOWN_KEY_REFERENCE,
    MISSING_REQUIRED_ACTION, DUPLICATE_REQUIRED_ACTION, EMPTY_TEXT_INPUT,
    MISSING_NUMERIC_ROW, DUPLICATE_NUMERIC_ROW, MISSING_OR_DUPLICATE_DIGIT,
    MISPLACED_DIGIT, INVALID_NUMERIC_ROW_CONTENT, MISPLACED_SPACE
}

data class LayoutValidationError(val code: LayoutErrorCode, val detail: String)

object KeyboardLayoutValidator {
    private val requiredActions = listOf(KeyAction.Space, KeyAction.Backspace, KeyAction.Enter)
    private val requiredDigits = ('0'..'9').map(Char::toString).toSet()

    fun validate(layout: KeyboardLayout): List<LayoutValidationError> {
        val errors = mutableListOf<LayoutValidationError>()
        fun add(code: LayoutErrorCode, detail: String) { errors += LayoutValidationError(code, detail) }

        if (layout.id.isBlank()) add(LayoutErrorCode.BLANK_LAYOUT_ID, "Layout ID is blank")
        if (layout.schemaVersion < 1) add(LayoutErrorCode.UNSUPPORTED_SCHEMA_VERSION, "Schema version must be at least 1")

        val keyIds = layout.keys.map { it.id }
        if (keyIds.size != keyIds.toSet().size) add(LayoutErrorCode.DUPLICATE_KEY_ID, "Key identifiers must be unique")
        val rowIds = layout.rows.map { it.id }
        if (rowIds.size != rowIds.toSet().size) add(LayoutErrorCode.DUPLICATE_ROW_ID, "Row identifiers must be unique")

        layout.keys.forEach {
            if (it.action is KeyAction.TextInput && it.action.text.isEmpty()) {
                add(LayoutErrorCode.EMPTY_TEXT_INPUT, "TextInput for key " + it.id.value + " is empty")
            }
        }

        requiredActions.forEach { action ->
            when (layout.keys.count { it.action == action }) {
                0 -> add(LayoutErrorCode.MISSING_REQUIRED_ACTION, "Missing required action " + action)
                1 -> Unit
                else -> add(LayoutErrorCode.DUPLICATE_REQUIRED_ACTION, "Required action occurs more than once: " + action)
            }
        }

        val known = keyIds.toSet()
        val placements = layout.rows.flatMap { row -> row.keyIds.map { id -> id to row } }
        placements.forEach { (id, _) ->
            if (id !in known) add(LayoutErrorCode.UNKNOWN_KEY_REFERENCE, "Unknown key reference " + id.value)
        }
        placements.groupBy { it.first }.filterValues { it.size > 1 }.keys.forEach {
            add(LayoutErrorCode.DUPLICATE_KEY_PLACEMENT, "Key placed more than once: " + it.value)
        }
        val placed = placements.map { it.first }.toSet()
        (known - placed).forEach { add(LayoutErrorCode.UNPLACED_KEY, "Key has no placement: " + it.value) }

        val numericRows = layout.rows.filter { it.kind == RowKind.NUMERIC }
        if (numericRows.isEmpty()) add(LayoutErrorCode.MISSING_NUMERIC_ROW, "Numeric row is required")
        if (numericRows.size > 1) add(LayoutErrorCode.DUPLICATE_NUMERIC_ROW, "Only one Numeric row is allowed")

        val digitKeys = layout.keys.filter { it.action is KeyAction.TextInput && it.action.text in requiredDigits }
        val digitCounts = digitKeys.groupingBy { (it.action as KeyAction.TextInput).text }.eachCount()
        requiredDigits.forEach { digit ->
            when (digitCounts[digit] ?: 0) {
                0 -> add(LayoutErrorCode.MISSING_OR_DUPLICATE_DIGIT, "Missing digit " + digit)
                1 -> Unit
                else -> add(LayoutErrorCode.MISSING_OR_DUPLICATE_DIGIT, "Duplicated digit " + digit)
            }
        }
        val numericIds = numericRows.flatMap { it.keyIds }.toSet()
        digitKeys.filter { it.id !in numericIds }.forEach {
            add(LayoutErrorCode.MISPLACED_DIGIT, "Digit must be in Numeric row: " + (it.action as KeyAction.TextInput).text)
        }
        numericRows.forEach { row ->
            row.keyIds.forEach { id ->
                val key = layout.keys.firstOrNull { it.id == id }
                val text = (key?.action as? KeyAction.TextInput)?.text
                if (text !in requiredDigits) {
                    add(LayoutErrorCode.INVALID_NUMERIC_ROW_CONTENT, "Numeric row may contain only digit keys 0–9: " + id.value)
                }
            }
        }

        val space = layout.keys.singleOrNull { it.action == KeyAction.Space }
        if (space != null) {
            val rowsContainingSpace = layout.rows.filter { space.id in it.keyIds }
            if (rowsContainingSpace.none { it.kind == RowKind.ALPHABETIC }) {
                add(LayoutErrorCode.MISPLACED_SPACE, "Space must be in an Alphabetic row")
            }
        }
        return errors
    }

    fun isValid(layout: KeyboardLayout): Boolean = validate(layout).isEmpty()
}
