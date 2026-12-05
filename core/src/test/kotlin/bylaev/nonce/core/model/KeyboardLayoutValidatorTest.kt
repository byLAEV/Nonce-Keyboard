package bylaev.nonce.core.model

import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFalse
import kotlin.test.assertTrue

class KeyboardLayoutValidatorTest {
    private fun textKey(id: String, text: String) =
        KeyDefinition(KeyId(id), text, KeyAction.TextInput(text))

    private fun referenceLayout(mode: LayoutMode = LayoutMode.NORMAL): KeyboardLayout {
        val letters = "qwertyuiopasdfghjklñzxcvbnm".map { textKey("letter." + it, it.toString()) }
        val digits = ('0'..'9').map { textKey("digit." + it, it.toString()) }
        val controls = listOf(
            KeyDefinition(KeyId("control.space"), "Space", KeyAction.Space),
            KeyDefinition(KeyId("control.backspace"), "Backspace", KeyAction.Backspace),
            KeyDefinition(KeyId("control.enter"), "Enter", KeyAction.Enter)
        )
        val extras = listOf(
            KeyDefinition(KeyId("control.shift"), "Shift", KeyAction.Shift),
            KeyDefinition(KeyId("control.mode"), "Mode", KeyAction.SwitchMode),
            KeyDefinition(KeyId("control.symbols"), "Symbols", KeyAction.SwitchSymbols)
        )
        val keys = letters + digits + controls + extras
        val rows = listOf(
            KeyboardRow(RowId("row.numeric"), RowKind.NUMERIC, digits.map { it.id }),
            KeyboardRow(RowId("row.additional"), RowKind.ADDITIONAL, extras.map { it.id }),
            KeyboardRow(RowId("row.alphabetic"), RowKind.ALPHABETIC,
                (letters.take(10) + controls[0] + letters.drop(10)).map { it.id }),
            KeyboardRow(RowId("row.control"), RowKind.CONTROL, listOf(controls[1].id, controls[2].id))
        )
        return KeyboardLayout("reference", 1, mode, keys, rows)
    }

    @Test fun normalReferenceLayoutIsValid() {
        assertTrue(KeyboardLayoutValidator.validate(referenceLayout()).isEmpty())
    }

    @Test fun nonceMayReorderLettersAndMoveSpaceWithoutChangingItsAction() {
        val normal = referenceLayout()
        val row = normal.rows.single { it.kind == RowKind.ALPHABETIC }
        val nonce = normal.copy(id = "nonce-test", mode = LayoutMode.NONCE,
            rows = normal.rows.map { if (it.id == row.id) it.copy(keyIds = row.keyIds.reversed()) else it })
        assertTrue(KeyboardLayoutValidator.isValid(nonce))
        assertEquals(KeyAction.Space, nonce.keys.single { it.id == KeyId("control.space") }.action)
    }

    @Test fun duplicateKeyIdIsRejected() {
        val layout = referenceLayout()
        assertTrue(KeyboardLayoutValidator.validate(layout.copy(keys = layout.keys + layout.keys.first()))
            .any { it.code == LayoutErrorCode.DUPLICATE_KEY_ID })
    }

    @Test fun duplicatePlacementIsRejected() {
        val layout = referenceLayout()
        val row = layout.rows.single { it.kind == RowKind.ALPHABETIC }
        val invalid = layout.copy(rows = layout.rows.map {
            if (it.id == row.id) it.copy(keyIds = it.keyIds + it.keyIds.first()) else it
        })
        assertTrue(KeyboardLayoutValidator.validate(invalid).any { it.code == LayoutErrorCode.DUPLICATE_KEY_PLACEMENT })
    }

    @Test fun missingRequiredActionIsRejected() {
        val layout = referenceLayout()
        val invalid = layout.copy(keys = layout.keys.filterNot { it.action == KeyAction.Enter })
        assertTrue(KeyboardLayoutValidator.validate(invalid).any { it.code == LayoutErrorCode.MISSING_REQUIRED_ACTION })
    }

    @Test fun spaceOutsideAlphabeticRowIsRejected() {
        val layout = referenceLayout()
        val invalid = layout.copy(rows = layout.rows.map { row ->
            when (row.kind) {
                RowKind.ALPHABETIC -> row.copy(keyIds = row.keyIds.filterNot { it == KeyId("control.space") })
                RowKind.CONTROL -> row.copy(keyIds = row.keyIds + KeyId("control.space"))
                else -> row
            }
        })
        assertTrue(KeyboardLayoutValidator.validate(invalid).any { it.code == LayoutErrorCode.MISPLACED_SPACE })
    }

    @Test fun missingDigitIsRejected() {
        val layout = referenceLayout()
        val row = layout.rows.single { it.kind == RowKind.NUMERIC }
        val missingDigitId = KeyId("digit.4")
        val invalid = layout.copy(
            keys = layout.keys.filterNot { it.id == missingDigitId },
            rows = layout.rows.map { current ->
                if (current.id == row.id) current.copy(keyIds = current.keyIds.filterNot { it == missingDigitId })
                else current
            }
        )
        assertTrue(KeyboardLayoutValidator.validate(invalid).any {
            it.code == LayoutErrorCode.MISSING_OR_DUPLICATE_DIGIT
        })
    }

    @Test fun nonDigitKeyInNumericRowIsRejected() {
        val layout = referenceLayout()
        val numeric = layout.rows.single { it.kind == RowKind.NUMERIC }
        val letterId = KeyId("letter.q")
        val alphabetic = layout.rows.single { it.kind == RowKind.ALPHABETIC }
        val invalid = layout.copy(rows = layout.rows.map { row ->
            when (row.id) {
                numeric.id -> row.copy(keyIds = row.keyIds + letterId)
                alphabetic.id -> row.copy(keyIds = row.keyIds.filterNot { it == letterId })
                else -> row
            }
        })
        assertTrue(KeyboardLayoutValidator.validate(invalid).any {
            it.code == LayoutErrorCode.INVALID_NUMERIC_ROW_CONTENT
        })
    }

    @Test fun digitDefinedOutsideNumericRowIsRejectedAsMisplaced() {
        val layout = referenceLayout()
        val numeric = layout.rows.single { it.kind == RowKind.NUMERIC }
        val additional = layout.rows.single { it.kind == RowKind.ADDITIONAL }
        val digitId = KeyId("digit.4")
        val invalid = layout.copy(rows = layout.rows.map { row ->
            when (row.id) {
                numeric.id -> row.copy(keyIds = row.keyIds.filterNot { it == digitId })
                additional.id -> row.copy(keyIds = row.keyIds + digitId)
                else -> row
            }
        })
        assertTrue(KeyboardLayoutValidator.validate(invalid).any {
            it.code == LayoutErrorCode.MISPLACED_DIGIT
        })
    }

    @Test fun emptyTextInputIsRejected() {
        val layout = referenceLayout()
        val bad = KeyDefinition(KeyId("bad.empty"), "Empty", KeyAction.TextInput(""))
        val invalid = layout.copy(keys = layout.keys + bad, rows = layout.rows.map {
            if (it.kind == RowKind.ADDITIONAL) it.copy(keyIds = it.keyIds + bad.id) else it
        })
        assertFalse(KeyboardLayoutValidator.isValid(invalid))
        assertTrue(KeyboardLayoutValidator.validate(invalid).any { it.code == LayoutErrorCode.EMPTY_TEXT_INPUT })
    }
}
