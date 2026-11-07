import dev.lyricstelescope.LinePresentationState;

public final class LinePresentationStateTest {
  public static void main(String[] args) {
    Object world = new Object();
    LinePresentationState<String> state = new LinePresentationState<>();
    state.begin(false,world);
    if (state.telescopeLine()) throw new AssertionError("normal initially");
    if (state.render(true, () -> "must not run")!=null) throw new AssertionError("normal line changed when scoping");
    state.begin(true,world);
    if (!state.telescopeLine()) throw new AssertionError("new telescope line");
    if (!"A".equals(state.render(true, () -> "A"))) throw new AssertionError("scope rendered wrong");
    if (!"A".equals(state.render(false, () -> { throw new AssertionError("should not render when scope dropped"); }))) throw new AssertionError("scope switch changed proxy");
    if (!"A".equals(state.render(true, () -> null))) throw new AssertionError("temporary null proxy should not change presentation");
    if (!"B".equals(state.render(true, () -> "B"))) throw new AssertionError("resume scope");
    state.invalidateIfOtherLevel(new Object());
    if (state.telescopeLine() || state.render(false, () -> "bad")!=null) throw new AssertionError("dimension change stale");
    state.begin(false,world);
    if (state.render(true, () -> "bad")!=null) throw new AssertionError("later line changed on scope");
    System.out.println("PASS: per-line latch, scope enter/leave, proxy persistence, next line, level change");
  }
}
