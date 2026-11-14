package dev.lyricstelescope;

import net.fabricmc.loader.api.FabricLoader;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.screens.Screen;

import java.io.IOException;
import java.io.InputStream;
import java.io.OutputStream;
import java.nio.file.AtomicMoveNotSupportedException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.StandardCopyOption;
import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;
import java.util.Optional;
import java.util.Properties;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.atomic.AtomicBoolean;

/**
 * In-game, explicitly consented local compatibility setup for the player's OWN
 * Complementary Unbound installation. This NEVER edits the original ZIP or
 * Iris settings, downloads shader files, or redistributes pack code.
 *
 * The original 2.0.2 glyphs are already packed-fullbright. Only the optional
 * generated copy bypasses Complementary's DoLighting for the UV2 248/248 tag.
 *
 * This integration remains experimental pending a real Iris/26.3 GPU test.
 */
public final class LightingCompatibility {
    private static final String KEY = "lighting.complementaryUnlitEnabled";

    private static final Path RECORD = FabricLoader.getInstance().getConfigDir()
            .resolve("spatial-lyrics-lighting.properties");
    private static final Object LOCK = new Object();
    private static volatile String generatedName = "";
    private static volatile String originalName = "";
    private static volatile String preparedSha = "";
    private static volatile String status = "Original lighting; no shaderpack files changed.";
    private static volatile String armedSource;
    private static volatile long armedAt;
    private static final AtomicBoolean working = new AtomicBoolean(false);
    private static volatile boolean loaded;
    private static volatile boolean packVerified;
    private static volatile long packStamp;
    private static volatile long lastCheckAt;
    private static volatile boolean lastActive;
    private static final ExecutorService WORKER = Executors.newSingleThreadExecutor(r -> {
        Thread thread = new Thread(r, "SpatialLyrics-local-shaderpack");
        thread.setDaemon(true);
        return thread;
    });

    private LightingCompatibility() {}

    /** The only IO-heavy operation is consented on the UI; writes use a worker. */
    private static void load() {
        if (loaded) return;
        synchronized (LOCK) {
            if (loaded) return;
            Properties props = new Properties();
            try (InputStream in = Files.newInputStream(RECORD)) {
                props.load(in);
                generatedName = props.getProperty("generated", "");
                originalName = props.getProperty("original", "");
                preparedSha = props.getProperty("sha256", "");
            } catch (java.nio.file.NoSuchFileException ignored) {
                // No prior locally generated pack.
            } catch (IOException failure) {
                status = "Compatibility record unavailable: " + safeMessage(failure);
            }
            loaded = true;
        }
    }

    /**
     * Iris API exposes shader-in-use and openShaderScreen, but not pack name.
     * Use a *read-only* reflection of Iris 26.3's current config. This is
     * version-sensitive: if it changes, fail CLOSED and render original text.
     * Never write Iris config or select packs via an internal setter.
     */
    private static String currentIrisPack() {
        if (!FabricLoader.getInstance().isModLoaded("iris")) return "";
        try {
            Class<?> apiType = Class.forName("net.irisshaders.iris.api.v0.IrisApi");
            Object api = apiType.getMethod("getInstance").invoke(null);
            if (!Boolean.TRUE.equals(apiType.getMethod("isShaderPackInUse").invoke(api)))
                return "";
            Class<?> internal = Class.forName("net.irisshaders.iris.Iris");
            Object config = internal.getMethod("getIrisConfig").invoke(null);
            Object selected = config.getClass().getMethod("getShaderPackName").invoke(config);
            if (selected instanceof Optional<?> opt)
                return opt.map(Object::toString).orElse("");
        } catch (ReflectiveOperationException | LinkageError | RuntimeException ignored) {
            // Iris changed the internal pack-name getter; OFF is always safe.
        }
        return "";
    }

    private static Path shaderpacksDir() {
        Path game = FabricLoader.getInstance().getGameDir();
        if (FabricLoader.getInstance().isModLoaded("iris")) {
            try {
                Class<?> iris = Class.forName("net.irisshaders.iris.Iris");
                Object path = iris.getMethod("getShaderpacksDirectory").invoke(null);
                if (path instanceof Path candidate && candidate.normalize().startsWith(game.normalize()))
                    return candidate;
            } catch (ReflectiveOperationException | LinkageError | RuntimeException ignored) {
                // Fall back to standard per-instance shaderpacks folder.
            }
        }
        return game.resolve("shaderpacks");
    }

    private static boolean simpleFileName(String name) {
        return !name.isBlank() && !name.contains("/") && name.indexOf((char)92) < 0
                && !name.equals(".") && !name.equals("..");
    }

    private static boolean isComplementaryUnbound(String name) {
        String check = name.toLowerCase(java.util.Locale.ROOT);
        return simpleFileName(name) && check.endsWith(".zip")
                && check.contains("complementary") && check.contains("unbound");
    }

