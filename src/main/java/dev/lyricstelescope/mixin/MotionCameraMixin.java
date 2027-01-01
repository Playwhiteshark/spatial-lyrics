package dev.lyricstelescope.mixin;

import dev.lyricstelescope.MotionTelemetry;
import net.minecraft.client.Camera;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(Camera.class)
public abstract class MotionCameraMixin {
    @Inject(method = "getFov", at = @At("RETURN"), require = 0)
    private void spatial$recordActualFov(CallbackInfoReturnable<Float> result) {
        MotionTelemetry.recordEffectiveFov(result.getReturnValue());
    }
}
