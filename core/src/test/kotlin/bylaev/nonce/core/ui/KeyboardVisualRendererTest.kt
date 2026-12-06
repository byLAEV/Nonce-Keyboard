package bylaev.nonce.core.ui

import bylaev.nonce.core.engine.NonceLayoutFixtures
import bylaev.nonce.core.engine.NonceLayoutGenerator
import bylaev.nonce.core.engine.NonceGenerationConfig
import bylaev.nonce.core.engine.SeededBoundedRandom
import bylaev.nonce.core.engine.SpacePolicy
import bylaev.nonce.core.model.KeyAction
import bylaev.nonce.core.model.KeyId
import bylaev.nonce.core.model.LayoutMode
import bylaev.nonce.core.model.RowKind
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertIs
import kotlin.test.assertNull
import kotlin.test.assertTrue

class KeyboardVisualRendererTest {
    @Test fun normalLayoutProducesOrderedVisualRowsAndStableKeyIdentity() {
        val layout = NonceLayoutFixtures.conventional()
        val result = assertIs<RenderResult.Ready>(KeyboardVisualRenderer.render(layout))
        assertEquals(LayoutMode.NORMAL, result.keyboard.mode)
        assertEquals(listOf(RowKind.NUMERIC, RowKind.ADDITIONAL, RowKind.ALPHABETIC, RowKind.CONTROL),
            result.keyboard.rows.map { it.kind })
        val space = result.keyboard.rows.flatMap { it.keys }.single { it.id == KeyId("control.space") }
        assertEquals(KeyAction.Space, space.action)
        assertEquals("Espacio", space.accessibilityLabel)
    }

    @Test fun nonceUsesSameRenderPathAndPreservesSemanticActions() {
        val normal = NonceLayoutFixtures.conventional()
        val nonce = NonceLayoutGenerator(SeededBoundedRandom(987L)).generate(
            normal,
            NonceGenerationConfig(spacePolicy = SpacePolicy.MOVABLE_WITHIN_ALPHABETIC_ROW)
        )
        val rendered = assertIs<RenderResult.Ready>(KeyboardVisualRenderer.render(nonce))
        assertEquals(LayoutMode.NONCE, rendered.keyboard.mode)
        assertEquals(KeyAction.Space, KeyboardVisualRenderer.actionFor(nonce, KeyId("control.space")))
        assertEquals(normal.keys.associate { it.id to it.action }, nonce.keys.associate { it.id to it.action })
        assertEquals(normal.rows.map { it.kind }, rendered.keyboard.rows.map { it.kind })
    }

    @Test fun invalidLayoutIsRejectedBeforeVisualPresentation() {
        val invalid = NonceLayoutFixtures.duplicatePlacement()
        val result = assertIs<RenderResult.Rejected>(KeyboardVisualRenderer.render(invalid))
        assertTrue(result.validationErrors.isNotEmpty())
        assertNull(KeyboardVisualRenderer.actionFor(invalid, KeyId("control.space")))
    }

    @Test fun keyActionLookupDoesNotDependOnLabelOrVisualIndex() {
        val normal = NonceLayoutFixtures.conventional()
        val alteredLabel = normal.copy(keys = normal.keys.map {
            if (it.id == KeyId("control.space")) it.copy(label = "Not the action") else it
        })
        val rendered = assertIs<RenderResult.Ready>(KeyboardVisualRenderer.render(alteredLabel))
        val space = rendered.keyboard.rows.flatMap { it.keys }.single { it.id == KeyId("control.space") }
        assertEquals("Not the action", space.label)
        assertEquals(KeyAction.Space, space.action)
        assertEquals(KeyAction.Space, KeyboardVisualRenderer.actionFor(alteredLabel, KeyId("control.space")))
    }

    @Test fun variantsArePassedThroughWithoutChangingKeyAction() {
        val normal = NonceLayoutFixtures.conventional()
        val keyId = KeyId("letter.a")
        val withVariants = normal.copy(keys = normal.keys.map {
            if (it.id == keyId) it.copy(variants = listOf(
                bylaev.nonce.core.model.KeyVariant(setOf(bylaev.nonce.core.model.KeyModifier.SHIFT), "A")
            )) else it
        })
        val rendered = assertIs<RenderResult.Ready>(KeyboardVisualRenderer.render(withVariants))
        val key = rendered.keyboard.rows.flatMap { it.keys }.single { it.id == keyId }
        assertEquals("A", key.variants.single().output)
        assertEquals(KeyAction.TextInput("a"), key.action)
    }
}
