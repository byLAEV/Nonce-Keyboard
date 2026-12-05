package bylaev.nonce.core.engine

import bylaev.nonce.core.model.KeyAction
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
    /** Enforce the BoundedRandom contract at the generator boundary. */
    private fun draw(bound: Int): Int {
        require(bound > 0) { "bound must be positive" }
        val value = random.nextInt(bound)
        require(value in 0 until bound) {
            "BoundedRandom returned $value outside [0, $bound)"
        }
        return value
    }

    fun generate(
        conventionalLayout: KeyboardLayout,
        config: NonceGenerationConfig
    ): KeyboardLayout {
        if (!config.enabled) return conventionalLayout
        require(conventionalLayout.mode == LayoutMode.NORMAL) {
            "Cannot generate Nonce layout from a source that is already in Nonce mode"
        }
        require(KeyboardLayoutValidator.isValid(conventionalLayout)) {
            "Cannot generate Nonce layout from an invalid source layout"
        }

        val alphabeticRows = conventionalLayout.rows.filter { it.kind == RowKind.ALPHABETIC }
        require(alphabeticRows.size == 1) { "Exactly one Alphabetic row is required" }
        val alphabeticRow = alphabeticRows.single()

        val spaceKeys = conventionalLayout.keys.filter { it.action == KeyAction.Space }
        require(spaceKeys.size == 1) { "Exactly one Space action is required" }
        val spaceId = spaceKeys.single().id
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
            val other = draw(index + 1)
            val value = shuffled[index]
            shuffled[index] = shuffled[other]
            shuffled[other] = value
        }

        val spacePosition = when (config.spacePolicy) {
            SpacePolicy.FIXED -> alphabeticRow.keyIds.indexOf(spaceId)
            SpacePolicy.MOVABLE_WITHIN_ALPHABETIC_ROW -> draw(alphabeticRow.keyIds.size)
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