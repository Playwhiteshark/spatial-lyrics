package dev.lyricstelescope;

import java.io.IOException;
import java.io.InputStream;
import java.io.OutputStream;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.StandardCopyOption;
import java.util.Map;
import java.util.Properties;

/**
 * The binary v0.1.0 renderer continues to read the same properties file.
 * This class supplies the live controls in Show the Lyrics' own Advanced page.
 * Never writes into the original mod's LyricsConfig JSON.
 */
public final class TelescopeSettings {
    private static final Path CONFIG = Path.of(System.getProperty("user.dir", "."),
            "config", "showlyrics-telescope.properties");
    // AUTO makes a one-time selection when each scoped flying lyric begins.
    // Manual Strong and World-fixed retain the two tested presentation modes.
    // Exact v0.1.15 legacy defaults receive a one-time, narrow migration.
    private static final String FLIGHT_MODE_KEY = "spyglass.flightStabilizationMode";
    private static final Map<String, String> DEFAULTS = Map.ofEntries(
            Map.entry("lighting.complementaryUnlitEnabled", "false"),
            Map.entry("normal.earlyFollowEnabled", "true"),
            Map.entry("normal.followStartSpeed", "4.0"),
            Map.entry("normal.followIntensityPercent", "30.0"),
            Map.entry("spyglass.enabled", "true"),
            Map.entry("spyglass.lockLinePresentation", "true"),
            Map.entry("spyglass.positionVarietyPercent", "70.0"),
            Map.entry("spyglass.forceLineLayout", "false"),
            Map.entry("caves.enabled", "false"),
            Map.entry("mobs.depthOcclusionEnabled", "false"),
            Map.entry("spyglass.skyAnchorDistanceBlocks", "384.0"),
            Map.entry("spyglass.proxyRenderDistanceBlocks", "64.0"),
            Map.entry("spyglass.apparentDistanceBlocks", "45.0"),
            Map.entry("spyglass.surfaceOffsetBlocks", "0.35"),
            Map.entry(FLIGHT_MODE_KEY, "AUTO")
    );
    private static final Properties values = new Properties();
    private static boolean loaded;
    private static long lastCheck;
    private static long lastStamp = -2;

    private TelescopeSettings() {}

    private static synchronized void load() {
        long now = System.currentTimeMillis();
        if (loaded && now - lastCheck < 500) return;
        lastCheck = now;
        try {
            long stamp = Files.exists(CONFIG) ? Files.getLastModifiedTime(CONFIG).toMillis() : -1;
            if (loaded && stamp == lastStamp) return;
            Properties fresh = new Properties();
            if (stamp != -1) {
                try (InputStream input = Files.newInputStream(CONFIG)) { fresh.load(input); }
            }
            boolean upgraded = FlightSettingsMigration.upgrade(fresh);
            // v0.1.21 allowed an unchecked UV2 override; invalidate ANY prior
            // opt-in once so the new runtime pack verification is required.
            if (!Boolean.parseBoolean(fresh.getProperty("lighting.compatibilityGuardApplied", "false"))) {
                fresh.setProperty("lighting.complementaryUnlitEnabled", "false");
                fresh.setProperty("lighting.compatibilityGuardApplied", "true");
                upgraded = true;
            }
            values.clear();
            values.putAll(fresh);
            loaded = true;
            lastStamp = stamp;
            if (upgraded) save();
        } catch (IOException | RuntimeException failure) {
            System.err.println("[Show Lyrics Telescope] Cannot load settings: " + failure);
        }
    }

    public static synchronized boolean booleanValue(String key) {
        load();
        return Boolean.parseBoolean(values.getProperty(key, DEFAULTS.getOrDefault(key, "false")));
    }

    public static synchronized double numberValue(String key) {
        load();
        String raw = values.getProperty(key, DEFAULTS.getOrDefault(key, "0"));
        try {
            double number = Double.parseDouble(raw);
            if (Double.isFinite(number)) return number;
        } catch (NumberFormatException ignored) { }
        return Double.parseDouble(DEFAULTS.getOrDefault(key, "0"));
    }

    /** Snapshot once per scoped lyric; the menu switch applies on the next line. */
    public static synchronized ScopedFlightMode flightStabilizationMode() {
        load();
        return ScopedFlightMode.fromProperty(
                values.getProperty(FLIGHT_MODE_KEY, DEFAULTS.get(FLIGHT_MODE_KEY)));
    }

    public static synchronized void cycleFlightStabilizationMode() {
        ScopedFlightMode next = flightStabilizationMode().next();
        values.setProperty(FLIGHT_MODE_KEY, next.name());
        save();
    }

    public static String flightStabilizationLabel() {
        return flightStabilizationMode().label();
    }

    public static synchronized void setBoolean(String key, Boolean value) {
        if (!DEFAULTS.containsKey(key) || value == null) return;
        load();
        values.setProperty(key, Boolean.toString(value));
        save();
    }

    public static synchronized void setNumber(String key, Double value) {
        if (!DEFAULTS.containsKey(key) || value == null || !Double.isFinite(value)) return;
        load();
        values.setProperty(key, Double.toString(value));
        if (FlightSettingsMigration.SKY_KEY.equals(key))
            values.setProperty(FlightSettingsMigration.SKY_UPGRADE_MARKER, "true");
        save();
    }

    public static synchronized void reset() {
        load();
        DEFAULTS.forEach(values::setProperty);
        values.setProperty("lighting.compatibilityGuardApplied", "true");
        values.setProperty(FlightSettingsMigration.SKY_UPGRADE_MARKER, "true");
        save();
    }

    private static void save() {
        try {
            Files.createDirectories(CONFIG.getParent());
            Path temporary = Files.createTempFile(CONFIG.getParent(), "showlyrics-telescope-", ".tmp");
            try {
                try (OutputStream output = Files.newOutputStream(temporary)) {
                    values.store(output, "Spatial Lyrics; managed by the original Show the Lyrics Advanced tab");
                }
                Files.move(temporary, CONFIG, StandardCopyOption.REPLACE_EXISTING);
            } finally {
                Files.deleteIfExists(temporary);
            }
            lastStamp = Files.getLastModifiedTime(CONFIG).toMillis();
            lastCheck = System.currentTimeMillis();
            loaded = true;
        } catch (IOException | RuntimeException failure) {
            System.err.println("[Show Lyrics Telescope] Cannot save settings: " + failure);
        }
    }
}
