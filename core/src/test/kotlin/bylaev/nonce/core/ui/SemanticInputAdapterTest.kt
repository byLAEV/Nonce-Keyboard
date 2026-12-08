package bylaev.nonce.core.ui

import bylaev.nonce.core.engine.NonceGenerationConfig
import bylaev.nonce.core.engine.NonceLayoutGenerator
import bylaev.nonce.core.engine.SeededBoundedRandom
import bylaev.nonce.core.engine.NonceGenerationConfig
import bylaev.nonce.core.engine.NonceLayoutGenerator
import bylaev.nonce.core.engine.SeededBoundedRandom
import bylaev.nonce.core.engine.SpacePolicy
import bylaev.nonce.core.model.KeyAction
import bylaev.nonce.core.model.LayoutMode
import bylaev.nonce.core.model.KeyId
import bylaev.nonce.core.model.LayoutMode
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFalse
import kotlin.test.assertTrue

class SemanticInputAdapterTest {
    @Test fun dispatchesSemanticActionWithoutTextBuffer() {
        val layout = KeyboardLayoutFixtures.validLayout()
        val controller = KeyboardSessionController(
            layout, NonceLayoutGenerator(SeededBoundedRandom(41)),
            NonceGenerationConfig(enabled = true, allowManualRegeneration = true)
        )
        controller.start(LayoutMode.NORMAL)
        val events = mutableListOf<KeyboardInputEvent>()
        val adapter = SemanticInputAdapter(controller) { events += it }

        val textKey = layout.keys.first { it.action is KeyAction.TextInput }
        assertTrue(adapter.dispatch(textKey.id))
        assertEquals(KeyboardInputEvent.InsertText((textKey.action as KeyAction.TextInput).text), events.single())
    }

    @Test fun inactiveOrUnknownKeyDoesNotDispatch() {
        val layout = KeyboardLayoutFixtures.validLayout()
        val controller = KeyboardSessionController(
            layout, NonceLayoutGenerator(SeededBoundedRandom(42)),
            NonceGenerationConfig(enabled = true, allowManualRegeneration = true)
        )
        val events = mutableListOf<KeyboardInputEvent>()
        val adapter = SemanticInputAdapter(controller) { events += it }
        assertFalse(adapter.dispatch(KeyId("unknown")))
        assertTrue(events.isEmpty())
    }
}
