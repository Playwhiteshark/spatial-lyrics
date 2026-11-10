package dev.lyricstelescope;

import java.util.Properties;

/**
 * Single-use migration of two exact legacy defaults.
 * This is not invoked every frame, never rewrites unrelated user settings,
 * and never overrides a value the user has changed after upgrading.
 */
public final class FlightSettingsMigration {
    public static final String SKY_KEY = "spyglass.skyAnchorDistanceBlocks";
    public static final String SKY_UPGRADE_MARKER = "spyglass.skyDistanceUpgradedV016";
    public static final String MODE_KEY = "spyglass.flightStabilizationMode";

    private FlightSettingsMigration() {}

    /** @return true if the supplied existing properties were modified. */
    public static boolean upgrade(Properties properties) {
        boolean changed = false;
        String mode = properties.getProperty(MODE_KEY);
        if (mode != null && mode.trim().equalsIgnoreCase("HYBRID")) {
            properties.setProperty(MODE_KEY, "AUTO");
            changed = true;
        }

        // The user's previously saved 192-block sky cap is the old default.
        // Explicitly move this exact old value to the requested 384 blocks
        // once; do not overwrite any other custom distance (or later 192).
        if (!Boolean.parseBoolean(properties.getProperty(SKY_UPGRADE_MARKER, "false"))) {
            String current = properties.getProperty(SKY_KEY);
            if (current != null) {
                try {
                    if (Double.parseDouble(current) == 192.0) {
                        properties.setProperty(SKY_KEY, "384.0");
                        changed = true;
                    }
                } catch (NumberFormatException ignored) {
                    // Leave unknown custom values unchanged.
                }
            }
            properties.setProperty(SKY_UPGRADE_MARKER, "true");
            changed = true;
        }
        return changed;
    }
}
