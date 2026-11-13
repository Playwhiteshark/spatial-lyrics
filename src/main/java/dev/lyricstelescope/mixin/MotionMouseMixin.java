package dev.lyricstelescope.mixin;

import dev.lyricstelescope.MotionTelemetry;
import net.minecraft.client.MouseHandler;
import net.minecraft.client.input.MouseButtonInfo;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/** SDL3 relative motion and scrolling, independent of game-frame sampling.
 * Optional hooks so an unexpected external mod remap cannot break gameplay.
 */
@Mixin(MouseHandler.class)
public abstract class MotionMouseMixin {
    // No mandatory @Shadow lookup at Mixin application time. Completely inert
    // before the user explicitly starts a recording session.
    private boolean spatial$isGrabbed() {
        return ((MouseHandler) (Object) this).isMouseGrabbed();
    }

    @Inject(method = "onMove", at = @At("HEAD"), require = 0)
    private void spatial$captureRelativeMouse(long handle, double xpos, double ypos,
                                              double xrel, double yrel, CallbackInfo ci) {
        if (!MotionTelemetry.isRecording()) return;
        MotionTelemetry.mouseEvent("move", xrel, yrel, spatial$isGrabbed());
    }

    @Inject(method = "onButton", at = @At("HEAD"), require = 0)
    private void spatial$captureButton(long handle, MouseButtonInfo info, int action, CallbackInfo ci) {
        if (!MotionTelemetry.isRecording()) return;
        MotionTelemetry.mouseButtonEvent(info.button(), action, info.modifiers(), spatial$isGrabbed());
    }

    @Inject(method = "onScroll", at = @At("HEAD"), require = 0)
    private void spatial$captureWheel(long handle, double xoffset, double yoffset,
                                     CallbackInfo ci) {
        if (!MotionTelemetry.isRecording()) return;
        MotionTelemetry.mouseEvent("scroll", xoffset, yoffset, spatial$isGrabbed());
    }
}
