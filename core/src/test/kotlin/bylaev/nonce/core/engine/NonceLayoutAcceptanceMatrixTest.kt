package bylaev.nonce.core.engine

import bylaev.nonce.core.model.*
import kotlin.test.Test
import kotlin.test.assertTrue

/**
 * Acceptance matrix for validator fixtures.
 * These tests establish expected outcomes before any generator changes.
 */
class NonceLayoutAcceptanceMatrixTest {
    private val valid = NonceLayoutFixtures.conventional()

    private fun expect(layout: KeyboardLayout, code: LayoutErrorCode) {
        val actual = KeyboardLayoutValidator.validate(layout).map { it.code }
        assertTrue(code in actual, "Expected $code, got $actual")
    }

    @Test fun duplicateKeyIdIsRejected() {
        expect(valid.copy(keys = valid.keys + valid.keys.first()), LayoutErrorCode.DUPLICATE_KEY_ID)
    }

    @Test fun duplicateRowIdIsRejected() {
        expect(valid.copy(rows = valid.rows + valid.rows.first()), LayoutErrorCode.DUPLICATE_ROW_ID)
    }

    @Test fun unknownKeyReferenceIsRejected() {
        val row = valid.rows.first()
        expect(valid.copy(rows = valid.rows.map {
            if (it.id == row.id) it.copy(keyIds = it.keyIds + KeyId("unknown.key")) else it
        }), LayoutErrorCode.UNKNOWN_KEY_REFERENCE)
    }

    @Test fun unplacedKeyIsRejected() {
        val extra = KeyDefinition(KeyId("test.unplaced"), "Unplaced", KeyAction.TextInput("x"))
        expect(valid.copy(keys = valid.keys + extra), LayoutErrorCode.UNPLACED_KEY)
    }

    @Test fun blankLayoutIdIsRejected() {
        expect(valid.copy(id = " "), LayoutErrorCode.BLANK_LAYOUT_ID)
    }

    @Test fun unsupportedSchemaVersionIsRejected() {
        expect(valid.copy(schemaVersion = 0), LayoutErrorCode.UNSUPPORTED_SCHEMA_VERSION)
    }

    @Test fun missingNumericRowIsRejected() {
        expect(valid.copy(rows = valid.rows.filterNot { it.kind == RowKind.NUMERIC }),
            LayoutErrorCode.MISSING_NUMERIC_ROW)
    }

    @Test fun duplicateNumericRowIsRejected() {
        val numeric = valid.rows.single { it.kind == RowKind.NUMERIC }
        expect(valid.copy(rows = valid.rows + numeric.copy(id = RowId("row.numeric.copy"))),
            LayoutErrorCode.DUPLICATE_NUMERIC_ROW)
    }

    @Test fun misplacedDigitIsRejected() {
        val numeric = valid.rows.single { it.kind == RowKind.NUMERIC }
        val additional = valid.rows.single { it.kind == RowKind.ADDITIONAL }
        val digit = KeyId("digit.4")
        expect(valid.copy(rows = valid.rows.map {
            when (it.id) {
                numeric.id -> it.copy(keyIds = it.keyIds.filterNot { key -> key == digit })
                additional.id -> it.copy(keyIds = it.keyIds + digit)
                else -> it
            }
        }), LayoutErrorCode.MISPLACED_DIGIT)
    }

    @Test fun emptyTextInputIsRejected() {
        val empty = KeyDefinition(KeyId("test.empty"), "Empty", KeyAction.TextInput(""))
        val additional = valid.rows.single { it.kind == RowKind.ADDITIONAL }
        expect(valid.copy(
            keys = valid.keys + empty,
            rows = valid.rows.map { if (it.id == additional.id) it.copy(keyIds = it.keyIds + empty.id) else it }
        ), LayoutErrorCode.EMPTY_TEXT_INPUT)
    }

    @Test fun missingBackspaceActionIsRejected() {
        val id = KeyId("control.backspace")
        expect(valid.copy(
            keys = valid.keys.filterNot { it.id == id },
            rows = valid.rows.map { it.copy(keyIds = it.keyIds.filterNot { key -> key == id }) }
        ), LayoutErrorCode.MISSING_REQUIRED_ACTION)
    }

    @Test fun duplicateEnterActionIsRejected() {
        val duplicate = KeyDefinition(KeyId("control.enter.copy"), "Enter copy", KeyAction.Enter)
        val control = valid.rows.single { it.kind == RowKind.CONTROL }
        expect(valid.copy(
            keys = valid.keys + duplicate,
            rows = valid.rows.map { if (it.id == control.id) it.copy(keyIds = it.keyIds + duplicate.id) else it }
        ), LayoutErrorCode.DUPLICATE_REQUIRED_ACTION)
    }
}
