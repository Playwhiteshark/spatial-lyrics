package dev.lyricstelescope;

import java.util.Properties;
import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;

/** Ensure new long sky distance is applied only to the old 192-block default. */
public final class FlightSettingsMigrationTest {
    @Test void legacyDefaultAndOldHybridSettingsUpgradeTogether() {
        Properties p = new Properties();
        p.setProperty(FlightSettingsMigration.SKY_KEY,"192.0");
        p.setProperty(FlightSettingsMigration.MODE_KEY,"HYBRID");
        p.setProperty("spyglass.apparentDistanceBlocks","102.0");
        p.setProperty("spyglass.positionVarietyPercent","70.0");
        assertTrue(FlightSettingsMigration.upgrade(p));
        assertEquals("384.0",p.getProperty(FlightSettingsMigration.SKY_KEY));
        assertEquals("AUTO",p.getProperty(FlightSettingsMigration.MODE_KEY));
        assertEquals("102.0",p.getProperty("spyglass.apparentDistanceBlocks"));
        assertEquals("70.0",p.getProperty("spyglass.positionVarietyPercent"));
        assertEquals("true",p.getProperty(FlightSettingsMigration.SKY_UPGRADE_MARKER));
        assertFalse(FlightSettingsMigration.upgrade(p),"Migration must be one-shot");
    }

    @Test void customDistanceIsNeverOverwritten() {
        Properties p = new Properties();
        p.setProperty(FlightSettingsMigration.SKY_KEY,"512.0");
        p.setProperty(FlightSettingsMigration.MODE_KEY,"STRONG");
        FlightSettingsMigration.upgrade(p);
        assertEquals("512.0",p.getProperty(FlightSettingsMigration.SKY_KEY));
        assertEquals("STRONG",p.getProperty(FlightSettingsMigration.MODE_KEY));
    }

    @Test void laterUserSelected192Remains192() {
        Properties p = new Properties();
        p.setProperty(FlightSettingsMigration.SKY_KEY,"192.0");
        p.setProperty(FlightSettingsMigration.SKY_UPGRADE_MARKER,"true");
        assertFalse(FlightSettingsMigration.upgrade(p));
        assertEquals("192.0",p.getProperty(FlightSettingsMigration.SKY_KEY));
    }

    @Test void missingDistanceUsesNewDefaultInsteadOfInventingUserValue() {
        Properties p = new Properties();
        assertTrue(FlightSettingsMigration.upgrade(p));
        assertNull(p.getProperty(FlightSettingsMigration.SKY_KEY));
        assertEquals("true",p.getProperty(FlightSettingsMigration.SKY_UPGRADE_MARKER));
        assertFalse(FlightSettingsMigration.upgrade(p));
    }
}
