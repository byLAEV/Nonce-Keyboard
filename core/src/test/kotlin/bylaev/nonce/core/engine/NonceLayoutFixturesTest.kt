package bylaev.nonce.core.engine

import bylaev.nonce.core.model.*
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertTrue

class NonceLayoutFixturesTest {
    @Test fun conventionalFixtureIsValid() {
        assertTrue(KeyboardLayoutValidator.isValid(NonceLayoutFixtures.conventional()))
    }

    @Test fun additionalRowContainsExactlyTheTwelveAgreedSymbols() {
        val layout = NonceLayoutFixtures.conventional()
        val row = layout.rows.single { it.kind == RowKind.ADDITIONAL }
        val symbols = row.keyIds.map { id ->
            (layout.keys.single { it.id == id }.action as KeyAction.TextInput).text
        }
        assertEquals(NonceLayoutFixtures.frequentSymbols, symbols)
    }

    @Test fun reorderedLettersFixtureIsValidAndPreservesActions() {
        val normal = NonceLayoutFixtures.conventional()
        val nonce = NonceLayoutFixtures.nonceLettersReordered()
        assertTrue(KeyboardLayoutValidator.isValid(nonce))
        assertEquals(normal.keys.associate { it.id to it.action }, nonce.keys.associate { it.id to it.action })
        assertEquals(LayoutMode.NONCE, nonce.mode)
    }

    @Test fun movedSpaceFixtureIsValidAndRetainsItsAction() {
        val normal = NonceLayoutFixtures.conventional()
        val nonce = NonceLayoutFixtures.nonceSpaceMoved()
        assertTrue(KeyboardLayoutValidator.isValid(nonce))
        assertEquals(KeyAction.Space, nonce.keys.single { it.id == KeyId("control.space") }.action)
        val normalIndex = normal.rows.single { it.kind == RowKind.ALPHABETIC }.keyIds.indexOf(KeyId("control.space"))
        val nonceIndex = nonce.rows.single { it.kind == RowKind.ALPHABETIC }.keyIds.indexOf(KeyId("control.space"))
        assertTrue(normalIndex != nonceIndex)
    }

    @Test fun duplicatePlacementFixtureIsRejected() {
        assertTrue(KeyboardLayoutValidator.validate(NonceLayoutFixtures.duplicatePlacement())
            .any { it.code == LayoutErrorCode.DUPLICATE_KEY_PLACEMENT })
    }

    @Test fun missingDigitFixtureIsRejected() {
        assertTrue(KeyboardLayoutValidator.validate(NonceLayoutFixtures.missingDigit())
            .any { it.code == LayoutErrorCode.MISSING_OR_DUPLICATE_DIGIT })
    }

    @Test fun nonDigitNumericRowFixtureIsRejected() {
        assertTrue(KeyboardLayoutValidator.validate(NonceLayoutFixtures.nonDigitInNumericRow())
            .any { it.code == LayoutErrorCode.INVALID_NUMERIC_ROW_CONTENT })
    }

    @Test fun spaceOutsideAlphabeticFixtureIsRejected() {
        assertTrue(KeyboardLayoutValidator.validate(NonceLayoutFixtures.spaceOutsideAlphabeticRow())
            .any { it.code == LayoutErrorCode.MISPLACED_SPACE })
    }

    @Test fun missingRequiredActionFixtureIsRejected() {
        assertTrue(KeyboardLayoutValidator.validate(NonceLayoutFixtures.missingEnter())
            .any { it.code == LayoutErrorCode.MISSING_REQUIRED_ACTION })
    }

    @Test fun duplicateRequiredActionFixtureIsRejected() {
        assertTrue(KeyboardLayoutValidator.validate(NonceLayoutFixtures.duplicateSpaceAction())
            .any { it.code == LayoutErrorCode.DUPLICATE_REQUIRED_ACTION })
    }
}
