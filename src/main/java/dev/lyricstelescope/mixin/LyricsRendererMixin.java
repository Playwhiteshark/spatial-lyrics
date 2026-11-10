package dev.lyricstelescope.mixin;

import com.mojang.blaze3d.vertex.PoseStack;
import com.showthelyrics.config.LyricsConfig;
import com.showthelyrics.render.Lyrics3DRenderer.CameraView;
import dev.lyricstelescope.TelescopeLineGate;
import dev.lyricstelescope.TelescopeLogic;
import net.minecraft.world.phys.Vec3;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/**
 * Source-owned v0.1.7 renderer integration. Previously these hooks survived
 * only as patched bytecode in legacy-0.1.0.jar. The cave/depth/layout
 * experiments were inactive and are no longer injected.
 */
@Mixin(targets = "com.showthelyrics.render.Lyrics3DRenderer", remap = false)
public abstract class LyricsRendererMixin {
    @Shadow(remap = false) private static Vec3 worldAnchor;
    @Shadow(remap = false) private static float anchorScale;
    // Verified against upstream Show the Lyrics 2.0.2 bytecode.
    @Shadow(remap = false) private static double anchorConfiguredDistance;
    @Shadow(remap = false) private static double anchorPlacedDistance;

    private static Vec3 spatial$previousAnchor;
    private static float spatial$previousScale;
    private static boolean spatial$applied;

    @Inject(method = "placeAnchor", at = @At("TAIL"), remap = false)
    private static void spatial$newLyric(CameraView view, LyricsConfig config,
                                         double distance, CallbackInfo ci) {
        TelescopeLineGate.newLine();
    }

    @Inject(method = "pushAnchor", at = @At("HEAD"), remap = false)
    private static void spatial$beforePush(PoseStack matrices, CameraView view,
                                           LyricsConfig config, CallbackInfo ci) {
        spatial$applied = false;
        TelescopeLogic.SpyglassResult transformed = TelescopeLineGate.spyglass(
                view.pos(), view.orientation(), worldAnchor, anchorScale,
                anchorConfiguredDistance, anchorPlacedDistance);
        if (transformed == null) return;
        spatial$previousAnchor = worldAnchor;
        spatial$previousScale = anchorScale;
        spatial$applied = true;
        worldAnchor = transformed.proxy();
        anchorScale = transformed.scale();
    }

    @Inject(method = "pushAnchor", at = @At("RETURN"), remap = false)
    private static void spatial$afterPush(PoseStack matrices, CameraView view,
                                          LyricsConfig config, CallbackInfo ci) {
        if (!spatial$applied) return;
        worldAnchor = spatial$previousAnchor;
        anchorScale = spatial$previousScale;
        spatial$applied = false;
    }
}
