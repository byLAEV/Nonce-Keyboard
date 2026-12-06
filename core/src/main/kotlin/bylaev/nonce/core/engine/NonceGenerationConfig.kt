package bylaev.nonce.core.engine

/** User-selectable Space behavior; all other key groups stay outside the shuffle. */
enum class SpacePolicy {
    FIXED,
    MOVABLE_WITHIN_ALPHABETIC_ROW
}

/**
 * Platform-neutral Phase 1 generation settings.
 * UI/platform code maps preferences to this value object and enforces
 * lifecycle/manual-regeneration policy before invoking the generator.
 */
data class NonceGenerationConfig(
    val enabled: Boolean = true,
    val spacePolicy: SpacePolicy = SpacePolicy.FIXED,
    /** UI/platform policy flag; the core generator does not enforce it. */
    val allowManualRegeneration: Boolean = true,
)
