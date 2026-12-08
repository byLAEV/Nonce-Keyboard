package bylaev.nonce.core.ui

import bylaev.nonce.core.engine.NonceGenerationConfig
import bylaev.nonce.core.engine.NonceLayoutGenerator
import bylaev.nonce.core.engine.NonceLayoutFixtures
import bylaev.nonce.core.engine.SeededBoundedRandom
import bylaev.nonce.core.engine.SpacePolicy
import bylaev.nonce.core.model.KeyAction
import bylaev.nonce.core.model.KeyId
import bylaev.nonce.core.model.LayoutMode
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFalse
import kotlin.test.assertTrue

class SemanticInputAdapterTest {
    private fun activeController(seed: Long): KeyboardSessionController {
        val normal = NonceLayoutFixtures.conventional()
        return KeyboardSessionController(
            normal,
            NonceLayoutGenerator(SeededBoundedRandom(seed)),
            NonceGenerationConfig(
                enabled = true,
                spacePolicy = SpacePolicy.MOVABLE_WITHIN_ALPHABETIC_ROW,
                allowManualRegeneration = true
            )
        ).also { it.start(LayoutMode.NORMAL) }
    }

    @Test fun dispatchesSemanticActionWithoutTextBuffer() {
        val controller = activeController(41)
        val events = mutableListOf<KeyboardInputEvent>()
        val adapter = SemanticInputAdapter(controller) { events += it }
        val keyId = controller.currentLayout()!!.keys.first { it.action is KeyAction.TextInput }.id

        assertTrue(adapter.dispatch(keyId))
        assertEquals(
            KeyboardInputEvent.InsertText((controller.actionFor(keyId) as KeyAction.TextInput).text),
            events.single()
        )
    }

    @Test fun unknownKeyDoesNotDispatch() {
        val controller = activeController(42)
        val events = mutableListOf<KeyboardInputEvent>()
        val adapter = SemanticInputAdapter(controller) { events += it }

        assertFalse(adapter.dispatch(KeyId("unknown")))
        assertTrue(events.isEmpty())
    }
}
