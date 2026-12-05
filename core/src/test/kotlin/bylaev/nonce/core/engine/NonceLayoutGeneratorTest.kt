package bylaev.nonce.core.engine

import bylaev.nonce.core.model.*
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertNotEquals
import kotlin.test.assertTrue
import kotlin.test.assertFailsWith

class NonceLayoutGeneratorTest {
    private fun generator(seed: Long = 20261205L) = NonceLayoutGenerator(SeededBoundedRandom(seed))

    @Test fun disabledConfigurationReturnsOriginalLayout() {
        val source = NonceLayoutFixtures.conventional()
        assertEquals(source, generator().generate(source, NonceGenerationConfig(enabled = false)))
    }

    @Test fun fixedSpacePreservesItsPositionAndAction() {
        val source = NonceLayoutFixtures.conventional()
        val result = generator().generate(source, NonceGenerationConfig(spacePolicy = SpacePolicy.FIXED))
        val sourceRow = source.rows.single { it.kind == RowKind.ALPHABETIC }
        val resultRow = result.rows.single { it.kind == RowKind.ALPHABETIC }
        assertEquals(sourceRow.keyIds.indexOf(KeyId("control.space")), resultRow.keyIds.indexOf(KeyId("control.space")))
        assertEquals(KeyAction.Space, result.keys.single { it.id == KeyId("control.space") }.action)
        assertTrue(KeyboardLayoutValidator.isValid(result))
    }

    @Test fun movableSpaceRemainsInsideAlphabeticRow() {
        val source = NonceLayoutFixtures.conventional()
        val result = generator(42L).generate(source, NonceGenerationConfig(
            spacePolicy = SpacePolicy.MOVABLE_WITHIN_ALPHABETIC_ROW
        ))
        val row = result.rows.single { it.kind == RowKind.ALPHABETIC }
        assertTrue(KeyId("control.space") in row.keyIds)
        assertEquals(KeyAction.Space, result.keys.single { it.id == KeyId("control.space") }.action)
        assertTrue(KeyboardLayoutValidator.isValid(result))
    }

    @Test fun generatedLayoutPreservesAllKeyDefinitionsAndActions() {
        val source = NonceLayoutFixtures.conventional()
        val result = generator().generate(source, NonceGenerationConfig(
            spacePolicy = SpacePolicy.MOVABLE_WITHIN_ALPHABETIC_ROW
        ))
        assertEquals(source.keys.associateBy { it.id }, result.keys.associateBy { it.id })
        assertEquals(source.rows.map { it.id to it.kind }, result.rows.map { it.id to it.kind })
    }

    @Test fun numericAndAdditionalRowsRemainUnchanged() {
        val source = NonceLayoutFixtures.conventional()
        val result = generator().generate(source, NonceGenerationConfig(
            spacePolicy = SpacePolicy.MOVABLE_WITHIN_ALPHABETIC_ROW
        ))
        source.rows.filter { it.kind != RowKind.ALPHABETIC }.forEach { original ->
            assertEquals(original.keyIds, result.rows.single { it.id == original.id }.keyIds)
        }
    }

    @Test fun invalidSourceLayoutIsRejected() {
        assertFailsWith<IllegalArgumentException> {
            generator().generate(NonceLayoutFixtures.duplicatePlacement(), NonceGenerationConfig())
        }
    }

    @Test fun sameSeedProducesSameLayout() {
        val source = NonceLayoutFixtures.conventional()
        val config = NonceGenerationConfig(spacePolicy = SpacePolicy.MOVABLE_WITHIN_ALPHABETIC_ROW)
        assertEquals(generator(7L).generate(source, config), generator(7L).generate(source, config))
    }

    @Test fun generatedLetterPositionsAreStatisticallyBalanced() {
        val source = NonceLayoutFixtures.conventional()
        val letters = source.rows.single { it.kind == RowKind.ALPHABETIC }.keyIds
            .filterNot { it == KeyId("control.space") }
        val counts = letters.associateWith { IntArray(letters.size) }
        val trials = 6000
        repeat(trials) { seed ->
            val result = NonceLayoutGenerator(SeededBoundedRandom(seed.toLong())).generate(
                source, NonceGenerationConfig(spacePolicy = SpacePolicy.FIXED)
            )
            val row = result.rows.single { it.kind == RowKind.ALPHABETIC }
            letters.forEach { key -> counts.getValue(key)[row.keyIds.filterNot { it == KeyId("control.space") }.indexOf(key)]++ }
        }
        val expected = trials.toDouble() / letters.size
        counts.values.forEach { positions ->
            positions.forEach { count ->
                assertTrue(kotlin.math.abs(count - expected) < expected * 0.20,
                    "Position count $count differs too much from expected $expected")
            }
        }
    }

    @Test fun movableSpaceVisitsEveryAlphabeticPosition() {
        val source = NonceLayoutFixtures.conventional()
        val rowSize = source.rows.single { it.kind == RowKind.ALPHABETIC }.keyIds.size
        val counts = IntArray(rowSize)
        repeat(6000) { seed ->
            val result = NonceLayoutGenerator(SeededBoundedRandom(seed.toLong())).generate(
                source, NonceGenerationConfig(spacePolicy = SpacePolicy.MOVABLE_WITHIN_ALPHABETIC_ROW)
            )
            val row = result.rows.single { it.kind == RowKind.ALPHABETIC }
            counts[row.keyIds.indexOf(KeyId("control.space"))]++
        }
        val expected = 6000.0 / rowSize
        counts.forEach { count ->
            assertTrue(kotlin.math.abs(count - expected) < expected * 0.20,
                "Space position count $count differs too much from expected $expected")
        }
    }
}
