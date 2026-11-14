package dev.lyricstelescope;

import java.io.IOException;
import java.io.InputStream;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.HashMap;
import java.util.Map;
import java.util.zip.ZipEntry;
import java.util.zip.ZipFile;
import java.util.zip.ZipOutputStream;

/** Pure, testable local ZIP copy operation; never mutates original shaderpack.
 * No third-party shaderpack source or other assets are distributed with the mod.
 */
public final class LocalShaderpackCopy {
    public static final String[] PROGRAMS = {
            "gbuffers_textured.glsl", "gbuffers_entities.glsl", "gbuffers_block.glsl"
    };
    public static final String HEADER = ComplementaryShaderPatch.HEADER;
    private static final int MAX_ENTRIES = 16000;
    private static final long MAX_TOTAL_BYTES = 512L * 1024 * 1024;
    private static final long MAX_ENTRY_BYTES = 32L * 1024 * 1024;

    private LocalShaderpackCopy() {}

    public static void generate(Path source, Path target) throws IOException {
        try (ZipFile zip = new ZipFile(source.toFile())) {
            Map<String, String> selected = new HashMap<>();
            var entries = java.util.Collections.list(zip.entries());
            if (entries.size() > MAX_ENTRIES) throw new IOException("Shaderpack has too many files");
            long total = 0;
            for (ZipEntry entry : entries) {
                if (entry.isDirectory()) continue;
                long size = entry.getSize();
                if (size < 0 || size > MAX_ENTRY_BYTES)
                    throw new IOException("Unexpected ZIP entry size: " + entry.getName());
                total += size;
                if (total > MAX_TOTAL_BYTES)
                    throw new IOException("Uncompressed shaderpack exceeds safe size limit");
                for (String name : PROGRAMS) {
                    if (entry.getName().endsWith("shaders/program/" + name)) {
                        if (selected.putIfAbsent(name, entry.getName()) != null)
                            throw new IOException("Ambiguous shader program in ZIP: " + name);
                    }
                }
            }
            if (selected.size() != PROGRAMS.length)
                throw new IOException("Complementary program layout unsupported");
            Map<String, byte[]> patches = new HashMap<>();
            for (String program : PROGRAMS) {
                ZipEntry sourceEntry = zip.getEntry(selected.get(program));
                String input = new String(readBounded(zip, sourceEntry), StandardCharsets.UTF_8);
                patches.put(selected.get(program),
                        ComplementaryShaderPatch.patchProgram(input, program).getBytes(StandardCharsets.UTF_8));
            }

            try (ZipOutputStream out = new ZipOutputStream(Files.newOutputStream(target))) {
                for (ZipEntry entry : entries) {
                    ZipEntry copied = new ZipEntry(entry.getName());
                    if (entry.getTime() >= 0) copied.setTime(entry.getTime());
                    out.putNextEntry(copied);
                    if (!entry.isDirectory()) {
                        byte[] replacement = patches.get(entry.getName());
                        if (replacement != null) {
                            out.write(replacement);
                        } else {
                            try (InputStream in = zip.getInputStream(entry)) {
                                in.transferTo(out);
                            }
                        }
                    }
                    out.closeEntry();
                }
            }
        }
        if (!isValidGenerated(target))
            throw new IOException("Generated pack did not pass self-validation");
    }

    private static byte[] readBounded(ZipFile zip, ZipEntry entry) throws IOException {
        try (InputStream in = zip.getInputStream(entry);
             java.io.ByteArrayOutputStream out = new java.io.ByteArrayOutputStream()) {
            byte[] b = new byte[8192];
            int n;
            while ((n = in.read(b)) != -1) {
                if (out.size() + n > MAX_ENTRY_BYTES)
                    throw new IOException("Shader program too large");
                out.write(b, 0, n);
            }
            return out.toByteArray();
        }
    }

    public static boolean isValidGenerated(Path zipPath) {
        if (!Files.isRegularFile(zipPath) || Files.isSymbolicLink(zipPath)) return false;
        try (ZipFile zip = new ZipFile(zipPath.toFile())) {
            for (String name : PROGRAMS) {
                var matched = java.util.Collections.list(zip.entries()).stream()
                        .filter(e -> e.getName().endsWith("shaders/program/" + name)).toList();
                if (matched.size() != 1) return false;
                String text = new String(readBounded(zip, matched.getFirst()), StandardCharsets.UTF_8);
                if (!text.startsWith(HEADER)
                        || !text.contains("if (spatialLyricsUnlit < 0.5)"))
                    return false;
            }
            return true;
        } catch (IOException failure) {
            return false;
        }
    }


}
