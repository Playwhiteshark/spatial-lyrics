package dev.lyricstelescope.mixin;

import dev.lyricstelescope.TelescopeCavePolicy;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/** Correct the original render() distance assignment before anchorScale is derived. */
@Mixin(targets = "com.showthelyrics.render.Lyrics3DRenderer", remap = false)
public abstract class CaveScaleMixin {
    @Shadow(remap = false) private static double anchorPlacedDistance;

    @Inject(method = "render", at = @At(value = "FIELD",
            target = "Lcom/showthelyrics/render/Lyrics3DRenderer;anchorPlacedDistance:D",
            opcode = 179, shift = At.Shift.AFTER), remap = false)
    private static void telescope$correctCaveScale(CallbackInfo ci) {
        anchorPlacedDistance = TelescopeCavePolicy.afterOriginalDistanceWrite(anchorPlacedDistance);
    }
}
