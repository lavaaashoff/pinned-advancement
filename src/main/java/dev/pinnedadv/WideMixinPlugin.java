package dev.pinnedadv;

import net.fabricmc.loader.api.FabricLoader;
import org.objectweb.asm.tree.ClassNode;
import org.spongepowered.asm.mixin.extensibility.IMixinConfigPlugin;
import org.spongepowered.asm.mixin.extensibility.IMixinInfo;

import java.util.List;
import java.util.Set;

/**
 * Mods that widen or replace the advancement menu themselves: with one installed our *Wide* mixins are skipped.
 * The *Reloaded* mixins only apply when Advancements Reloaded is present.
 */
public final class WideMixinPlugin implements IMixinConfigPlugin {
	@Override
	public boolean shouldApplyMixin(String targetClassName, String mixinClassName) {
		// not via WideScreen: loading it here could pull in Minecraft classes before they are mixed
		if (mixinClassName.endsWith("WideMixin")) return !menuModLoaded();
		if (mixinClassName.endsWith("ReloadedMixin")) return FabricLoader.getInstance().isModLoaded("advancements_reloaded");
		return true;
	}

	public static boolean menuModLoaded() {
		FabricLoader l = FabricLoader.getInstance();
		return l.isModLoaded("advancementinfo") || l.isModLoaded("advancements_reloaded");
	}

	@Override public void onLoad(String mixinPackage) {}
	@Override public String getRefMapperConfig() { return null; }
	@Override public void acceptTargets(Set<String> myTargets, Set<String> otherTargets) {}
	@Override public List<String> getMixins() { return null; }
	@Override public void preApply(String targetClassName, ClassNode targetClass, String mixinClassName, IMixinInfo mixinInfo) {}
	@Override public void postApply(String targetClassName, ClassNode targetClass, String mixinClassName, IMixinInfo mixinInfo) {}
}
