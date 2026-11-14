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
    private static volatile String originalOptionsFingerprint = "missing";
    private static volatile String generatedOptionsFingerprint = "missing";
    private static volatile boolean syncConflict;
    private static volatile boolean cancelPending;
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
                originalOptionsFingerprint = props.getProperty("originalOptions", "missing");
                generatedOptionsFingerprint = props.getProperty("generatedOptions", "missing");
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
        // Loaded pack name, not a stale config name. Fail closed on GPU errors.
        return IrisPackBridge.activePackName();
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
        if (lastCheckAt != 0 && now - lastCheckAt < 100_000_000L)
            return lastActive;
        synchronized (LOCK) {
            now = System.nanoTime();
            if (lastCheckAt != 0 && now - lastCheckAt < 100_000_000L)
                return lastActive;
            load();
            String pack = currentIrisPack();
            boolean valid = simpleFileName(generatedName)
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
            return "Managed copy ready. Turn ON to select it automatically";
        }
        return status;
    }

    /** One visible player-facing ON/OFF control, with confirmation only
     * the first time a local copy of that source pack must be created. */
    public static String mainButtonLabel() {
        if (working.get()) return "Preparing local copy...";
        if (TelescopeSettings.booleanValue(KEY)) return "Turn OFF (restore original)";
        String pack=currentIrisPack();
        if (pack.equals(armedSource) && !pack.isBlank()
                && System.nanoTime()-armedAt < 90_000_000_000L)
            return "CONFIRM — turn ON shadow-free lyrics";
        return "Turn ON shadow-free lyrics";
    }

    public static boolean canPrepare() {
        return !working.get() && isComplementaryUnbound(currentIrisPack());
    }

    /** Called by the only ON/OFF control. Restoring is immediate. */
    public static void toggleAutomatic() {
        if (TelescopeSettings.booleanValue(KEY)) {
            restore();
            return;
        }
        if (working.get()) return;
        load();
        String current=currentIrisPack();
        if (current.equals(generatedName) && verifyGenerated()) {
            TelescopeSettings.setBoolean(KEY,true);
            lastCheckAt=0;
            status="Shadow-free compatibility ON (experimental).";
            return;
        }
        if (!isComplementaryUnbound(current)) {
            status="Select your original Complementary Unbound pack in Iris first.";
            return;
        }
        preparePressed();
    }

    /** A first-ever modified copy requires an explicit confirmation. A
     * previously prepared copy for the SAME original ZIP source is reused. */
    public static void preparePressed() {
        if (!canPrepare()) {
            status="Select your original Complementary Unbound ZIP in Iris first.";
            return;
        }
        String source=currentIrisPack();
        synchronized(LOCK) {
            boolean alreadyTrusted = source.equals(originalName)
                    && simpleFileName(generatedName) && verifyGenerated();
            if (!alreadyTrusted && (!source.equals(armedSource)
                    || System.nanoTime()-armedAt > 90_000_000_000L)) {
                armedSource=source;
                armedAt=System.nanoTime();
                status="Review: a PRIVATE local copy modifies third-party shader code."
                        +" The original ZIP is preserved; its license still applies."
                        +" Shader settings will sync automatically on switching."
                        +" Click CONFIRM to enable; never redistribute the copy.";
                return;
            }
            armedSource=null;
            if (!working.compareAndSet(false,true)) return;
            cancelPending=false;
        }
        WORKER.execute(() -> {
            try {
                Prepared result=prepareLocal(source);
                // Copy active original options to INACTIVE derived sidecar.
                // The copy is private, never overwrites the original.
                ShaderOptionSync.copy(optionsFor(source),optionsFor(result.outputName),
                        optionsBackupDir(),null);
                String originalHash=ShaderOptionSync.fingerprint(optionsFor(source));
                Minecraft.getInstance().execute(() ->
                        activatePrepared(source,result,originalHash));
            } catch(Exception failure){
                status="Unable to prepare shaderpack; original unchanged: "+safeMessage(failure);
                System.err.println("[Spatial Lyrics] Shader setup failed: "+failure);
                working.set(false);
            }
        });
    }

    /** Called only on Minecraft's client thread after the local worker ends. */
    private static void activatePrepared(String original,Prepared prepared,String originalHash){
        try {
            if (cancelPending)
                throw new IOException("User cancelled setup before activation");
            if (!original.equals(currentIrisPack()))
                throw new IOException("Shaderpack changed while preparing; no switch performed");
            synchronized(LOCK){
                generatedName=prepared.outputName;
                originalName=original;
                preparedSha=prepared.sourceSha;
                originalOptionsFingerprint=originalHash;
                packVerified=false;
                lastCheckAt=0;
                saveRecord();
            }
            IrisPackBridge.switchTo(prepared.outputName);
            generatedOptionsFingerprint=ShaderOptionSync.fingerprint(optionsFor(prepared.outputName));
            saveRecord();
            TelescopeSettings.setBoolean(KEY,true);
            lastCheckAt=0;
            if (!shouldTag()) throw new IOException("The loaded pack did not pass compatibility verification");
            syncConflict=false;
            status="ON: automatic Complementary shadow bypass (experimental, verify in-game).";
        } catch(Exception failure){
            TelescopeSettings.setBoolean(KEY,false);
            lastActive=false;
            lastCheckAt=0;
            status="Activation failed; original text restored: "+safeMessage(failure);
            try{
                if(IrisPackBridge.activePackIs(prepared.outputName))
                    IrisPackBridge.switchTo(original);
            }catch(Exception rollbackFailure){
                status+=". Open Iris to restore the original shaderpack.";
            }
            System.err.println("[Spatial Lyrics] Shader activation failed: "+failure);
        } finally{
            working.set(false);
        }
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

    private static Path optionsFor(String pack) throws IOException {
        if (!simpleFileName(pack)
                || !pack.toLowerCase(java.util.Locale.ROOT).endsWith(".zip"))
            throw new IOException("Unexpected shaderpack options name");
        Path dir=shaderpacksDir().normalize();
        Path file=dir.resolve(pack+".txt").normalize();
        if (!file.getParent().equals(dir))
            throw new IOException("Unsafe options path");
        return file;
    }

    private static Path optionsBackupDir() {
        return FabricLoader.getInstance().getConfigDir()
                .resolve("spatial-lyrics").resolve("shader-options-backup");
    }

    private static void saveRecord() throws IOException {
        Properties properties = new Properties();
        properties.setProperty("generated", generatedName);
        properties.setProperty("original", originalName);
        properties.setProperty("sha256", preparedSha);
        properties.setProperty("originalOptions", originalOptionsFingerprint);
        properties.setProperty("generatedOptions", generatedOptionsFingerprint);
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

    /** Turn OFF tagging before touching disk; even a failed pack switch
     * cannot leave lyrics emitting the out-of-range sentinel. */
    public static void restore() {
        // Also cancel an in-progress worker: it must NOT re-enable after Undo.
        cancelPending=true;
        TelescopeSettings.setBoolean(KEY,false);
        lastActive=false;lastCheckAt=0;
        armedSource=null;
        load();
        if (working.get()) {
            status="Original glyph lighting restored; previous preparation finishing.";
            return;
        }
        if (!generatedName.equals(currentIrisPack()) || !isComplementaryUnbound(originalName)){
            status="Original lyric lighting restored; selected pack unchanged.";
            return;
        }
        String syncNote="";
        try {
            // The compatible pack was active: preserve new in-game shader
            // option changes in the original inactive pack if unconflicted.
            ShaderOptionSync.copy(optionsFor(generatedName),optionsFor(originalName),
                    optionsBackupDir(),originalOptionsFingerprint);
            originalOptionsFingerprint=ShaderOptionSync.fingerprint(optionsFor(originalName));
            generatedOptionsFingerprint=ShaderOptionSync.fingerprint(optionsFor(generatedName));
            saveRecord();
            syncConflict=false;
        } catch(IOException failure){
            syncConflict=true;
            syncNote=" Settings not overwritten (conflict): "+safeMessage(failure);
        }
        try {
            IrisPackBridge.switchTo(originalName);
            status="Original Complementary automatically restored."+syncNote;
        } catch(Exception failure){
            status="Glyphs restored, but Iris could not switch packs: "
                    +safeMessage(failure)+". Use Open Iris to select original."+syncNote;
        }
    }

    public static void enableOrRestore() { toggleAutomatic(); }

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
        if (working.get()) return "Preparing/switching internally; original ZIP untouched.";
        if (armedSource!=null && armedSource.equals(currentIrisPack())
                && System.nanoTime()-armedAt < 90_000_000_000L)
            return "Consent: a personal copy modifies shaderpack code; review its license."
                    +" Original ZIP stays untouched; shader options sync across modes."
                    +" Press CONFIRM to continue. No redistribution.";
        return "Single ON/OFF switch. Managed shaderpack, Iris selection and option"
                +" synchronization are automatic. Restore is always available."
                +" Experimental for Complementary Unbound only.";
    }

    public static String generatedLabel() {
        load();
        if (syncConflict) return "Settings conflict: both copies preserved (no overwrite).";
        if (TelescopeSettings.booleanValue(KEY))
            return "Managed compatibility active — original ZIP safe.";
        return originalName.isEmpty() ? "No managed pack yet" : "Original: "+originalName;
    }
}
