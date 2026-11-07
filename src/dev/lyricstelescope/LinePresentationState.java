package dev.lyricstelescope;

import java.util.function.Supplier;

/**
 * Presentation is selected at an upstream lyric anchor event, not every frame.
 * Minecraft-independent lifecycle state for tests and for the gate.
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
        return lastRenderedProxy;
    }
}
