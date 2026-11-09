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
    private static final Map<String, String> DEFAULTS = Map.ofEntries(
            Map.entry("spyglass.enabled", "true"),
            Map.entry("spyglass.lockLinePresentation", "true"),
            Map.entry("follow.onFoot.enabled", "true"),
            Map.entry("follow.onFoot.sprintStrengthPercent", "20.0"),
            Map.entry("follow.spyglass.stationary", "true"),
            Map.entry("follow.elytraAware", "true"),
            Map.entry("caves.minimumDistanceBlocks", "6.0"),
            Map.entry("spyglass.forceLineLayout", "false"),
            Map.entry("caves.enabled", "false"),
            Map.entry("mobs.depthOcclusionEnabled", "false"),
            Map.entry("spyglass.skyAnchorDistanceBlocks", "192.0"),
            Map.entry("spyglass.proxyRenderDistanceBlocks", "64.0"),
            Map.entry("spyglass.apparentDistanceBlocks", "45.0"),
            Map.entry("spyglass.surfaceOffsetBlocks", "0.35")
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
            values.clear();
            values.putAll(fresh);
            loaded = true;
            lastStamp = stamp;
            // One-time compatibility migration: old defaults forcibly changed SCATTER
            // to LINES and silently disabled original See Through Walls.
            // Persist the new choices so our legacy renderer reads them as well.
            if (!"done".equals(values.getProperty("migration.v014"))) {
                values.setProperty("spyglass.forceLineLayout", "false");
                values.setProperty("mobs.depthOcclusionEnabled", "false");
                values.setProperty("migration.v014", "done");
                save();
            }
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
        save();
    }

    public static synchronized void reset() {
        load();
        DEFAULTS.forEach(values::setProperty);
        save();
    }

    private static void save() {
        try {
            Files.createDirectories(CONFIG.getParent());
            Path temporary = Files.createTempFile(CONFIG.getParent(), "showlyrics-telescope-", ".tmp");
            try {
                try (OutputStream output = Files.newOutputStream(temporary)) {
                    values.store(output, "Show the Lyrics Telescope; managed by the in-game Advanced tab");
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
