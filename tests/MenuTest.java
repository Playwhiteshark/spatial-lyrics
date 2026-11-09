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
    if (added.size()!=15) throw new AssertionError("expected 15 rows, got "+added.size());
    if (!added.get(0).label.equals("original advanced")) throw new AssertionError("original settings lost");
    int toggles=0, sliders=0, buttons=0;
    for (Row row: added) {
        if (row instanceof ToggleRow toggle) {
            toggles++;
            if (toggle.label.equals("showlyrics_telescope.option.spyglass")) {
                if (!toggle.field.get()) throw new AssertionError("spyglass should default ON");
            }
        }
        if (row instanceof SliderRow slider) {
            sliders++;
            if (slider.label.equals("showlyrics_telescope.option.proxy")) {
                slider.field.set(72.0);
                if (TelescopeSettings.numberValue("spyglass.proxyRenderDistanceBlocks")!=72.0) throw new AssertionError("slider not stored");
            }
            if (slider.label.equals("showlyrics_telescope.option.variety")) {
                if (TelescopeSettings.numberValue("spyglass.positionVarietyPercent") != 70.0)
                    throw new AssertionError("70% default variety");
                slider.field.set(0.0);
                if (TelescopeSettings.numberValue("spyglass.positionVarietyPercent") != 0.0)
                    throw new AssertionError("0% legacy option not stored");
            }
        }
        if (row instanceof ButtonRow button) {
            buttons++;button.action.run();
        }
    }
    if (toggles!=2 || sliders!=5 || buttons!=3) throw new AssertionError("wrong controls");
    if (!TelescopeSettings.booleanValue("spyglass.lockLinePresentation")) throw new AssertionError("line lock must default ON");
    if (TelescopeSettings.booleanValue("spyglass.forceLineLayout")) throw new AssertionError("SCATTER must remain available");
    if (TelescopeSettings.numberValue("spyglass.proxyRenderDistanceBlocks")!=64.0) throw new AssertionError("reset slider");
    if (TelescopeSettings.numberValue("spyglass.positionVarietyPercent")!=70.0)
        throw new AssertionError("reset should restore 70% variety");
    Path conf=tmp.resolve("config/showlyrics-telescope.properties");
    if (!Files.exists(conf)) throw new AssertionError("expected config on disk");
    if (!"SPATIAL LYRICS — SPYGLASS".equals(TelescopeTranslations.translate("showlyrics_telescope.header"))) throw new AssertionError("i18n");
    System.out.println("PASS: advanced page, originals retained, 2 toggles, 5 sliders, 3 buttons, persistent config, reset, translations");
 }
}
