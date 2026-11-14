package dev.lyricstelescope.mixin;

import com.mojang.blaze3d.vertex.PoseStack;
import com.showthelyrics.config.LyricsConfig;
import com.showthelyrics.render.Lyrics3DRenderer.CameraView;
import dev.lyricstelescope.TelescopeLineGate;
import dev.lyricstelescope.TelescopeLogic;
import dev.lyricstelescope.TelescopeSettings;
import dev.lyricstelescope.NormalMovementFollow;
import dev.lyricstelescope.LyricLighting;
import net.minecraft.client.Minecraft;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.world.phys.Vec3;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.ModifyArg;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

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
    // Verified original Show the Lyrics 2.0.2 private static method.
    @Shadow(remap = false) private static double horizontalSpeed() {
        throw new AssertionError("Mixin shadow not transformed");
    }

    private static Vec3 spatial$previousAnchor;
    private static float spatial$previousScale;
    private static boolean spatial$applied;

    /**
     * Only for normal unscoped on-foot movement. In particular, never alter
     * either scoped or unscoped elytra, riding or the original other modes.
     */
    private static boolean spatial$onFootFollowActive() {
        if (!TelescopeSettings.booleanValue("normal.earlyFollowEnabled")) return false;
        LocalPlayer player = Minecraft.getInstance().player;
        return player != null && !player.isScoping()
                && !player.isFallFlying() && !player.isPassenger();
    }

    /**
     * Original renderer moves worldAnchor once by the real camera delta:
     *   min(1, anchorFollow3D) * followStrength().
     * On foot only, the intensity slider controls 0–100% OF THE ORIGINAL
     * anchorFollow3D maximum, not an override. Thus a master setting of
     * 80% caps all on-foot follow at 80% even with intensity set to 100%.
     * It is NOT a second anchor controller or a text placement replacement.
     */
    @Inject(method = "followStrength", at = @At("RETURN"),
            cancellable = true, remap = false)
    private static void spatial$onFootFollowStrength(CallbackInfoReturnable<Double> result) {
        if (!spatial$onFootFollowActive()) return;
        double strength = NormalMovementFollow.effectiveFollow(
                horizontalSpeed(),
                TelescopeSettings.numberValue("normal.followStartSpeed"),
                TelescopeSettings.numberValue("normal.followIntensityPercent"));
        result.setReturnValue(strength);
    }

    /**
     * The original renderer already sends fullbright (15728880) for all
     * text. Only after the user selects a *separate compatible Complementary
     * pack* do we tag the original text's lightmap UV2 with an otherwise
     * out-of-range value. The patched pack detects this raw vertex attribute
     * BEFORE its lightmap normalization clamps it to 1, and skips DoLighting
     * for those glyph fragments only. Other blocks, particles, entities and
     * other mods' text remain in the original lighting path.
     *
     * No extra glyph render, depth mode change, alpha change, camera movement,
     * timeline change, shaderpack modifications or HUD overlay.
     *
     * If another shaderpack or vanilla is selected, the user MUST leave the
     * toggle OFF, or unusual UV2 may cause a rendering artifact.
     */
    @ModifyArg(method = "lambda$render$0",
            at = @At(value = "INVOKE",
                    target = "Lnet/minecraft/client/renderer/OrderedSubmitNodeCollector;submitText(Lcom/mojang/blaze3d/vertex/PoseStack;FFLnet/minecraft/util/FormattedCharSequence;ZLnet/minecraft/client/gui/Font$DisplayMode;IIII)V",
                    remap = false),
            index = 6, require = 0, remap = false)
    private static int spatial$markLyricVertices(int packedLight) {
        return LyricLighting.mark(packedLight, TelescopeSettings.booleanValue("lighting.complementaryUnlitEnabled"));
    }

    @Inject(method = "placeAnchor", at = @At("TAIL"), remap = false)
    private static void spatial$newLyric(CameraView view, LyricsConfig config,
                                         double distance, CallbackInfo ci) {
        TelescopeLineGate.newLine();
        dev.lyricstelescope.MotionTelemetry.onLyricAnchor(worldAnchor);
        dev.lyricstelescope.PlacementTelemetry.newLine(
                view.pos(), view.orientation(), worldAnchor);
    }

    @Inject(method = "pushAnchor", at = @At("HEAD"), remap = false)
    private static void spatial$beforePush(PoseStack matrices, CameraView view,
                                           LyricsConfig config, CallbackInfo ci) {
        spatial$applied = false;
        TelescopeLogic.SpyglassResult transformed = TelescopeLineGate.spyglass(
                view.pos(), view.orientation(), worldAnchor, anchorScale,
                anchorConfiguredDistance, anchorPlacedDistance);
        if (transformed == null) {
            dev.lyricstelescope.PlacementTelemetry.observe(
                    view.pos(), view.orientation(), worldAnchor, worldAnchor.add(0, 0.5, 0),
                    null, anchorScale, false, config);
            return;
        }
        spatial$previousAnchor = worldAnchor;
        spatial$previousScale = anchorScale;
        spatial$applied = true;
        worldAnchor = transformed.proxy();
        anchorScale = transformed.scale();
        dev.lyricstelescope.PlacementTelemetry.observe(
                view.pos(), view.orientation(), spatial$previousAnchor, worldAnchor.add(0, 0.5, 0),
                TelescopeLogic.physicalAnchorForTelemetry(), anchorScale, true, config);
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
