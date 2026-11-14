"""Synthetic fixtures: ensure the pack-copy generator is tightly scoped and reversible.

Fixtures are intentionally original compositions, NOT Complementary shader source.
"""
import tempfile
import unittest
import zipfile
from pathlib import Path
from scripts.make_complementary_lyrics_unlit import (
    TARGETS, PatchError, patch_glsl, patch_zip
)

FIXTURE = """// synthetic, not a copied shader file
#ifdef FRAGMENT_SHADER
in vec2 lmCoord;
void main() {
    vec4 color = vec4(1.0);
    DoLighting(color, shadowMult, p, v,
               len, geoNormal, normal, dither,
               world, lightMap, true, false, true,
               false, 0, 0.0, 1.0, 0.0);
    PreserveFogAndDepth(color);
}
#endif
#ifdef VERTEX_SHADER
out vec2 lmCoord;
void main() {
    lmCoord  = GetLightMapCoordinates();
}
#endif
"""


class GeneratorTests(unittest.TestCase):
    def test_only_wraps_lighting_and_leaves_fog(self):
        value = patch_glsl(FIXTURE, filename="gbuffers_textured.glsl")
        self.assertIn("gl_MultiTexCoord1.x > 240.5", value)
        self.assertIn("gl_MultiTexCoord1.y > 240.5", value)
        self.assertIn("if (spatialLyricsUnlit < 0.5) {", value)
        self.assertEqual(value.count("DoLighting("), 1)
        self.assertIn("PreserveFogAndDepth(color);", value)
        self.assertEqual(value.count("flat in float spatialLyricsUnlit;"), 1)
        self.assertEqual(value.count("flat out float spatialLyricsUnlit;"), 1)

    def test_refuses_unknown_or_already_patched_program(self):
        with self.assertRaises(PatchError):
            patch_glsl("void main() {}", filename="test")
        with self.assertRaises(PatchError):
            patch_glsl(patch_glsl(FIXTURE, filename="test"), filename="test")

    def test_original_zip_untouched_and_only_three_programs_differ(self):
        with tempfile.TemporaryDirectory() as directory:
            root = Path(directory)
            original = root / "Complementary.zip"
            candidate = root / "Complementary-SpatialLyricsUnlit.zip"
            names = ["shaders/program/" + n for n in TARGETS]
            with zipfile.ZipFile(original, "w") as z:
                for name in names:
                    z.writestr(name, FIXTURE)
                z.writestr("shaders/program/final.glsl", "underwater waves remain untouched")
                z.writestr("shaders/shaders.properties", "shadows=on")
            original_bytes = original.read_bytes()
            patched = patch_zip(original, candidate)
            self.assertEqual(len(patched), 3)
            self.assertEqual(original.read_bytes(), original_bytes)
            with zipfile.ZipFile(candidate) as z:
                self.assertEqual(z.read("shaders/program/final.glsl"),
                                 b"underwater waves remain untouched")
                self.assertEqual(z.read("shaders/shaders.properties"), b"shadows=on")
                for name in names:
                    self.assertIn(b"spatialLyricsUnlit", z.read(name))
            with self.assertRaises(PatchError):
                patch_zip(original, candidate)
            with self.assertRaises(PatchError):
                patch_zip(original, original)


if __name__ == "__main__":
    unittest.main()
