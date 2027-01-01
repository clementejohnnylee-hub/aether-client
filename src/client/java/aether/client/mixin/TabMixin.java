package aether.client.mixin;

import aether.client.AetherClient;
import aether.client.Badge;
import net.minecraft.network.chat.Component;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.components.PlayerTabOverlay;
import net.minecraft.client.multiplayer.PlayerInfo;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;

/** Shows each player's ping as a number in the player list. */
@Mixin(PlayerTabOverlay.class)
public class TabMixin {
	@Inject(method = "renderPingIcon", at = @At("HEAD"), cancellable = true)
	private void aether$number(GuiGraphics g, int width, int x, int y, PlayerInfo info, CallbackInfo ci) {
		if (!AetherClient.module("tabping").enabled) return;
		ci.cancel();
		Minecraft mc = Minecraft.getInstance();
		String ping = String.valueOf(info.getLatency());
		int color = info.getLatency() < 100 ? 0xFF55FF55 : info.getLatency() < 250 ? 0xFFFFFF55 : 0xFFFF5555;
		g.drawString(mc.font, ping, x + width - mc.font.width(ping) - 1, y, color);
	}

	@Inject(method = "getNameForDisplay", at = @At("RETURN"), cancellable = true)
	private void aether$badge(PlayerInfo info, CallbackInfoReturnable<Component> cir) {
		if (Badge.isYou(info.getProfile().id())) cir.setReturnValue(Badge.before(cir.getReturnValue()));
	}
}
