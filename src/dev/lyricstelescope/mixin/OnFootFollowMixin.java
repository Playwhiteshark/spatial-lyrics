package dev.lyricstelescope.mixin;

import dev.lyricstelescope.OnFootFollow;
import dev.lyricstelescope.TelescopeLineGate;
import dev.lyricstelescope.TelescopeSettings;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

/** Adjust only the upstream speed gate; it still owns all movement and rendering. */
@Mixin(targets = "com.showthelyrics.render.Lyrics3DRenderer", remap = false)
public abstract class OnFootFollowMixin {
    @Shadow(remap = false)
    private static double horizontalSpeed() { throw new AssertionError("Mixin shadow was not transformed"); }

    @Inject(method = "followStrength()D", at = @At("RETURN"), cancellable = true, remap = false)
    private static void telescope$gentleOnFoot(CallbackInfoReturnable<Double> cir) {
        boolean follow = TelescopeSettings.booleanValue("follow.onFoot.enabled");
        boolean freeze = TelescopeSettings.booleanValue("follow.spyglass.stationary");
        if (!follow && !freeze) return;
        double value = OnFootFollow.strength(cir.getReturnValue(), horizontalSpeed(),
                follow, TelescopeSettings.numberValue("follow.onFoot.sprintStrengthPercent"),
                TelescopeLineGate.isTelescopeLine(), freeze);
        if (value != cir.getReturnValue()) cir.setReturnValue(value);
    }
}
