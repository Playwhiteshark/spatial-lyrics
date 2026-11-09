import dev.lyricstelescope.TelescopeLineGate;
import dev.lyricstelescope.TelescopeSettings;

public final class SpyglassOnlyGateTest {
  public static void main(String[] args) {
    if (TelescopeLineGate.forceScopedLine()) throw new AssertionError("cannot force LINES");
    if (TelescopeLineGate.enforceDepth()) throw new AssertionError("depth override disabled");
    if (TelescopeLineGate.caveRescue(null, null, null) != null) throw new AssertionError("cave rescue disabled");
    if (!TelescopeSettings.booleanValue("spyglass.lockLinePresentation")) throw new AssertionError("lock default");
    System.out.println("PASS: SCATTER, depth and cave experiments excluded");
  }
}
