import java.nio.file.Files;
import java.nio.file.Path;
import java.util.Properties;
import dev.lyricstelescope.TelescopeSettings;

/** Existing settings survive adding an independent placement-variety control. */
public final class SettingsUpgradeTest {
    public static void main(String[] args) throws Exception {
        Path root = Files.createTempDirectory("spatial-settings-upgrade-");
        Path folder = Files.createDirectories(root.resolve("config"));
        Path file = folder.resolve("showlyrics-telescope.properties");
        Properties old = new Properties();
        old.setProperty("spyglass.apparentDistanceBlocks", "102.0");
        old.setProperty("spyglass.skyAnchorDistanceBlocks", "192.0");
        old.setProperty("spyglass.lockLinePresentation", "true");
        old.setProperty("follow.elytraAware", "true"); // inactive v0.1.4 legacy key
        try (var stream = Files.newOutputStream(file)) { old.store(stream, "synthetic prior config"); }
        System.setProperty("user.dir", root.toString());
        if (TelescopeSettings.numberValue("spyglass.positionVarietyPercent") != 70.0)
            throw new AssertionError("new control must default to 70% without overwriting older files");
        if (TelescopeSettings.numberValue("spyglass.apparentDistanceBlocks") != 102.0)
            throw new AssertionError("existing user scale was replaced");
        if (!TelescopeSettings.booleanValue("spyglass.lockLinePresentation"))
            throw new AssertionError("presentation lock was lost");
        TelescopeSettings.setNumber("spyglass.positionVarietyPercent", 0.0);
        Properties saved = new Properties();
        try (var stream = Files.newInputStream(file)) { saved.load(stream); }
        if (!"0.0".equals(saved.getProperty("spyglass.positionVarietyPercent")))
            throw new AssertionError("legacy centred mode must be selectable");
        if (!"102.0".equals(saved.getProperty("spyglass.apparentDistanceBlocks")))
            throw new AssertionError("original apparent distance not preserved");
        if (!"true".equals(saved.getProperty("follow.elytraAware")))
            throw new AssertionError("must not destroy unrelated old user settings");
        System.out.println("PASS: existing user settings retained, 70% initial variety, 0% centred fallback");
    }
}
