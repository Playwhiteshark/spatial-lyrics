package dev.lyricstelescope;

import org.junit.jupiter.api.Test;
import java.io.IOException;
import static org.junit.jupiter.api.Assertions.*;

class ComplementaryShaderPatchTest {
    private static final String SHADER = """
            /////////////////////////////////////
            // Complementary Shaders by EminGT //
            /////////////////////////////////////
            #ifdef FRAGMENT_SHADER
            in vec2 lmCoord;
            void main() {
              vec4 color = vec4(1.0);
              DoLighting(color, shadowMult, playerPos,
                         viewPos, length, normal, normal, dither,
                         worldNormal, lmCoord, true, false, true,
                         false, 0, 0.0, 1.0, 0.0);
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
    @Test void wrapsOnlyLightingPreservingFogAndWorldPass() throws Exception {
        String patched = ComplementaryShaderPatch.patchProgram(SHADER, "gbuffers_entities.glsl");
        assertTrue(patched.startsWith(ComplementaryShaderPatch.HEADER));
        assertTrue(patched.contains("flat in float spatialLyricsUnlit;"));
        assertTrue(patched.contains("flat out float spatialLyricsUnlit;"));
        assertTrue(patched.contains("gl_MultiTexCoord1.x > 240.5"));
        assertTrue(patched.contains("if (spatialLyricsUnlit < 0.5) {"));
        assertTrue(patched.contains("DoLighting(color"));
        assertTrue(patched.contains("DoFog(color);"));
        assertFalse(patched.contains("\\nflat in float"), "GLSL must contain real line breaks");
    }
    @Test void refusesUnknownVersionsAndDoublePatch() throws Exception {
        assertThrows(IOException.class,
            () -> ComplementaryShaderPatch.patchProgram("void main() {}", "unknown"));
        assertThrows(IOException.class,
            () -> ComplementaryShaderPatch.patchProgram(
                ComplementaryShaderPatch.patchProgram(SHADER, "entity"), "entity"));
        String changed = SHADER.replace("DoLighting", "DifferentLighting");
        assertThrows(IOException.class,
            () -> ComplementaryShaderPatch.patchProgram(changed, "entity"));
    }
}
