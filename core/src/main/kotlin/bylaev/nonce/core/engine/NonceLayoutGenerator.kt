package bylaev.nonce.core.engine

import bylaev.nonce.core.model.KeyAction
import bylaev.nonce.core.model.KeyId
import bylaev.nonce.core.model.KeyboardLayout
import bylaev.nonce.core.model.LayoutMode
import bylaev.nonce.core.model.RowKind
import bylaev.nonce.core.model.KeyboardLayoutValidator
import java.security.SecureRandom

/** Production source backed by the JVM cryptographic random provider. */
class SecureBoundedRandom(
    private val secureRandom: SecureRandom = SecureRandom()
) : BoundedRandom {
    override fun nextInt(bound: Int): Int {
        require(bound > 0) { "bound must be positive" }
        return secureRandom.nextInt(bound)
    }
}

/**
 * Constrained Nonce layout generator.
 * It permutes alphabetic letter positions only; numeric and additional-symbol rows
 * remain untouched. Space is independently fixed or inserted into an allowed
 * alphabetic position. Key definitions and actions are never rewritten.
 */
class NonceLayoutGenerator(
    private val random: BoundedRandom
) {
    fun generate(
        conventionalLayout: KeyboardLayout,
        config: NonceGenerationConfig
    ): KeyboardLayout {
        if (!config.enabled) return conventionalLayout
        require(KeyboardLayoutValidator.isValid(conventionalLayout)) {
            "Cannot generate Nonce layout from an invalid source layout"
        }

        val alphabeticRows = conventionalLayout.rows.filter { it.kind == RowKind.ALPHABETIC }
        require(alphabeticRows.size == 1) { "Exactly one Alphabetic row is required" }
        val alphabeticRow = alphabeticRows.single()
        val spaceId = KeyId("control.space")
        require(alphabeticRow.keyIds.count { it == spaceId } == 1) {
            "Alphabetic row must contain exactly one Space key"
        }

        val definitions = conventionalLayout.keys.associateBy { it.id }
        val letters = alphabeticRow.keyIds.filter { it != spaceId }
        require(letters.isNotEmpty() && letters.all { id ->
            val text = (definitions[id]?.action as? KeyAction.TextInput)?.text
            id.value.startsWith("letter.") && text != null && text.codePointCount(0, text.length) == 1
        }) { "Alphabetic row may contain only letter keys and Space" }

        val shuffled = letters.toMutableList()
        for (index in shuffled.lastIndex downTo 1) {
            val other = random.nextInt(index + 1)
            val value = shuffled[index]
            shuffled[index] = shuffled[other]
            shuffled[other] = value
        }

        val spacePosition = when (config.spacePolicy) {
            SpacePolicy.FIXED -> alphabeticRow.keyIds.indexOf(spaceId)
            SpacePolicy.MOVABLE_WITHIN_ALPHABETIC_ROW -> random.nextInt(alphabeticRow.keyIds.size)
        }
        val reordered = shuffled.toMutableList().apply { add(spacePosition, spaceId) }

        val result = conventionalLayout.copy(
            id = conventionalLayout.id + ".nonce",
            mode = LayoutMode.NONCE,
            rows = conventionalLayout.rows.map { row ->
                if (row.id == alphabeticRow.id) row.copy(keyIds = reordered) else row
            }
        )
        val errors = KeyboardLayoutValidator.validate(result)
        require(errors.isEmpty()) {
            "Generated Nonce layout failed validation: " + errors.joinToString { it.code.name }
        }
        return result
    }
}
