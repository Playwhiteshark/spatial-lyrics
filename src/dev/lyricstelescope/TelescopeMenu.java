package dev.lyricstelescope;

import java.lang.reflect.Constructor;
import java.lang.reflect.Method;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;
import java.util.function.BiConsumer;
import java.util.function.BooleanSupplier;
import java.util.function.DoubleFunction;
import java.util.function.Function;
import java.util.function.Supplier;

/**
 * Extends the ORIGINAL mod's Advanced page, reusing its Row, Field and Page
 * controls instead of installing Mod Menu or replacing the existing GUI.
 * Reflection here deliberately isolates v0.1.1 from the upstream 26.3 class
 * version (Java 25) while this repair is built on a JDK 21-only host.
 */
public final class TelescopeMenu {
    private TelescopeMenu() {}

    @SuppressWarnings({"rawtypes", "unchecked"})
    public static void appendToAdvanced(List pages) {
        try {
            Class<?> rowType = Class.forName("com.showthelyrics.gui.controls.Row");
            Class<?> fieldType = Class.forName("com.showthelyrics.gui.controls.Field");
            Class<?> toggleType = Class.forName("com.showthelyrics.gui.controls.ToggleRow");
            Class<?> sliderType = Class.forName("com.showthelyrics.gui.controls.SliderRow");
            Class<?> headerType = Class.forName("com.showthelyrics.gui.controls.HeaderRow");
            Class<?> noteType = Class.forName("com.showthelyrics.gui.controls.NoteRow");
            Class<?> buttonType = Class.forName("com.showthelyrics.gui.controls.ButtonRow");
            Method fieldFactory = fieldType.getMethod("of", Function.class, BiConsumer.class);
            Constructor<?> toggleConstructor = toggleType.getConstructor(String.class, fieldType);
            Constructor<?> sliderConstructor = sliderType.getConstructor(String.class, fieldType,
                    double.class, double.class, double.class, DoubleFunction.class);
            for (int index = 0; index < pages.size(); index++) {
                Object existing = pages.get(index);
                Class<?> pageType = existing.getClass();
                if (!"advanced".equals(pageType.getMethod("id").invoke(existing))) continue;
                List<Object> combined = new ArrayList<>((List<?>) pageType.getMethod("rows").invoke(existing));
                combined.add(headerType.getConstructor(String.class).newInstance("showlyrics_telescope.header"));
                combined.add(noteType.getConstructor(Supplier.class).newInstance(
                        (Supplier<String>) () -> "Add-on options (saved immediately; no Mod Menu needed)."));
                addToggle(combined, fieldFactory, toggleConstructor, "spyglass.enabled", "spyglass");
                addToggle(combined, fieldFactory, toggleConstructor, "spyglass.lockLinePresentation", "lineLock");
                addToggle(combined, fieldFactory, toggleConstructor, "spyglass.forceLineLayout", "oneLine");
                addToggle(combined, fieldFactory, toggleConstructor, "mobs.depthOcclusionEnabled", "mobs");
                addToggle(combined, fieldFactory, toggleConstructor, "caves.enabled", "caves");
                addToggle(combined, fieldFactory, toggleConstructor, "follow.onFoot.enabled", "runningFollow");
                addSlider(combined, fieldFactory, sliderConstructor, "follow.onFoot.sprintStrengthPercent", "runningStrength", 0, 100, 5);
                addToggle(combined, fieldFactory, toggleConstructor, "follow.spyglass.stationary", "stationarySpyglass");
                addToggle(combined, fieldFactory, toggleConstructor, "follow.elytraAware", "elytraAware");
                addSlider(combined, fieldFactory, sliderConstructor, "caves.minimumDistanceBlocks", "caveMinimum", 2, 12, 1);
                addSlider(combined, fieldFactory, sliderConstructor, "spyglass.skyAnchorDistanceBlocks", "sky", 32, 512, 16);
                addSlider(combined, fieldFactory, sliderConstructor, "spyglass.proxyRenderDistanceBlocks", "proxy", 8, 112, 4);
                addSlider(combined, fieldFactory, sliderConstructor, "spyglass.apparentDistanceBlocks", "apparent", 12, 120, 3);
                addSlider(combined, fieldFactory, sliderConstructor, "spyglass.surfaceOffsetBlocks", "offset", 0.08, 1.2, 0.04);
                combined.add(buttonType.getConstructor(String.class, Supplier.class, Supplier.class,
                        BooleanSupplier.class, Runnable.class).newInstance(
                        "showlyrics_telescope.reset",
                        (Supplier<String>) () -> "Restore Telescope defaults",
                        (Supplier<String>) () -> "Reset",
                        (BooleanSupplier) () -> true,
                        (Runnable) TelescopeSettings::reset));
                Object updated = pageType.getConstructor(String.class, String[].class, List.class)
                        .newInstance("advanced", pageType.getMethod("icon").invoke(existing), combined);
                pages.set(index, updated);
                return;
            }
            System.err.println("[Show Lyrics Telescope] Advanced tab not found; add-on controls unavailable");
        } catch (ReflectiveOperationException | RuntimeException failure) {
            System.err.println("[Show Lyrics Telescope] Could not add Advanced tab controls: " + failure);
        }
    }

    private static void addToggle(List<Object> rows, Method factory, Constructor<?> constructor,
                                  String key, String label) throws ReflectiveOperationException {
        Function<Object, Boolean> getter = ignored -> TelescopeSettings.booleanValue(key);
        BiConsumer<Object, Boolean> setter = (ignored, value) -> TelescopeSettings.setBoolean(key, value);
        Object field = factory.invoke(null, getter, setter);
        rows.add(constructor.newInstance("showlyrics_telescope.option." + label, field));
    }

    private static void addSlider(List<Object> rows, Method factory, Constructor<?> constructor,
                                  String key, String label, double min, double max, double step)
            throws ReflectiveOperationException {
        Function<Object, Double> getter = ignored -> TelescopeSettings.numberValue(key);
        BiConsumer<Object, Double> setter = (ignored, value) -> TelescopeSettings.setNumber(key, value);
        Object field = factory.invoke(null, getter, setter);
        DoubleFunction<String> formatter = val -> label.equals("runningStrength") ? String.format(Locale.ROOT, "%.0f%%", val) : label.equals("offset")
                ? String.format(Locale.ROOT, "%.2f blocks", val)
                : String.format(Locale.ROOT, "%.0f blocks", val);
        rows.add(constructor.newInstance("showlyrics_telescope.option." + label, field, min, max, step, formatter));
    }
}
