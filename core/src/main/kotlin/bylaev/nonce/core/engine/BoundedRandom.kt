package bylaev.nonce.core.engine

/** Minimal injectable bounded-random interface for production and reproducible tests. */
fun interface BoundedRandom {
    /** Returns a value in [0, bound). */
    fun nextInt(bound: Int): Int
}
