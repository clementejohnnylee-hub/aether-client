package aether.client.mixin;

import aether.client.AetherClient;
import net.minecraft.client.renderer.ScreenEffectRenderer;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(ScreenEffectRenderer.class)
public class FireMixin {
	@Inject(method = "renderFire", at = @At("HEAD"), cancellable = true)
	private static void aether$hide(CallbackInfo ci) {
		if (AetherClient.module("nofire").enabled) ci.cancel();
	}
}
