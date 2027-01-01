package aether.client.mixin;

import aether.client.AetherClient;
import aether.client.Tweaks;
import net.minecraft.client.gui.GuiGraphics;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;

@Mixin(GuiGraphics.class)
public class TooltipMixin {
	@Inject(method = "renderTooltip", at = @At("HEAD"))
	private void aether$shift(CallbackInfo ci) {
		GuiGraphics g = (GuiGraphics) (Object) this;
		g.pose().pushMatrix();
		g.pose().translate(0f, AetherClient.module("tooltips").enabled ? Tweaks.tooltipScroll : 0f);
	}

	@Inject(method = "renderTooltip", at = @At("RETURN"))
	private void aether$unshift(CallbackInfo ci) {
		((GuiGraphics) (Object) this).pose().popMatrix();
	}
}
