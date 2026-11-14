package dev.lyricstelescope;

import java.io.IOException;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

/**
 * Pure source transform of the user's OWN local Complementary shader copy.
 * Do not redistribute modified shaderpack content with this add-on.
 *
 * The tag branch skips shader-calculated shadows only for lyric pixels. All
 * normal world fragments still use upstream DoLighting; world depth, fog and
 * underwater final scene effects remain in their existing render passes.
 *
 * Actual UV2=248 transport through Iris/26.3 is pending gameplay validation.
 */
public final class ComplementaryShaderPatch {
    public static final String HEADER =
            "// Spatial Lyrics v0.1.22: tag-only lyric lighting bypass";
    private static final String VARIABLE = "spatialLyricsUnlit";
    private static final Pattern LIGHT_CALL = Pattern.compile(
            "(?m)^([ \\t]*)DoLighting\\([\\s\\S]*?\\);");

    private ComplementaryShaderPatch() {}

    public static String patchProgram(String input, String name) throws IOException {
        if (input.contains(HEADER)) throw new IOException(name + " already patched");
        if (!input.contains("Complementary Shaders by EminGT"))
            throw new IOException(name + " is not recognised Complementary shader source");
        if (count(input, "in vec2 lmCoord;") != 1
                || count(input, "out vec2 lmCoord;") != 1
                || count(input, "lmCoord  = GetLightMapCoordinates();") != 1)
            throw new IOException(name + " has changed vertex layout");
        Matcher m = LIGHT_CALL.matcher(input);
        if (!m.find()) throw new IOException(name + " has no original lighting call");
        String call = m.group(0);
        String prefix = m.group(1);
        if (m.find()) throw new IOException(name + " has more than one lighting call");

        String output = input.replace("in vec2 lmCoord;",
                "in vec2 lmCoord;\nflat in float " + VARIABLE + ";");
        output = output.replace("out vec2 lmCoord;",
                "out vec2 lmCoord;\nflat out float " + VARIABLE + ";");
        output = output.replace("lmCoord  = GetLightMapCoordinates();",
                "lmCoord  = GetLightMapCoordinates();\n    " + VARIABLE
                + " = gl_MultiTexCoord1.x > 240.5 && gl_MultiTexCoord1.y > 240.5 ? 1.0 : 0.0;");
        Matcher replacedCall = LIGHT_CALL.matcher(output);
        StringBuffer out = new StringBuffer();
        if (!replacedCall.find()) throw new IOException("Could not re-locate DoLighting");
        replacedCall.appendReplacement(out, Matcher.quoteReplacement(
                prefix + "if (" + VARIABLE + " < 0.5) {\n"
                + call + "\n" + prefix + "} // Spatial Lyrics: no shadows on tagged glyph"));
        replacedCall.appendTail(out);
        return HEADER + "\n" + out;
    }

    private static int count(String source, String search) {
        int pos = 0, result = 0;
        while ((pos = source.indexOf(search, pos)) >= 0) {
            ++result;
            pos += search.length();
        }
        return result;
    }
}
