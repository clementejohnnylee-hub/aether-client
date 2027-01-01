package aether.client.mixin;

import aether.client.AetherClient;
import net.minecraft.client.Camera;
import net.minecraft.client.renderer.GameRenderer;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(GameRenderer.class)
public class GameRendererMixin {
	@Inject(method = "renderLevel(Lnet/minecraft/client/DeltaTracker;)V", at = @At("TAIL"))
	private void aether$blur(net.minecraft.client.DeltaTracker delta, CallbackInfo ci) {
		aether.client.Visuals.postEffects();
	}

	@Inject(method = "getFov", at = @At("RETURN"), cancellable = true)
	private void aether$zoom(Camera camera, float partialTick, boolean useFovSetting, CallbackInfoReturnable<Float> cir) {
		// The call without the FOV setting is for the held item.
		if (useFovSetting) cir.setReturnValue(cir.getReturnValue() / AetherClient.zoomDivisor());
	}
}
