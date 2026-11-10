package dev.lyricstelescope;

/**
 * A per-lyric scoped elytra presentation choice. AUTO resolves once, at
 * anchor creation, to one of the two EXISTING complete presentation modes;
 * it never blends them or applies a correction when a lyric drifts.
 */
public enum ScopedFlightMode {
    AUTO("Automatic (choose once)"),
    STRONG("Strong follow (v0.1.13)"),
    WORLD_FIXED("World-fixed");

    private final String label;

    ScopedFlightMode(String label) {
        this.label = label;
    }

    public String label() {
        return label;
    }

    /** World-fixed retains real-world distance perspective. */
    public boolean stabilizesApproachSize() {
        return this != WORLD_FIXED;
    }

    /** World-fixed draws at the real XYZ position, not the 64-block proxy. */
    public boolean rendersAtRealWorldAnchor() {
        return this == WORLD_FIXED;
    }

    public ScopedFlightMode next() {
        return switch (this) {
            case AUTO -> STRONG;
            case STRONG -> WORLD_FIXED;
            case WORLD_FIXED -> AUTO;
        };
    }

    public static ScopedFlightMode fromProperty(String value) {
        if (value != null) {
            String name = value.trim();
            // Read existing v0.1.14-v0.1.15 settings without failing or
            // continuing the discarded mid-lyric Hybrid controller.
            if ("HYBRID".equalsIgnoreCase(name)) return AUTO;
            for (ScopedFlightMode mode : values()) {
                if (mode.name().equalsIgnoreCase(name)) return mode;
            }
        }
        return AUTO;
    }
}
