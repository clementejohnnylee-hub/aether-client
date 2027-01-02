package aether.client.mixin;

import aether.client.AetherClient;
import aether.client.Ui;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.screens.LevelLoadingScreen;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(LevelLoadingScreen.class)
public class LevelLoadingMixin {
	@Inject(method = "renderBackground", at = @At("HEAD"), cancellable = true)
	private void aether$sky(GuiGraphics g, int mouseX, int mouseY, float partialTick, CallbackInfo ci) {
		if (!AetherClient.module("menusky").enabled) return;
		Ui.sky(g, g.guiWidth(), g.guiHeight());
		ci.cancel();
	}
}
