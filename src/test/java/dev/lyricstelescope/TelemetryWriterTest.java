package dev.lyricstelescope;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;
import java.nio.file.Files;
import java.nio.file.Path;

import static org.junit.jupiter.api.Assertions.*;

class TelemetryWriterTest {
    @TempDir Path temp;

    @Test void writesCsvDirectlyToThreeFilesAndDrainsOnStop() throws Exception {
        TelemetryWriter recorder = TelemetryWriter.start(temp);
        recorder.writeMetadata("{\"schema_version\":2,\"initial_gamemode\":\"creative\"}");
        recorder.append(TelemetryWriter.Stream.SAMPLES, "100,1,frame,0");
        recorder.append(TelemetryWriter.Stream.CONTEXT, "200,2,0");
        recorder.append(TelemetryWriter.Stream.EVENTS, "300,3,0,scope,enter");
        recorder.append(TelemetryWriter.Stream.MOUSE, "350,4,move,4.2,-2.1,1,NaN,NaN,NaN");
        recorder.append(TelemetryWriter.Stream.MOUSE, "390,5,button,NaN,NaN,1,1,1,0");
        recorder.append(TelemetryWriter.Stream.PLACEMENTS, "400,6,1,1,shadow_0,1,2,3,-18,0,hypothetical_unrendered");
        recorder.append(TelemetryWriter.Stream.VISIBILITY, "450,7,1,1,actual_rendered,400,1,2,3,0,0,0,0,3,3,1,1,1,1,0,1,unknown,clear,none,3");
        recorder.append(TelemetryWriter.Stream.LYRICS, "500,8,1,1,100,500,450,next_line,2,1,1,100,50,10");
        recorder.close();
        assertTrue(recorder.awaitClose(3000), "Writer must drain and close");
        assertTrue(Files.readString(recorder.directory().resolve("metadata.json")).contains("\"initial_gamemode\":\"creative\""));
        assertTrue(Files.readString(recorder.directory().resolve("samples.csv")).contains("100,1,frame,0"));
        assertTrue(Files.readString(recorder.directory().resolve("context.csv")).contains("200,2,0"));
        assertTrue(Files.readString(recorder.directory().resolve("events.csv")).contains("300,3,0,scope,enter"));
        assertTrue(Files.readString(recorder.directory().resolve("mouse.csv")).contains("350,4,move,4.2,-2.1,1"));
        assertTrue(Files.readString(recorder.directory().resolve("placements.csv")).contains("shadow_0"));
        assertTrue(Files.readString(recorder.directory().resolve("visibility.csv")).contains("actual_rendered"));
        assertTrue(Files.readString(recorder.directory().resolve("lyrics.csv")).contains("next_line"));
        assertEquals(0, recorder.dropped());
        assertTrue(recorder.bytesWritten() > 0);
        assertTrue(recorder.error().isEmpty());
    }

    @Test void recordingIsLocalAndCreatesUniqueSessionDirectory() throws Exception {
        TelemetryWriter first = TelemetryWriter.start(temp);
        first.close();
        assertTrue(first.awaitClose(3000));
        TelemetryWriter second = TelemetryWriter.start(temp);
        second.close();
        assertTrue(second.awaitClose(3000));
        assertNotEquals(first.directory(), second.directory());
    }
}
