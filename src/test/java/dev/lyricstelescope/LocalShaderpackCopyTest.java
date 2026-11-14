package dev.lyricstelescope;

import org.junit.jupiter.api.Test;
import java.nio.file.Path;
import java.nio.file.Files;
import java.nio.charset.StandardCharsets;
import java.util.zip.ZipFile;
import java.util.zip.ZipOutputStream;
import java.util.zip.ZipEntry;
import static org.junit.jupiter.api.Assertions.*;

class LocalShaderpackCopyTest {
    private static final String SHADER = """
        /////////////////////////////////////
        // Complementary Shaders by EminGT //
        /////////////////////////////////////
        #ifdef FRAGMENT_SHADER
        in vec2 lmCoord;
        void main() {
            vec4 color = texture2D(tex, texCoord) * glColor;
            DoLighting(color, shadowMult, playerPos, viewPos, length,
                    geoNormal, normal, dither, worldGeoNormal,
                    lmCoord, true, false, true, false, 0, 0.0, 1.0, 0.0);
            DoFog(color);
        }
        #endif
        #ifdef VERTEX_SHADER
        out vec2 lmCoord;
        void main() {
            lmCoord  = GetLightMapCoordinates();
        }
        #endif
        """;

    @Test void writesOnlyASeparateCompatibleCopyAndPreservesSceneAndOriginal() throws Exception {
        Path dir=Files.createTempDirectory("spatial-lyrics-synthetic-zip");
        try {
            Path original=dir.resolve("original.zip");
            Path generated=dir.resolve("new.zip");
            try (ZipOutputStream out=new ZipOutputStream(Files.newOutputStream(original))) {
                for (String name: LocalShaderpackCopy.PROGRAMS) {
                    out.putNextEntry(new ZipEntry("shaders/program/"+name));
                    out.write(SHADER.getBytes(StandardCharsets.UTF_8));
                    out.closeEntry();
                }
                out.putNextEntry(new ZipEntry("shaders/program/final.glsl"));
                out.write("underwater warp stays unchanged".getBytes(StandardCharsets.UTF_8));
                out.closeEntry();
                out.putNextEntry(new ZipEntry("shaders/world0/gbuffers_entities_translucent.fsh"));
                out.write("#include \"/program/gbuffers_entities.glsl\"".getBytes(StandardCharsets.UTF_8));
                out.closeEntry();
            }
            byte[] originalBytes=Files.readAllBytes(original);
            LocalShaderpackCopy.generate(original,generated);
            assertArrayEquals(originalBytes,Files.readAllBytes(original));
            assertTrue(LocalShaderpackCopy.isValidGenerated(generated));
            assertFalse(LocalShaderpackCopy.isValidGenerated(original));
            try (ZipFile zip=new ZipFile(generated.toFile())) {
                assertEquals("underwater warp stays unchanged",new String(zip.getInputStream(
                    zip.getEntry("shaders/program/final.glsl")).readAllBytes(),StandardCharsets.UTF_8));
                assertEquals("#include \"/program/gbuffers_entities.glsl\"",new String(zip.getInputStream(
                    zip.getEntry("shaders/world0/gbuffers_entities_translucent.fsh")).readAllBytes(),StandardCharsets.UTF_8));
                for (String name: LocalShaderpackCopy.PROGRAMS) {
                    String text=new String(zip.getInputStream(zip.getEntry(
                        "shaders/program/"+name)).readAllBytes(),StandardCharsets.UTF_8);
                    assertTrue(text.startsWith(ComplementaryShaderPatch.HEADER));
                    assertTrue(text.contains("if (spatialLyricsUnlit < 0.5)"));
                    assertTrue(text.contains("DoFog(color);"));
                }
            }
        } finally {
            try (var paths=Files.list(dir)) {
                paths.forEach(path -> {try {Files.deleteIfExists(path);} catch(Exception e) {throw new RuntimeException(e);}});
            }
            Files.deleteIfExists(dir);
        }
    }

    @Test void missingProgramFailsClosed() throws Exception {
        Path dir=Files.createTempDirectory("spatial-lyrics-missing");
        try {
            Path original=dir.resolve("original.zip"), output=dir.resolve("new.zip");
            try (ZipOutputStream out=new ZipOutputStream(Files.newOutputStream(original))) {
                out.putNextEntry(new ZipEntry("shaders/program/gbuffers_entities.glsl"));
                out.write(SHADER.getBytes(StandardCharsets.UTF_8));
                out.closeEntry();
            }
            assertThrows(java.io.IOException.class,() -> LocalShaderpackCopy.generate(original,output));
            assertFalse(Files.exists(output));
        } finally {
            Files.deleteIfExists(dir.resolve("original.zip"));
            Files.deleteIfExists(dir.resolve("new.zip"));
            Files.deleteIfExists(dir);
        }
    }
}
