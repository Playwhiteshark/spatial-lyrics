package dev.lyricstelescope;

/**
 * Per-line scoped elytra translation policy.
 * Size normalization and approach-size guards are independent of this choice.
 */
public enum ScopedFlightMode {
    HYBRID("Adaptive hybrid"),
    STRONG("Strong follow (v0.1.13)"),
    WORLD_FIXED("World-fixed");

    private final String label;

    ScopedFlightMode(String label) {
        this.label = label;
    }

    public String label() {
        return label;
    }

    public ScopedFlightMode next() {
        return switch (this) {
            case HYBRID -> STRONG;
            case STRONG -> WORLD_FIXED;
            case WORLD_FIXED -> HYBRID;
        };
    }

    public static ScopedFlightMode fromProperty(String value) {
        if (value != null) {
            for (ScopedFlightMode mode : values()) {
                if (mode.name().equalsIgnoreCase(value.trim())) return mode;
            }
        }
        return HYBRID;
    }
}
