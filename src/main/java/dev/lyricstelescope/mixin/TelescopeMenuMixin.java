package dev.lyricstelescope.mixin;

import java.util.List;
import dev.lyricstelescope.TelescopeMenu;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(targets = "com.showthelyrics.gui.MenuPages", remap = false)
public abstract class TelescopeMenuMixin {
    @Inject(method = "build(Ljava/lang/Runnable;)Ljava/util/List;", at = @At("RETURN"), remap = false)
    private static void telescope$addSettings(java.lang.Runnable callback, CallbackInfoReturnable<List<?>> cir) {
        TelescopeMenu.appendToPosition(cir.getReturnValue());
    }
}