    private static String safeMessage(Throwable exception) {
        String message = exception.getMessage();
        if (message == null) return exception.getClass().getSimpleName();
        String clean = message.replaceAll("[\\r\\n]+", " ");
        return clean.substring(0, Math.min(clean.length(), 150));
    }

    /** Never modifies original font args except when configuration AND active
     * verified local pack both match. A stale v0.1.21 toggle alone is inert. */
    public static boolean shouldTag() {
        if (!TelescopeSettings.booleanValue(KEY)) return false;
        long now = System.nanoTime();
        if (lastCheckAt != 0 && now - lastCheckAt < 750_000_000L)
            return lastActive;
        synchronized (LOCK) {
            now = System.nanoTime();
            if (lastCheckAt != 0 && now - lastCheckAt < 750_000_000L)
                return lastActive;
            load();
            String pack = currentIrisPack();
            boolean valid = !working.get() && simpleFileName(generatedName)
                    && generatedName.equals(pack) && verifyGenerated();
            lastActive = valid;
            lastCheckAt = now;
            return valid;
        }
    }

    public static String currentPackLabel() {
        String name = currentIrisPack();
        return name.isEmpty() ? "No active compatible Iris pack" : name;
    }

    public static String stateLabel() {
        load();
        if (working.get()) return "Preparing a separate local pack copy...";
        if (shouldTag()) return "Shadow bypass ON (experimental; in-game test required)";
        if (TelescopeSettings.booleanValue(KEY)) return
                "Paused safely: incompatible or inactive shaderpack";
        if (!generatedName.isEmpty()) {
            String active = currentIrisPack();
            if (generatedName.equals(active)) return "Compatible pack selected; lighting OFF";
            return "Copy ready: select it in Iris to enable";
        }
        return status;
    }

    public static String setupLabel() {
        if (working.get()) return "Preparing...";
        String active = currentIrisPack();
        if (active.equals(armedSource) && !active.isEmpty()
                && System.nanoTime() - armedAt < 90_000_000_000L)
            return "CONFIRM — prepare local copy";
        return "Prepare compatible copy (review first)";
    }

    public static boolean canPrepare() {
        return !working.get() && isComplementaryUnbound(currentIrisPack());
    }

    /** First press reveals permission/undo information; second confirms. */
    public static void preparePressed() {
        if (!canPrepare()) {
            status = "Select your ORIGINAL Complementary Unbound ZIP in Iris first.";
            return;
        }
        String sourceName = currentIrisPack();
        synchronized (LOCK) {
            if (!sourceName.equals(armedSource)
                    || System.nanoTime() - armedAt > 90_000_000_000L) {
                armedSource = sourceName;
                armedAt = System.nanoTime();
                status = "Review: LOCAL copy only. Original unchanged. Modified pack"
                        + " may have license restrictions; DO NOT redistribute."
                        + " Click CONFIRM to create. Restore always turns tagging OFF.";
                return;
            }
            armedSource = null;
            if (!working.compareAndSet(false, true)) return;
        }
        WORKER.execute(() -> {
            try {
                Prepared result = prepareLocal(sourceName);
                synchronized (LOCK) {
                    generatedName = result.outputName;
                    originalName = sourceName;
                    preparedSha = result.sourceSha;
                    packVerified = false;
                    saveRecord();
                    status = "Created " + result.outputName
                            + ". Select it in Iris, then enable here. Undo: Restore original.";
                    lastCheckAt = 0;
                }
            } catch (Exception failure) {
                status = "Preparation failed; original untouched: " + safeMessage(failure);
                System.err.println("[Spatial Lyrics] Compatible shaderpack preparation failed: " + failure);
            } finally {
                working.set(false);
            }
        });
    }

    private record Prepared(String outputName, String sourceSha) {}

    private static Prepared prepareLocal(String sourceName)
            throws IOException, NoSuchAlgorithmException {
        if (!isComplementaryUnbound(sourceName))
            throw new IOException("Unsupported shaderpack name; expected Complementary Unbound ZIP");
        Path dir = shaderpacksDir().toRealPath();
        Path source = dir.resolve(sourceName).normalize();
        if (!source.getParent().equals(dir) || Files.isSymbolicLink(source) || !Files.isRegularFile(source))
            throw new IOException("Original ZIP is not a regular file in this instance");
        MessageDigest digest = MessageDigest.getInstance("SHA-256");
        try (InputStream in = Files.newInputStream(source)) {
            byte[] buffer = new byte[16 * 1024];
            int size;
            while ((size = in.read(buffer)) != -1) digest.update(buffer, 0, size);
        }
        byte[] sourceHash = digest.digest();
        String sha = java.util.HexFormat.of().formatHex(sourceHash);
        // Names generated here do NOT include the protected pack's brand name.
        String outputName = "SpatialLyrics-Unlit-" + sha.substring(0, 16) + ".zip";
        Path target = dir.resolve(outputName);
        if (Files.exists(target)) {
            if (LocalShaderpackCopy.isValidGenerated(target)) return new Prepared(outputName, sha);
            throw new IOException("A file with the generated name already exists and differs");
        }
        Path tmp = Files.createTempFile(dir, ".spatial-lyrics-", ".tmp");
        try {
            LocalShaderpackCopy.generate(source, tmp);
            try {
                Files.move(tmp, target, StandardCopyOption.ATOMIC_MOVE);
            } catch (AtomicMoveNotSupportedException ignored) {
                Files.move(tmp, target);
            }
            return new Prepared(outputName, sha);
        } finally {
            Files.deleteIfExists(tmp);
        }
    }

