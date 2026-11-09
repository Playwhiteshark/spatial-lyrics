import java.nio.file.*;
import java.util.*;
import dev.lyricstelescope.*;
import com.showthelyrics.gui.MenuPages.Page;
import com.showthelyrics.gui.controls.*;

public class MenuTest {
 public static void main(String[] args) throws Exception {
    Path tmp=Files.createTempDirectory("showlyrics-menu-test-");
    System.setProperty("user.dir",tmp.toString());
    List<Page> pages = new ArrayList<>();
    pages.add(new Page("general",new String[]{"g"},List.of(new Row("original general"))));
    pages.add(new Page("advanced",new String[]{"a"},List.of(new Row("original advanced"))));
    TelescopeMenu.appendToAdvanced((List) pages);
    if (pages.size()!=2 || !pages.get(1).id().equals("advanced")) throw new AssertionError("page lost");
    List<Row> added = pages.get(1).rows();
    if (added.size()!=18) throw new AssertionError("expected 16 rows, got "+added.size());
    if (!added.get(0).label.equals("original advanced")) throw new AssertionError("original settings lost");
    int toggles=0, sliders=0, buttons=0;
    for (Row row: added) {
        if (row instanceof ToggleRow toggle) {
            toggles++;
            if (toggle.label.equals("showlyrics_telescope.option.caves")) {
                if (toggle.field.get()) throw new AssertionError("caves must default to false");
                toggle.field.set(true);
                if (!TelescopeSettings.booleanValue("caves.enabled")) throw new AssertionError("menu change not stored");
            }
        }
        if (row instanceof SliderRow slider) {
            sliders++;
            if (slider.label.equals("showlyrics_telescope.option.proxy")) {
                slider.field.set(72.0);
                if (TelescopeSettings.numberValue("spyglass.proxyRenderDistanceBlocks")!=72.0) throw new AssertionError("slider not stored");
            }
        }
        if (row instanceof ButtonRow button) {
            buttons++;button.action.run();
        }
    }
    if (toggles!=8 || sliders!=6 || buttons!=1) throw new AssertionError("wrong controls");
    if (TelescopeSettings.booleanValue("spyglass.forceLineLayout")) throw new AssertionError("original SCATTER layout must survive");
    if (TelescopeSettings.booleanValue("mobs.depthOcclusionEnabled")) throw new AssertionError("depth should be opt-in by default");
    if (!TelescopeSettings.booleanValue("follow.elytraAware")) throw new AssertionError("elytra setting");
    if (TelescopeSettings.numberValue("caves.minimumDistanceBlocks") != 6) throw new AssertionError("cave minimum");
    if (!TelescopeSettings.booleanValue("spyglass.lockLinePresentation")) throw new AssertionError("line lock default/reset");
    if (!TelescopeSettings.booleanValue("follow.onFoot.enabled") || !TelescopeSettings.booleanValue("follow.spyglass.stationary")) throw new AssertionError("follow defaults");
    if (TelescopeSettings.numberValue("follow.onFoot.sprintStrengthPercent") != 20) throw new AssertionError("follow amount default");
    if (TelescopeSettings.booleanValue("caves.enabled")) throw new AssertionError("reset did not work");
    if (TelescopeSettings.numberValue("spyglass.proxyRenderDistanceBlocks")!=64.0) throw new AssertionError("reset slider");
    Path conf=tmp.resolve("config/showlyrics-telescope.properties");
    if (!Files.exists(conf)) throw new AssertionError("expected config on disk");
    if (!"Depth-tested lyrics".equals(TelescopeTranslations.translate("showlyrics_telescope.option.mobs"))) throw new AssertionError("i18n");
    System.out.println("PASS: advanced page, originals retained, 8 toggles, 6 sliders, persistent config, reset, translations");
 }
}
