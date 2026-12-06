package bylaev.nonce.core.ui

import bylaev.nonce.core.engine.NonceGenerationConfig
import bylaev.nonce.core.engine.NonceLayoutGenerator
import bylaev.nonce.core.engine.SeededBoundedRandom
import bylaev.nonce.core.model.KeyAction
import bylaev.nonce.core.model.KeyId
import bylaev.nonce.core.model.LayoutMode
import bylaev.nonce.core.model.RowKind
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFalse
import kotlin.test.assertNotNull
import kotlin.test.assertNull
import kotlin.test.assertTrue

class KeyboardSessionControllerTest {
    private fun controller(
        manual: Boolean = true,
        seed: Long = 42L
    ): KeyboardSessionController {
        val normal = bylaev.nonce.core.engine.NonceLayoutFixtures.conventional()
        return KeyboardSessionController(
            normal,
            NonceLayoutGenerator(SeededBoundedRandom(seed)),
            NonceGenerationConfig(
                enabled = true,
                spacePolicy = bylaev.nonce.core.engine.SpacePolicy.MOVABLE_WITHIN_ALPHABETIC_ROW,
                allowManualRegeneration = manual
            )
        )
    }

    @Test fun repeatedStartKeepsSameNonceLayoutForActiveSession() {
        val controller = controller()
        val first = controller.start(LayoutMode.NONCE) as KeyboardSessionResult.Success
        val second = controller.start(LayoutMode.NONCE) as KeyboardSessionResult.Success
        assertEquals(first.layout, second.layout)
        assertEquals(first.layout, controller.currentLayout())
    }

    @Test fun presentationUsesStableIdsAndSemanticActions() {
        val controller = controller()
        controller.start(LayoutMode.NONCE)
        val presentation = assertNotNull(controller.presentation())
        val space = presentation.rows.flatMap { it.keys }.single { it.id == KeyId("control.space") }
        assertEquals(KeyAction.Space, space.action)
        assertTrue(presentation.rows.any { it.kind == RowKind.NUMERIC && it.keys.size == 10 })
        assertTrue(presentation.rows.any { it.kind == RowKind.ADDITIONAL && it.keys.size == 12 })
    }

    @Test fun explicitRegenerationReplacesActiveLayoutWhenAllowed() {
        val controller = controller()
        val first = controller.start(LayoutMode.NONCE) as KeyboardSessionResult.Success
        val regenerated = controller.regenerateManually() as KeyboardSessionResult.Success
        assertEquals(LayoutMode.NONCE, regenerated.layout.mode)
        assertTrue(regenerated.layout.id.endsWith(".nonce"))
        assertNotNull(controller.currentLayout())
        // Random stream advances; the layout may differ, but key identities/actions remain intact.
        assertEquals(first.layout.keys.associate { it.id to it.action },
            regenerated.layout.keys.associate { it.id to it.action })
    }

    @Test fun manualRegenerationCanBeDisabledByPolicy() {
        val controller = controller(manual = false)
        controller.start(LayoutMode.NONCE)
        assertEquals(
            KeyboardSessionResult.Failure(KeyboardSessionError.MANUAL_REGENERATION_DISABLED),
            controller.regenerateManually()
        )
    }

    @Test fun regenerationRequiresActiveSession() {
        assertEquals(
            KeyboardSessionResult.Failure(KeyboardSessionError.SESSION_NOT_ACTIVE),
            controller().regenerateManually()
        )
    }

    @Test fun endingSessionDiscardsLayoutAndAllowsFreshSession() {
        val controller = controller()
        controller.start(LayoutMode.NONCE)
        controller.endSession()
        assertNull(controller.currentLayout())
        assertNull(controller.presentation())
        assertTrue(controller.start(LayoutMode.NONCE) is KeyboardSessionResult.Success)
    }

    @Test fun explicitModeChangeReturnsToNormalLayout() {
        val controller = controller()
        controller.start(LayoutMode.NONCE)
        val result = controller.changeMode(LayoutMode.NORMAL) as KeyboardSessionResult.Success
        assertEquals(LayoutMode.NORMAL, result.layout.mode)
        assertFalse(result.layout.id.endsWith(".nonce"))
        assertEquals(KeyAction.Space, controller.actionFor(KeyId("control.space")))
    }
}
