package dev.lyricstelescope.mixin;

import dev.lyricstelescope.MotionTelemetry;
import net.minecraft.client.renderer.GameRenderer;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(GameRenderer.class)
public abstract class MotionFrameMixin {
    @Inject(method = "render", at = @At("TAIL"), require = 0)
    private void spatial$recordCameraFrame(CallbackInfo ci) {
        MotionTelemetry.onFrame();
    }
}
