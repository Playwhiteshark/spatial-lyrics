import dev.lyricstelescope.LinePresentationState;

public final class LinePresentationStateTest {
  public static void main(String[] args) {
    Object world = new Object();
    LinePresentationState<String> state = new LinePresentationState<>();
    state.begin(false, world);
    if (state.telescopeLine()) throw new AssertionError("normal initially");
    if (state.render(true, () -> "must not run") != null) throw new AssertionError("normal line changed on scoping");
    state.begin(true, world);
    if (!state.telescopeLine()) throw new AssertionError("new telescope lyric");
    if (!"A".equals(state.render(true, () -> "A"))) throw new AssertionError("scope first render");
    if (!"A".equals(state.render(false, () -> { throw new AssertionError("cannot rerender after unscope"); }))) throw new AssertionError("scope transformation lost");
    if (!"A".equals(state.render(true, () -> null))) throw new AssertionError("temporary missing proxy lost state");
    state.invalidateIfOtherLevel(new Object());
    if (state.telescopeLine()) throw new AssertionError("stale dimension lyric");
    state.begin(false, world);
    if (state.render(true, () -> "bad") != null) throw new AssertionError("new normal lyric modified");
    System.out.println("PASS: original lyric remains in its mode until next line / level change");
  }
}
