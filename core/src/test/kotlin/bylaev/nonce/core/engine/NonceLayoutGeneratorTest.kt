package bylaev.nonce.core.engine

import bylaev.nonce.core.model.*
import kotlin.test.Test
import kotlin.test.assertEquals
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
        val spaceId = source.keys.single { it.action == KeyAction.Space }.id
        assertEquals(sourceRow.keyIds.indexOf(spaceId), resultRow.keyIds.indexOf(spaceId))
        assertEquals(KeyAction.Space, result.keys.single { it.id == spaceId }.action)
        assertTrue(KeyboardLayoutValidator.isValid(result))
    }

    @Test fun movableSpaceRemainsInsideAlphabeticRow() {
        val source = NonceLayoutFixtures.conventional()
        val result = generator(42L).generate(source, NonceGenerationConfig(
            spacePolicy = SpacePolicy.MOVABLE_WITHIN_ALPHABETIC_ROW
        ))
        val row = result.rows.single { it.kind == RowKind.ALPHABETIC }
        val spaceId = source.keys.single { it.action == KeyAction.Space }.id
        assertTrue(spaceId in row.keyIds)
        assertEquals(KeyAction.Space, result.keys.single { it.id == spaceId }.action)
        assertTrue(KeyboardLayoutValidator.isValid(result))
    }

    @Test fun generatorDoesNotRequireConventionalSpaceId() {
        val source = NonceLayoutFixtures.conventional()
        val oldId = source.keys.single { it.action == KeyAction.Space }.id
        val newId = KeyId("layout.space-key")
        val renamed = source.copy(
            keys = source.keys.map { if (it.id == oldId) it.copy(id = newId) else it },
            rows = source.rows.map { row -> row.copy(keyIds = row.keyIds.map { if (it == oldId) newId else it }) }
        )
        val result = generator(91L).generate(renamed, NonceGenerationConfig(
            spacePolicy = SpacePolicy.MOVABLE_WITHIN_ALPHABETIC_ROW
        ))
        assertEquals(KeyAction.Space, result.keys.single { it.id == newId }.action)
        assertTrue(newId in result.rows.single { it.kind == RowKind.ALPHABETIC }.keyIds)
    }

    @Test fun outOfRangeRandomSourceIsRejected() {
        val invalidRandom = BoundedRandom { bound -> bound }
        assertFailsWith<IllegalArgumentException> {
            NonceLayoutGenerator(invalidRandom).generate(
                NonceLayoutFixtures.conventional(), NonceGenerationConfig()
            )
        }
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

    @Test fun nonceLayoutCannotBeUsedAsGenerationSource() {
        val source = NonceLayoutFixtures.conventional()
        val nonce = generator().generate(source, NonceGenerationConfig())
        assertFailsWith<IllegalArgumentException> {
            generator(13L).generate(nonce, NonceGenerationConfig())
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
            .filterNot { it == source.keys.single { key -> key.action == KeyAction.Space }.id }
        val counts = letters.associateWith { IntArray(letters.size) }
        val trials = 6000
        repeat(trials) { seed ->
            val result = NonceLayoutGenerator(SeededBoundedRandom(seed.toLong())).generate(
                source, NonceGenerationConfig(spacePolicy = SpacePolicy.FIXED)
            )
            val row = result.rows.single { it.kind == RowKind.ALPHABETIC }
            letters.forEach { key ->
                counts.getValue(key)[row.keyIds.filterNot { it == source.keys.single { k -> k.action == KeyAction.Space }.id }.indexOf(key)]++
            }
        }
        val expected = trials.toDouble() / letters.size
        counts.values.forEach { positions ->
            positions.forEach { count ->
                assertTrue(kotlin.math.abs(count - expected) < expected * 0.25,
                    "Position count $count differs too much from expected $expected")
            }
        }
    }

    @Test fun movableSpaceVisitsEveryAlphabeticPosition() {
        val source = NonceLayoutFixtures.conventional()
        val spaceId = source.keys.single { it.action == KeyAction.Space }.id
        val rowSize = source.rows.single { it.kind == RowKind.ALPHABETIC }.keyIds.size
        val counts = IntArray(rowSize)
        repeat(6000) { seed ->
            val result = NonceLayoutGenerator(SeededBoundedRandom(seed.toLong())).generate(
                source, NonceGenerationConfig(spacePolicy = SpacePolicy.MOVABLE_WITHIN_ALPHABETIC_ROW)
            )
            val row = result.rows.single { it.kind == RowKind.ALPHABETIC }
            counts[row.keyIds.indexOf(spaceId)]++
        }
        val expected = 6000.0 / rowSize
        counts.forEach { count ->
            assertTrue(kotlin.math.abs(count - expected) < expected * 0.20,
                "Space position count $count differs too much from expected $expected")
        }
    }
}