package bylaev.nonce.core.engine

import kotlin.random.Random

/** Seeded deterministic source: test-only; never use for production layouts. */
class SeededBoundedRandom(seed: Long) : BoundedRandom {
    private val random = Random(seed)
    override fun nextInt(bound: Int): Int {
        require(bound > 0)
        return random.nextInt(bound)
    }
}
