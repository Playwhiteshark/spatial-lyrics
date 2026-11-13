package dev.lyricstelescope;

/** Interpretable, mutually exclusive movement regime for model stratification.
 * Always keep raw state flags alongside this convenience label. */
public final class MotionMode {
    private MotionMode() {}
    public static String classify(String gameMode, boolean elytra, boolean vehicle,
                                  boolean abilityFlying, boolean swimming, boolean inWater,
                                  boolean grounded, boolean sprinting, boolean sneaking) {
        if (elytra) return "elytra_flight"; // Even in Creative.
        if (vehicle) return "vehicle";
        if ("spectator".equals(gameMode)) return "spectator_flight";
        if (abilityFlying) return "creative".equals(gameMode) ? "creative_flight" : "ability_flight";
        if (swimming) return "swimming";
        if (inWater) return "water";
        if (!grounded) return "airborne"; // Jump, fall, launch, knockback: do not assume which.
        if (sprinting) return "sprinting";
        if (sneaking) return "sneaking";
        return "grounded";
    }
}
