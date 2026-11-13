package dev.lyricstelescope.mixin;

import dev.lyricstelescope.MotionTelemetry;
import net.minecraft.client.renderer.GameRenderer;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(GameRenderer.class)
public abstract class MotionFrameMixin {
    @Inject(method = "getFov", at = @At("RETURN"), require = 0)
    private void spatial$recordActualFov(CallbackInfoReturnable<Double> result) {
        MotionTelemetry.recordEffectiveFov(result.getReturnValue());
    }

    @Inject(method = "render", at = @At("TAIL"), require = 0)
    private void spatial$recordCameraFrame(CallbackInfo ci) {
        MotionTelemetry.onFrame();
    }
}
