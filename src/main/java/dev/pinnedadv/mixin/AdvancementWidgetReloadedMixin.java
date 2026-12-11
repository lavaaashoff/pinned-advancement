package dev.pinnedadv.mixin;

import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import dev.pinnedadv.PinnedAdvancement;
import dev.pinnedadv.PinnedHud;
import net.minecraft.advancements.AdvancementNode;
import net.minecraft.advancements.DisplayInfo;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.GuiPipeline;
import net.minecraft.resources.Identifier;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Pseudo;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;

/** Blue frame for the pinned advancement in Advancements Reloaded's screen (applied only when that mod is present). */
@Pseudo
@Mixin(targets = "codes.atomys.advr.screens.AdvancementReloadedWidget", remap = false)
public abstract class AdvancementWidgetReloadedMixin {
	@Shadow @Final private AdvancementNode advancement;
	@Shadow @Final private DisplayInfo display;

	@WrapOperation(method = "renderWidgets",
			at = @At(value = "INVOKE", target = "Lnet/minecraft/client/gui/GuiGraphicsExtractor;blitSprite(Lnet/minecraft/client/gui/GuiPipeline;Lnet/minecraft/resources/Identifier;IIII)V"),
			require = 0)
	private void pinnedadv$blueFrame(GuiGraphicsExtractor g, GuiPipeline pipeline, Identifier sprite, int x, int y, int w, int h, Operation<Void> original) {
		if (sprite.getPath().contains("_frame_") && PinnedAdvancement.isPinned(advancement.holder().id())) {
			g.blitSprite(pipeline, PinnedHud.frameSprite(display.type()), x, y, w, h, PinnedHud.PINNED_TINT);
			return;
		}
		original.call(g, pipeline, sprite, x, y, w, h);
	}
}
