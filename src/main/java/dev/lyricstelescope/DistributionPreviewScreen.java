package dev.lyricstelescope;

import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.network.chat.Component;

/**
 * Read-only screen plotting the SAME SpyglassPlacement.choose() candidates
 * used by in-world lyrics. A diagnostic angular map, NOT a fake 3D renderer:
 * camera FOV, lens crop, collisions and actual text width are intentionally
 * NOT included. Compare with the existing in-world Test Lab to isolate those.
 */
public final class DistributionPreviewScreen extends Screen {
    private final Screen previous;
    private final double variety;
    private final long nextIndex;
    private boolean showLabels = true;

    private DistributionPreviewScreen(Screen previous) {
        super(Component.literal("Spatial Lyrics - distribution preview"));
        this.previous = previous;
        this.variety = TelescopeSettings.numberValue("spyglass.positionVarietyPercent");
        this.nextIndex = TelescopeLineGate.nextScopedLyricIndex();
    }

    public static void open() {
        Minecraft minecraft = Minecraft.getInstance();
        minecraft.gui.setScreen(new DistributionPreviewScreen(minecraft.gui.screen()));
    }

    @Override
    protected void init() {
        this.addRenderableWidget(Button.builder(Component.literal("Toggle sample labels"),
                button -> showLabels = !showLabels)
                .bounds(this.width / 2 - 176, this.height - 26, 168, 20).build());
        this.addRenderableWidget(Button.builder(Component.literal("Back to settings"),
                button -> onClose()).bounds(this.width / 2 + 8, this.height - 26, 168, 20).build());
    }

    @Override
    public void onClose() {
        this.minecraft.gui.setScreen(this.previous);
    }

    @Override
    public void extractRenderState(GuiGraphicsExtractor graphics, int mouseX, int mouseY, float delta) {
        super.extractRenderState(graphics, mouseX, mouseY, delta);
        int cx = this.width / 2;
        int cy = (this.height - 14) / 2;
        int radius = Math.max(12, Math.min((this.width - 84) / 2, (this.height - 123) / 2));
        graphics.centeredText(this.font, this.title, cx, 10, 0xFFFFFFFF);
        graphics.centeredText(this.font,
                "Generated lyric CENTRES, camera-angle map, variety " + Math.round(variety) + "%",
                cx, 23, 0xFFB8DFEE);

        // The ring is the 100% angular envelope, NOT the Minecraft spyglass
        // overlay edge. Angle-to-screen projection depends on the actual FOV.
        for (int angle = 0; angle < 360; angle += 3) {
            double radians = Math.toRadians(angle);
            int px = cx + (int) Math.round(radius * Math.cos(radians));
            int py = cy + (int) Math.round(radius * Math.sin(radians));
            graphics.fill(px, py, px + 2, py + 2, 0xFF4C6677);
        }
        graphics.fill(cx - radius, cy, cx + radius, cy + 1, 0x665D8693);
        graphics.fill(cx, cy - radius, cx + 1, cy + radius, 0x665D8693);

        // Iterate exactly the next 64 generated positions. The first eight
        // predict the NEXT scoped lyrics, not an arbitrary fixed sequence.
        for (int i = 0; i < SpyglassPlacement.PREVIEW_SAMPLES; i++) {
            SpyglassPlacement.Offset offset = SpyglassPlacement.choose(nextIndex + i, variety);
            int x = cx + (int) Math.round(offset.yawDegrees()
                    / SpyglassPlacement.MAX_ANGLE_DEGREES * radius);
            int y = cy - (int) Math.round(offset.pitchDegrees()
                    / SpyglassPlacement.MAX_ANGLE_DEGREES * radius);
            boolean firstCycle = i < 8;
            int size = firstCycle ? 3 : 2;
            int color = firstCycle ? 0xFFFFD166 : 0xFF65BDE4;
            graphics.fill(x - size, y - size, x + size + 1, y + size + 1, color);
            if (firstCycle) {
                String sample = showLabels ? String.format("Test %02d", i + 1)
                        : String.valueOf(i + 1);
                graphics.text(this.font, sample, x + 5, y - 9, 0xFFFFFFFF, true);
            }
        }
        graphics.centeredText(this.font,
                "Gold 1-8: next eight scoped lyrics | Blue: remaining 56 generated centres",
                cx, this.height - 70, 0xFFEAEAEA);
        graphics.centeredText(this.font,
                "Circle = +/-" + SpyglassPlacement.MAX_ANGLE_DEGREES
                + " degrees at 100%, NOT the actual spyglass border",
                cx, this.height - 56, 0xFFB8C8CF);
        graphics.centeredText(this.font,
                "Labels are approximations; compare with real Test Lab for FOV and text extent.",
                cx, this.height - 42, 0xFFB8C8CF);
    }
}
