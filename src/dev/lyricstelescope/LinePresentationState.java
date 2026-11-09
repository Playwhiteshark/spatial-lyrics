package dev.lyricstelescope;

import java.util.function.Supplier;

/** Select presentation at the lyric anchor event rather than per rendered frame. */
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
