package aether.client.mixin;

import aether.client.AetherClient;
import net.minecraft.client.MouseHandler;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(MouseHandler.class)
public class MouseHandlerMixin {
	@Inject(method = "onScroll", at = @At("HEAD"), cancellable = true)
	private void aether$zoomScroll(long window, double horizontal, double vertical, CallbackInfo ci) {
		if (AetherClient.scrollZoom(vertical)) ci.cancel();
	}
}
