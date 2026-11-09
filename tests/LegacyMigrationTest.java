import java.nio.file.*;
import java.util.*;
import dev.lyricstelescope.TelescopeSettings;

public class LegacyMigrationTest {
    public static void main(String[] args) throws Exception {
        Path tmp=Files.createTempDirectory("showlyrics-v014-migration-");
        Path file=tmp.resolve("config/showlyrics-telescope.properties");
        Files.createDirectories(file.getParent());
        Files.writeString(file,"spyglass.forceLineLayout=true\nmobs.depthOcclusionEnabled=true\nfollow.onFoot.sprintStrengthPercent=35.0\n");
        System.setProperty("user.dir",tmp.toString());
        if(TelescopeSettings.booleanValue("spyglass.forceLineLayout")) throw new AssertionError("should keep original layout");
        if(TelescopeSettings.booleanValue("mobs.depthOcclusionEnabled")) throw new AssertionError("should respect see through");
        if(TelescopeSettings.numberValue("follow.onFoot.sprintStrengthPercent")!=35) throw new AssertionError("unrelated setting lost");
        Properties properties=new Properties();
        try(var in=Files.newInputStream(file)){properties.load(in);}
        if(!"done".equals(properties.getProperty("migration.v014"))) throw new AssertionError("marker missing");
        if(!"false".equals(properties.getProperty("spyglass.forceLineLayout"))) throw new AssertionError("older helper not updated");
        TelescopeSettings.setBoolean("spyglass.forceLineLayout",true);
        if(!TelescopeSettings.booleanValue("spyglass.forceLineLayout")) throw new AssertionError("option can't be reenabled");
        System.out.println("PASS: migration written once and original user settings preserved");
    }
}
