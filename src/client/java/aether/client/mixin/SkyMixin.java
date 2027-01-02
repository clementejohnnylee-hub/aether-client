package aether.client.mixin;

import aether.client.AetherClient;
import aether.client.Ui;
import aether.client.gui.TitleMenuScreen;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.screens.Screen;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(Screen.class)
public class SkyMixin {
	@Inject(method = "renderPanorama", at = @At("HEAD"), cancellable = true)
	private void aether$sky(GuiGraphics g, float partialTick, CallbackInfo ci) {
		// The main menu keeps the game's own world view.
		if ((Object) this instanceof TitleMenuScreen || !AetherClient.module("menusky").enabled) return;
		Ui.sky(g, g.guiWidth(), g.guiHeight());
		ci.cancel();
	}
}
