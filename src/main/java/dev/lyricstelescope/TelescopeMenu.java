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
                // This is the ORIGINAL normal-mode anchor-follow engine.
                // Only its activation speed threshold is widened on foot;
                // no alternate anchor placement or camera-relative renderer.
                combined.add(headerType.getConstructor(String.class).newInstance("showlyrics_telescope.normal.header"));
                combined.add(noteType.getConstructor(Supplier.class).newInstance(
                        (Supplier<String>) () -> "0–100% of the original Anchor Follow strength while on foot. Elytra unchanged."));
                addToggle(combined, fieldFactory, toggleConstructor,
                        "normal.earlyFollowEnabled", "earlyFollow");
                addSlider(combined, fieldFactory, sliderConstructor,
                        "normal.followStartSpeed", "followStart", 2.0, 7.0, 0.5);
                addSlider(combined, fieldFactory, sliderConstructor,
                        "normal.followIntensityPercent", "followIntensity", 0.0, 100.0, 5.0);
                combined.add(headerType.getConstructor(String.class).newInstance("showlyrics_telescope.header"));
                combined.add(noteType.getConstructor(Supplier.class).newInstance(
                        (Supplier<String>) () -> "Spyglass only: other rendering experiments are intentionally disabled."));
                addToggle(combined, fieldFactory, toggleConstructor, "spyglass.enabled", "spyglass");
                addToggle(combined, fieldFactory, toggleConstructor, "spyglass.lockLinePresentation", "lineLock");
                addSlider(combined, fieldFactory, sliderConstructor, "spyglass.positionVarietyPercent", "variety", 0, 100, 10);
                addSlider(combined, fieldFactory, sliderConstructor, "spyglass.skyAnchorDistanceBlocks", "sky", 32, 512, 16);
                addSlider(combined, fieldFactory, sliderConstructor, "spyglass.proxyRenderDistanceBlocks", "proxy", 8, 112, 4);
                addSlider(combined, fieldFactory, sliderConstructor, "spyglass.apparentDistanceBlocks", "apparent", 12, 120, 3);
                addSlider(combined, fieldFactory, sliderConstructor, "spyglass.surfaceOffsetBlocks", "offset", 0.08, 1.2, 0.04);
                combined.add(headerType.getConstructor(String.class).newInstance("showlyrics_telescope.flight.header"));
                combined.add(noteType.getConstructor(Supplier.class).newInstance(
                        (Supplier<String>) () -> "Automatic chooses World-fixed or Strong follow once per flying lyric."));
                combined.add(buttonType.getConstructor(String.class, Supplier.class, Supplier.class,
                        BooleanSupplier.class, Runnable.class).newInstance(
                        "showlyrics_telescope.option.flightMode",
                        (Supplier<String>) () -> "Flight stabilization",
                        (Supplier<String>) TelescopeSettings::flightStabilizationLabel,
                        (BooleanSupplier) () -> true,
                        (Runnable) TelescopeSettings::cycleFlightStabilizationMode));
                combined.add(buttonType.getConstructor(String.class, Supplier.class, Supplier.class,
                        BooleanSupplier.class, Runnable.class).newInstance(
                        "showlyrics_telescope.reset",
                        (Supplier<String>) () -> "Restore Spatial Lyrics defaults",
                        (Supplier<String>) () -> "Reset",
                        (BooleanSupplier) () -> true,
                        (Runnable) TelescopeSettings::reset));

                combined.add(headerType.getConstructor(String.class).newInstance("showlyrics_telescope.lighting.header"));
                combined.add(noteType.getConstructor(Supplier.class).newInstance(
                        (Supplier<String>) LightingCompatibility::notice));
                combined.add(noteType.getConstructor(Supplier.class).newInstance(
                        (Supplier<String>) () -> "Iris: " + LightingCompatibility.currentPackLabel()));
                combined.add(noteType.getConstructor(Supplier.class).newInstance(
                        (Supplier<String>) LightingCompatibility::generatedLabel));
                combined.add(noteType.getConstructor(Supplier.class).newInstance(
                        (Supplier<String>) LightingCompatibility::stateLabel));
                combined.add(buttonType.getConstructor(String.class, Supplier.class, Supplier.class,
                        BooleanSupplier.class, Runnable.class).newInstance(
                        "showlyrics_telescope.lighting.iris",
                        (Supplier<String>) () -> "Shader selection",
                        (Supplier<String>) () -> "Open Iris",
                        (BooleanSupplier) () -> true,
                        (Runnable) LightingCompatibility::openIrisScreen));
                combined.add(buttonType.getConstructor(String.class, Supplier.class, Supplier.class,
                        BooleanSupplier.class, Runnable.class).newInstance(
                        "showlyrics_telescope.lighting.prepare",
                        (Supplier<String>) () -> "Make reversible local copy",
                        (Supplier<String>) LightingCompatibility::setupLabel,
                        (BooleanSupplier) LightingCompatibility::canPrepare,
                        (Runnable) LightingCompatibility::preparePressed));
                combined.add(buttonType.getConstructor(String.class, Supplier.class, Supplier.class,
                        BooleanSupplier.class, Runnable.class).newInstance(
                        "showlyrics_telescope.lighting.enable",
                        (Supplier<String>) () -> "Shadow-free lyrics",
                        (Supplier<String>) LightingCompatibility::enableLabel,
                        (BooleanSupplier) () -> TelescopeSettings.booleanValue("lighting.complementaryUnlitEnabled") || LightingCompatibility.canEnable(),
                        (Runnable) LightingCompatibility::enableOrRestore));
                combined.add(buttonType.getConstructor(String.class, Supplier.class, Supplier.class,
                        BooleanSupplier.class, Runnable.class).newInstance(
                        "showlyrics_telescope.lighting.restore",
                        (Supplier<String>) () -> "Safety / undo",
                        (Supplier<String>) () -> "Restore original now",
                        (BooleanSupplier) () -> true,
                        (Runnable) LightingCompatibility::restore));
                combined.add(headerType.getConstructor(String.class).newInstance("showlyrics_telescope.motion.header"));
                combined.add(noteType.getConstructor(Supplier.class).newInstance(
                        (Supplier<String>) () -> "Opt-in LOCAL recording; positions relative to session start. 20 Hz physics, frame and 2 Hz environment samples."));
                combined.add(buttonType.getConstructor(String.class, Supplier.class, Supplier.class,
                        BooleanSupplier.class, Runnable.class).newInstance(
                        "showlyrics_telescope.motion.rate",
                        (Supplier<String>) () -> "Frame sample target",
                        (Supplier<String>) MotionTelemetry::rateLabel,
                        (BooleanSupplier) () -> !MotionTelemetry.isRecording(),
                        (Runnable) MotionTelemetry::cycleRate));
                combined.add(buttonType.getConstructor(String.class, Supplier.class, Supplier.class,
                        BooleanSupplier.class, Runnable.class).newInstance(
                        "showlyrics_telescope.motion.toggle",
                        (Supplier<String>) MotionTelemetry::toggleLabel,
                        (Supplier<String>) MotionTelemetry::statusText,
                        (BooleanSupplier) () -> true,
                        (Runnable) MotionTelemetry::toggle));
                // Test-only fixture uses PreviewState and the real world 3D renderer.
                // The interval selection and active test never modify saved config.
                combined.add(headerType.getConstructor(String.class).newInstance("showlyrics_telescope.testlab.header"));
                combined.add(noteType.getConstructor(Supplier.class).newInstance(
                        (Supplier<String>) () -> "Run eight sample lyrics in-world; no song or Spotify needed."));
                combined.add(buttonType.getConstructor(String.class, Supplier.class, Supplier.class,
                        BooleanSupplier.class, Runnable.class).newInstance(
                        "showlyrics_telescope.testlab.interval",
                        (Supplier<String>) () -> "Sample interval",
                        (Supplier<String>) TestLab::intervalLabel,
                        (BooleanSupplier) () -> !TestLab.isActive(),
                        (Runnable) TestLab::nextInterval));
                combined.add(buttonType.getConstructor(String.class, Supplier.class, Supplier.class,
                        BooleanSupplier.class, Runnable.class).newInstance(
                        "showlyrics_telescope.testlab.startstop",
                        (Supplier<String>) TestLab::statusText,
                        (Supplier<String>) TestLab::toggleLabel,
                        (BooleanSupplier) () -> true,
                        (Runnable) TestLab::toggle));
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
        DoubleFunction<String> formatter = val -> label.equals("offset")
                ? String.format(Locale.ROOT, "%.2f blocks", val)
                : label.equals("variety") || label.equals("followIntensity")
                ? String.format(Locale.ROOT, "%.0f%%", val)
                : label.equals("followStart")
                ? String.format(Locale.ROOT, "%.1f blocks/s", val)
                : String.format(Locale.ROOT, "%.0f blocks", val);
        rows.add(constructor.newInstance("showlyrics_telescope.option." + label, field, min, max, step, formatter));
    }
}
