package dev.lyricstelescope.mixin;

import dev.lyricstelescope.MotionTelemetry;
import net.minecraft.client.Minecraft;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(Minecraft.class)
public abstract class MotionTickMixin {
    @Inject(method = "tick", at = @At("TAIL"), require = 0)
    private void spatial$recordPhysicsTick(CallbackInfo ci) {
        MotionTelemetry.onTick();
    }
}
