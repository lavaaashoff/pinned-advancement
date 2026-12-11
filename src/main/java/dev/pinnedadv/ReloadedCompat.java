package dev.pinnedadv;

import net.fabricmc.loader.api.FabricLoader;
import net.minecraft.advancements.AdvancementHolder;
import net.minecraft.client.gui.screens.Screen;

import java.lang.reflect.Field;
import java.lang.reflect.Method;
import java.util.Optional;

/**
 * Advancements Reloaded replaces the advancement menu with its own screen. No compile-time dependency:
 * the advancement under the mouse is found by reflection (selectedTab → clickOnWidget → holder).
 */
public final class ReloadedCompat {
	public static final boolean LOADED = FabricLoader.getInstance().isModLoaded("advancements_reloaded");
	private static final String SCREEN = "codes.atomys.advr.screens.AdvancementReloadedScreen";

	private static Class<?> screenClass;
	private static Field selectedTab;
	private static Method clickOnWidget, holder;
	private static boolean failed;

	private ReloadedCompat() {}

	public static boolean isScreen(Screen s) {
		return LOADED && s != null && init() && screenClass.isInstance(s);
	}

	/** The advancement under (mx, my) in the Advancements Reloaded screen, or null. */
	public static AdvancementHolder hovered(Screen s, double mx, double my) {
		if (!isScreen(s)) return null;
		try {
			Object tab = ((Optional<?>) selectedTab.get(s)).orElse(null);
			if (tab == null) return null;
			Object widget = clickOnWidget.invoke(tab, 0, 0, mx, my);
			return widget == null ? null : (AdvancementHolder) holder.invoke(widget);
		} catch (Throwable t) {
			fail(t);
			return null;
		}
	}

	private static boolean init() {
		if (screenClass != null) return true;
		if (failed) return false;
		try {
			Class<?> sc = Class.forName(SCREEN);
			Class<?> tc = Class.forName("codes.atomys.advr.screens.AdvancementReloadedTab");
			Class<?> wc = Class.forName("codes.atomys.advr.screens.AdvancementReloadedWidget");
			selectedTab = sc.getDeclaredField("selectedTab");
			selectedTab.setAccessible(true);
			clickOnWidget = tc.getMethod("clickOnWidget", int.class, int.class, double.class, double.class);
			holder = wc.getMethod("holder");
			screenClass = sc;
			return true;
		} catch (Throwable t) {
			fail(t);
			return false;
		}
	}

	private static void fail(Throwable t) {
		if (!failed) PinnedAdvancement.LOGGER.warn("Advancements Reloaded support disabled", t);
		failed = true;
		screenClass = null;
	}
}
