package dev.lyricstelescope;

/**
 * Per-line scoped elytra translation policy.
 * World-fixed uses physical world geometry and natural perspective while
 * actively scoped/gliding; Strong and Hybrid retain proxy size stabilization.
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

    /**
     * Only the truly world-fixed comparison uses natural perspective:
     * physical text size stays fixed, so angular size varies as 1/distance.
     * Keep the established approach-size safeguard for Strong and Hybrid.
     */
    public boolean stabilizesApproachSize() {
        return this != WORLD_FIXED;
    }

    /** Only this mode bypasses the camera-relative 64-block rendering proxy. */
    public boolean rendersAtRealWorldAnchor() {
        return this == WORLD_FIXED;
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
