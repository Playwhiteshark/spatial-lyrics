package dev.lyricstelescope;

import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;
import java.io.IOException;
import java.nio.file.*;

class ShaderOptionSyncTest {
    @Test void settingsFollowCurrentModeAndOriginalChangesCannotBeOverwrittenSilently()throws Exception{
        Path dir=Files.createTempDirectory("spatial-lyrics-options-test");
        try{
            Path original=dir.resolve("Original.zip.txt"),managed=dir.resolve("SpatialLyrics-Unlit.zip.txt"),backup=dir.resolve("backups");
            Files.writeString(original,"SHADOW_QUALITY=3\nCLOUD_QUALITY=2\n");
            ShaderOptionSync.copy(original,managed,backup,null);
            assertEquals(Files.readString(original),Files.readString(managed));
            String baseline=ShaderOptionSync.fingerprint(original);
            Files.writeString(managed,"SHADOW_QUALITY=4\nCLOUD_QUALITY=2\n");
            ShaderOptionSync.copy(managed,original,backup,baseline);
            assertEquals(Files.readString(original),Files.readString(managed));
            assertTrue(Files.list(backup).findAny().isPresent());
            String later=ShaderOptionSync.fingerprint(original);
            Files.writeString(original,"CLOUD_QUALITY=0\n");
            Files.writeString(managed,"CLOUD_QUALITY=4\n");
            assertThrows(IOException.class,()->ShaderOptionSync.copy(managed,original,backup,later));
            assertEquals("CLOUD_QUALITY=0\n",Files.readString(original));
        }finally{
            try(var walk=Files.walk(dir)){walk.sorted(java.util.Comparator.reverseOrder()).forEach(p->{try{Files.deleteIfExists(p);}catch(IOException ex){throw new RuntimeException(ex);}});}
        }
    }
    @Test void missingOriginalSidecarResetsManagedSidecarAndKeepsBackup() throws Exception {
        Path dir=Files.createTempDirectory("spatial-lyrics-no-settings");
        try {
            Path original=dir.resolve("A.zip.txt"),managed=dir.resolve("B.zip.txt");
            Files.writeString(managed,"DISPLAY=unchanged\n");
            ShaderOptionSync.copy(original,managed,dir.resolve("backup"),null);
            assertFalse(Files.exists(managed), "missing options = Iris defaults");
            try (var stream=Files.list(dir.resolve("backup"))) {
                assertTrue(stream.findAny().isPresent(), "stale options backed up");
            }
            assertEquals("missing",ShaderOptionSync.fingerprint(original));
        } finally {
            try (var walk=Files.walk(dir)) {
                walk.sorted(java.util.Comparator.reverseOrder()).forEach(path -> {
                    try {Files.deleteIfExists(path);} catch(IOException e) {throw new RuntimeException(e);}
                });
            }
        }
    }
}