    private static void saveRecord() throws IOException {
        Properties properties = new Properties();
        properties.setProperty("generated", generatedName);
        properties.setProperty("original", originalName);
        properties.setProperty("sha256", preparedSha);
        Files.createDirectories(RECORD.getParent());
        Path temp = Files.createTempFile(RECORD.getParent(), "spatial-lyrics-light-", ".tmp");
        try {
            try (OutputStream out = Files.newOutputStream(temp)) {
                properties.store(out, "Spatial Lyrics locally generated shaderpack. Never edit Iris config.");
            }
            Files.move(temp, RECORD, StandardCopyOption.REPLACE_EXISTING);
        } finally {
            Files.deleteIfExists(temp);
        }
    }

    private static boolean verifyGenerated() {
        if (!simpleFileName(generatedName)) return false;
        try {
            Path path = shaderpacksDir().resolve(generatedName).normalize();
            if (!path.getParent().equals(shaderpacksDir().normalize())) return false;
            long stamp = Files.getLastModifiedTime(path).toMillis();
            if (!packVerified || stamp != packStamp) {
                packVerified = LocalShaderpackCopy.isValidGenerated(path);
                packStamp = stamp;
            }
            return packVerified;
        } catch (IOException | RuntimeException failure) {
            packVerified = false;
            return false;
        }
    }

    public static boolean canEnable() {
        load();
        return !working.get() && simpleFileName(generatedName)
                && generatedName.equals(currentIrisPack()) && verifyGenerated();
    }

    public static String enableLabel() {
        return TelescopeSettings.booleanValue(KEY)
                ? "Restore original lyric lighting"
                : "Enable shadow-free lyrics (experimental)";
    }

    /** True one-click undo: no external pack selection is necessary to remove
     * the tag. The compatible pack shades all untagged text normally. */
    public static void enableOrRestore() {
        if (TelescopeSettings.booleanValue(KEY)) {
            restore();
        } else if (canEnable()) {
            TelescopeSettings.setBoolean(KEY, true);
            lastCheckAt = 0;
            status = "Shadow bypass enabled for the matching generated pack.";
        } else {
            status = "Not enabled: select the generated compatible pack in Iris.";
        }
    }

    public static void restore() {
        TelescopeSettings.setBoolean(KEY, false);
        lastActive = false;
        lastCheckAt = 0;
        status = "Original glyph lighting restored. Existing shaderpack not changed.";
    }

    /** Supported Iris API: open the selector; never touch Iris config's setters. */
    public static void openIrisScreen() {
        if (!FabricLoader.getInstance().isModLoaded("iris")) {
            status = "Iris not installed.";
            return;
        }
        try {
            Class<?> apiType = Class.forName("net.irisshaders.iris.api.v0.IrisApi");
            Object api = apiType.getMethod("getInstance").invoke(null);
            Minecraft game = Minecraft.getInstance();
            Object ui = apiType.getMethod("openMainIrisScreenObj", Object.class)
                    .invoke(api, game.gui.screen());
            if (ui instanceof Screen screen) {
                game.gui.setScreen(screen);
            } else {
                status = "Iris selection screen is not available.";
            }
        } catch (ReflectiveOperationException | LinkageError | RuntimeException error) {
            status = "Cannot open Iris screen: " + safeMessage(error);
        }
    }

    public static String notice() {
        load();
        if (working.get()) return "Preparing a local copy; original unchanged.";
        if (armedSource != null && armedSource.equals(currentIrisPack())
                && System.nanoTime() - armedAt < 90_000_000_000L)
            return "LOCAL PERSONAL COPY ONLY; no redistribution. Original kept."
                    + " A copy modifies third-party shader code: review its license."
                    + " Click CONFIRM to create; Restore is always available.";
        return "Select ORIGINAL Unbound in Iris, click Prepare and confirm,"
                + " select generated pack in Iris, Enable. Restore = one click."
                + " Never overwrites or removes original shaderpack.";
    }

    public static String generatedLabel() {
        load();
        return generatedName.isBlank() ? "No compatible copy prepared"
                : "Generated: " + generatedName
                + (originalName.isBlank() ? "" : " (from " + originalName + ")");
    }
}
