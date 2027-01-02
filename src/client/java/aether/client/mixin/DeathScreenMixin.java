package aether.client.mixin;

import aether.client.Death;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.screens.DeathScreen;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(DeathScreen.class)
public class DeathScreenMixin {
	@Inject(method = "render(Lnet/minecraft/client/gui/GuiGraphics;IIF)V", at = @At("HEAD"), cancellable = true)
	private void aether$hideText(GuiGraphics g, int mouseX, int mouseY, float partialTick, CallbackInfo ci) {
		if (Death.watching()) ci.cancel();
	}

	@Inject(method = "renderBackground(Lnet/minecraft/client/gui/GuiGraphics;IIF)V", at = @At("HEAD"), cancellable = true)
	private void aether$hideRed(GuiGraphics g, int mouseX, int mouseY, float partialTick, CallbackInfo ci) {
		if (Death.watching()) ci.cancel();
	}
}
