package dev.lyricstelescope;

import java.util.function.Supplier;

/**
 * Presentation is chosen when an upstream lyric gets a new world anchor.
 * Camera/spyglass transitions may not change an existing lyric's presentation.
 * This class has no Minecraft dependency so its lifecycle can be regression tested.
 */
public final class LinePresentationState<T> {
    private boolean telescope;
    private T lastRenderedProxy;
    private Object originatingLevel;

    public void begin(boolean scoping, Object level) {
        telescope = scoping;
        lastRenderedProxy = null;
        originatingLevel = level;
    }

    public boolean telescopeLine() { return telescope; }

    public void invalidateIfOtherLevel(Object level) {
        if (originatingLevel != null && level != null && originatingLevel != level) {
            telescope = false;
            lastRenderedProxy = null;
            originatingLevel = level;
        }
    }

    public T render(boolean nowScoping, Supplier<T> telescopeRenderer) {
        if (!telescope) return null;
        if (nowScoping) {
            T newProxy = telescopeRenderer.get();
            if (newProxy != null) lastRenderedProxy = newProxy;
            return newProxy != null ? newProxy : lastRenderedProxy;
        }
        // Preserve last text transform instead of abruptly reverting to ordinary 3D text.
        return lastRenderedProxy;
    }
}
