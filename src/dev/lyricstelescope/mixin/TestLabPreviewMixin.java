package dev.lyricstelescope.mixin;

import com.showthelyrics.config.LyricsConfig;
import com.showthelyrics.lyrics.Lyrics;
import com.showthelyrics.media.TrackInfo;
import dev.lyricstelescope.TestLab;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

/** Feed test-only original-text fixtures through PreviewState's real 3D route. */
@Mixin(targets = "com.showthelyrics.render.PreviewState", remap = false)
public abstract class TestLabPreviewMixin {
    @Inject(method = "track()Lcom/showthelyrics/media/TrackInfo;", at = @At("HEAD"),
            cancellable = true, remap = false)
    private static void spatial$testTrack(CallbackInfoReturnable<TrackInfo> cir) {
        if (TestLab.isActive()) cir.setReturnValue(TestLab.syntheticTrack());
    }

    @Inject(method = "lyrics()Lcom/showthelyrics/lyrics/Lyrics;", at = @At("HEAD"),
            cancellable = true, remap = false)
    private static void spatial$testLyrics(CallbackInfoReturnable<Lyrics> cir) {
        if (TestLab.isActive()) cir.setReturnValue(TestLab.syntheticLyrics());
    }

    // Run cleanup before PreviewState checks its demo flag when the world changes.
    @Inject(method = "standsIn(Lcom/showthelyrics/media/TrackInfo;Lcom/showthelyrics/lyrics/Lyrics;Lcom/showthelyrics/config/LyricsConfig;)Z",
            at = @At("HEAD"), remap = false)
    private static void spatial$verifyWorld(TrackInfo track, Lyrics lyrics, LyricsConfig config,
                                             CallbackInfoReturnable<Boolean> cir) {
        TestLab.isActive();
    }
}
