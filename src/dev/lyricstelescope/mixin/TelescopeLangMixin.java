package dev.lyricstelescope.mixin;

import dev.lyricstelescope.TelescopeTranslations;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(targets = "com.showthelyrics.i18n.Lang", remap = false)
public abstract class TelescopeLangMixin {
    @Inject(method = "tr(Ljava/lang/String;[Ljava/lang/Object;)Ljava/lang/String;", at = @At("HEAD"),
            cancellable = true, remap = false)
    private static void telescope$translation(String key, Object[] values, CallbackInfoReturnable<String> cir) {
        String translated = TelescopeTranslations.translate(key);
        if (translated != null) cir.setReturnValue(translated);
    }
}
