package dev.lyricstelescope.mixin;

import dev.lyricstelescope.OnFootFollow;
import dev.lyricstelescope.TelescopeFollowRuntime;
import dev.lyricstelescope.TelescopeLineGate;
import dev.lyricstelescope.TelescopeSettings;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

/** Reuse upstream follow behaviour; temporarily remove its low-speed master gate. */
@Mixin(targets = "com.showthelyrics.render.Lyrics3DRenderer", remap = false)
public abstract class OnFootFollowMixin {
    @Shadow(remap = false)
    private static double horizontalSpeed() { throw new AssertionError("Mixin shadow not transformed"); }

    @Inject(method = "render", at = @At("HEAD"), remap = false)
    private static void telescope$enableIndependentRunningFollow(CallbackInfo ci) {
        TelescopeFollowRuntime.beginFrame(horizontalSpeed(), TelescopeLineGate.isFallFlying());
    }

    @Inject(method = "render", at = @At("RETURN"), remap = false)
    private static void telescope$restoreOriginalAnchorFollowing(CallbackInfo ci) {
        TelescopeFollowRuntime.endFrame();
    }

    @Inject(method = "followStrength()D", at = @At("RETURN"), cancellable = true, remap = false)
    private static void telescope$gentleOnFoot(CallbackInfoReturnable<Double> cir) {
        boolean follow = TelescopeSettings.booleanValue("follow.onFoot.enabled");
        boolean freeze = TelescopeSettings.booleanValue("follow.spyglass.stationary");
        boolean elytra = TelescopeLineGate.isFallFlying();
        if (!follow && !freeze) return;
        double value = OnFootFollow.strength(cir.getReturnValue(), horizontalSpeed(),
                follow && !elytra,
                TelescopeSettings.numberValue("follow.onFoot.sprintStrengthPercent"),
                TelescopeLineGate.isTelescopeLine(),
                freeze && !(elytra && TelescopeSettings.booleanValue("follow.elytraAware")));
        if (value != cir.getReturnValue()) cir.setReturnValue(value);
    }
}
