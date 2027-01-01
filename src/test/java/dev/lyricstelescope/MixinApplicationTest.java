package dev.lyricstelescope;

import net.fabricmc.loader.api.FabricLoader;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.ValueSource;

import java.lang.reflect.Field;
import java.lang.reflect.Modifier;
import java.util.Arrays;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

/**
 * Loads each hooked class through Fabric Loader, which applies our Mixins to
 * the pinned Minecraft and Show the Lyrics. A changed method signature fails
 * here instead of crashing the game at startup. It doesn't render anything.
 */
public final class MixinApplicationTest {
    @Test void addOnAndPinnedUpstreamAreLoadedTogether() {
        assertTrue(FabricLoader.getInstance().isModLoaded("showlyrics_telescope"));
        assertTrue(FabricLoader.getInstance().isModLoaded("showthelyrics"));
    }

    @Test void settingsAppearInTheRealPositionPage() throws ReflectiveOperationException {
        List<?> pages = (List<?>) Class.forName("com.showthelyrics.gui.MenuPages")
                .getMethod("build", Runnable.class).invoke(null, (Runnable) () -> { });
        long withOurSettings = 0;
        for (Object page : pages) {
            Object id = page.getClass().getMethod("id").invoke(page);
            for (Object row : (List<?>) page.getClass().getMethod("rows").invoke(page)) {
                if (!hasOurLabel(row)) continue;
                assertEquals("place", id);
                withOurSettings++;
            }
        }
        assertTrue(withOurSettings > 10, "Only " + withOurSettings + " add-on rows in the menu");
    }

    private static boolean hasOurLabel(Object row) throws IllegalAccessException {
        for (Class<?> type = row.getClass(); type != Object.class; type = type.getSuperclass()) {
            for (Field field : type.getDeclaredFields()) {
                if (field.getType() != String.class || Modifier.isStatic(field.getModifiers())) continue;
                field.setAccessible(true);
                if (String.valueOf(field.get(row)).startsWith("showlyrics_telescope.")) return true;
            }
        }
        return false;
    }

    @ParameterizedTest
    @ValueSource(strings = {
            "com.showthelyrics.render.Lyrics3DRenderer",
            "com.showthelyrics.render.PreviewState",
            "com.showthelyrics.gui.MenuPages",
            "com.showthelyrics.i18n.Lang",
            "net.minecraft.client.Camera",
            "net.minecraft.client.Minecraft",
            "net.minecraft.client.MouseHandler",
            "net.minecraft.client.renderer.GameRenderer"})
    void hooksApply(String target) throws ClassNotFoundException {
        Class<?> type = Class.forName(target, false, getClass().getClassLoader());
        assertTrue(Arrays.stream(type.getDeclaredMethods())
                        .anyMatch(m -> m.getName().contains("spatial$") || m.getName().contains("telescope$")),
                "No add-on hook was merged into " + target);
    }
}
